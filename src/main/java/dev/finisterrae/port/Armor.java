package dev.finisterrae.port;

import dev.finisterrae.FinisTerrae;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Armor materials. Durability is set per item through {@link #props} (newer versions keep the multiplier on the
 * material); the worn texture is textures/models/armor/&lt;name&gt;_layer_1.png (and _layer_2 for leggings).
 */
public final class Armor {
    private Armor() {}

    /** Kept so the mod constructor's registration order reads the same; materials are plain objects here. */
    public static void register(IEventBus modBus) {}

    /** Defense in boots, leggings, chestplate, helmet, body order, as the newer constructor lists them (body unused). */
    public static ArmorMaterial material(String name, int boots, int leggings, int chest, int helmet, int body,
            int enchant, SoundEvent sound, float toughness, float knockbackResistance, TagKey<Item> repair) {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, boots);
        defense.put(ArmorItem.Type.LEGGINGS, leggings);
        defense.put(ArmorItem.Type.CHESTPLATE, chest);
        defense.put(ArmorItem.Type.HELMET, helmet);
        String id = FinisTerrae.id(name).toString();
        return new ArmorMaterial() {
            @Override
            public int getDurabilityForType(ArmorItem.Type type) {
                return 0;
            }

            @Override
            public int getDefenseForType(ArmorItem.Type type) {
                return defense.getOrDefault(type, 0);
            }

            @Override
            public int getEnchantmentValue() {
                return enchant;
            }

            @Override
            public SoundEvent getEquipSound() {
                return sound;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return Ingredient.of(repair);
            }

            @Override
            public String getName() {
                return id;
            }

            @Override
            public float getToughness() {
                return toughness;
            }

            @Override
            public float getKnockbackResistance() {
                return knockbackResistance;
            }
        };
    }

    public static Item.Properties props(Item.Properties p, int durabilityMultiplier, ArmorItem.Type type) {
        int base = switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return p.durability(base * durabilityMultiplier);
    }
}
