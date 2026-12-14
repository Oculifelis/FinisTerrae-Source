package dev.finisterrae.port;

import dev.finisterrae.FinisTerrae;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Armor materials as registered holders. Newer versions keep the durability multiplier on the material and draw the
 * worn texture from an equipment asset; here the multiplier goes on the item and the texture is
 * textures/models/armor/&lt;name&gt;_layer_1.png (and _layer_2 for leggings).
 */
public final class Armor {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, FinisTerrae.MODID);

    private Armor() {}

    public static void register(IEventBus modBus) {
        MATERIALS.register(modBus);
    }

    /** Defense in boots, leggings, chestplate, helmet, body order, as the newer constructor lists them. */
    public static Holder<ArmorMaterial> material(String name, int boots, int leggings, int chest, int helmet, int body,
            int enchant, Holder<SoundEvent> sound, float toughness, float knockbackResistance, TagKey<Item> repair) {
        return MATERIALS.register(name, () -> {
            Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
            defense.put(ArmorItem.Type.BOOTS, boots);
            defense.put(ArmorItem.Type.LEGGINGS, leggings);
            defense.put(ArmorItem.Type.CHESTPLATE, chest);
            defense.put(ArmorItem.Type.HELMET, helmet);
            defense.put(ArmorItem.Type.BODY, body);
            return new ArmorMaterial(defense, enchant, sound, () -> Ingredient.of(repair),
                List.of(new ArmorMaterial.Layer(FinisTerrae.id(name))), toughness, knockbackResistance);
        });
    }

    public static Item.Properties props(Item.Properties p, int durabilityMultiplier, ArmorItem.Type type) {
        return p.durability(type.getDurability(durabilityMultiplier));
    }
}
