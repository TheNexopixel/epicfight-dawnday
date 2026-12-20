package net.dawn_day.network;

import net.neoforged.fml.loading.FMLEnvironment;

public final class ClientOnly {
    private ClientOnly() {}

    public static void run(Runnable runnable) {
        if (FMLEnvironment.dist.isClient()) runnable.run();
    }
}
