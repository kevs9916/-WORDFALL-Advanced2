# WORDFALL Advanced — early development project

Target: Minecraft Java 1.21.1 / NeoForge 21.1.x / Java 21.

## Included in this starter build
- `/worldfall start`
- `/worldfall approach`
- `/worldfall crimson`
- `/worldfall impact`
- `/worldfall confirm`
- `/worldfall reset`
- A procedural particle-sphere placeholder that scales by phase.
- Thunderstorm/night ambience, ash/fire particles, explosion particles, blindness and slowness at impact.

## Important limitations of this early build
This is a **source project**, not a compiled or tested `.jar`. The environment used to prepare it did not have the NeoForge/Gradle dependencies available to compile and launch Minecraft. The particle sphere is a visual placeholder, not a textured 3D Earth model. The impact does **not** delete terrain: `/worldfall confirm` explicitly reports that terrain destruction is not implemented yet. It is intentionally not wired to destructive world-editing code.

The requested global terrain destruction should be implemented as a separate, opt-in phase with a backup-first warning, dimension/radius selection, chunk batching, and a second confirmation. Deleting every block in every generated and ungenerated chunk would be unsafe and can corrupt or make a world unusable.

## Build
1. Install a 64-bit Java 21 JDK.
2. Open this folder in IntelliJ IDEA with Gradle support.
3. Allow Gradle to download the NeoForge 21.1.172 toolchain and dependencies.
4. Run `gradle build` (or `gradlew build` if you add the official Gradle wrapper).
5. The resulting jar will be in `build/libs/`.

NeoForge's official 1.21.1 setup guide: https://docs.neoforged.net/docs/1.21.1/gettingstarted/
