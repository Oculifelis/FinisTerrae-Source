package dev.finisterrae.compat;

import com.fundamentum.recipeview.RecipeViews;
import com.fundamentum.recipeview.ViewCategory;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.edge.VoidCatches;
import dev.finisterrae.edge.VoidTransmutation;
import dev.finisterrae.phased.Lighthouses;
import dev.finisterrae.phased.Scorch;
import dev.finisterrae.phased.VoidOil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Recipe viewer pages through Fundamentum, which shows them in JEI and REI when either is installed and does nothing
 * otherwise. Every page reads a datapack table that is synced to clients, so pack changes show up after /reload or on
 * joining a server: void fishing (finisterrae/void_catches), void transmutation, lighthouse fuels, wick charges, scorch
 * and boiling void oil.
 */
public final class FTViews {
    public static final String FISHING = "finisterrae:void_fishing";
    public static final String TRANSMUTATION = "finisterrae:void_transmutation";
    public static final String FUEL = "finisterrae:lighthouse_fuel";
    public static final String CHARGE = "finisterrae:wick_charge";
    public static final String SCORCH = "finisterrae:scorch";
    public static final String BOILING = "finisterrae:void_oil_boiling";

    private static final ResourceLocation END_TAG = ResourceLocation.withDefaultNamespace("is_end");

    private FTViews() {}

    public static void init() {
        fishing();
        transmutation();
        fuels();
        charges();
        scorch();
        boiling();
        RecipeViews.info(() -> stacks("finisterrae:void_iron_block"),
            () -> List.of(Component.translatable("info.finisterrae.void_iron_block")));
        RecipeViews.info(() -> stacks("finisterrae:void_brine_bucket"),
            () -> List.of(Component.translatable("info.finisterrae.void_brine")));
        RecipeViews.info(() -> stacks("finisterrae:spectral_bell"),
            () -> List.of(Component.translatable("info.finisterrae.spectral_bell")));
    }

    private static void fishing() {
        ViewCategory<Map.Entry<ResourceLocation, JsonObject>> c = RecipeViews.<Map.Entry<ResourceLocation, JsonObject>>category(FISHING)
            .title(Component.translatable("view.finisterrae.void_fishing"))
            .icon(() -> stack("finisterrae:void_rod"))
            .size(160, 64)
            .arrow(46, 4, 0)
            .catalysts(() -> stacks("finisterrae:void_rod"));
        int rod = c.input(4, 4);
        int lure = c.input(24, 4);
        int out = c.output(80, 4);
        c.recipes(() -> sorted(VoidCatches.TABLE.rawEntries(), e -> !display(e).isEmpty()))
            .key(e -> e.getKey().getNamespace() + "/" + e.getKey().getPath())
            .fill((e, page) -> {
                JsonObject j = e.getValue();
                page.items(rod, stacks("finisterrae:void_rod"));
                if (j.has("offhand")) {
                    page.items(lure, itemsOf(j.get("offhand").getAsString()));
                }
                page.items(out, display(e));
                page.text(Component.translatable("view.finisterrae.weight", j.has("weight") ? j.get("weight").getAsInt() : 1), 104, 8);
                page.text(where(j), 2, 26);
                page.text(when(j), 2, 38);
                if (j.has("serpent") && j.get("serpent").getAsBoolean()) {
                    page.text(Component.translatable("view.finisterrae.serpent"), 2, 50);
                }
            });
    }

