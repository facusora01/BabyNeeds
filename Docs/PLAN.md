# Plan de desarrollo

Fuente de verdad sobre qué falta. Al terminar algo, pasarlo a **Hecho** en el mismo commit que
lo implementa. Lo que surja nuevo va a **Pendiente**.

## En curso

- Nada. NeoForge y Fabric se publicaron el 2026-12-18 (fases 4 y 5).

## Pendiente

Orden decidido por Facu (2026-12-17): primero todas las features nuevas en 1.20.1, después
portar todo junto a las otras 10 ramas de una sola vez, publicar, y recién ahí NeoForge y Fabric.
No se porta feature por feature: cada port cuesta 10 PRs, así que se hace uno solo con todo.
Las fases van en orden: no se empieza una hasta cerrar la anterior.

Prioridad: **alta** = lo próximo, **media** = después, **baja** = algún día.

Ramas: cada versión vive en su rama (`1.20.1`, la rama por defecto, `1.20.4`, ..., `26.3`). Un
cambio se hace primero en 1.20.1 y se lleva a cada versión con una rama temporal
(`feat/x-1.21.4`) y un PR a esa rama. Cómo portar y qué archivos dependen de la versión:
[PORTS.md](PORTS.md).

Las 11 ramas: 1.20.1, 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2 y
26.3.

### Próxima versión (alta)

