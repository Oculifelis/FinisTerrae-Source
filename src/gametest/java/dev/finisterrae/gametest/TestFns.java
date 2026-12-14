package dev.finisterrae.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.gametest.framework.GameTestHelper;

/** Test bodies by name, filled at mod construction and read when the tests are registered. */
final class TestFns {
    private final Map<String, Supplier<Consumer<GameTestHelper>>> fns = new LinkedHashMap<>();

    void register(String name, Supplier<Consumer<GameTestHelper>> fn) {
        this.fns.put(name, fn);
    }

    Consumer<GameTestHelper> get(String name) {
        return this.fns.get(name).get();
    }
}
