# Guía de ports

Cómo llevar BabyNeeds de Forge 1.20.1 a las versiones nuevas y después a NeoForge y Fabric.
Las fases y su estado están en [PLAN.md](PLAN.md), sección "Ports". Este archivo dice cómo hacer
cada una sin depender de la memoria de una sesión.

Estado al 2026-12-08: P1 a P6 hechas, hasta 26.3, la última de Forge (ramas `port/<versión>`). Siguen NeoForge (P7)
y Fabric (P8), a futuro. Desde 1.21.11 el
build usa ForgeGradle 7 y Gradle 9: para versiones nuevas, partir del `build.gradle` del MDK.

## Antes de empezar cualquier fase

1. Confirmar qué versiones soporta cada loader hoy. Lo que se sabía al armar esto:
   - Última versión de Minecraft: 26.1.x, con Java 25. NeoForge y Fabric la soportan.
   - Forge (maven, 2026-12-08): 1.20.4-49.2.13, 1.20.6-50.2.15, 1.21.1-52.1.21, 1.21.4-54.1.22,
     1.21.5-55.1.18, 1.21.8-58.1.26, 1.21.10-60.1.18, 1.21.11-61.2.5, 26.1.2-64.1.6 y hasta
     26.3-66.1.11. Forge sí llega a la última. Lista: `maven-metadata.xml` en
     <https://maven.minecraftforge.net/net/minecraftforge/forge/>.
2. Partir de la rama de la fase anterior (P1 parte de `main`): `git switch -c port/<versión>`.
3. Tener instalado el JDK de la versión destino: 17 hasta 1.20.4, 21 desde 1.20.6 y 25 desde 26.1.
   El `java` del sistema es el 25 y Gradle 8.5 no corre con él: hasta P1, usar
   `JAVA_HOME=~/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.20.1+1`. Desde P2, el
   JDK 21: `JAVA_HOME=~/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2`.
4. Leer el primer error de compilación, no el último. Los demás suelen venir de ese.
5. Guardar una copia de un mundo de la fase anterior con crías, madres y pasto comido, para
   abrirlo después con la versión nueva.

## Cómo se hace una fase

1. En `gradle.properties`, cambiar `minecraft_version`, `minecraft_version_range`,
   `forge_version`, `forge_version_range`, `loader_version_range` y `mapping_version`. Tomar los
   valores del MDK de esa versión, que trae los rangos correctos.
2. Si el MDK trae otro `build.gradle` o una versión de ForgeGradle distinta, copiar su
   estructura y volver a poner lo propio del mod (las corridas `run` y el `--quickPlay`, si se usa).
3. Subir el JDK del CI (`.github/workflows/build.yml`) al de la versión destino.
4. `./gradlew build` y arreglar hasta que compile. Las clases puras (`*Calculator`, `PigPose`,
   `PawStroke`, `LegFold`) casi no deberían romperse, y sus tests tienen que pasar sin tocarlos.
5. Datos en `src/main/resources`: subir `pack_format` en `pack.mcmeta` y renombrar carpetas si la
   versión lo pide (ver P3).
6. Probar en el juego con la arena `tools/bntest` (ver su README): crías que maman, pastoreo,
   embestida, echarse, chancho en el barro, agua turbia y clueca. Anotar en la bitácora qué se vio
   y qué no.
7. Abrir el mundo guardado de la fase anterior: las crías siguen en su etapa con su madre, el
   pasto comido sigue registrado y no hay errores de NBT en el log.
8. Probar en servidor dedicado (`./gradlew runServer` y un cliente que entre). Ver abajo cómo.
9. Actualizar PLAN, BITACORA y CHANGELOG en el mismo commit, y abrir el PR.

## Partes del código que dependen de la versión

Inventario hecho sobre la 1.20.1. Cuando una fase cambie algo de esto, actualizar la tabla.

