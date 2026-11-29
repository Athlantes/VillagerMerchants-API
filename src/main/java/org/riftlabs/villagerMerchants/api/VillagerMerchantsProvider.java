package org.riftlabs.villagerMerchants.api;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VillagerMerchantsProvider {
    private static volatile VillagerMerchantsAPI api;

    private VillagerMerchantsProvider() {}

    public static @Nullable VillagerMerchantsAPI get() {
        return api;
    }

    public static void register(@NotNull VillagerMerchantsAPI instance) {
        api = instance;
    }

    public static void unregister() {
        api = null;
    }
}