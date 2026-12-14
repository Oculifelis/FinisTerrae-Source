package dev.finisterrae.edge;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.function.Supplier;

/** Brewing uses of the wild fish: a Tidebell turns an Awkward Potion to Slow Falling, a Glowtail to Night Vision, a Nacre Puffer to
 * Water Breathing, a Puffcap to Leaping, a Tangle Puffer to Turtle Master and a Starscale to Luck. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class FishBrewing {
    private FishBrewing() {}

    @SubscribeEvent
    public static void brewing(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("tidebell").get(), Potions.SLOW_FALLING));
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("glowtail").get(), Potions.NIGHT_VISION));
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("nacre_puffer").get(), Potions.WATER_BREATHING));
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("puffcap").get(), Potions.LEAPING));
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("tangle_puffer").get(), Potions.TURTLE_MASTER));
            BrewingRecipeRegistry.addRecipe(new Mix(Potions.AWKWARD, () -> FTItems.FISH.get("starscale").get(), Potions.LUCK));
        });
    }

    /** A vanilla-style potion mix: any potion, splash or lingering bottle of one potion, plus the ingredient, gives another. */
    private record Mix(Potion from, Supplier<? extends Item> ingredient, Potion to) implements IBrewingRecipe {
        @Override
        public boolean isInput(ItemStack input) {
            return (input.is(Items.POTION) || input.is(Items.SPLASH_POTION) || input.is(Items.LINGERING_POTION))
                && PotionUtils.getPotion(input) == this.from;
        }

        @Override
        public boolean isIngredient(ItemStack ingredient) {
            return ingredient.is(this.ingredient.get());
        }

        @Override
        public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
            if (!this.isInput(input) || !this.isIngredient(ingredient)) {
                return ItemStack.EMPTY;
            }
            return PotionUtils.setPotion(new ItemStack(input.getItem()), this.to);
        }
    }
}
