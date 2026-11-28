# VillagerMerchants Developer API

Hook into VillagerMerchants from your own plugin to build custom rewards, quest integrations, economy logs, or web dashboards.

- **Package:** `org.riftlabs.villagerMerchants.api` (and `.api.event`)
- **API Version:** `1` (`VillagerMerchantsAPI.API_VERSION`)
- **Target:** Paper / Folia 1.21+, Java 21
- **Note:** Everything outside the `api` package is internal and subject to change without notice.

---

## Installation

You do not need the full plugin JAR to compile against the API—it is published as a standalone artifact on JitPack.

### `plugin.yml`

Declare VillagerMerchants as a dependency so Bukkit/Paper loads it before your plugin and exposes its API classes on the classpath:

```yaml
# Use depend if your plugin requires VillagerMerchants:
depend: [VillagerMerchants]

# Use softdepend if the integration is optional:
softdepend: [VillagerMerchants]
```

### Gradle (Kotlin DSL)

```kotlin
repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("com.github.Athlantes:VillagerMerchants-API:1.0.0")
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.21.4-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>com.github.Athlantes</groupId>
        <artifactId>VillagerMerchants-API</artifactId>
        <version>1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

> **Always use `compileOnly` / `provided`.** Do not shade the API into your JAR—loading duplicate API classes at runtime causes `ClassCastException`s and prevents Bukkit from dispatching events to your listeners.

---

## Accessing the API

```java
import org.riftlabs.villagerMerchants.api.VillagerMerchantsAPI;

@Override
public void onEnable() {
    if (!VillagerMerchantsAPI.isAvailable()) {
        getLogger().warning("VillagerMerchants not found, disabling integration.");
        return;
    }

    VillagerMerchantsAPI api = VillagerMerchantsAPI.get();
}
```

Alternatively, look it up via Bukkit's `ServicesManager`:

```java
var registration = getServer().getServicesManager().getRegistration(VillagerMerchantsAPI.class);
if (registration != null) {
    VillagerMerchantsAPI api = registration.getProvider();
}
```

Calling `VillagerMerchantsAPI.get()` before VillagerMerchants is enabled throws an `IllegalStateException`. Avoid calling it inside `static` initializers.

---

## Events

All API events are **informational** (non-cancellable) and fire *after* the action has already been processed and saved. Register them like any standard Bukkit event.

| Event | When it fires | Key methods |
|---|---|---|
| `ShopCreateEvent` | A player rents an available shop (after payment and save) | `getRenter()`, `getShop()`, `getRentDays()`, `getRentPrice()` |
| `ShopBuyEvent` | A player buys from a shop (after items and currency transfer) | `getBuyer()`, `getShop()`, `getTrade()`, `getTimes()`, `getUnitPrice()`, `getTotalPrice()`, `getTotalItemCount()`, `isMoneyTrade()` |
| `ShopRentEndEvent` | A shop rental ends and the shop is removed | `getShop()`, `getReason()`, `areItemsKept()` |

### `ShopRentEndEvent.Reason`

- `EXPIRED` — The rental expired and the grace period has passed.
- `CANCELLED` — The owner cancelled the rental through the shop menu.
- `ADMIN_REMOVED` — An admin deleted the NPC (`/vm remove`, `/vm mm remove`, or `/vm meg remove`).

### Notes on `ShopBuyEvent`

- **One click = one event.** Shift-clicking to buy 10 times fires a single `ShopBuyEvent` with `getTimes() == 10`.
- `getUnitPrice()` already accounts for any active shop sale discount.
- For item-for-item trades (no currency involved), `getUnitPrice()` and `getTotalPrice()` return `0`. Check `getTrade().pay1()` and `pay2()` for the per-trade item cost, and multiply by `getTimes()`.
- `getShop()` returns the shop's state *immediately after* the purchase.

### Event Examples

**Reward a player on their first shop:**

```java
@EventHandler
public void onShopCreate(ShopCreateEvent event) {
    var player = event.getRenter();
    if (VillagerMerchantsAPI.get().countShopsOwned(player.getUniqueId()) == 1) {
        player.sendMessage("Congrats on your first shop! You earned 1,000 quest points.");
        // Grant reward...
    }
}
```

**Track "Sell 100 items" quest progress:**

```java
@EventHandler
public void onShopBuy(ShopBuyEvent event) {
    UUID seller = event.getShop().owner();
    questManager.addProgress(seller, "sell-items", event.getTotalItemCount());
}
```

**Log shop closures:**

```java
@EventHandler
public void onRentEnd(ShopRentEndEvent event) {
    getLogger().info("Shop " + event.getShop().id() + " (" + event.getShop().ownerName() + ") closed: " + event.getReason());
}
```

---

## Threading & Folia Support

Events are **synchronous** and fire on whichever thread triggered the action:

| Event | Thread |
|---|---|
| `ShopCreateEvent`, `ShopBuyEvent` | The interacting player's thread (on Folia: their region thread) |
| `ShopRentEndEvent` | `EXPIRED`: Global scheduler · `CANCELLED`: Owner's thread · `ADMIN_REMOVED`: Admin's thread |

Keep the following rules in mind:

1. **Keep listeners fast.** Offload blocking work (HTTP requests, external database queries) to an async thread.
2. **Respect Folia regions.** Never modify entities or blocks belonging to another region directly inside a listener; schedule the task on the appropriate region scheduler instead.
3. **Reads are thread-safe.** All getter methods (`getShop`, `getShops`, etc.) return immutable snapshots and can be called safely from any thread.
4. **Writes require the main thread.** Mutating methods such as `addRentDays` must be called on the main server thread (or the global region scheduler on Folia).

---

## `VillagerMerchantsAPI` Reference

| Method | Description |
|---|---|
| `getApiVersion()` | Returns the API version of the installed VillagerMerchants plugin |
| `getShop(UUID shopId)` | Looks up a shop by its persistent UUID (`Optional<ShopInfo>`) |
| `getShopByNpc(String npcId)` | Looks up the active shop assigned to an NPC slot ID (from `/vm create`) |
| `getShopByEntity(UUID entityId)` | Looks up a shop by the clicked NPC entity's UUID |
| `getShops()` | Returns all currently rented shops |
| `getShopsOwnedBy(UUID owner)` | Returns all shops owned by the given player |
| `countShopsOwned(UUID owner)` | Returns how many shops the given player owns |
| `isShopMember(UUID shopId, UUID player)` | Returns `true` if the player is the shop owner or listed as staff |
| `getTrades(UUID shopId)` | Returns all configured trades for a shop (`List<TradeInfo>`) |
| `getServerTotalSales()` | Returns total lifetime transactions across the server |
| `getServerTotalMoney()` | Returns total lifetime currency earned across all shops |
| `addRentDays(UUID shopId, int days)` | Adds free rental days to a shop, bypassing the owner's max rent cap |

### Usage Snippets

```java
// List all shops owned by a player
var api = VillagerMerchantsAPI.get();
for (ShopInfo shop : api.getShopsOwnedBy(player.getUniqueId())) {
    player.sendMessage(shop.npcId() + " — " + shop.totalSales() + " sales, "
            + shop.ratingAverage() + "★ (" + shop.ratingCount() + ")");
}