    private static void transmutation() {
        ViewCategory<Map.Entry<ResourceLocation, JsonObject>> c = RecipeViews.<Map.Entry<ResourceLocation, JsonObject>>category(TRANSMUTATION)
            .title(Component.translatable("view.finisterrae.void_transmutation"))
            .icon(() -> stack("finisterrae:void_iron_block"))
            .size(130, 40)
            .arrow(46, 4, 0);
        int in = c.input(4, 4);
        int out = c.output(80, 4);
        c.recipes(() -> sorted(VoidTransmutation.TABLE.rawEntries(), e -> has(e.getValue(), "input") && has(e.getValue(), "output")))
            .key(e -> e.getKey().getNamespace() + "/" + e.getKey().getPath())
            .fill((e, page) -> {
                JsonObject j = e.getValue();
                page.items(in, stacks(j.get("input").getAsString()));
                page.items(out, stacks(j.get("output").getAsString()));
                double depth = j.has("depth") ? j.get("depth").getAsDouble() : 8;
                page.text(Component.translatable("view.finisterrae.void_transmutation.depth", (int) Math.round(depth)), 2, 26);
            });
    }

    private static void fuels() {
        ViewCategory<ItemStack> c = RecipeViews.<ItemStack>category(FUEL)
            .title(Component.translatable("view.finisterrae.lighthouse_fuel"))
            .icon(() -> stack("finisterrae:lighthouse_wick"))
            .size(130, 40)
            .catalysts(() -> stacks("finisterrae:lighthouse_wick"));
        int in = c.input(4, 4);
        c.recipes(FTViews::fuelStacks)
            .key(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace(':', '/'))
            .fill((s, page) -> {
                page.item(in, s);
                int ticks = Lighthouses.burnTicks(s);
                page.text(Component.translatable("view.finisterrae.lighthouse_fuel.time", ticks / 1200), 28, 8);
            });
    }

    private static void charges() {
        ViewCategory<Map.Entry<ResourceLocation, JsonObject>> c = RecipeViews.<Map.Entry<ResourceLocation, JsonObject>>category(CHARGE)
            .title(Component.translatable("view.finisterrae.wick_charge"))
            .icon(() -> stack("finisterrae:lighthouse_wick"))
            .size(130, 40)
            .arrow(46, 4, 0)
            .catalysts(() -> stacks("finisterrae:lighthouse_wick"));
        int in = c.input(4, 4);
        int out = c.output(80, 4);
        c.recipes(() -> sorted(Lighthouses.CHARGES.rawEntries(), e -> loaded(e.getValue()) && has(e.getValue(), "input")
                && has(e.getValue(), "output")))
            .key(e -> e.getKey().getNamespace() + "/" + e.getKey().getPath())
            .fill((e, page) -> {
                JsonObject j = e.getValue();
                page.items(in, stacks(j.get("input").getAsString()));
                int count = j.has("count") ? j.get("count").getAsInt() : 1;
                page.items(out, stacks(j.get("output").getAsString()).stream().map(s -> s.copyWithCount(count)).toList());
                page.text(Component.translatable("view.finisterrae.wick_charge.note"), 2, 26);
            });
    }

    private static void scorch() {
        ViewCategory<Map.Entry<ResourceLocation, JsonObject>> c = RecipeViews.<Map.Entry<ResourceLocation, JsonObject>>category(SCORCH)
            .title(Component.translatable("view.finisterrae.scorch"))
            .icon(() -> stack("finisterrae:void_oil"))
            .size(130, 40)
            .arrow(46, 4, 0)
            .catalysts(() -> {
                List<ItemStack> list = new ArrayList<>(stacks("finisterrae:void_oil"));
                list.addAll(stacks("minecraft:flint_and_steel"));
                return list;
            });
        int in = c.input(4, 4);
        int out = c.output(80, 4);
        c.recipes(() -> sorted(Scorch.TABLE.rawEntries(), e -> has(e.getValue(), "from") && has(e.getValue(), "to")))
            .key(e -> e.getKey().getNamespace() + "/" + e.getKey().getPath())
            .fill((e, page) -> {
                JsonObject j = e.getValue();
                page.items(in, stacks(j.get("from").getAsString()));
                page.items(out, stacks(j.get("to").getAsString()));
                boolean oil = !j.has(Scorch.OIL) || j.get(Scorch.OIL).getAsBoolean();
                boolean beam = !j.has(Scorch.BEAM) || j.get(Scorch.BEAM).getAsBoolean();
                String key = oil && beam ? "both" : oil ? "oil" : "beam";
                page.text(Component.translatable("view.finisterrae.scorch." + key), 2, 26);
            });
    }

