# Plan de desarrollo

Fuente de verdad sobre qué falta. Al terminar algo, pasarlo a **Hecho** en el mismo commit que
lo implementa. Lo que surja nuevo va a **Pendiente**.

## En curso

- **Multi-loader (P7 + P8) en todas las versiones.** Mergeados: 1.21.1 (#97), 1.21.4 (#99), 1.21.5
  (#100), 1.21.8 (#101), 1.21.10 (#102), 1.21.11 (#103), 26.1.2 (#104) y 26.3 (#105). Abierto: #98 (1.20.6; su
  bitácora dice cliente sin probar, la de 26.1.2 dice probado: confirmarlo). Falta, en este orden:
  1. 1.20.4 y 1.20.1, desde 1.20.6 (Java 17).
  2. Publicar los jars de NeoForge y Fabric en Modrinth y CurseForge (decisión de Facu).

## Pendiente

Prioridad: **alta** = lo próximo, **media** = después, **baja** = algún día.

| # | Prioridad | Tarea | Notas |
|---|---|---|---|
| 12 | alta | Publicar la 0.1.0 (Forge 1.20.1) | Antes de P1, decisión de Facu (2026-12-07). Listo: fecha en `CHANGELOG.md`, jar de `./gradlew build` y textos en `Docs/PUBLICAR.md`. Falta que Facu cree los proyectos en Modrinth y CurseForge, suba el jar y ponga el tag `v0.1.0`. |


### Ports a otras versiones y loaders

Facu decidió (2026-12-05): primero subir la versión de Minecraft **solo en Forge**, y recién
después portar a NeoForge y Fabric. Cómo hacer cada fase, y qué archivos toca: [PORTS.md](PORTS.md).
Cada fase sale de la anterior en su propia rama
(que se llama como la versión: `1.20.4`, `26.3`); la 1.20.1 vive en la rama `1.20.1`, la rama por
defecto.

Versiones que se publican: 1.20.1 (actual), 1.21.1 (la que más usan los modpacks) y la más nueva.
Las intermedias se atraviesan para portar de a un salto de API por vez, pero no se publican.

| Fase | Prioridad | Destino | Qué rompe (lo que hay que tocar en este mod) |
|---|---|---|---|
| P5 | hecha | Forge 1.21.5 – 1.21.11 | Variantes de vaca, chancho y gallina (cálida/fría) con modelos propios: hay una pose por modelo. `CompoundTag.getX` devuelve `Optional`; desde 1.21.6 el guardado va por `ValueInput`/`ValueOutput` (`AnimalState`, `PastureData`). Render por nodos en 1.21.9. Forge corta en 1.21.10/11: confirmar hasta dónde llega. |
| P6 | hecha | Última versión (26.3) | Java 25, juego sin ofuscar. Si Forge no la soporta, esta fase va directo en NeoForge y se suma a P7. Se publica. |
| P7 | baja | NeoForge | Separar el código en `common` + un módulo por loader (plantilla MultiLoader o Architectury). Empezar por 1.21.1 y la última; 1.20.1 en NeoForge probablemente carga el jar de Forge (probarlo antes de portar). |
| P8 | baja | Fabric | Sobre el mismo `common`. Lo que Forge da y Fabric no: eventos de entidades (mixins o Fabric API), config (`babyneeds-common.toml`, usar Forge Config API Port), red, `getPersistentData` (`AnimalState`, pasa a la Data Attachment API) y el agua turbia (`FluidRenderHandler`). |

Antes de cada fase: correr los tests, probar en el juego con `tools/bntest` y anotar en la
bitácora qué se vio y qué no. Cada fase tiene que abrir un mundo guardado con la anterior sin
perder crías, etapas ni pasto comido (decisión de Facu, 2026-12-07).

## Hecho

### Multi-loader en 26.3 (2026-12-18)
- El código pasa a `common/` (NeoForm 26.3-2) más `forge/`, `neoforge/` (NeoForge 26.3.0.119) y
  `fabric/` (Fabric API 0.170.0+26.3, Forge Config API Port 26.3.1), igual que en 26.1.2.
- NeoForge 26.3 cambia `ModConfig.Type.COMMON` por `LOCAL`, que por defecto usaría
  `babyneeds-local.toml`: se registra con el nombre `babyneeds-common.toml` para no perder la config
  de nadie. La capa sobre la pantalla dentro del agua pasa de `renderOverlay` a `extractOverlay`.
- Servidor y cliente probados en los tres loaders, con mundos guardados en 26.1.2. En Fabric el agua
  turbia tiene tinte pero no niebla, como en las demás versiones.
- NeoForge marca `logoFile` como obsoleto y en desarrollo frena el arranque con un aviso: ahora es
  `iconFile`.

### Escarbado de toro y tercera tanda de especies (26.3, 2026-12-17)
- Portado desde 1.20.1 (PRs #72 y #74): la vaca escarba hacia atrás (`pawRaise`, `pawDrag`), y
  entran zorro, panda, oso polar y rana (`BambooGoal`, `SnapGoal`, `AnimalState.eats`, madre del
  osezno en `Motherhood.tickOrphan`). Detalle en el PLAN de 1.20.1.
- Mismo parche que 1.21.4, con los imports nuevos de 1.21.11. En `tools/bntest`, las escenas de 1.20.1 usan los nombres de 26.x (`advance_time`, `spawn_mobs`, feature `grass`). Probado en servidor dedicado (`world-server`): osezno con madre y leche; cachorro de zorro y la zorra deja al husk en 2.7 de 20; la osa se come el bacalao; el panda pasa de 30 a 51 cortando una caña, con las bases intactas; la rana sin slimes pasa de 20 a 41.9 en 2 minutos. Ojo: desde 1.21.2 el servidor se pausa tras 60 s sin jugadores (`pause-when-empty-seconds`), así que las pruebas largas necesitan un cliente conectado. Con cliente: la vaca de `s_ref` escarba con la cabeza baja y la pata derecha arrastrando hacia atrás (render de 1.21.4 en adelante).

### Miedo de la cabra y el camello (#9, 1.20.1, 2026-12-15)
- La cabra y el camello piensan con brain vanilla, no con goals, así que el miedo se escribe en sus
  memorias. Un testigo recibe `HURT_BY` con el golpe y su `AnimalPanic` lo hace huir; mientras dure
  el miedo, cada segundo se renueva `TEMPTATION_COOLDOWN_TICKS` (`Motherhood.keepBrainWary`),
  porque vanilla lo baja a cinco segundos cada vez que termina una tentación.
- Probado en servidor dedicado y cliente con tres cabras y trigo en la mano: sin golpe se acercan;
  golpeada una, huyen las tres y ninguna vuelve al trigo en 30 segundos. El camello usa las mismas
  memorias pero no se probó en el juego.
- Portado a todas las versiones (#17, PRs #49 a #58). Probado en el juego en 1.20.1, 1.21.1 y
  26.3; en las demás solo `./gradlew build`.
- Límite conocido: si el sensor de daño corre antes que el pánico, el testigo no huye (1 de cada
  20, más o menos). Igual queda sin seguir la comida.

### Patas plegadas en todas las versiones (#16, 2026-12-15)
- Portado a 1.20.4, 1.20.6 y 1.21.1 con los renderers propios de 1.20.1, y desde 1.21.4 con mixins
  al final de `setupAnim` en `AbstractEquineModel`, `LlamaModel` y `ChickenModel` (`ModelPoses`),
  así la armadura del caballo y la manta de la llama se pliegan con el modelo. PRs #31 a #46.
- Desde 26.1 las crías tienen modelo propio con las patas a su largo real: el potrillo pliega como
  el adulto y la cría de llama se hunde 9/16 de bloque.
- Probado en cada versión en servidor dedicado y cliente sobre piso de vidrio; el detalle por
  versión está en la bitácora de cada rama.

  versión está en la bitácora.
- El barro con textura (#15) también quedó en todas las versiones, 26.3 incluida.

### Barro con textura y pisadas (26.3, rama `feat/barro-textura`)
- El chancho embarrado lleva una capa de barro por textura vanilla (templado, cálido, frío y sus
  crías) en `textures/entity/pig_mud/`, hecha con la skill Codixel (`tools/mud/mud.js`): manchas
  húmedas con relieve, cargadas en patas, panza y hocico, salpicaduras en el lomo. `MudLayer` la
  dibuja con opacidad igual a la suciedad; un chancho de otro mod recibe el tinte de antes.
- Solo dos formas de embarrarse: revolcarse sobre barro o meterse en agua embarrada (densidad de
  barro al menos un cuarto de `MURK_SATURATION`, el agua que ya se ve turbia).
- Revolcón como un rolo: gira sobre el centro del cuerpo media vuelta para cada lado (flanco,
  lomo, el otro flanco), el eje sube y baja para apoyar la cara de abajo
  (`WallowRoll.axisHeight`) y el cuerpo avanza hacia el lado al que gira sin patinar
  (`WallowRoll.travel`). El avance es solo del dibujo, con la misma fórmula que el giro; la
  entidad queda quieta. El ángulo queda fijo en 180°: se sacaron `wallowRollAngle`,
  `wallowRollRadius` y `wallowRollHeight`.
- Giro suave y sin enterrarse: las esquinas del cuerpo se redondean en `axisHeight` (no salta de
  arista en arista), y el giro se apoya en la superficie que se ve del barro (el bloque se pisa a
  14/16) más 1/16 de hundimiento fijo. Se sacó `wallowSink` (0,18), que con el lomo abajo dejaba
  más de la mitad del cuerpo bajo tierra.
- En agua donde vanilla lo haría nadar, la pose termina (`HoldPoseGoal.mustSwim`): antes la
  bandera JUMP del goal no dejaba flotar al chancho y se ahogaba.
- El barro, las partículas y el sonido del revolcón pasan de `RestGoal` a `HoldPoseGoal`: un
  revolcón empezado de cualquier forma (incluido `/babyneeds pose wallowing`) embarra, siempre que
  sea sobre barro.
- Pisadas de barro (`MudPrints`, solo cliente): 5 s después de salir del barro o del agua, una
  pisada cada 0,4 bloques, alternando lados; duran 15 s y se desvanecen.

### P6b: Forge 26.3 (rama `26.3`, se publica)
- Forge 66.1.11, Gradle 9.7.1, `pack.mcmeta` 121, `eventbus-validator` 7.0.6. Se salteó 26.2.
- API: las constantes de entidades pasan de `EntityType` a `EntityTypes`; `Player.drop` pide un
  `Prediction`; `PoseStack.mulPose` toma una matriz (`new Matrix4f().rotation(q)`);
  `knockback` pide la fuente y el daño; `hurtMarked` pasa a `syncVelocity`; `submitModel` sin el
  último argumento; `renderOverlay` del fluido devuelve un `IRenderCallback`.
- Probado en el juego con el mundo de 26.1.2: vaca, oveja y cabra echadas, chancho revolcándose.
- P6 cerrada: 26.3 es la última versión de Forge al 2026-12-08.
- Barro arreglado (0.1.1): desde 1.21.10 la forma corta de `submitModel` toma el color del
  contorno, no un tinte, así que el barro no se veía; ahora usa la forma larga, se dibuja después
  del cuerpo (`order(1)`) y con la textura que el renderer da para cada chancho (variante y, desde
  26.1, cría).

### P6a: Forge 26.1.2 (rama `26.1.2`)
- Forge 64.1.6, Java 25 (CI incluido), ForgeGradle `[7.0.17,8)`, `pack.mcmeta` 101. El juego ya
  no está ofuscado: se borran `mapping_channel`/`mapping_version` y la línea `mappings`.
- Datos guardados: 26.1 los guarda en `dimensions/<ns>/<dimensión>/data/<ns>/<id>.dat` y vanilla
  no mueve los de los mods. `PastureData` y `WallowData` usan ids `babyneeds:pasture` y
  `babyneeds:wallow`, y `LegacyDataFiles` mueve `babyneeds_pasture.dat` y `babyneeds_wallow.dat`
  de su lugar viejo al cargar cada nivel (solo si el nuevo no existe). Probado: se movieron los
  de las tres dimensiones con su contenido.
- API: `EntityInteract` ya no existe (queda `EntityInteractSpecific`); `DistExecutor` se reemplaza
  por `FMLEnvironment.dist`; `EntityAttributeModificationEvent.BUS`; `displayClientMessage` pasa a
  `sendSystemMessage`; sonidos de vaca, chancho y gallina por variante (`*_SOUNDS.get(CLASSIC)`);
  `ItemParticleOption` con `Item`. El tinte del agua turbia pasa por `getModel`, que devuelve un
  `FluidModel` con un `BlockTintSource` propio (`MuddyTint`).
- Probado en el juego con el mundo de 1.21.11: vaca, oveja y cabra echadas, chancho revolcándose.
  No probado: agua turbia de cerca, embestida, clueca, y que el pasto migrado se vea comido.
- Barro arreglado (0.1.1): desde 1.21.10 la forma corta de `submitModel` toma el color del
  contorno, no un tinte, así que el barro no se veía; ahora usa la forma larga, se dibuja después
  del cuerpo (`order(1)`) y con la textura que el renderer da para cada chancho.

### P5d: Forge 1.21.11 (rama `1.21.11`, no se publica)
- Forge 61.2.5. ForgeGradle 6 ya no puede armar el entorno ("duplicate entry:
  mcp/client/Start.class"): el build pasa a ForgeGradle 7 y Gradle 9.3.1, con el `build.gradle`
  del MDK (corridas con `register`, `minecraft.dependency(...)`, repositorios de FG y
  `merge-source-sets` en `gradle.properties` en lugar del bloque `sourceSets.each`). Se suma
  `eventbus-validator` como en el MDK. `pack.mcmeta` en 94.
- Vanilla reorganizó paquetes: animales en `animal.cow`, `animal.pig`, `animal.chicken`,
  `animal.equine` (antes `horse`), etc.; modelos en `client.model.animal.*`;
  `ResourceLocation` pasa a `Identifier`; `RenderType.entityTranslucent` a `RenderTypes`;
  `Camera.getPosition()` a `position()`; permisos de comandos con
  `Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)`.
- Las reglas de juego cambiaron de nombre (`spawn_mobs`, `advance_weather`,
  `send_command_feedback`): actualizado `tools/bntest`.
- Probado en el juego con el mundo de 1.21.10: vaca, oveja y cabra echadas, chancho revolcándose.
- Barro arreglado (0.1.1): desde 1.21.10 la forma corta de `submitModel` toma el color del
  contorno, no un tinte, así que el barro no se veía; ahora usa la forma larga, se dibuja después
  del cuerpo (`order(1)`) y con la textura que el renderer da para cada chancho.

### P5c: Forge 1.21.10 (rama `1.21.10`, no se publica)
- Forge 60.1.18. ForgeGradle 6 sigue andando (el MDK trae FG 7 y Gradle 9; no hizo falta).
  `pack.mcmeta` pasa a `min_format`/`max_format` 88.
- Render por nodos: `RenderLayer.render` pasa a `submit(..., SubmitNodeCollector, ...)` y el
  barro se dibuja con `submitModel`. Los mixins de pose no cambiaron.
- `EntityRenderersEvent.AddLayers` ya no va por el bus del mod: pasó a `ClientRenderEvents`.
  Los ticks son interfaces (`event.level()`, `event.server()`).
- La textura del chancho es `pig/temperate_pig.png` desde 1.21.5: el barro de las ramas
  `1.21.5` y `1.21.8` apuntaba a una que ya no existe. Arreglado acá.
- Probado en el juego con el mundo de 1.21.8: vaca, oveja y cabra echadas, chancho revolcándose,
  cría embarrada.
- Barro arreglado (0.1.1): desde 1.21.10 la forma corta de `submitModel` toma el color del
  contorno, no un tinte, así que el barro no se veía; ahora usa la forma larga, se dibuja después
  del cuerpo (`order(1)`) y con la textura que el renderer da para cada chancho.

### P5b: Forge 1.21.8 (rama `1.21.8`, no se publica)
- Forge 58.1.26, `pack_format` 81. 1.21.6 y 1.21.7 solo tienen builds tempranos de Forge y se
  saltean. Forge pasa a EventBus 7: `SubscribeEvent` y `Priority` cambian de paquete, el bus del
  mod es un `BusGroup` (`getModBusGroup()`, `Evento.getBus(grupo).addListener`) y cancelar es
  devolver `true` desde el listener (`onBabySpawn`, `onCactus`, `onEntityInteract`). Los eventos
  ya no se heredan: los ticks se escuchan en `TickEvent.*.Post`.
- La niebla del agua turbia pasa a `modifyFogRender(..., FogData, Vector4f)`, que se modifica en
  el lugar. `serverLevel()` pasa a `level()`.
- Probado en el juego con el mundo de 1.21.5: vacas, ovejas y cabras echadas, chancho
  revolcándose. No probado: la niebla del agua turbia de cerca.

### P5a: Forge 1.21.5 (rama `1.21.5`, no se publica)
- Forge 55.1.18, `pack_format` 71. `CompoundTag` devuelve `Optional`: se usan `getIntOr`,
  `getCompoundOrEmpty`, `getListOrEmpty` y los UUID con `UUIDUtil.CODEC` (mismo formato en disco).
  `SavedData` pasa a `SavedDataType` con `CompoundTag.CODEC.xmap(load, save)`, así el archivo
  queda igual que antes. `Sheep` y `Wolf` cambian de paquete, `moveTo` de entidad pasa a `snapTo`
  y la mooshroom ya no extiende `Cow`: se compara con `AbstractCow`.
- Vacas y chanchos cálidos y fríos: sus modelos extienden `CowModel` y `PigModel`, así que los
  mixins ya los cubren. Probado en el juego: se echan, se sientan y se acuestan.

### P4: Forge 1.21.4 (rama `1.21.4`, no se publica)
- Forge 54.1.22, `pack_format` 61. El render pasa a `EntityRenderState`, y 1.21.4 tiene modelos
  de cría aparte que el renderer no deja cambiar. En vez de copiar cinco renderers de vanilla, el
  mod suma mixins (los primeros): uno guarda la entidad en el estado de render y otros posan las
  patas al final de `setupAnim` de `QuadrupedModel`, `SheepModel`, `SheepFurModel` y `GoatModel`.
  Se borraron los diez `Posed*Model`/`Posed*Renderer`; las poses viven en `ModelPoses` y
  `LegFold`. Ya no hay conflicto con otro mod que reemplace el renderer del chancho.
- Los mixins se declaran en el manifiesto (`MixinConfigs`) y con `-mixin.config` en las corridas:
  Forge no lee `[[mixins]]` de `mods.toml`. Sin refmap: Forge 1.21.4 corre con nombres oficiales.
- Servidor: `Properties.setId` en el bloque, efectos de comida por `DataComponents.CONSUMABLE`,
  sonidos como `Holder`, `displayClientMessage`, `isSolidRender()`, `create(level, reason)`,
  `server.schedule`, niebla del agua turbia con `FogParameters`.
- Probado en servidor dedicado con el mundo de P3: echarse (vaca, oveja, cabra), chancho con barro,
  sentado y acostado, vaca escarbando y cabeza baja.

### P3: Forge 1.21.1 (rama `1.21.1`, publicada)
- Forge 52.1.21, `pack_format` 48. `ResourceLocation.fromNamespaceAndPath` y
  `withDefaultNamespace`; carpetas `loot_table` y `tags/block`; colores de modelo como un `int`
  ARGB (`FastColor.ARGB32`) en la lana y el barro; `Sheep.getColor`; modificador de `scale` con
  `ResourceLocation`; `AddLayers.getEntityRenderer`.
- La arena `tools/bntest` pasa a `function/` y `pack_format` 48 en esta rama.
- Probado en servidor dedicado con el mundo de P2: datos intactos (el ternero siguió creciendo),
  lana teñida y `jeb_`, poses, capa de barro.
- Publicada en Modrinth como `0.1.0+1.21.1`. Tag `v0.1.0+1.21.1`.

### P2: Forge 1.20.6 (rama `1.20.6`, no se publica)
- Forge 50.2.15, Java 21, `pack_format` 41. Comida por componentes (`DataComponents.FOOD`,
  `FoodProperties.nutrition()` y `effects()`), `SavedData` con `HolderLookup.Provider`.
- El tamaño por etapa pasa al atributo vanilla `scale` con un modificador transitorio
  (`AnimalState.applyStageScale`): mueve modelo y hitbox juntos, viaja solo al cliente y no se
  guarda, así que sacar el mod no deja nada. Se sacó el escalado del render.
- Probado en servidor dedicado con el mundo de P1: datos intactos, crías con escala 0.62, poses bien.

### P1: Forge 1.20.4 (rama `1.20.4`, no se publica)
- Forge 49.2.13. Red con `ChannelBuilder` y `CustomPayloadEvent`, `SavedData.Factory`,
  `Blocks.SHORT_GRASS`, `Properties.ofFullCopy`, `pack_format` 26, y clases y recursos en la misma
  carpeta de salida (lo pide Forge 49, viene del MDK).
- Forge sacó `EntityEvent.Size`: se borró `StageSize` y en esta versión el hitbox no sigue la
  etapa. Vuelve en P2.
- Probado en servidor dedicado con el mundo de 1.20.1: crías, madres con leche y nutrición
  intactas, sin errores de NBT; echarse, pararse, sentarse y revolcarse llegan al cliente.

### Patas plegadas de caballo, llama y gallina (#3, 1.20.1, 2026-12-15)
- `LegFold.tuck` pliega una pata bajo la panza: la gira 90 grados, mueve el pivote y la acorta a la
  mitad (dos huesos doblados). Renderers propios para gallina, llama, caballo, burro y mula; la
  armadura del caballo y la manta de la llama usan el mismo modelo plegado.
- Gallina: patas hacia adelante, apenas bajo la panza y medio píxel detrás del pecho: no se ven de
  frente ni de costado, solo desde abajo a través de vidrio.
- Llama: echada como un camélido (kush), manos atrás y patas adelante bajo el cuerpo; de costado no
  se ven, desde abajo sí.
- Caballo, burro y mula: el cuerpo descansa sobre las patas plegadas, que asoman bajo el vientre como
  en un caballo echado de verdad. El potrillo y la cría de llama se hunden con su propia medida
  (`Species.beddedDepth(boolean)`): el potrillo tiene patas mucho más largas para su cuerpo y la
  cría de llama más cortas que la mitad del adulto.
- Probado en servidor dedicado y cliente sobre un piso de vidrio, adultos y crías, de costado, de
  frente, a ras del vidrio y desde abajo.

### Barro con textura en todas las versiones (#15, 2026-12-15)
- Portado a 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11 y 26.1.2 (PRs #20 a
  #28), cada uno probado en servidor dedicado y cliente. Lo que cambió en cada versión está en la
  bitácora.

### Barro con textura y pisadas (1.20.1, rama `feat/barro-1.20.1`)
Lo mismo que se hizo en 26.3 (ver más abajo), portado a 1.20.1:
- Capa `textures/entity/pig_mud/pig.png` hecha con la skill Codixel (`tools/mud/mud.js`) desde el
  `pig.png` de 1.20.1: manchas húmedas con relieve en patas, panza y hocico, salpicaduras en el
  lomo. `MudLayer` la dibuja con opacidad igual a la suciedad, también en las crías (mismo modelo a
  la mitad de tamaño).
- Solo dos formas de embarrarse: revolcarse sobre barro o meterse en agua embarrada.
- Revolcón como un rolo hasta el lomo, suave y sin enterrarse (`WallowRoll`); la distancia a la
  superficie del barro se divide por la escala de la etapa, que en 1.20.1 ya está en la pila.
- En agua honda la pose termina y el chancho nada (`HoldPoseGoal.mustSwim`).
- Un revolcón forzado con `/babyneeds pose wallowing` también embarra.
- Pisadas de barro (`MudPrints`), con `TextureSheetParticle` en vez del `SingleQuadParticle` de 26.3.

### Antes de los ports
- Licencia LGPL-3.0 (`COPYING.LESSER` y `COPYING`), decisión de Facu. Se borró `TEMPLATE_LICENSE.txt`,
  que era el MIT de la plantilla de NeoForged.
- Fuera el `accesstransformer.cfg` vacío. El CI compila con JDK 17, el de 1.20.1.
- Probado en servidor dedicado (2026-12-07): arranca sin errores del mod, un cliente entra, los
  comandos andan y las poses de echarse llegan al cliente.

### Pose echada e ícono
- Cabra echada revisada en servidor dedicado (2026-12-08): baja, pliega las patas dentro del pelaje y
  se inclina al costado, sin patas atravesando el piso. Capturas en `Docs/capturas/`.
- Vaca, oveja y cabra se echan de costado: delanteras plegadas, traseras hacia un lado, cuerpo
  inclinado 11°. El flanco se sortea por animal. La pose se arma con `tools/poses`.
- Ícono: `Docs/icon.gif` (256 px, 40 frames, ~720 KB) para la página del mod, y `logo.png` como
  `logoFile` en `mods.toml`.

### Especies
- Vaca (y mooshroom), oveja, chancho, cabra y gallina.
- Gallina: sin leche, sin amamantar, sin adopción; el pollito come solo desde que nace. Solo
  las adultas ponen huevos (`chicken.restrictEggsToAdults`).

### Caballo, llama y conejo
- Caballo, burro y mula (`Species.HORSE`), llama (`LLAMA`) y conejo (`RABBIT`) entran al sistema
  completo: etapas, hambre, pastoreo, leche y amamantar, hitbox por etapa.
- Caballo y llama: el potrillo come su comida de la mano (trigo, azúcar, manzana, heno; el heno vale
  9 trigos). El adulto con hambre come de la mano; el lleno queda en manos de vanilla (cura y doma).
  Lo dorado (heno para la llama) sigue siendo para cruzar. Se echan sobre el pecho (11/16 y 12/16),
  nunca con jinete.
- La yegua que defiende se encabrita (`makeMad`). La llama defiende escupiendo con su goal vanilla,
  sin persecución cuerpo a cuerpo.
- Conejo: camadas casi siempre, de 2 a 5 (`rabbit.*`), con ubre chica. La coneja no defiende: huye
  (`Species.defends`). No tiene pose de descanso.
- Fuera: caballos esqueleto y zombi, camello y llamas del comerciante.

### Camello, lobo, gato, ajolote y tortuga
- Entran al sistema con su propia forma de comer (`Species.Diet`): el camello pasta donde hay pasto y
  ramonea en el desierto (`BrowseGoal`): arbustos secos sin arrancarlos, y la punta de un cactus de 2
  o más bloques, que vuelve a crecer. Las espinas no le hacen daño. Lobo, gato y
  ajolote cazan (`onPreyKilled`, comida según la vida máxima de la presa) y lobo y gato además comen
  su comida del piso (`ScavengeGoal`); la tortuga come pasto marino sin arrancarlo (`SeagrassGoal`).
- Cachorros, gatitos y crías de camello maman. Ajolote y tortuga salen del huevo comiendo solos.
- Defienden la cría solo el lobo (con su mordida vanilla, nunca contra su dueño). La mascota de
  cualquier especie no ataca a su dueño.
- El balde de pez tropical dado a un ajolote bebé devuelve el balde de agua.
- El loro queda afuera: en vanilla no se cruza.

### Gallina
- Cruzar gallinas con semillas no hace pollito al instante: la gallina se pone clueca y los
  pollitos nacen bajo ella (`Brooding.start`).
- Clueca: a veces el huevo que la gallina adulta iba a poner no sale; se echa encima y a los 5 min
  nacen de 1 a 3 pollitos que son suyos y la siguen (`Brooding`). No pasa si hay 12 gallinas o más
  a 16 bloques. Abandona la nidada si la golpean, si cae al agua o si tiene hambre. El tiempo que
  le falta se guarda en la gallina, así sobrevive a la descarga del chunk.
- Baño de polvo (`RestGoal`): en arena, tierra, coarse dirt o pasto comido, sin lluvia, se echa un
  rato y tira partículas y el sonido del bloque. Es su forma de descansar, como el barro del chancho.
- Un pollito sin gallina (de huevo tirado, o huérfano) lo adopta la gallina adulta más cercana a
  4 bloques, siempre: no hay leche en juego, solo alguien a quien seguir.
- La gallina echada baja 5/16 de bloque, igual que vaca, oveja y cabra (`Species.beddedDepth`).

### Crecimiento y hambre
- Cuatro etapas (bebé, destetado, juvenil, adulto). Se avanza comiendo, con tiempo mínimo por
  etapa; sin timer que salve a una cría mal alimentada.
- La edad vanilla se fija según la etapa: los bebés tienen edad negativa, el juvenil queda en
  cooldown de cruce y el adulto queda libre.
- La comida de la mano es un rescate, no un atajo: si está lleno la rechaza, y solo un 10% cuenta
  para crecer (`growth.handFeedGrowth`). Facu eligió esto en vez de volver al tiempo mínimo por
  etapa.
- Hambre al ritmo de un día de juego, inanición si no come. Morir de hambre es raro: hasta
  `hunger.starvationDeathTicks` (3 días de juego en cero, por defecto) el hambre deja al animal en
  medio corazón y no lo mata. Vale para todas las especies. Bien alimentado, recupera medio corazón
  por minuto.
- Tamaño por etapa, en el render y en el hitbox (`StageSize`). Servidor y cliente leen la etapa
  cada uno de su lado y recalculan el hitbox cuando cambia.

### Leche y amamantar
- La cría va hasta su propia madre y mama (`NurseGoal`).
- La chancha se acuesta para que mame la camada (`SowNursingGoal`); el lechón pide y la madre
  decide.
- La leche sale de la nutrición de la madre; bajo el umbral no produce, y sin demanda se seca.
- Una ubre para toda la camada: producción proporcional al tamaño, reparto parejo y ración
  mínima por mamada.
- Ordeñar con balde saca leche real y respeta la que necesita la cría.
- Balde de leche como biberón solo para recién nacidos.

### Pasto
- Pastoreo propio (`GrazeGoal`): primero lo que tiene abajo, después el pasto alcanzable
  verificado con A*.
- El pasto comido queda como `grazed_dirt`, que vanilla no repone; al cumplirse la ventana pasa
  a tierra común.
- Tierra pelada y pisada más allá de la ventana se compacta en coarse dirt (si
  `pasture.degradation` está prendido).
- Registro por nivel de la tierra pelada (`PastureData`), que se poda solo.
- Con `pasture.degradation` apagado, el pasto comido igual vuelve a ser tierra común al cumplirse la
  ventana. Ese interruptor solo apaga la compactación.
- Un cerdo que hoza tierra infértil la afloja de una: queda como pasto recién comido, con ventana
  de recuperación nueva. La azada también la recupera (vanilla).

### Chancho
- Come comida tirada (`ScavengeGoal`), cultivos maduros alcanzables (`ForageGoal`) y hoza la
  tierra (`RootGoal`); cada parche rinde menos y se agota.
- Barro: hozar rinde más, y la chancha con barro cerca puede tener camadas de hasta 4.
- Come de la mano cualquier comida, con su valor y sus efectos.

### Barro y agua
- Agua cerca de barro se tiñe de marrón por bloque, en degradé; niebla marrón bajo el agua.
  Sigue siendo agua vanilla.
- La tierra bajo el agua cerca de barro se vuelve barro con el tiempo (por timestamp, no por
  tick).
- El barro de abajo cuenta para el tinte.

### Poses y animaciones
- Chancho: parado, sentado, acostado de cualquier lado, revolcándose, cabeza abajo. Pose por
  parte del modelo, transición suave de un segundo, un solo paquete por cambio.
- El revolcón va de un flanco al otro (±90°, `animation.wallowRollAngle`); con 270 daba una vuelta
  entera de más.
- La cría de ajolote sigue a la madre a paso de nado vanilla (su velocidad base es 5 veces la de una
  vaca).
- El camello alcanza la punta del cactus parado en el piso al lado de la columna: busca comida hasta
  2 bloques arriba de sus patas, llega a 3 bloques con el cuello, y como es ancho su camino termina a
  un bloque del lugar (pegado a la columna no entra).
- Capa de barro sobre el chancho, que se seca o se lava en agua limpia.
- Comer: la oveja recupera su animación vanilla; el resto baja la cabeza.
- Vaca: retrocede, prepara la embestida y el golpe se ve.
- Vaca y mooshroom con modelo propio (`PosedCowModel`): antes de embestir se plantan, bajan la
  cabeza y escarban dos veces con la pata delantera derecha (pose `PAWING`, curva en `PawStroke`).
  Cada pasada levanta tierra del bloque de abajo con su sonido, y antes de cargar resopla. Los
  ángulos se ajustan en `animation.paw*`. La curva se simula cuadro por cuadro contra la geometría
  de la pata en `PawStrokeTest` (sin saltos, la pezuña se levanta y no se entierra).

### Descanso
- Vaca, oveja y cabra se echan sobre el pecho (pose `BEDDED`) cuando comieron y no tienen nada que
  hacer: una vez por minuto en promedio, entre 15 y 45 s (`rest.bedChance`, `rest.bedTicks`). Se
  levantan si tienen hambre o si su madre (o ellas) tiene un blanco. Pliegan las patas bajo el
  cuerpo (`LegFold`: las delanteras hacia atrás, las traseras hacia adelante y un poco afuera) y toda
  la figura baja hasta apoyarlas (`Species.beddedDepth`: 10/16 vaca y oveja, 4/16 cabra), así la
  lana y los hongos bajan con el cuerpo; el bebé baja la mitad. La oveja tiene renderer propio
  porque la lana es otro modelo.

### Madres y huérfanos
- Un huérfano que se acerca a un adulto: 50% adopción (le baja la leche), si no, cabezazo y
  rechazo por unos minutos.
- La madre defiende a la cría corriendo; vaca y cabra embisten (`RamGoal`), más probable cuanto
  más lejos esté el atacante. Giran hacia el blanco antes y durante la carga.
- Estilo por especie. Cabra: retrocede, baja la cabeza, lanza lejos, sonidos de cabra, x1.5 de
  probabilidad. Vaca: no retrocede (de cerca no embiste), se planta y muge, empujón corto y fuerte.
- Mientras defiende, la madre no entra en pánico al recibir golpes, y cada golpe de su blanco le
  renueva el enojo. (La cabra tiene pánico propio en su brain vanilla, sin tocar.)
- La cría (bebé o destetado) sigue a su propia madre hasta `nursing.searchRadius`, y corre si
  está lejos.
- Cada madre usa su propio sonido de alarma; los golpes de quien no tiene cuernos suenan a golpe
  seco, no a cabra.
- Dar de comer no hace cruzar ni seguir; los herbívoros solo aceptan trigo.
- Golpear a uno asusta a la manada: los de su especie a 10 bloques huyen con él (menos la madre que
  defiende), y durante 1 min ninguno va tras la comida de la mano (`motherhood.fearTicks`). Fuera
  lobo, llama y cabra.
- Solo la madre que defiende tiene su blanco controlado por el mod. Antes se le borraba el blanco a
  cualquier animal cada segundo, y el lobo domado no atacaba lo que golpeaba el dueño.

### Carcasa
- Bebé y destetado no dan nada, el juvenil da 45% y el adulto rinde completo.
- Rinde según condición: el animal muerto de hambre da 25%, con escala continua; las fracciones
  se sortean.
- Corre en prioridad HIGHEST para que otros mods de loot multipliquen la carcasa real.

### Documentación
- README raíz al día: gallinas, regeneración del pasto, el cerdo que afloja la tierra infértil y
  la embestida por especie.

### Pruebas en el juego
- Todo el #8 probado en el juego el 2026-12-05, primero por Facu y después los arreglos por Claude
  con la arena `tools/bntest`.

### Herramientas
- Comandos `/babyneeds info | stage | feed | drain | uninstall`.
- Shift + clic derecho con la mano vacía muestra el estado.
- Config completa en `babyneeds-common.toml`.
- Tests de los calculadores y de `PigPose`.
