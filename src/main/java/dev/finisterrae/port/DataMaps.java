package dev.finisterrae.port;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The two NeoForge data maps the mod ships, read from the same files on Forge 1.20.1:
 * data/&lt;ns&gt;/data_maps/block/strippables.json and data/&lt;ns&gt;/data_maps/item/furnace_fuels.json.
 * Datapacks can still add to or replace them.
 */
public final class DataMaps {
    private static volatile Map<Block, Block> strippables = Map.of();
    private static volatile Map<Item, Integer> fuels = Map.of();

    private DataMaps() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> {
            e.addListener(new Reader("data_maps/block"));
            e.addListener(new Reader("data_maps/item"));
        });
        MinecraftForge.EVENT_BUS.addListener(DataMaps::strip);
        MinecraftForge.EVENT_BUS.addListener(DataMaps::fuel);
    }

    private static void strip(BlockEvent.BlockToolModificationEvent e) {
        if (e.getToolAction() != ToolActions.AXE_STRIP) {
            return;
        }
        BlockState state = e.getState();
        Block to = strippables.get(state.getBlock());
        if (to != null) {
            BlockState out = to.defaultBlockState();
            if (state.hasProperty(RotatedPillarBlock.AXIS) && out.hasProperty(RotatedPillarBlock.AXIS)) {
                out = out.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
            }
            e.setFinalState(out);
        }
    }

    private static void fuel(FurnaceFuelBurnTimeEvent e) {
        Integer t = fuels.get(e.getItemStack().getItem());
        if (t != null) {
            e.setBurnTime(t);
        }
    }

    private static final class Reader extends SimpleJsonResourceReloadListener {
        private final boolean blocks;

        Reader(String dir) {
            super(new com.google.gson.Gson(), dir);
            this.blocks = dir.endsWith("block");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            String want = this.blocks ? "strippables" : "furnace_fuels";
            Map<Block, Block> strip = new HashMap<>();
            Map<Item, Integer> fuel = new HashMap<>();
            files.forEach((id, json) -> {
                if (!id.getPath().equals(want) || !json.isJsonObject()) {
                    return;
                }
                JsonObject root = json.getAsJsonObject();
                if (root.has("replace") && root.get("replace").getAsBoolean()) {
                    strip.clear();
                    fuel.clear();
                }
                if (!root.has("values")) {
                    return;
                }
                for (Map.Entry<String, JsonElement> v : root.getAsJsonObject("values").entrySet()) {
                    ResourceLocation key = ResourceLocation.tryParse(v.getKey());
                    if (key == null || !v.getValue().isJsonObject()) {
                        continue;
                    }
                    JsonObject o = v.getValue().getAsJsonObject();
                    if (this.blocks && o.has("stripped_block")) {
                        Block from = ForgeRegistries.BLOCKS.getValue(key);
                        Block to = ForgeRegistries.BLOCKS.getValue(ResourceLocation.tryParse(o.get("stripped_block").getAsString()));
                        if (from != null && to != null && ForgeRegistries.BLOCKS.containsKey(key)) {
                            strip.put(from, to);
                        }
                    } else if (!this.blocks && o.has("burn_time")) {
                        Item item = ForgeRegistries.ITEMS.getValue(key);
                        if (item != null && ForgeRegistries.ITEMS.containsKey(key)) {
                            fuel.put(item, o.get("burn_time").getAsInt());
                        }
                    }
                }
            });
            if (this.blocks) {
                strippables = Map.copyOf(strip);
            } else {
                fuels = Map.copyOf(fuel);
            }
        }
    }
}