| Parte | Archivos | Por qué se rompe |
|---|---|---|
| Red | `ModMessages` | Usa `SimpleChannel` de Forge, que cambia en 1.20.2+ y no existe en NeoForge ni Fabric. |
| Datos del animal | `AnimalState` | Guarda todo en `getPersistentData()`. NeoForge recomienda attachments y Fabric no tiene `getPersistentData`: usar la Data Attachment API de Fabric. |
| Datos del nivel | `PastureData`, `WallowData` | `SavedData` con `CompoundTag`. Cambia la firma de carga en 1.20.2 (`SavedData.Factory`) y el NBT en 1.21.5. |
| Render | `Posed*Model`, `Posed*Renderer`, `MudLayer`, `LegFold`, `ClientRenderEvents`, `BabyNeedsClient` | Desde 1.21.2 los renderers trabajan sobre `EntityRenderState`, no sobre la entidad. Es la parte más cara de portar. |
| Agua turbia | `MurkyWaterRendering`, `MuddyWater` | Lee por reflexión el campo privado `FluidType.renderProperties` de Forge. Si falla, el agua se ve limpia y nada se rompe. NeoForge y Fabric piden otra forma (en Fabric, `FluidRenderHandler`). |
| Eventos | `AnimalEvents`, `Motherhood`, `Brooding`, `ClientRenderEvents` | `LivingHurtEvent`, `LivingAttackEvent`, `LivingTickEvent`, `TickEvent.*`, `EntityEvent.Size`, `BabyEntitySpawnEvent` y otros. NeoForge los renombra o divide; Fabric no tiene casi ninguno (usar Fabric API o mixins). |
| Daño y entidades | `AnimalEvents`, `Brooding`, `Motherhood`, `RamGoal`, `ScavengeGoal` | `hurt(...)` pasa a `hurtServer(ServerLevel, ...)` y la creación de entidades pide un motivo de spawn (1.21.2+). |
| Config | `Config` | `ForgeConfigSpec`. NeoForge tiene `ModConfigSpec`; en Fabric, Forge Config API Port. |
| Metadatos | `src/main/templates/META-INF/mods.toml` | NeoForge usa `neoforge.mods.toml`; Fabric, `fabric.mod.json`. |
| Recursos | `data/babyneeds/loot_tables`, `data/minecraft/tags` | En 1.21 las carpetas pasan a singular: `loot_table`, `tags/block`, `tags/item`, `tags/entity_type`. |

Lo que no depende de la versión: las clases `*Calculator`, `GrowthStage`, `PigPose`, `PawStroke`
y sus tests. En P7 son lo primero que va al módulo común.

## Notas por fase

**P1, Forge 1.20.4.** Hecha. Red: `ChannelBuilder.named(...).networkProtocolVersion(1).simpleChannel()`,
`messageBuilder(...).encoder/decoder/consumerMainThread(...).add()` y `send(msg, target)`.
`SavedData.Factory(constructor, load, null)`. `Blocks.GRASS` pasa a `SHORT_GRASS`. En `build.gradle`,
el bloque `sourceSets.each` del MDK: sin él el servidor dice "has mods that were not found".
Forge sacó `EntityEvent.Size` (desde 1.20.2) y no hay evento que lo reemplace: el hitbox por
etapa vuelve en P2 con el atributo `scale`. Para ver APIs sin documentación: `javap -cp` sobre el
jar `*_mapped_official_*` en `~/.gradle/caches/forge_gradle/minecraft_user_repo`.

**P2, Forge 1.20.6.** Hecha. Java 21. La comida se lee del componente `DataComponents.FOOD`
(`stack.isEdible()` y `getFoodProperties` ya no están). `SavedData` carga y guarda con un
`HolderLookup.Provider`. El hitbox por etapa vuelve con el atributo `scale` (modificador
transitorio con UUID fijo; en 1.21 los modificadores pasan a usar `ResourceLocation`). Por RCON,
`gamemode` a veces no responde: no mandarlo en la misma tanda.

