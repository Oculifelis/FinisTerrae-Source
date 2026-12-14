package dev.finisterrae.edge;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTItems;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/** Brewing uses of the wild fish: a Tidebell turns an Awkward Potion to Slow Falling, a Glowtail to Night Vision, a Nacre Puffer to
 * Water Breathing, a Puffcap to Leaping, a Tangle Puffer to Turtle Master and a Starscale to Luck. */
@EventBusSubscriber(modid = FinisTerrae.MODID)
public final class FishBrewing {
    private FishBrewing() {}

    @SubscribeEvent
    public static void brewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("tidebell").get(), Potions.SLOW_FALLING);
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("glowtail").get(), Potions.NIGHT_VISION);
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("nacre_puffer").get(), Potions.WATER_BREATHING);
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("puffcap").get(), Potions.LEAPING);
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("tangle_puffer").get(), Potions.TURTLE_MASTER);
        event.getBuilder().addMix(Potions.AWKWARD, FTItems.FISH.get("starscale").get(), Potions.LUCK);
    }
}
