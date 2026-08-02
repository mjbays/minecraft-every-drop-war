# Every Drop Is War

A Fabric mod for **Minecraft 1.21.11**. Every mob you kill drops a weapon instead of its usual loot,
and the world gets more dangerous the longer the killing goes on.

> **This is the `modern-warfare` branch (v2.0.0).** Everything below, plus:
>
> - **Every block you break drops something for the war** — mostly cartridges, regularly
>   guns/med kits/melee weapons, and (rarely) a Battle Tank or War Blimp. Config: `blockDropsEnabled`,
>   `blockDropChance`.
> - **Four firearms** — Service Pistol, Trench SMG, War Shotgun, Marksman Rifle. All fire
>   arrow-based bullets and consume one **Cartridge** per shot (creative mode exempt).
> - **Field Med Kit / Surgeon's Kit** — instant heal + regeneration on a cooldown; the Surgeon's Kit
>   also cures poison/wither/fire and grants absorption.
> - **Battle Tank** — a drivable vehicle item. Right-click the ground to deploy, right-click the tank
>   to climb in, steer with the camera + WASD. Its turret automatically shells hostile mobs in range.
> - **War Blimp** — a flying vehicle. Aim with the camera; press forward to climb/dive along your
>   look pitch. Drops lit TNT on any hostile mob passing underneath.
> - Mobs now also drop modern hardware on top of their melee weapon; the Warden/Wither/Dragon
>   drop a vehicle.
>
> The original (melee-only) version lives on the `master` branch as v1.0.0.

## What it does

**Every death arms somebody.** Kill anything and it drops a weapon. What you get depends on how
dangerous the thing you killed was — a chicken hands you a wooden sword, an iron golem hands you a
netherite axe, and the Warden hands you a small pile of end-game gear.

**Threat decides the loot.** Mobs are sorted into six tiers by their own health, attack, and armour
stats, so modded mobs slot in without any extra configuration:

| Tier | Roughly | Drops |
| --- | --- | --- |
| Conscript | chickens, bats | wooden/stone swords, bows |
| Grunt | skeletons, spiders, creepers | stone/iron swords, Fang Daggers |
| Soldier | zombies, blazes, witches | iron gear, crossbows, Bone Cleavers |
| Elite | endermen, hoglins, guardians | diamond gear, tridents, Ender Edges |
| Warlord | iron golems, ravagers, evokers | netherite, maces, Siege Mauls |
| Apocalypse | Warden, Wither, Ender Dragon | a small armoury, all of it enchanted |

**Signature weapons.** Certain enemies have a good chance of dropping the weapon that belongs to
them — skeletons drop Bone Cleavers, creepers drop Fuse Blades, endermen drop Ender Edges.

**Enchantments scale.** Dropped weapons roll random enchantments from a pool appropriate to the
weapon, with a budget set by the mob's tier, the current war level, and your Looting level.

**The war escalates.** The world keeps a body count. Every 150 kills the War Level rises (up to 10),
and every level makes drops better *and* arms the mobs shooting back at you. Check it with `/war`.

**Mobs fight back.** From War Level 1, empty-handed zombies, skeletons, piglins, pillagers and their
friends start spawning with weapons from the same arsenal — including the custom ones, effects and
all. A zombie holding a Blaze Lance will set you on fire.

## The custom arsenal

| Weapon | Dropped by | What it does |
| --- | --- | --- |
| **Rusted Shiv** | zombies, husks, drowned | fast; 30% chance to open a bleeding wound |
| **Bone Cleaver** | skeletons, strays, bogged | slows everything it hits, extra damage to undead |
| **Fang Dagger** | spiders, cave spiders | very fast; poisons on hit |
| **Fuse Blade** | creepers | 15% chance to detonate the target (terrain-safe) |
| **Ender Edge** | endermen, shulkers | 25% chance to blink you behind whatever you just cut |
| **Blaze Lance** | blazes, ghasts, magma cubes | ignites the target and burns hotter; fireproof |
| **Siege Maul** | iron golems, ravagers, brutes | slow and heavy; shockwave that flattens everything nearby |
| **Oblivion Blade** | Warden, Wither, Ender Dragon | heals you for a third of the damage dealt; blinds the target |

All of them work in a mob's hands too.

## Progression is preserved

Wiping every hostile loot table would make the game unwinnable, so the mod hands back the drops you
genuinely cannot progress without: blaze rods, ender pearls, ghast tears, totems of undying, wither
skeleton skulls, gunpowder, string, bones, shulker shells, prismarine, and so on. Passive animals
keep their normal drops by default so food and leather still work — turn that off in the config if
you want the full chaos.

Boss loot (Ender Dragon, Wither) is never touched.

## Commands

```
/war
```
Shows the current War Level, the body count, and how many kills until the next escalation.

```
/war level <0-100>
```
Operator only. Forces the War Level, for testing or for skipping straight to the bad part.

## Config

Written to `config/every_drop_is_war.json` on first launch.

| Option | Default | Meaning |
| --- | --- | --- |
| `weaponDropsEnabled` | `true` | Master switch for weapon drops |
| `dropOnAnyDeath` | `true` | Off = only player kills drop weapons |
| `passiveMobsDropWeapons` | `true` | Animals drop weapons too |
| `passiveMobDropChance` | `0.6` | How often an animal bothers |
| `maxBonusDrops` | `2` | Extra rolls beyond the guaranteed one |
| `replaceHostileLoot` | `true` | Wipe hostile mobs' vanilla loot |
| `replacePassiveLoot` | `false` | Wipe animals' loot too (removes all meat/leather) |
| `keepProgressionDrops` | `true` | Hand back progression-critical items |
| `escalationEnabled` | `true` | War Level rises with the body count |
| `killsPerWarLevel` | `150` | Kills per escalation |
| `maxWarLevel` | `10` | Ceiling |
| `announceEscalation` | `true` | Broadcast when the war escalates |
| `armHostileMobs` | `true` | Mobs spawn armed |
| `armMobsFromWarLevel` | `1` | War Level at which that starts |
| `armMobChance` | `0.35` | Base chance, before war-level scaling |

## Building

Requires JDK 21.

```bash
./gradlew build
```

The mod jar lands in `build/libs/every-drop-is-war-1.0.0.jar` (ignore the `-sources` jar).

## Installing

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.11.
2. Drop [Fabric API](https://modrinth.com/mod/fabric-api) into your `mods` folder.
3. Drop `every-drop-is-war-1.0.0.jar` in next to it.

Works on both client and dedicated server. Clients don't strictly need it on a server, but they will
see the custom weapons as missing textures if they don't have it.