**P3, Forge 1.21.1.** Hecha y publicada. `ResourceLocation.fromNamespaceAndPath` y
`withDefaultNamespace`. Carpetas `loot_table` y `tags/block`. `renderToBuffer` y
`coloredCutoutModelCopyLayerRender` toman el color como un `int` ARGB. `AttributeModifier` usa un
`ResourceLocation` en vez de UUID. La arena de pruebas también cambia: `function/` en singular y
`pack_format` 48; copiarla de nuevo a `run/world-server/datapacks/bntest`. Para mirar un chancho
con barro sin esperar: `summon pig ... {ForgeData:{BabyNeeds:{Muddiness:1.0d}}}`.

**P4, Forge 1.21.4.** Hecha. Se resolvió con mixins y no con renderers propios: el estado de
render no trae la entidad (`EntityRendererMixin` + `EntityRenderStateMixin` la guardan, se lee con
`PosedState.entityOf`) y las poses van al final de `setupAnim` (`QuadrupedModelMixin` y los de
oveja, lana y cabra, que llaman a `ModelPoses`). Desde 1.21.2 cada `setupAnim` resetea las partes,
así que ya no hace falta devolverlas a su lugar. Los mixins se declaran con `MixinConfigs` en el
manifiesto y `-mixin.config=babyneeds.mixins.json` en las corridas; `[[mixins]]` en `mods.toml`
no anda en Forge. El servidor: `setId` en el bloque (si falta: "Block id not set"),
`DataComponents.CONSUMABLE` para los efectos, `SoundEvents.X.value()`, `displayClientMessage`,
`create(level, EntitySpawnReason)`, `server.schedule`. `hurt` sigue compilando en 1.21.4.

**P5, Forge 1.21.5 a 1.21.11.** 1.21.5 hecha: ver PLAN, Hecho, P5a. Ojo con reemplazos en bloque:
`moveTo` también es el método de la navegación, que no cambió. La vaca, el chancho y la gallina tienen variantes cálida y fría con
modelos propios: cada modelo necesita su pose, y `LegFold` depende de la geometría de las patas.
`CompoundTag.getX` devuelve `Optional`. Desde 1.21.6 el guardado de entidades usa
`ValueInput`/`ValueOutput`. En 1.21.9 el render pasa a nodos de envío. Ver hasta qué versión
llega Forge.

**P6, 26.1.x.** Se publica. Java 25 y juego sin ofuscar: se dejan los mappings. Si Forge no está,
hacer esta fase en NeoForge junto con P7.

**P7, NeoForge.** Primero, probar si el jar de Forge 1.20.1 carga en NeoForge 1.20.1. Si carga,
no hace falta un port para esa versión. Para 1.21.1 y la última, separar el proyecto en `common`
y un módulo por loader (plantilla MultiLoader-Template o Architectury). Elegir la herramienta
cuando se empiece, comparando cuál sigue mantenida.

**P8, Fabric.** Sobre el mismo `common`. Ver en la tabla de arriba qué falta en Fabric: eventos,
datos del animal, red, config y agua turbia.

## Probar en servidor dedicado

`run/` ya tiene `eula.txt` y `server.properties` (offline, mundo llano `world-server` con `bntest`,
RCON en el puerto 25575 con clave `bntest`). Nada de eso está en git.

- El cliente y el servidor no pueden compartir `run/`, porque los dos escriben `logs/latest.log`.
  Para la prueba, en `build.gradle` se pone el cliente en `runs/client` con
  `'--quickPlayMultiplayer', '127.0.0.1:25565'`, sin commitearlo.
- Usar `127.0.0.1`, no `localhost`: por IPv6 (`::1`) el login se cuelga y el servidor corta a los 30 s.
- Los comandos se mandan por RCON (un script de 20 líneas en Python alcanza), y las capturas de la
  ventana se sacan con `PrintWindow`, sin traerla al frente.

## Al publicar

- Subir `mod_version` en `gradle.properties` y anotar la versión de Minecraft y el loader en
  `CHANGELOG.md`.
- Cuando salga el primer port a NeoForge o Fabric, sacar del changelog la línea que dice que
  se está trabajando en él.