    private static void boiling() {
        ViewCategory<Integer> c = RecipeViews.<Integer>category(BOILING)
            .title(Component.translatable("view.finisterrae.void_oil_boiling"))
            .icon(() -> stack("finisterrae:void_oil"))
            .size(130, 52)
            .arrow(46, 4, 0)
            .catalysts(() -> {
                List<ItemStack> list = new ArrayList<>(stacks("minecraft:cauldron"));
                list.addAll(stacks("minecraft:campfire"));
                list.addAll(stacks("minecraft:magma_block"));
                list.addAll(stacks("minecraft:lava_bucket"));
                return list;
            });
        int kelp = c.input(4, 4);
        int bottle = c.input(24, 4);
        int out = c.output(80, 4);
        c.recipes(() -> List.of(VoidOil.kelpCost()))
            .key(n -> "boiling")
            .fill((n, page) -> {
                page.items(kelp, stacks("finisterrae:void_kelp").stream().map(s -> s.copyWithCount(n)).toList());
                page.items(bottle, stacks("minecraft:glass_bottle"));
                page.items(out, stacks("finisterrae:void_oil"));
                page.text(Component.translatable("view.finisterrae.void_oil_boiling.note"), 2, 26);
                page.text(Component.translatable("view.finisterrae.void_oil_boiling.note2"), 2, 38);
            });
    }

    // ---- helpers

