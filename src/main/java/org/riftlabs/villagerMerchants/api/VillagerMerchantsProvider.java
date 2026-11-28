package org.riftlabs.villagerMerchants.api;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Holds the running {@link VillagerMerchantsAPI}. Only VillagerMerchants itself calls {@link #register} and
 * {@link #unregister}; other plugins use {@link VillagerMerchantsAPI#get()}.
 */
public final class VillagerMerchantsProvider {
    private static volatile VillagerMerchantsAPI api;

    private VillagerMerchantsProvider() {}

    /** The running API, or {@code null} while VillagerMerchants is not enabled. */
    public static @Nullable VillagerMerchantsAPI get() { return api; }

    /** INTERNAL: called by VillagerMerchants once it is fully enabled. */
    public static void register(@NotNull VillagerMerchantsAPI instance) { api = instance; }

    /** INTERNAL: called by VillagerMerchants when it disables. */
    public static void unregister() { api = null; }
}