Pedido de Facu (2026-12-22): la próxima versión lleva el fix del crash con Galosphere (#120) en **las 11 ramas**, también
en las que no tienen el crash, para asegurarse de que no pase. La 0.2.1 lo publicó en 1.20.1, 1.20.4, 1.20.6 y 1.21.1.

| # | Prioridad | Tarea | Notas |
|---|---|---|---|
| G1 | alta | Llevar el fix a 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2 y 26.3 | Ahí el caballo ya usa el renderer de vanilla (la pose va en `EquineModelMixin`), así que `PosedHorseRenderer` no se porta: volvería a reemplazarlo. Lo que se suma es un test que falle si el mod registra un renderer propio para el caballo. |
| G2 | alta | Arrancar cada versión y loader con Galosphere, si existe para esa versión | 1.21.4 y 1.21.5 ya cargan en NeoForge (2026-12-22). Falta su Fabric. Al 2026-12-22 no hay Galosphere para 1.21.8 en adelante: volver a mirar antes de publicar. |
| G3 | alta | Publicar las huellas de barro en esas 7 ramas | Están en `Unreleased`. Mirarlas antes en el juego, sobre todo de 1.21.10 en adelante, donde se dibujan con otro código. |

### Futuras versiones (baja)

Facu las dejó para más adelante (2026-12-18). Ninguna frena la 0.2.0, que ya está publicada.

| # | Prioridad | Tarea | Notas |
|---|---|---|---|
| N6 | baja | Entrar a un servidor desde un cliente NeoForge 1.20.1 | La conexión directa al arrancar da timeout también sin el mod. Falta probar desde la lista de servidores. |
| F3 | baja | Niebla marrón bajo el agua en Fabric | Ver #97. |

### Estructura multi-loader (fases 4 y 5, cerradas)

Decisión de Facu (2026-12-17): estructura `common` + un módulo por loader, como aconsejó el supervisor, y NeoForge y Fabric en **las 11 versiones** (no solo 1.21.1 y 26.3). Consejo del supervisor: estructura tipo MultiLoader-Template
(`common/ forge/ neoforge/ fabric/` dentro de cada rama elegida), sin Architectury API, porque solo
15 de 71 clases tocan Forge (sobre todo `AnimalEvents`, `Config`, `ModMessages`, `ModBlocks`,
`MurkyWaterRendering`). No hacer ramas por loader (serían 22 a 33). NeoForge y Fabric en 1.21.1 y
26.3; 1.20.1 no se porta si el jar de Forge carga en NeoForge (N1). Primer PR: en 1.21.1, solo
mover a `common` + `forge` sin cambiar nada (el jar de Forge tiene que salir igual). Riesgo de datos:
Forge guarda el estado en `ForgeData.BabyNeeds`, NeoForge en `NeoForgeData` y Fabric no lo tiene;
sin un mixin que copie `ForgeData.BabyNeeds` al cargar, un mundo pasado de Forge pierde crías y
etapas. `PastureData`/`WallowData` y el id `babyneeds:grazed_dirt` se conservan si no cambian. Notas en [PORTS.md](PORTS.md), P7.

En cada fase: correr los tests, probar en el juego con `tools/bntest` y anotar en la bitácora qué
se vio y qué no. Cada versión nueva tiene que abrir un mundo guardado con la anterior sin perder
crías, etapas ni pasto comido (decisión de Facu, 2026-12-07).

## Hecho

### NeoForge y Fabric publicados (N1, N5, F2, 2026-12-18)
- 21 archivos 0.2.0 en Modrinth y CurseForge: NeoForge en 10 versiones y Fabric en las 11. El archivo de
  Forge 1.20.1 quedó marcado también como NeoForge.
- Cada jar final se probó en un servidor real con reinicio y en un cliente real. NeoForge 1.20.1 se probó
  en servidor y, el cliente, en un jugador.
- Fabric de 1.21.8, 1.21.10 y 1.21.11 no arrancaba con el Fabric Loader mínimo que declaraba: lo pedía más
  nuevo Forge Config API Port, que va dentro del jar. Mínimo corregido (PRs #108 a #110).

### Multi-loader en 1.20.1 y en las 11 versiones (N2, N3, N4, F1, 2026-12-18)
- `common/` + `forge/` + `fabric/` en 1.20.1; en las demás, también `neoforge/`. En 1.20.1 NeoForge usa el jar
  de Forge. Probado en servidor y cliente de Forge y Fabric, y con los jars finales en servidores reales
  (NeoForge incluido). Límite: Fabric no tiene la niebla marrón bajo el agua (#97).

### El jar de Forge 1.20.1 en servidor NeoForge 1.20.1 (N1, 2026-12-17)
- Servidor NeoForge 47.1.106 (con Java 17) en la carpeta temporal, sin ventana, con
  `babyneeds-0.2.0+1.20.1.jar` tal cual: carga sin errores ni excepciones, registra el datapack del
  mod, crea `babyneeds-common.toml` y los comandos andan. `t_sp` y `t_frog` dieron lo mismo que en
  Forge (osezno con madre y leche, la zorra defiende, la osa come el bacalao, el panda corta caña sin
  tocar la base, la rana sin slimes pasa de 20 a 41.9). NeoForge 1.20.1 sigue guardando en
  `ForgeData`, así que un mundo de Forge abre igual.

### Release 0.2.0 (2026-12-17)
- `mod_version=0.2.0` y changelog con fecha en las 11 ramas (PRs #85 a #95); jar de cada una con
  `./gradlew build`, revisado: versión 0.2.0 y las clases nuevas adentro.
- Publicada en Modrinth y CurseForge como `0.2.0+<versión>` en las 11 versiones (también
  `0.2.0+1.20.1`: la 0.1.0 de 1.20.1 había salido como `0.1.0` a secas). Tags `v0.2.0+<versión>`.
- Límite: en 1.21.11 y 26.x la primera compilación después de cambiar de rama sale vacía (el jar
  sin clases, y los tests fallan con "package Species does not exist"); la segunda sale bien. Antes
  de subir un jar, contar sus clases.

### Fases 1 y 2: features nuevas y port a las 10 ramas (2026-12-17)
- Fase 1 en 1.20.1: zorro, panda, oso polar y rana (PR #74), con las decisiones de Facu; las
  abejas quedan afuera.
- Fase 2: el escarbado de toro (#72) y las especies, portados a las 10 ramas (PRs #75 a #84),
  mergeados el 2026-12-17. Probado en el juego en 1.20.1, 1.21.1 y 26.3; detalle en la bitácora.

### Zorro, panda, oso polar y rana (1.20.1, 2026-12-17)
- Entran al sistema (`Species.FOX`, `PANDA`, `POLAR_BEAR`, `FROG`). Zorro, oso polar y rana cazan
  (`Diet.HUNTER`); el panda come bambú (`Diet.BAMBOO`): lo del piso con `ScavengeGoal` y corta una
  caña con `BambooGoal`, que se come el segmento que muerde (nunca la base) y el resto cae como ítem.
- El oso polar come pescado (`AnimalState.eats`: vanilla no le da comida, porque no se cruza). Al
  osezno que viene con el mundo se le asigna la osa más cercana a 16 bloques, sin sorteo
  (`Motherhood.tickOrphan`), y a ella le baja la leche.
- La madre que ya ataca con su propio goal vanilla (lobo, zorro, panda, oso polar; la llama escupe)
  no recibe el `MeleeAttackGoal` del mod. Antes era una lista de especies; ahora se detecta el goal.
- La rana entra solo adulta: el renacuajo es un pez para el juego. Las abejas quedan afuera.
- Probado en servidor dedicado (`tools/bntest`, `t_sp`): el osezno toma a la osa como madre y ella
  tiene leche; nace un cachorro de zorro con madre y la zorra deja al husk que lo golpeó en 2.7 de
  20; la osa con hambre se come el bacalao del piso; el panda pasa de 30 a 70 de nutrición cortando
  dos cañas, las bases quedan y el bambú cae; la rana se come dos slimes y un magma cube (27.8 a
  41.4). Sin cliente: el render no cambia.
- La rana come bichos del piso (`SnapGoal`, pedido de Facu): mira un bloque de pasto, tierra, barro,
  musgo o un nenúfar y le tira la lengua con la animación y el sonido vanilla (`Pose.USING_TONGUE`).
  Es el picoteo de la gallina: la mayoría falla y el bloque se agota. Los bichos no se dibujan, y el
  bloque no suena ni suelta pedacitos (Facu: el ruido de pasto no tenía sentido, no come pasto). La lengua sale recta hacia adelante,
  como cazando al vuelo, no hacia el piso: Facu la dejó así, sin moscas ni modelo propio. Sin slimes, en pasto, pasó de 20 a 35.9 de nutrición en 2 minutos.

### Ports de Forge, P1 a P6 (2026-12-08 a 2026-12-15)
- Forge 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2 y 26.3, cada uno en
  su rama. Qué rompió cada salto (red, `SavedData.Factory`, `ResourceLocation`, `EntityRenderState`,
  variantes de vaca, chancho y gallina, `ValueInput`/`ValueOutput`): [PORTS.md](PORTS.md) y la
  bitácora de cada rama.
- Publicadas: la 0.1.0 de 1.20.1 a 1.21.8 y la 0.1.1 de 1.21.10 en adelante (8 y 9 de diciembre).

### Escarbado de toro y galería (1.20.1, 2026-12-17)
- La vaca escarba hacia atrás: arrastra la pezuña apoyada y la vuelve levantada; la tierra sale
  hacia atrás. Config `pawRaise` y `pawDrag` (antes `pawLift` y `pawScrape`).
- Galería de Modrinth: chancho embarrado como principal (y en la descripción), GIF de la
  embestida, chancha con lechones y ternero mamando.
- Galería de CurseForge (#12, proyecto `1862386`): las mismas seis capturas, el chancho embarrado
  como destacada y arriba en la descripción. `ProtectiveMother.gif` se re-codificó a 1 MB (CurseForge
  acepta hasta 2 MB por imagen); mismos 210 cuadros y mismo tamaño.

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
  se inclina al costado, sin patas atravesando el piso. Capturas en `Docs/images/`.
- Vaca, oveja y cabra se echan de costado: delanteras plegadas, traseras hacia un lado, cuerpo
  inclinado 11°. El flanco se sortea por animal. La pose se arma con `tools/poses`.
- Ícono: `Docs/images/icon.gif` (256 px, 40 frames, ~720 KB) para la página del mod, y `logo.png` como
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
