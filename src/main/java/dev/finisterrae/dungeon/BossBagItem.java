package dev.finisterrae.dungeon;


import net.minecraft.world.InteractionResultHolder;import dev.finisterrae.sound.FTSounds;
import com.fundamentum.bossbag.BossBags;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * A Finis Terrae boss bag backed by Fundamentum's {@link com.fundamentum.bossbag.BossBagItem}.
 * Bags dropped by bosses carry Fundamentum's boss data (multiplayer owner-locked drops + XP + always-drops);
 * plain creative or test stacks without boss data still open directly via {@link #table()}.
 */
public class BossBagItem extends com.fundamentum.bossbag.BossBagItem {
    public BossBagItem(Properties props) {
        super(props);
    }

    public ResourceKey<LootTable> table() {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(this);
        return ResourceKey.create(Registries.LOOT_TABLE, id.withPath("gameplay/boss_bag/" + id.getPath()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
    }

    private InteractionResult use26(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (BossBags.boss(bag) != null) {
            return super.use(level, player, hand).getResult();
        }
        if (level instanceof ServerLevel server) {
            open(server, player);
            bag.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** Rolls the bag's table directly and hands the items to the player. Returns how many stacks came out. */
    public int open(ServerLevel server, Player player) {
        LootTable table = server.getServer().reloadableRegistries().getLootTable(table());
        LootParams params = new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withLuck(player.getLuck())
            .create(LootContextParamSets.GIFT);
        int n = 0;
        for (ItemStack s : table.getRandomItems(params)) {
            n++;
            if (!player.addItem(s)) {
                player.drop(s, false);
            }
        }
        server.playSound(null, player.blockPosition(), FTSounds.ev("item.boss_bag.open"), SoundSource.PLAYERS, 1.0F, 1.0F);
        return n;
    }
}
