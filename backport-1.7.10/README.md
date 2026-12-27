# Ice and Fire fire dragon backport for 1.7.10

This independent Gradle project targets Minecraft 1.7.10 with Forge 10.13.4.1614. The reference source is Ice and Fire 2.1.13 for Minecraft 1.20.1 (`0526aad94119b705a86207623481b087c4d052ca`). Rendering uses the pinned `Goodbird-git/Geckolib-Unofficial-1.7.10` submodule.

## Build

Use JDK 17 for Gradle. The Spotless/google-java-format version in this template is not compatible with the Java 21 runtime. Python 3 is only needed to regenerate assets.

From the repository root:

```bash
git submodule update --init --recursive
cd backport-1.7.10
./gradlew build
```

The `buildGeckolib` task builds the submodule automatically. The development runtime also needs the unofficial GeckoLib 1.7.10 mod; a production installation needs its obfuscated jar. The build verifies that both production jars declare Minecraft 1.7.10 in `mcmod.info`.

## Test in Minecraft

Install Forge 10.13.4.1614 for Minecraft 1.7.10. Java 8 is the expected runtime for this classic Forge installation; the build itself requires JDK 17. After running `./gradlew build`, copy these two files into the Forge `mods` directory:

- `build/libs/iceandfire-0.1.0.jar`
- `geckolib/build/libs/geckolib3-0.0.0.jar`

Do not copy the `-dev.jar` or `-sources.jar` files. Start the Forge 1.7.10 profile and create a creative world. The items are in the Ice and Fire creative tab, or they can be given with:

```text
/give @p iceandfire:fire_dragon_egg_red 1
/give @p iceandfire:dragon_meal 64
/give @p iceandfire:dragon_stick_fire 1
/give @p iceandfire:dragon_flute 1
/give @p minecraft:saddle 1
```

Use the egg to summon a dragon, then try the controls below. Compilation, asset parser tests, and jar metadata checks pass; an actual Minecraft client/server smoke test has not been performed yet.

## Regenerate dragon assets

```bash
python3 tools/convert_tabula.py src/main/tabula/firedragon src/main/resources/assets/iceandfire
```

The converter reads the 57 original Tabula poses, validates their shared 104-cube geometry, writes male and female GeckoLib models, and generates 22 state and attack animations per gender. Animation rotations are deltas from each base pose because GeckoLib adds them to the model's initial rotations.

## Current controls

- Fire dragon egg: summon a dragon of the selected variant.
- Dragon meal: tame an untamed dragon or encourage breeding in a tamed adult.
- Fire dragon stick: toggle flight; sneak while using it to toggle hovering.
- Dragon flute: toggle fire breath.
- Saddle: mount or dismount a tamed dragon. While riding, sneak to breathe fire.
- Empty hand: toggle sitting; sneak with an empty hand to toggle sleeping.

## Scope

The current vertical slice includes summoning, taming, breeding, growth stages, variants, basic AI, riding, flight, hovering, fire breath, sounds, textures, and GeckoLib state animations. Dragon armor and inventory GUI, egg blocks and hatching, roosts and cave generation, loot tables, advancement integration, and the remaining procedural animation details are still being ported.
