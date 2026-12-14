package dev.finisterrae.port;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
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
        /** Main-hand attack damage and speed modifiers (added to the player's base 1 damage and 4 speed); NaN for none. */
        public float damage = Float.NaN;
        public float speed = Float.NaN;
        /** Extra entity reach in blocks (Forge's reach attribute). */
        public float reach;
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

    /** Main-hand weapon modifiers: damage and speed added to the player's base values, plus extra entity reach. */
    public static Item.Properties attributes(Item.Properties p, double damage, double speed, double reach) {
        Data d = of(p);
        d.damage = (float) damage;
        d.speed = (float) speed;
        d.reach = (float) reach;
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
        d.damage = damage + tier.getAttackDamageBonus();
        d.speed = speed;
        return p.durability(tier.getUses());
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
        d.damage = tier.getAttackDamageBonus();
        d.speed = 1.0F / attackDuration - 4.0F;
        return p.durability(tier.getUses());
    }
}
