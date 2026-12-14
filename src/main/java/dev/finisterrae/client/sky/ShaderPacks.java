package dev.finisterrae.client.sky;

import java.lang.reflect.Method;
import net.minecraftforge.fml.ModList;
import com.fundamentum.client.Emissive;

/** True while an Iris or Oculus shader pack is in use; delegates to Fundamentum's Emissive helper. */
public final class ShaderPacks {
    private ShaderPacks() {}

    public static boolean active() {
        return Emissive.shadersOn();
    }
}
