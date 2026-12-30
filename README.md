<p align="center">
	<img width=256px src="GitHub/logo.png" />
</p>
A mod designed to encourage dietary variety! Apple Pie Edition continues Spice of Life: Sweet Potato Edition, which brought Spice of Life: Potato Edition to newer versions, which itself was a fork of Spice of Life: Carrot Edition. They share the goal of rewarding the player for eating a variety of food, with two main differences to Carrot Edition:

1. Rather than permanently giving the player max health when they eat a new food, this mod gives variable benefits depending on how diverse the player's *current* diet is. So if the player receives benefits for eating a bunch of new foods, they have to **maintain** that level of diversity to keep those benefits. This is to encourage automation of a variety of food production systems, rather than encouraging the player to eat each food once.
2. The benefits for dietary diversity are completely customizable and not just limited to max health. Benefits can be modifiers of any attribute like max health, attack damage, armor, movement speed, etc., or any potion effect, from vanilla or any mod. The thresholds for acquiring benefits, the exact calculation for food diversity, how much any individual food contributes to diversity, and more are all configurable.

Needs [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric), on the server and the clients. [AttributeFix](https://www.curseforge.com/minecraft/mc-mods/attributefix) is necessary if you want certain attributes to go above the default maximum limit.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

### Features

This mod keeps track of the past 32 (configurable) foods you've eaten, and assigns a diversity score based on how diverse those foods are. The greater the variety of foods you've eaten, the higher your diversity score is, with a greater weight on recently eaten foods. You are then given various benefits depending on how high your current diversity score is. 

Note that this means your diversity score is constantly and dynamically changing depending on what your current and past diet looks like. Thus, you can have a lot of benefits after eating a bunch of different foods, but if you go back to eating only bread, you will gradually lose all of your benefits. To get higher diversity scores, you need to keep including more and more different types of foods in your diet.

The exact computation of the diversity score is fairly involved, but I've included a description in the [wiki](https://github.com/tarinoita/Spice-of-Life-Sweet-Potato-Edition/wiki). The method of computation is also very configurable, along with what benefits the player receives and at what diversity threshold they will receive those benefits. Please read the wiki to see exactly what the config does and how to change it.

By default, this mod gives you more max health the more diverse your diet is. Also by default, for increasingly high levels of diversity, you can receive permanent speed, strength, regeneration, and armor toughness bonuses (as long as you maintain that diverse diet). 

The ceiling for maxing out your diversity is very high (and can be configured to be even higher), so if there are tons of different foods from various mods, such as HarvestCraft, there will **always be an incentive to automate every type of food**, no matter how much you have already automated.  No more having a set of staple foods and never having any incentive to branch out! No more making a complex dish or hunting exotic game only to realize you don't have any incentive to make it ever again! 

### Items

**Food Book** - The food book gives you all the information you need to know, including your current diversity score, all of the foods you've eaten in the past that are currently contributing to your diversity, and what benefits you have unlocked and can unlock. It can also be opened with a key (in the Inventory section of the controls, unbound by default), if you don't want to carry around a physical item.

**Lunchbag and Lunchbox** - That's right, the lunchbag and lunchbox from the original Spice of Life are back! They function similarly, by holding food items and automatically selecting the food that will give you the maximum diversity increase (or the minimum diversity loss). Sneak and use one to open it. Crafting a bigger one out of it keeps the food inside. 

### Commands

- /solapplepie diversity
    Tells you your current diversity score. The score is easily accessed with the Food Book, but this offers another convenient way to do it.
- /solapplepie clear
    Clears the stored list of foods a player has eaten and resets their benefits. This is useful for testing when editing the config or when you want to start over.
- /solapplepie sync
    Forces a sync of the food list to the client, for when something went wrong and it's mismatched.
- /solapplepie reload
    Reads the config again, like `/reload` does (operators only).

Operators can add a player's name to the first three.

### FAQs

- How do I make custom benefits?
  - Read the config, then read the wiki if you are still unsure.
- Where is the config located?
  - `config/solapplepie-server.toml`, on the server or in your own game for singleplayer. A world with its own `serverconfig/solapplepie-server.toml` uses that one, and a modpack's `defaultconfigs/solapplepie-server.toml` comes before the one in `config`. The log says which file was read. What only concerns your own screen is in `config/solapplepie-client.toml`.
- Is it possible to have penalties for low diversity, in addition to benefits for high diversity?
  - Yes: put a minus in front of a benefit. `-effect,slowness,0` gives Slowness until the threshold is reached.
- Help! Something isn't working!
  - If you use wrong syntax in the config, the log says what is wrong with it. If you haven't touched your config/can't figure what's wrong, please report issues [here](https://github.com/txnimc/Spice-of-Life-Apple-Pie/issues).

### Building

Built from one source tree for all versions with [Stonecutter](https://stonecutter.kikugie.dev/). Needs JDK 25 for Gradle (other JDKs are downloaded as needed). See `dev/playtest/README.md` for the automated playtests.

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```

### Credits

- Many thanks to Kevun1 for creating the original [Spice of Life: Potato Edition](https://github.com/Kevun1/Spice-of-Life-Potato-Edition), my personal favorite Spice of Life variant and a must-have for any of my servers, alongside Pam's Harvestcraft or Farmer's Delight.
- Thanks also to Cazsius and the rest of the team that worked on [Spice of Life: Carrot Edition](https://github.com/Cazsius/Spice-of-Life-Carrot-Edition), which the original Potato Edition was forked from.
- Tarinoita ported Potato Edition to 1.18 as [Spice of Life: Sweet Potato Edition](https://github.com/tarinoita/Spice-of-Life-Sweet-Potato-Edition), which this mod continues.
- Parts of the lunchbox code are adapted from [Cyclic](https://github.com/Lothrazar/Cyclic) by Lothrazar (Samson Bassett), MIT license.
