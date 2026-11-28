package org.riftlabs.villagerMerchants.api;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public API of VillagerMerchants. Everything outside the {@code org.riftlabs.villagerMerchants.api} packages is
 * internal and may change without notice.
 *
 * <pre>{@code
 * VillagerMerchantsAPI api = VillagerMerchantsAPI.get();
 * api.getShop(shopId).ifPresent(shop -> getLogger().info(shop.ownerName() + " has " + shop.totalSales() + " sales"));
 * }</pre>
 *
 * Reading is safe from any thread (results are immutable snapshots). Methods that change something say so and must
 * be called from the server's main thread (on Folia: a global-region task).
 */
public interface VillagerMerchantsAPI {

    /** Increases when something is added to the API; never changes for a fix. */
    int API_VERSION = 1;

    /**
     * The API instance.
     *
     * @throws IllegalStateException if VillagerMerchants is not enabled (declare it in your plugin.yml as depend /
     *                               softdepend, and call this from onEnable or later, not from a static initializer)
     */
    static @NotNull VillagerMerchantsAPI get() {
        VillagerMerchantsAPI api = VillagerMerchantsProvider.get();
        if (api == null) throw new IllegalStateException("VillagerMerchants is not enabled");
        return api;
    }

    /** True once VillagerMerchants is fully enabled. Handy when it is only a softdepend. */
    static boolean isAvailable() { return VillagerMerchantsProvider.get() != null; }

    /** {@link #API_VERSION} of the installed plugin (may be higher than the one you compiled against). */
    int getApiVersion();

    // ------------------------------------------------------------ shops

    /** A shop by its stable id (the id carried by every event). */
    @NotNull Optional<ShopInfo> getShop(@NotNull UUID shopId);

    /** The shop rented at a NPC slot (the id used by /vm create), or empty if the slot is free or unknown. */
    @NotNull Optional<ShopInfo> getShopByNpc(@NotNull String npcId);

    /** The shop whose NPC body currently has this entity UUID (the villager a player clicks). */
    @NotNull Optional<ShopInfo> getShopByEntity(@NotNull UUID entityId);

    /** Every rented shop (snapshots). */
    @NotNull Collection<ShopInfo> getShops();

    /** Shops rented by a player (empty list if none). */
    @NotNull List<ShopInfo> getShopsOwnedBy(@NotNull UUID owner);

    /** How many shops a player rents right now. */
    int countShopsOwned(@NotNull UUID owner);

    /** True if the player owns or is staff in the shop. False if the shop does not exist. */
    boolean isShopMember(@NotNull UUID shopId, @NotNull UUID player);

    /** The complete offers of a shop, in slot order (empty if the shop does not exist). */
    @NotNull List<TradeInfo> getTrades(@NotNull UUID shopId);

    // ------------------------------------------------------------ server totals

    /** Trades executed on the whole server, ever. */
    long getServerTotalSales();

    /** Money earned by all shops together, ever. */
    double getServerTotalMoney();

    // ------------------------------------------------------------ changing things

    /**
     * Gives a shop extra rent days for free (a quest reward, a vote reward...). Ignores the owner's maximum rent
     * duration. Saves the shop and refreshes its name tag. Main thread only.
     *
     * @return false if the shop does not exist or {@code days} is not positive
     */
    boolean addRentDays(@NotNull UUID shopId, int days);
}