// Grant 3 bonus rental days (must run on the main thread)
VillagerMerchantsAPI.get().addRentDays(shopId, 3);
```

---

## Data Models

### `ShopInfo` (immutable record)

| Field | Description |
|---|---|
| `id` | Persistent shop UUID (survives restarts; **not** the NPC entity UUID) |
| `owner`, `ownerName` | Owner UUID and last known username (may be `null`) |
| `npcId` | NPC slot ID the shop is bound to |
| `location` | Serialized location (`world;x;y;z;yaw;pitch`) |
| `rentExpiry` | Expiration timestamp in epoch milliseconds |
| `open` | `true` while rent is active; `false` during the grace period |
| `onSale`, `salePercent` | Whether a shop-wide discount is active and its percentage |
| `featured` | Whether the shop has a featured listing |
| `ratingAverage`, `ratingCount` | Average star rating and total vote count |
| `totalSales` | Transactions completed under the current owner |
| `tradeCount` | Number of configured trades in the shop |
| `staff` | Unmodifiable `Map<UUID, String>` mapping staff UUIDs to role names |

Helper methods: `isMember(UUID)` and `rentTimeLeftMillis()`.

### `TradeInfo` (immutable record)

Exposes `slot`, `result`, `pay1`, `pay2`, `price`, and `isMoney()`. All `ItemStack` instances are defensive copies and can be mutated safely.

---

## Complete Example Plugin

### `plugin.yml`

```yaml
name: ShopQuests
main: com.example.shopquests.ShopQuests
version: 1.0
api-version: '1.21'
depend: [VillagerMerchants]
```

### `ShopQuests.java`

```java
package com.example.shopquests;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.riftlabs.villagerMerchants.api.VillagerMerchantsAPI;
import org.riftlabs.villagerMerchants.api.event.ShopBuyEvent;
import org.riftlabs.villagerMerchants.api.event.ShopCreateEvent;
import org.riftlabs.villagerMerchants.api.event.ShopRentEndEvent;

public final class ShopQuests extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Hooked into VillagerMerchants (API v"
                + VillagerMerchantsAPI.get().getApiVersion() + ")");
    }

    @EventHandler
    public void onCreate(ShopCreateEvent event) {
        getLogger().info(event.getRenter().getName() + " rented " + event.getShop().npcId()
                + " for " + event.getRentDays() + " days (" + event.getRentPrice() + ")");
    }

    @EventHandler
    public void onBuy(ShopBuyEvent event) {
        if (event.isMoneyTrade() && event.getTotalPrice() >= 10_000) {
            getLogger().info("Large sale: " + event.getBuyer().getName() + " -> "
                    + event.getShop().ownerName() + " (" + event.getTotalPrice() + ")");
        }
    }

    @EventHandler
    public void onRentEnd(ShopRentEndEvent event) {
        getLogger().info("Shop closed (" + event.getReason() + "): " + event.getShop().ownerName());
    }
}
```

---

## FAQ

**Can I cancel a purchase?**  
No. All API events are informational. If you want to restrict certain trades, use the anti-abuse settings in `config.yml`.

**Do events fire when shops are loaded on server startup?**  
No. `ShopCreateEvent` only fires when a player rents a new shop, and `ShopRentEndEvent` only fires when a shop is removed.

**How should I handle `softdepend` safely?**  
Check `VillagerMerchantsAPI.isAvailable()` in `onEnable()` and keep all classes that import VillagerMerchants types separated from your main plugin class. Otherwise, the JVM may throw a `NoClassDefFoundError` when VillagerMerchants isn't installed.

**How does API versioning work?**  
`VillagerMerchantsAPI.API_VERSION` increments whenever new API methods or events are introduced. Compare `api.getApiVersion()` against the version you compiled with before calling newer methods.

**Where can I request new events or API methods?**  
Open an issue on this repository or reach out through the plugin's support channel.