    private static List<Map.Entry<ResourceLocation, JsonObject>> sorted(Map<ResourceLocation, JsonObject> raw,
                                                                  java.util.function.Predicate<Map.Entry<ResourceLocation, JsonObject>> keep) {
        List<Map.Entry<ResourceLocation, JsonObject>> out = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonObject> e : raw.entrySet()) {
            if (e.getValue() != null && keep.test(e)) {
                out.add(e);
            }
        }
        out.sort(Comparator.comparing(e -> e.getKey().toString()));
        return out;
    }

    private static boolean has(JsonObject j, String field) {
        return j.has(field) && j.get(field).isJsonPrimitive();
    }

    private static boolean loaded(JsonObject j) {
        return !j.has("requires_mod") || dev.finisterrae.config.FTModules.modPresent(j.get("requires_mod").getAsString());
    }

    /** What a catch shows: its "display" list, or the item named like the entry. Empty when its mod is missing. */
    private static List<ItemStack> display(Map.Entry<ResourceLocation, JsonObject> e) {
        JsonObject j = e.getValue();
        if (!loaded(j)) {
            return List.of();
        }
        List<ItemStack> out = new ArrayList<>();
        if (j.has("display") && j.get("display").isJsonArray()) {
            for (JsonElement el : j.getAsJsonArray("display")) {
                out.addAll(itemsOf(el.getAsString()));
            }
        } else {
            out.addAll(stacks(e.getKey().toString()));
        }
        return out;
    }

    private static Component where(JsonObject j) {
        List<Component> names = new ArrayList<>();
        if (j.has("biomes") && j.get("biomes").isJsonArray()) {
            for (JsonElement el : j.getAsJsonArray("biomes")) {
                String s = el.getAsString();
                if (s.startsWith("#")) {
                    ResourceLocation tag = ResourceLocation.tryParse(s.substring(1));
                    names.add(END_TAG.equals(tag) ? Component.translatable("view.finisterrae.anywhere_end") : Component.literal(s));
                } else {
                    ResourceLocation id = ResourceLocation.tryParse(s);
                    names.add(id == null ? Component.literal(s) : Component.translatable("biome." + id.getNamespace() + "." + id.getPath()));
                }
            }
        }
        if (names.isEmpty()) {
            names.add(Component.translatable("view.finisterrae.anywhere"));
        }
        MutableComponent line = Component.empty();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                line.append(", ");
            }
            line.append(names.get(i));
        }
        if (j.has("under_antipodes") && j.get("under_antipodes").getAsBoolean()) {
            line.append(", ").append(Component.translatable("view.finisterrae.under_antipodes"));
        }
        return line;
    }

    private static Component when(JsonObject j) {
        MutableComponent line = Component.empty();
        List<Component> parts = new ArrayList<>();
        if (j.has("night")) {
            parts.add(Component.translatable(j.get("night").getAsBoolean() ? "view.finisterrae.night" : "view.finisterrae.day"));
        }
        if (j.has("moon_phases") && j.get("moon_phases").isJsonArray()) {
            List<Integer> phases = new ArrayList<>();
            j.getAsJsonArray("moon_phases").forEach(el -> phases.add(el.getAsInt()));
            if (phases.equals(List.of(0))) {
                parts.add(Component.translatable("view.finisterrae.full_moon"));
            } else if (phases.equals(List.of(4))) {
                parts.add(Component.translatable("view.finisterrae.new_moon"));
            } else {
                parts.add(Component.translatable("view.finisterrae.moon_phases", phases.toString()));
            }
        }
        if (j.has("max_y")) {
            parts.add(Component.translatable("view.finisterrae.max_y", j.get("max_y").getAsInt()));
        }
        if (j.has("min_y")) {
            parts.add(Component.translatable("view.finisterrae.min_y", j.get("min_y").getAsInt()));
        }
        if (j.has("min_rod_tier")) {
            parts.add(Component.translatable("view.finisterrae.rod_tier", j.get("min_rod_tier").getAsInt()));
        }
        if (j.has("near_structure") && j.get("near_structure").isJsonObject()) {
            JsonObject ns = j.getAsJsonObject("near_structure");
            parts.add(Component.translatable("view.finisterrae.near_structure", ns.get("structure").getAsString()));
        }
        if (parts.isEmpty()) {
            parts.add(Component.translatable("view.finisterrae.any_time"));
        }
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                line.append(", ");
            }
            line.append(parts.get(i));
        }
        return line;
    }

    /** Every fuel: the lighthouse_fuel tag plus the lighthouse_fuels table. */
    private static List<ItemStack> fuelStacks() {
        List<ItemStack> out = new ArrayList<>();
        List<Item> seen = new ArrayList<>();
        for (ItemStack s : itemsOf("#" + Lighthouses.FUEL.location())) {
            seen.add(s.getItem());
            out.add(s);
        }
        for (Map.Entry<ResourceLocation, JsonObject> e : sorted(Lighthouses.FUELS.rawEntries(), e -> loaded(e.getValue()) && has(e.getValue(), "item"))) {
            for (ItemStack s : stacks(e.getValue().get("item").getAsString())) {
                if (!seen.contains(s.getItem())) {
                    seen.add(s.getItem());
                    out.add(s);
                }
            }
        }
        return out;
    }

    /** An item id, or "#tag" for every item in that tag. */
    private static List<ItemStack> itemsOf(String s) {
        if (!s.startsWith("#")) {
            return stacks(s);
        }
        ResourceLocation id = ResourceLocation.tryParse(s.substring(1));
        if (id == null) {
            return List.of();
        }
        TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
        List<ItemStack> out = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.isEmpty() && stack.is(tag)) {
                out.add(stack);
            }
        }
        return out;
    }

    private static List<ItemStack> stacks(String id) {
        ItemStack s = stack(id);
        return s.isEmpty() ? List.of() : List.of(s);
    }

    private static ItemStack stack(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null) {
            return ItemStack.EMPTY;
        }
        return BuiltInRegistries.ITEM.getOptional(key).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }
}
