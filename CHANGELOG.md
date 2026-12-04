# Changelog

## 4.1.1-lakuna.1 (2026-12-04)

Port of MilkBowl/LocalShops 4.1.1 to Paper 1.21.1 (Java 21), from the final
upstream state (last push 2016).

### Build / platform

- New Maven build: paper-api 1.21.1 and VaultAPI 1.7.1 (both provided),
  Java 21, `api-version: '1.21'`. The old Bukkit 1.9 / Vault 1.2.32
  dependencies and the Java 6 compiler settings are gone. The source layout
  (`src/`, root `plugin.yml` + `props/`) is unchanged.

### Item system replaced (Vault's item package is gone)

- LocalShops identified items through `net.milkbowl.vault.item.Items` /
  `ItemInfo`, which Vault removed after 1.2.x. A from-scratch replacement
  now ships inside LocalShops under the same package so the rest of the
  code is untouched:
  - An item is its flattened `Material`. Display/search names are derived
    from the material key ("Red Wool"); name matching ignores case, spaces
    and underscores.
  - The numeric id stored in shop files is now a stable synthetic id
    (position in the key-sorted material list) — **not** a pre-1.13 legacy
    id. The sub type is always 0, since variants are separate materials
    after the flattening. Shop files keep the original `id:subtype`
    format, so the loader/saver logic is unchanged; pre-flattening shop
    files whose entries carry a non-zero data value will not resolve and
    are treated as broken shop data, as upstream did for unknown items.
  - Inventory matching that compared `ItemStack.getDurability()` against
    the sub type now compares materials only (durability is damage, not a
    variant, since 1.13).

### Flattening fixes

- `Material.SIGN` / `SIGN_POST` / `WALL_SIGN` no longer exist; all sign
  checks (block listener, player listener, `ShopSign.isValid`) now use
  `Tag.SIGNS` / `Tag.WALL_SIGNS` / `Tag.STANDING_SIGNS`.
- `ItemStack.getTypeId()` in the buy flow replaced by `Items.itemByStack`.

### Bug fix: purchases crashed after charging the player

- `ResourceManager` built messages with `String.replaceAll`, whose
  replacement string treats `$` specially. The buy/sell messages embed the
  economy-formatted cost (e.g. "$100.00"), so the `$1…` sequence was read
  as a regex group reference and threw `IndexOutOfBoundsException` —
  after the money had moved but before the items were handed over. All
  token substitutions in `ResourceManager` are now literal replacements.
  (Whether this fired in 2016 depended on the economy plugin's currency
  format; with EssentialsX it always did.)

### Verified

- Workshop survival2 has an unrelated plugin in its stack that cancels
  block breaks environment-wide, which trips LocalShops' (upstream)
  protection check that fires synthetic `BlockBreakEvent`s; the functional
  test therefore ran on a minimal Paper 1.21.1 stack with only Vault
  1.7.3 + EssentialsX 2.21.1 + LocalShops:
  create shop → `/shop add` moves 10 diamonds into stock → set sell/buy
  prices (50/40) → a second player buys 2: balance −$100, 2 diamonds
  delivered, shop stock persisted 20 → 18 in the `.shop` file.
- Enable on the full workshop stack (survival2) is also confirmed.
- Also built and enable-checked against Paper 26.3 / Java 25.
- Note: Vault's permission nodes keep their upstream defaults (op-only);
  grant `localshops.local.*` / `localshops.global.*` to regular players
  through your permission setup, as in 2016.
