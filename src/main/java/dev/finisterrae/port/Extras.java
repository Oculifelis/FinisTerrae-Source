package dev.finisterrae.port;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Item settings that newer versions keep on Item.Properties (enchantability, repair items, damage per hit, sword and
 * shield behaviour). They are parked here per Properties object and read back by {@link PortItem}.
 */
public final class Extras {
    public static final class Data {
        public int enchant;
        public Supplier<Ingredient> repair;
        public int weaponDamage;
        public boolean sword;
        public boolean shield;
    }

    private static final Map<Item.Properties, Data> DATA = new WeakHashMap<>();

    private Extras() {}

    public static synchronized Data of(Item.Properties p) {
        return DATA.computeIfAbsent(p, k -> new Data());
    }

    public static synchronized Data take(Item.Properties p) {
        Data d = DATA.remove(p);
        return d == null ? new Data() : d;
    }

    public static Item.Properties enchantable(Item.Properties p, int value) {
        of(p).enchant = value;
        return p;
    }

    public static Item.Properties repairable(Item.Properties p, Supplier<Ingredient> repair) {
        of(p).repair = repair;
        return p;
    }

    /** Durability lost per hit, as the Weapon component does. */
    public static Item.Properties weapon(Item.Properties p, int damagePerHit) {
        of(p).weaponDamage = damagePerHit;
        return p;
    }

    public static Item.Properties shield(Item.Properties p) {
        of(p).shield = true;
        return p;
    }

    /** A sword made from a tier: durability, repair, enchantability, cobweb mining, damage and speed. */
    public static Item.Properties sword(Item.Properties p, Tier tier, float damage, float speed) {
        Data d = of(p);
        d.enchant = tier.getEnchantmentValue();
        d.repair = tier::getRepairIngredient;
        d.weaponDamage = 1;
        d.sword = true;
        return p.durability(tier.getUses()).component(DataComponents.TOOL, SwordItem.createToolProperties())
            .attributes(SwordItem.createAttributes(tier, damage, speed));
    }

    /**
     * A spear made from a tier. The charge, stab animation and reach of newer spears come from Fundamentum's spear
     * handling (spears tag); here only durability, repair, enchantability, damage and speed.
     */
    public static Item.Properties spear(Item.Properties p, Tier tier, float attackDuration) {
        Data d = of(p);
        d.enchant = tier.getEnchantmentValue();
        d.repair = tier::getRepairIngredient;
        d.weaponDamage = 1;
        return p.durability(tier.getUses()).attributes(ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, tier.getAttackDamageBonus(),
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, 1.0F / attackDuration - 4.0,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build());
    }
}
