package dev.finisterrae.port;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

/** An item that applies the {@link Extras} set on its properties: enchantability, repair, hit damage, sword, shield. */
public class PortItem extends Item {
    private final Extras.Data extras;
    /** Built on first use: Forge's reach attribute is registered after items. */
    private Multimap<Attribute, AttributeModifier> modifiers;

    public PortItem(Item.Properties properties) {
        super(properties);
        this.extras = Extras.take(properties);
    }

    private static final java.util.UUID REACH_UUID = java.util.UUID.fromString("7f3c1a52-9d0e-4b8a-a1f6-2e5c9b4d8a31");

    @Override
    @SuppressWarnings("deprecation")
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (this.modifiers == null) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
            if (!Float.isNaN(this.extras.damage)) {
                b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", this.extras.damage,
                    AttributeModifier.Operation.ADDITION));
            }
            if (!Float.isNaN(this.extras.speed)) {
                b.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", this.extras.speed,
                    AttributeModifier.Operation.ADDITION));
            }
            if (this.extras.reach != 0.0F) {
                b.put(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH_UUID, "Weapon reach",
                    this.extras.reach, AttributeModifier.Operation.ADDITION));
            }
            this.modifiers = b.build();
        }
        return slot == EquipmentSlot.MAINHAND && !this.modifiers.isEmpty() ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public int getEnchantmentValue() {
        return this.extras.enchant;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return this.extras.enchant > 0 && stack.getCount() == 1 && this.canBeDepleted() || super.isEnchantable(stack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return this.extras.repair != null ? this.extras.repair.get().test(repairCandidate) : super.isValidRepairItem(stack, repairCandidate);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.postHurtEnemy(stack, target, attacker);
        return true;
    }

    /** After a landed hit: durability per hit, as newer versions do after hurtEnemy. Subclasses add on-hit effects. */
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this.extras.weaponDamage > 0) {
            stack.hurtAndBreak(this.extras.weaponDamage, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !(this.extras.sword && player.isCreative());
    }

    /** Swords cut cobwebs fast and sword-efficient blocks a little faster, as the vanilla sword does. */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (this.extras.sword) {
            if (state.is(Blocks.COBWEB)) {
                return 15.0F;
            }
            return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return this.extras.sword && state.is(Blocks.COBWEB) || super.isCorrectToolForDrops(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (this.extras.sword && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, miner, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        return true;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction ability) {
        if (this.extras.sword && ToolActions.DEFAULT_SWORD_ACTIONS.contains(ability)) {
            return true;
        }
        if (this.extras.shield && ToolActions.DEFAULT_SHIELD_ACTIONS.contains(ability)) {
            return true;
        }
        return super.canPerformAction(stack, ability);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return this.extras.shield ? UseAnim.BLOCK : super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return this.extras.shield ? 72000 : super.getUseDuration(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (this.extras.shield) {
            ItemStack stack = player.getItemInHand(hand);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return super.use(level, player, hand);
    }
}
