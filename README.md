# FrendsLauncher Android

Java Minecraft on Android, fork of [Amethyst](https://github.com/AngelAuraMC/Amethyst-Android) (the maintained successor of PojavLauncher) with the FrendsLauncher design: modpack cards, empty state with a create button, own package `com.kaktys.frendslauncher` and game folder `games/FrendsLauncher`.

This repository holds the FrendsLauncher changes as an overlay. CI checks out the upstream Amethyst source (LGPL-3.0, see upstream LICENSE), applies these files on top, builds the APK and publishes it in Releases.

Base: AngelAuraMC/Amethyst-Android branch `v3_openjdk`, commit `b0c24f8`.
