package dev.finisterrae.port;

import dev.finisterrae.FinisTerrae;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

/**
 * Data that only loads with another mod. Forge 1.20.1 reads no conditions on loot tables, so each such table sits in
 * compat/&lt;modid&gt;/ in the jar, a built-in data pack that is switched on only when that mod is loaded.
 */
public final class CompatPacks {
    private CompatPacks() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(CompatPacks::addPacks);
    }

    private static void addPacks(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        Path compat = ModList.get().getModFileById(FinisTerrae.MODID).getFile().findResource("compat");
        if (!Files.isDirectory(compat)) {
            return;
        }
        List<Path> dirs;
        try (Stream<Path> s = Files.list(compat)) {
            dirs = s.filter(Files::isDirectory).toList();
        } catch (IOException ex) {
            return;
        }
        for (Path dir : dirs) {
            String mod = dir.getFileName().toString().replace("/", "");
            if (!dev.finisterrae.config.FTModules.modPresent(mod)) {
                continue;
            }
            String id = FinisTerrae.MODID + ":compat/" + mod;
            e.addRepositorySource(add -> {
                Pack pack = Pack.readMetaAndCreate(id, Component.literal("Finis Terrae + " + mod), true,
                        name -> new PathPackResources(name, dir, true), PackType.SERVER_DATA, Pack.Position.TOP,
                        PackSource.BUILT_IN);
                if (pack != null) {
                    add.accept(pack);
                }
            });
        }
    }
}
