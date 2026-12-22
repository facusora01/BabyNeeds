# Bitácora de desarrollo

Una entrada por sesión o por sección terminada, la más nueva arriba. Para retomar, leer la última
entrada y después [PLAN.md](PLAN.md).

## 2026-12-22: 0.2.1, crash al arrancar con Galosphere (#120), de 1.20.1 a 1.21.1

**Qué.** Galosphere castea el renderer del caballo a `HorseRenderer` en `AddLayers` y el nuestro era una copia que
no heredaba de él, porque el de vanilla es `final`: `ClassCastException` y el juego no arranca. En Fabric no
rompía (usa `instanceof`), pero el caballo perdía la capa de estandarte de Galosphere.

**Arreglado.** El access transformer y el access widener le sacan el `final` y `PosedHorseRenderer` hereda de
`HorseRenderer`. De 1.21.4 en adelante no hace falta: ahí la pose va por mixin y el renderer es el de vanilla.

**Probado en el juego.** Crash replicado antes del arreglo en 1.20.1 Forge (Galosphere 1.5.2) y 1.21.1 NeoForge
(1.5.5). Con el arreglo, esos dos y Fabric en ambas versiones entran al mundo, con caballos parados y echados, con
armadura y sin ella. 1.20.4 y 1.20.6 no tienen Galosphere: llevan el mismo arreglo, probado sin él. Las
huellas de barro se vieron en las cuatro versiones (en 1.21.1 solo en Forge). El jar final de Forge 1.20.1 se probó además en una
instalación real con Galosphere; los otros diez, solo en el entorno de desarrollo.

**Ojo.** Forge 1.20.4 falla con `--quickPlaySingleplayer` (`LootModifierManager`), también sin el arreglo. Para
probar ahí: servidor dedicado y `--quickPlayMultiplayer`.

**Publicación.** 0.2.1 solo en 1.20.1, 1.20.4, 1.20.6 y 1.21.1, que son las del crash: 11 archivos, con las huellas de
barro incluidas. Las otras 7 versiones siguen en 0.2.0, con las huellas en `Unreleased`.

## 2026-12-20: huellas de barro más largas, en las 11 versiones (sin publicar)

**Qué.** El chancho deja huellas durante 60 segundos al salir del barro (antes 5) y cada huella dura 120 (antes 15).
Tiempos elegidos por Facu. Son constantes: `PrintSurface.TRAIL_TICKS` y `MudPrints.Print.LIFETIME`.

**Arreglado**
- El arreglo de las huellas en el aire, que solo estaba en 1.20.1, pasó a las otras 10 versiones.
- Un chancho que ya estaba embarrado al entrar al mundo dejaba huellas sin límite: la cuenta partía de
  `Long.MIN_VALUE` y se desbordaba. Ahora cuenta desde que el cliente lo ve por primera vez.

**Probado en el juego, solo en 1.20.1 (Fabric).** El rastro para a los 60 segundos y a los 180 no queda ninguna huella.
Un chancho que camina sin parar junta 119. Con 16.000 a la vez, el cuadro tarda alrededor de un 3% más. En las otras 10
versiones: compila en los tres loaders y pasan los tests, sin probar en el juego.

**Sin publicar** (decisión de Facu): no se armaron jars. Está en `Unreleased` del CHANGELOG de cada branch, para sumarlo
a la próxima versión. Al publicar: ponerle número y fecha a esa sección, y mirar las huellas en el juego al menos en
1.21.10 o posterior, donde se dibujan con otro código.

## 2026-12-20: estudio de grabación y video general

**Qué.** Un video de casi dos minutos, en inglés y español, que explica el mod y lo muestra: cámara externa, actores,
shaders y el chancho embarrado como hilo cómico. Se filma y se monta con comandos: `:fabric:runFilm` y
`tools/film/post.mjs`. El uso está en [tools/film/README.md](../tools/film/README.md) y el guion en
[tools/film/GUION.md](../tools/film/GUION.md).

**Cómo.** Source set `film`, solo en Fabric y fuera de los jars. El juego avanza a paso fijo (1/60 s por cuadro, un tick
cada 3 cuadros), así la cámara no tiene tirones aunque el shader tarde.

**Notas.**
- El shader guarda el tiempo entre cuadros: un paso negativo deja la imagen negra para siempre. Por eso su reloj siempre
  avanza 1/fps.
- El set espera a que los chunks acepten entidades. Antes, la carga tardía le pisaba el estado a los animales ya armados.

**Arreglado.** Las huellas de barro podían quedar en el aire: usaban la altura del chancho, no la del suelo. Pasaba al
subir a una cama o con la pata fuera del borde. Ahora se apoyan en la superficie, no cuelgan de los bordes y se van si se
rompe el bloque (`PrintSurface`, con tests).

**Publicado.** YouTube en inglés (`CMv2P29cnno`) y español (`JFMmGCG1ryg`), y en las descripciones de Modrinth y
CurseForge.

## 2026-12-18: 0.2.0 publicada para NeoForge y Fabric

**Qué.** 21 archivos nuevos en Modrinth y CurseForge, con la misma versión 0.2.0 (decisión de Facu). El
archivo de Forge 1.20.1 se marcó también como NeoForge.

**Probado.** Los jars finales en servidores y clientes reales de cada versión y loader: estado y
`grazed_dirt` después de reiniciar, poses, barro y agua turbia, con capturas.

**Arreglado.** Fabric de 1.21.8, 1.21.10 y 1.21.11 declaraba Fabric Loader 0.16.14 y no arrancaba:
Forge Config API Port pide 0.17.0 (0.18.0 en 1.21.11). No se veía en desarrollo, solo con una instalación real.

**Ojo.** `/babyneeds pose lying` es la pose de la chancha que amamanta y acuesta a cualquier animal a 90
grados. Para ver descansar a una vaca, oveja o cabra se usa `pose bedded`.

**Por dónde seguir.** Modrinth todavía revisa el proyecto. Quedan N6 y F3, las dos de prioridad baja.

## 2026-12-18: multi-loader en 1.20.1, la última versión

**Qué.** `common/` + `forge/` + `fabric/`, armada desde el árbol de 1.20.4. No hay módulo `neoforge/`:
NeoForge 1.20.1 carga el jar de Forge. Fabric API 0.92.13+1.20.1, Forge Config API Port 8.0.3. Con esto las
11 versiones tienen la estructura nueva.

**Probado.** `./gradlew build` con 123 tests en verde. Servidor dedicado con `t_sp` y `t_frog` en Forge y
Fabric. Los jars finales en servidores reales de Forge 47.4.10, NeoForge 47.1.106 (con el jar de Forge) y
Fabric: `t_sp` anda, el estado y `grazed_dirt` siguen después de reiniciar, y la caja de golpe mide lo mismo
en los tres para cada etapa. Cliente de Forge y Fabric con capturas: poses, capa de barro y agua turbia. La
niebla marrón anda en Forge; Fabric no la tiene (#97).

**Notas.**
- `common/` compila con `net.neoforged.moddev.legacyforge` y `mcpVersion`: no hay NeoForm para 1.20.1. Su
  access transformer va con nombres SRG (`f_21345_`).
- En Fabric API de 1.20.1 el render del agua se registra en cada carga de recursos y pisa el del mod: el tinte
  se instala justo después, en `LiquidBlockRendererMixin`. Probado también con F3+T.
- En Fabric los datos del animal se leen antes de `readAdditionalSaveData`, porque la edad refresca la caja y
  la caja pregunta la etapa (`StageSize`).

**Ojo.** Una de las pruebas del cliente de Fabric se cortó en el login, sin error en ningún log. La siguiente,
con el mismo jar, entró bien. No se sabe la causa.

**Por dónde seguir.** El cliente de NeoForge 1.20.1 (N1) y decidir cuándo publicar NeoForge y Fabric (N5, F2).

## 2026-12-17: Forge 1.20.1 en NeoForge 1.20.1 (N1)

**Qué.** Facu dio permiso para bajar y ejecutar el instalador oficial de NeoForge 1.20.1
(47.1.106). Servidor en la carpeta temporal con el jar de la 0.2.0 tal cual. Con Java 25 no arranca
("Unsupported class file major version 69"): se usó la JDK 17 que Gradle ya tenía en
`~/.gradle/jdks`. El supervisor recomendó la estructura multi-loader (anotada en Fase 4).

**Probado.** Solo servidor, sin ventana (Facu está usando la computadora): carga limpio, `t_sp` y
`t_frog` igual que en Forge. No se probó el cliente de NeoForge.

**Por dónde seguir.** Facu confirma la estructura (N2) y las versiones (N3). El cliente NeoForge
1.20.1 se prueba cuando Facu pueda prestar la pantalla.

## 2026-12-17: 0.2.0 publicada

**Qué.** PRs #85 a #95 mergeados (versión 0.2.0 en las 11 ramas), tags `v0.2.0+<versión>`
pusheados, y los 11 jars subidos a Modrinth (como `0.2.0+<versión>`, cliente y servidor) y a
CurseForge (archivos 10380854 a 10380866), con las notas del changelog de cada rama. Facu aprobó
mergear y publicar.

**Probado.** Modrinth lista las 11 versiones, `listed`, con `client_and_server`. CurseForge aceptó
los 11 archivos; no se revisó la página pública (CurseForge los procesa antes de mostrarlos).

**Ojo.** Al armar los jars, 1.21.11 y 26.1.2 salieron sin clases en la primera compilación
después de cambiar de rama. Se rearmaron y se contaron las clases de los 11 antes de subir.

**Por dónde seguir.** Fase 4, NeoForge. Facu pidió que las pruebas en el juego no le tomen la
pantalla: solo servidor dedicado, sin abrir el cliente.

## 2026-12-17: versión 0.2.0

**Qué.** `mod_version=0.2.0` y la sección Unreleased del changelog pasa a 0.2.0 con fecha: barro
del chancho, miedo de manada de cabra y camello, escarbado de toro y zorro, panda, oso polar y rana.
Se publica en Modrinth y CurseForge como `0.2.0+1.20.1`, con el tag `v0.2.0+1.20.1`.

## 2026-12-17: port del escarbado y las especies a las 10 ramas

**Qué.** Un solo parche de código (el diff de `src` y `tools` desde antes del #72 hasta el #74),
aplicado con `git apply -3` en cada rama, con los docs de cada rama al día. PRs #75 a #84.
- Desde 1.20.6, conflictos solo donde la rama usa `DataComponents.FOOD`: se tomó lo de la rama
  con `AnimalState.eats` en vez de `isFood`.
- Desde 1.21.1, las funciones de `tools/bntest` van en `function/` y el ítem usa `count`.
- Desde 1.21.4 no hay `PosedCowModel`: el escarbado va en `ModelPoses.paw`, y el pivote de la pata
  lo repone el `resetPose` del modelo en cada cuadro.
- Desde 1.21.11, zorro, panda, oso polar y rana están en paquetes propios (`animal.fox`, ...), y
  las gamerules tienen nombres nuevos (`advance_time`, `spawn_mobs`); en 26.x la feature de pasto
  es `grass`. Las escenas de 1.20.1 que se portaron se ajustaron.

**Probado.** `./gradlew build` con tests en las 10 ramas. En el juego (servidor dedicado, `t_sp` y
`t_frog`): 1.21.1 y 26.3, todo como en 1.20.1. En 26.3, con cliente, la vaca escarba con la cabeza
baja y la pata arrastrando hacia atrás. Ojo: desde 1.21.2 el servidor se pausa a los 60 s sin
jugadores (`pause-when-empty-seconds`); la primera prueba de la rana en 26.3 salió congelada por
eso, y se repitió con el cliente conectado. En 1.21.11 la feature de pasto de `s_pen` no se probó.

**Por dónde seguir.** Facu mergea #73, #74 y #75 a #84. Después, Fase 3: la 0.2.0.

## 2026-12-17: zorro, panda, oso polar y rana

**Qué.** Arranca la Fase 1. Facu eligió cómo entra cada especie: la zorra defiende al cachorro,
al osezno se le asigna madre al generarse (vanilla no cruza osos polares), el panda come bambú del
piso y de la caña, y la rana entra solo adulta. Las abejas quedan afuera. Detalle en PLAN.md, Hecho.

**Probado.** Servidor dedicado con `world-1201` (el `world-server` lo guardó una versión más nueva
y 1.20.1 ya no lo abre) y `/function bntest:t_sp`; los resultados se leyeron por RCON, porque sin
jugadores conectados `tellraw` no queda en el log. Todo pasó: ver Hecho. La rana saltaba las paredes
de vidrio de 3 y salía del corral: el corral ahora tiene techo. La rana tarda un par de minutos en
ir por el slime. No se probó con cliente (no hay cambios de render), ni darle comida de la mano.

**Rana que come bichos.** La rana lejos de un pantano no tenía qué cazar. Facu pidió que tire la
lengua al piso como si agarrara bichitos; dudaba de sumar una textura de moscas (como las hojas de
los árboles). Se hizo sin textura nueva: `SnapGoal` hereda el picoteo de la gallina y usa la pose
`USING_TONGUE` y el sonido de vanilla. La propuesta fue no dibujar las moscas, porque vanilla no
tiene una partícula de insecto y habría que hacer textura y partícula propias en las 11 ramas; queda
como opción si la lengua sola no se entiende (E6). Probado en servidor: sin slimes, en un corral de
pasto, la rana pasó de 20 a 35.9 en 2 minutos. El primer intento del test le había puesto un piso de
vidrio encima del pasto y la rana comía igual a través del vidrio (el alcance mide del bloque de la
rana al de abajo); el test se corrigió. No se vio con cliente.

**Con cliente.** Escena `s_frog` (corral de barreras, cámara de costado) y 300 capturas con
`PrintWindow`; los cuadros con lengua se encontraron contando píxeles rosados. La lengua sale recta
hacia adelante y un poco hacia arriba, un bloque o más: parece que caza algo en el aire, no que
agarra bichos del piso. Facu escuchó el sonido de pasto al comer: venía del `levelEvent 2001`
heredado de la gallina, y se sacó para la rana (`PeckGoal.scratch`, vacío en `SnapGoal`). Eso
último no se volvió a probar en el juego, solo compila.

**Decidió Facu.** La lengua queda como en vanilla, sin moscas ni modelo propio. No hay más
features para la 0.2.0: la Fase 1 se cierra y arranca el port a las 10 ramas.

**Por dónde seguir.** Fase 2: portar el escarbado y las especies a 1.20.4 y siguientes. Si Facu no quiere otra feature en la 0.2.0,
Fase 2: portar todo a las 10 ramas.

## 2026-12-17: plan por fases hasta NeoForge y Fabric

**Qué.** El plan tenía los ports P1 a P6 todavía en Pendiente, aunque las 11 ramas de Forge ya
estaban hechas y publicadas, y no tenía una tarea para el próximo release. Se rehízo `PLAN.md` en
cuatro fases: release 0.2.0 (lo que está en Unreleased más el escarbado portado a las 10 ramas),
tercera tanda de especies como 0.3.0, NeoForge y Fabric. P1 a P6 pasaron a Hecho.

**Decidió Facu.** Primero cerrar todo lo pendiente en Forge (en las 11 ramas) y después NeoForge y
Fabric.

**Propuesto, a confirmar por Facu.** Que las especies nuevas vayan en la 0.3.0 y no demoren la 0.2.0;
que NeoForge y Fabric arranquen solo en 1.21.1 y la última versión (N3); lo que hay que decidir de
cada especie antes de hacerla (tabla de la Fase 2).

**Cambio de Facu (mismo día).** Se mergeó el #72, pero el escarbado no se porta todavía: primero
todas las features nuevas en 1.20.1 (las especies), después un solo port con todo a las 10 ramas y
recién ahí la 0.2.0. Las especies entran en la 0.2.0; ya no hay 0.3.0. El plan quedó en cinco
fases: features, port, release, NeoForge, Fabric.

**Por dónde seguir.** Fase 1: elegir la primera especie y resolver sus preguntas.

## 2026-12-17: carpeta de imágenes en inglés

**Qué.** Facu pidió juntar todas las imágenes en una carpeta con nombres en inglés. `Docs/capturas/`
pasa a `Docs/images/`, y el ícono `Docs/icon.gif` también va ahí. Renombres: `Embestida.gif` a
`ProtectiveMother.gif`, `cabra-echada.png` a `GoatLying.png` y `cabra-parada.png` a
`GoatStanding.png`. Las entradas anteriores de esta bitácora quedan con los nombres viejos.

**CurseForge.** Las seis imágenes de la galería quedaron destacadas (con estrella), porque el
carrusel de abajo de la descripción solo muestra las destacadas. La página pública seguía mostrando
solo tres por la caché de CurseForge.

## 2026-12-17: galería de CurseForge

**Qué.** Facu notó que en CurseForge la galería estaba vacía y la descripción no tenía la foto del
chancho embarrado, como sí la tiene Modrinth. El proyecto ya existía (ID `1862386`, con los jars
0.1.1), así que el #12 se cierra. Desde la web de autores se subieron las seis capturas de
`Docs/capturas/`, el chancho embarrado quedó como destacada y se insertó arriba en la descripción.
CurseForge rechaza imágenes de más de 2 MB: `Embestida.gif` (3.7 MB) se re-codificó con Pillow a
1 MB, con los mismos 210 cuadros, 800x448 y paleta completa (cuadro 1 idéntico al original), y
reemplaza al anterior en el repo.

Después Facu sacó las dos de la cabra en CurseForge y les puso título a las otras. Faltaban dos
que sí están en Modrinth, "A resting herd" y "Overgrazed pasture": se bajaron del CDN de Modrinth
a `Docs/capturas/` (`RestingHerd.png`, `OvergrazedPasture.png`), se subieron a CurseForge y se les
puso el título y la descripción de Modrinth. La tabla de la galería quedó en `PUBLICAR.md`.

**Probado.** En la consola de autores las seis imágenes tienen el mismo título y la misma
descripción que en Modrinth. La página pública tardaba en actualizarse (seguía mostrando la galería
anterior, por caché). El orden de la galería en CurseForge no se tocó: las dos nuevas quedaron al
final.

**Por dónde seguir.** Mergear el PR #72. Si Modrinth tiene el GIF viejo de 3.7 MB, no hace falta
cambiarlo.

## 2026-12-17: escarbado de toro y galería de Modrinth

**Qué.**
- **Escarbado.** Facu notó que la vaca escarbaba del medio hacia adelante, como tirando tierra
  adelante. Ahora arrastra la pezuña desde abajo de ella hacia atrás, apoyada en el suelo, y la
  vuelve adelante levantada, como un toro. `PawStroke` se rehízo (arrastre suave en la primera
  mitad, vuelta en el aire con el ángulo sostenido en los extremos para que no patine); la tierra
  de `RamGoal.paw()` ahora sale hacia atrás. Claves de config renombradas: `pawLift` pasa a
  `pawRaise` (default 2.5) y `pawScrape` a `pawDrag` (default 0.55).
- **Galería de Modrinth.** `MuddyPig.jpeg` es la imagen principal y va arriba en la descripción.
  Se subieron también `Embestida.gif` (animación 2D pixel art: Steve golpea al ternero, la madre
  escarba, embiste y lo hace volar; hecha con la skill Codixel), `SowLitter.png` (chancha echada
  amamantando cuatro lechones, momento real) y `CalfNursing.png` (ternero al lado de la ubre).
- **Escenas de captura** en `tools/bntest`: `s_ref`/`s_paw` (fondo verde para escarbar),
  `s_nurse`, `s_pen` (corrales con pasto, flores y árboles en 280..330), `s_calf`, `s_calf2`,
  `s_calf3`.

**Decidió Facu.** Estilo de la animación: chibi pixel art tipo arte del Mob Vote, vaca basada en
la moobloom recoloreada a marrón, Steve con cabeza de cubo y su propia cara (sin mechones).

**Ojo.** `CalfNursing.png` está armada: el ternero mamó de verdad, pero a un ángulo malo, así que
para la foto se lo congeló (NoAI) y se lo puso junto a la ubre. Si Facu prefiere solo momentos
reales, se saca de la galería. Para que la chancha pariera camada al primer intento se puso
`pig.dryLitterChance = 1.0` en `run/config`, ya revertido.

**Probado.** `./gradlew test` pasa (123 tests). En el juego, con ráfagas de capturas: la pezuña
arrastra hacia atrás apoyada y vuelve levantada. El cliente se cayó una vez con 0xC0000409
(crash nativo, sin rastro del mod en el log).

**Por dónde seguir.** Mergear el PR de esta rama. Después, #12: CurseForge (Facu crea el proyecto
y pasa el ID) y subir ahí las mismas capturas (hecho, ver la entrada de arriba).

## 2026-12-15: captura del chancho embarrado

**Qué.** Facu sumó `Docs/capturas/MuddyPig.jpeg` para subirla a la galería de Modrinth y
CurseForge: un chancho embarrado sentado, con las pisadas que deja al salir del revolcadero.
Anotada en `PUBLICAR.md`. Por error entró antes en la rama `26.1.2` (PR #69, junto con los docs de
las ramas); ahí queda, no molesta.

## 2026-12-15: ramas con el nombre de la versión

**Qué.** Facu pidió que en GitHub queden solo las ramas de versión, con el nombre de la versión y
nada más. Se borraron 48 ramas de trabajo ya mergeadas, `port/<versión>` pasó a `<versión>`
(`1.20.4`, ..., `26.3`) y `main` pasó a `1.20.1`, que es la rama por defecto. Al renombrar, GitHub
cerró sin mergear los PRs de la cadena de ports (#8 a #17), que nunca se iban a mergear. Los docs
vivos (PLAN, PORTS, README, PUBLICAR) usan los nombres nuevos; la bitácora anterior queda como se
escribió. Una feature se lleva a cada versión con una rama temporal y un PR a la rama de la
versión, que se borra al mergear.

## 2026-12-15: miedo de la cabra en todas las versiones (#17)

**Qué.** El miedo de manada de cabras y camellos llegó rama por rama de 1.20.4 a 26.3 (PRs #49 a
#58). Un solo cambio de código: en 1.21.5 y después, `AnimalState.afraidTicks` lee `getLongOr`,
porque `CompoundTag.getLong` devuelve `Optional`. Desde 1.21.1 `AnimalPanic` arranca si el daño
de `HURT_BY` está en el tag `panic_causes`, que incluye el ataque del jugador. **Probado** en juego
en 1.21.1 y 26.3 (servidor dedicado + cliente, tres cabras y trigo en mano); en las demás, solo
`./gradlew build`. **Sigue:** #12 (publicar, depende de Facu) y al final #6 (especies nuevas).

## 2026-12-15: miedo de la cabra y el camello (#9, 1.20.1)

**Qué.** Golpear una cabra o un camello ahora asusta a la manada, como a las demás especies. La
cabra y el camello usan brain vanilla, no goals: a los testigos se les pone la memoria `HURT_BY`
(arranca su `AnimalPanic`) y, mientras dura el miedo, `TEMPTATION_COOLDOWN_TICKS` se renueva una
vez por segundo desde el tick de sistemas.

**Primer intento.** El cooldown se ponía una sola vez, en el golpe: la víctima volvía al trigo a
los 6 segundos, porque `FollowTemptation.stop` lo baja a 100 ticks cuando el pánico corta la
tentación. Por eso ahora se renueva cada segundo.

**Probado** en 1.20.1, servidor dedicado + cliente, con tres cabras y el jugador con trigo en la
mano. Sin golpe, las tres se acercan al trigo. Golpeada una por el jugador (`/damage ... by`), las
tres huyen y ninguna vuelve en 30 segundos. El camello no se probó. `./gradlew build` en verde. **Sigue:** llevarlo a las
demás versiones (#17).

## 2026-12-15: patas plegadas en todas las versiones (#16)

**Qué.** Las patas plegadas de caballo, burro, mula, llama y gallina, con el arreglo de los dedos de
la gallina, llegaron rama por rama a 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10,
1.21.11, 26.1.2 y 26.3 (PRs #31 a #46). Hasta 1.21.1 con los renderers propios de 1.20.1; desde
1.21.4 con mixins en `setupAnim` (`ModelPoses`). En 1.21.11 los modelos se mudaron a
`client.model.animal.*`. Desde 26.1 las crías tienen modelo propio: el potrillo pliega las patas a
la mitad como el adulto y la cría de llama se hunde 9/16 de bloque con las patas 2 unidades bajo
el pivote. 26.3 recibió por primera vez la cadena de ports entera. **Probado** en juego en cada
versión, servidor dedicado + cliente, piso de vidrio. **Sigue:** #12 (publicar, depende de Facu),
#9 (miedo de la cabra) y al final #6 (especies).

## 2026-12-15: la gallina echada ya no muestra los dedos de frente

**Qué.** Mirada de frente, a la gallina echada le asomaban los dedos amarillos bajo la pechuga (se
vio al portar a 1.21.5). Las patas plegadas quedan ahora una décima de píxel bajo la panza y medio
píxel más atrás del pecho. **Probado** en 1.20.1, servidor dedicado + cliente: de frente, de
costado y a ras del vidrio no se ven; desde abajo, a través del vidrio, sí. `./gradlew build` en
verde.

## 2026-12-15: patas plegadas de caballo, llama y gallina (#3, 1.20.1)

**Qué.** En `feat/patas-plegadas`, desde `main`. Facu pidió (loop del 2026-12-15) hacerlo ahora y
que se parezca a la vida real; la decisión anterior de esperar a `EntityRenderState` queda atrás: se
porta después rama por rama (#16). `LegFold.tuck` gira la pata a lo largo, mueve el pivote bajo la
panza y la acorta a la mitad con `yScale`. Renderers nuevos: `PosedChickenRenderer`,
`PosedLlamaRenderer` (con su capa de manta) y `PosedHorseRenderer` (copia del `HorseRenderer`
vanilla, que es `final`, con capa de armadura; `Chested` para burro y mula).

**Probado.** Servidor dedicado + cliente, piso de vidrio a y=-57, animales con `NoAI` y
`/babyneeds pose bedded`:
- Gallina y pollito: de costado sin patas; desde abajo, las dos patas bajo la pechuga.
- Llama: con el pivote en 14 asomaba una franja de pata a ras del vidrio; se subió a 11.5 y de
  costado y de frente no se ve nada, desde abajo se ven plegadas. Cría de llama: se hundía 6
  unidades con el cuerpo a 3 del piso; ahora 3, con el pivote de sus patas en 18.5.
- Caballo, burro, mula: patas plegadas bajo el vientre, visibles de costado como un caballo echado.
  El potrillo flotaba (se hundía 5.5 con la panza a ~9 del piso); ahora 9.
- `./gradlew build` con los 14 tests en verde.

**Nota.** La pose `bedded` del comando dura 600 ticks: las capturas hay que sacarlas dentro de esa
ventana o el animal ya está parado. Y `pose` toca a todo animal a 8 bloques del que la recibe.

**Sigue.** Llevar las patas plegadas a las otras versiones (#16), después el resto del plan y al
final las especies nuevas (#6).

## 2026-12-15: el barro, en todas las versiones (#15)

**Qué.** El barro de 1.20.1 se llevó rama por rama a 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8,
1.21.10, 1.21.11 y 26.1.2 (PRs #20 a #28, cada uno mergeado en su `port/*`), mergeando cada rama en la
siguiente. Cada una se probó en servidor dedicado y cliente con la misma prueba: rolo y embarrado
de adultos (y variantes desde 1.21.5) y cría, agua embarrada sin ahogarse, pisadas sobre pasto que
se desvanecen. El detalle por versión está en la bitácora de cada rama. Lo que más cambió:
- 1.20.2+: `getU`/`getV` del sprite reciben fracción, no píxeles (pisadas de colores si no).
- 1.21.1+: la etapa achica con el atributo de escala, aplicado después del rolo: el cuerpo se mide
  con `entity.getScale()`.
- 1.21.5+: una capa de barro por variante; `mud.js` acepta `*_pig.png`.
- 1.21.10+: `submitModel` y `SingleQuadParticle`. 26.1+: cría con modelo y capa propios.

**Sigue.** #3, patas plegadas de caballo, llama y gallina.

## 2026-12-15: barro con textura en 1.20.1

**Qué.** En la rama `feat/barro-1.20.1`, desde `main`, se portó todo lo del barro hecho en 26.3
(PR #18): la capa de barro con la skill Codixel, el agua embarrada que embarra, el revolcón como
rolo hasta el lomo, la pose que se corta en agua honda, el revolcón forzado que embarra y las
pisadas. `tools/mud/mud.js` ya no depende de la versión: genera una capa por cada `pig*.png` de la
carpeta que se le pasa, con las cajas del adulto, del frío o de la cría según el nombre. En 1.20.1
hay una sola textura (`pig.png`), sacada del `client.jar` de la caché de ForgeGradle.

**Diferencias con 26.3.** `MudLayer` usa `renderToBuffer` con alfa; `MudPrints` usa
`TextureSheetParticle` y arma el cuadrado plano a mano; la cría es el modelo adulto a escala 0,5, y
como la escala de la etapa ya está en la pila, la altura sobre el barro se divide por ella.

**Probado en el juego** (servidor dedicado `world-1201` y cliente, por RCON): los chanchos ruedan
hasta el lomo sobre el barro, quedan con el cuerpo arriba de la superficie y se embarran (1,0 en
segundos); las crías también. En agua embarrada se embarra, la pose se corta y flota. Las pisadas
salen sobre pasto alternando lados y a los 15 s ya no están; sobre barro no salen. `./gradlew
build` pasa con los tests (incluido `WallowRollTest`).

**Sigue.** Portar el barro a las ramas intermedias (#15), después las patas plegadas (#3).

## 2026-12-08: 0.1.0 publicada en Modrinth

**Qué.** Facu pidió hacerlo todo con las keys. Se mergeó el PR #6, tag `v0.1.0` sobre `main`, y por
API de Modrinth: proyecto `babyneeds` (`nmT4jpB9`) con descripción, ícono `logo.png` (el gif pasa
el límite de tamaño) y las dos capturas de la cabra; versión 0.1.0 (Forge 1.20.1, cliente y
servidor) y enviado a revisión. Modrinth pidió el entorno por la API v3 antes de aceptarlo.

**CurseForge, trabado.** No se puede crear un proyecto por API y `CF_PROJECT_ID` es el de Mob Level.
Falta que Facu cree el proyecto en la web.

**Qué decidió Facu.** Empezar los ports hacia adelante en Forge. NeoForge y Fabric, más adelante.

## 2026-12-08: preparar la 0.1.0

**Qué.** Se mergeó el PR #5 (licencia y limpieza). En la rama `chore/release-0.1.0`: fecha de la
0.1.0 en `CHANGELOG.md` y `Docs/PUBLICAR.md` con los pasos para subir una versión, los datos del
proyecto y la descripción en inglés para pegar en Modrinth y CurseForge. El jar
`build/libs/babyneeds-0.1.0.jar` compila con JDK 17.

**Problema.** `./gradlew` falla con `Unsupported class file major version 69`: el `java` del
sistema es el 25 y Gradle 8.5 no lo soporta. Se corre con `JAVA_HOME` apuntando al JDK 17 que
Gradle bajó (anotado en `PORTS.md`).

**Cabra (#11), revisada.** Servidor dedicado y cliente, la escena `v_stage` y `v_bed` por RCON y
capturas con `PrintWindow` desde varios ángulos. La cabra echada baja, pliega las patas dentro del
pelaje y se inclina al costado como la vaca y la oveja; parada se ve normal. Capturas en
`Docs/capturas/`. Ojo: el primer `v_bed` dejó la mooshroom parada; un segundo `pose bedded` la echó.

**Falta.** Que Facu cree las páginas, suba el jar y ponga el tag `v0.1.0` (#12).

## 2026-12-07: antes de los ports

**Qué.** Revisión de lo que faltaba antes de empezar P1. Se mergearon los PRs #2 (pose de costado e
ícono) y #4 (plan de ports): el #3 tenía como base `fix/pose-echada` y se mergeó ahí, así que sus
commits llegaron a `main` por el #4. En la rama `chore/pre-release`:
- Licencia LGPL-3.0: `COPYING.LESSER` y `COPYING` con los textos de gnu.org, `mod_license` en
  `gradle.properties` y una sección en el README. Fuera `TEMPLATE_LICENSE.txt`, que era el MIT de la
  plantilla de NeoForged.
- Fuera el `accesstransformer.cfg` vacío y su línea en `build.gradle`.
- El CI compila con JDK 17 en vez de 21. Se sube en cada fase de port.
- README raíz: tres límites viejos corregidos (el hitbox ya sigue la etapa, caballo, llama y conejo
  ya están en el sistema, y vaca, oveja y cabra pliegan las patas).

**Qué decidió Facu.** Publicar la 0.1.0 antes de P1, en Modrinth y CurseForge (#12). Licencia
LGPL-3.0. Mirar la cabra echada ahora (#11) y dejar las patas de caballo y llama (#3) para después
de P4, para no portarlas dos veces. Cada fase tiene que abrir un mundo de la fase anterior sin perder
datos: quedó como paso fijo en `PORTS.md`. Aceptar el EULA para probar en servidor dedicado.

**Probado en servidor dedicado.** `./gradlew runServer` con un mundo llano y la arena `bntest`;
cliente aparte en `runs/client` que entra solo con `--quickPlayMultiplayer`. El servidor arranca sin
errores del mod, el cliente entra, `bntest:go` y los comandos `/babyneeds` andan por RCON, y la vaca
y la oveja se ven echadas de costado en el cliente: la pose viaja por la red. Por `localhost` el
login se colgaba, porque entraba por IPv6 (`::1`). Con `127.0.0.1` anda. Cómo repetirlo:
`PORTS.md`, "Probar en servidor dedicado".

**Lo que no se vio.** La cabra echada no se distinguió bien en las capturas. Queda en el #11 para
que la mire Facu.

**Seguir por.** #11 (cabra) y #12 (publicar la 0.1.0). Después, P1.

## 2026-12-05: plan de ports

**Qué.** Se armaron las fases para llevar el mod a las versiones nuevas (sección "Ports" del PLAN,
P1 a P8) y se creó `CHANGELOG.md` en la raíz, en inglés como el README, con la 0.1.0 y el aviso de
que se trabaja en los ports a NeoForge y Fabric.

**Qué decidió Facu.** Por ahora solo Forge: primero subir la versión de Minecraft en Forge y
después portar a NeoForge y Fabric.

**Lo que se sabe y lo que no.** La versión más nueva es la 26.1.x (Java 25), con NeoForge y Fabric
disponibles. No está confirmado que Forge llegue a 26.1 ni hasta qué 1.21.x llega: verificarlo al
empezar P5 y P6.

**Guía.** `Docs/PORTS.md` tiene el paso a paso de cada fase y el inventario de lo que depende de la versión (red, datos del animal, render, agua turbia, eventos, config, recursos).

**Seguir por.** P1 (Forge 1.20.4) en una rama `port/1.20.4`, cuando Facu quiera empezar. Leer antes `Docs/PORTS.md`.

## 2026-12-05: echarse de costado, con un editor de patas

**Qué.** Facu marcó que la pose de echarse estaba mal: con las cuatro patas plegadas derechas bajo
el cuerpo, la vaca quedaba sentada como un gato. Una vaca se echa sobre el pecho pero volcada a un
flanco, con las delanteras plegadas y las traseras afuera, hacia el otro lado.

- `tools/poses/index.html`: editor 3D con los cubos y pivotes vanilla de vaca y oveja. Cada pata
  tiene giros X/Y/Z y movimiento del pivote; el cuerpo, hundirse, inclinarse y correrse; la cabeza,
  giros X/Z. Exporta un JSON. Publicado como artefacto para que Facu armara la pose.
- Facu armó la pose (inclinación de 11°, hundir 11 px) y quedó en `LegFold.LEFT_ON_TOP`.
- `LegFold.apply` escribe xRot, yRot, zRot y pivote de cada pata y el giro de la cabeza, todo cada
  frame porque los modelos se comparten. El flanco se sortea con `LyingSide`, como los chanchos; del
  otro flanco, la misma pose en espejo.
- `ClientRenderEvents.applyBedded` inclina el cuerpo de vaca, oveja y cabra sobre un eje a lo largo
  del lomo, a 6/16 del suelo. Vaca y oveja se hunden 11/16 en vez de 10/16.

**Probado en el juego.** Vaca y oveja se echan inclinadas, con las traseras hacia un lado y la
cabeza derecha; se vio la variante de los dos flancos. La cabra no se miró (pendiente #11).

**Ícono.** Corral limpio en el mundo `Test`, en 200 -60 103. Vaca y oveja echadas con `NoAI`, y su
ternero y cordero parados adelante. Un bloque de comandos mueve al jugador espectador en círculo
cada tick (`tp ^ ^ ^ facing`). Se grabó la ventana a 10 fps con `ImageGrab`, se recortó y se armó
el GIF con Pillow: `Docs/icon.gif`, y el primer frame como `src/main/resources/logo.png` (`logoFile`).
Facu pidió que no faltaran las crías y que no se vieran experiencia ni pasto comido.

**Lecciones del manejo del cliente.**
- El juego se pausa al perder el foco: F3+P lo desactiva (`pauseOnLostFocus:false` en `run/options.txt`).
- Con la config de prueba, un animal con `NoAI` se muere de hambre en ~2 min: darle `/babyneeds feed`.
- `/babyneeds pose` dura 30 s (600 ticks): reaplicarlo justo antes de grabar.
- Pegar comandos con el portapapeles es frágil: si el foco se va a otra ventana, el comando se
  pega ahí. Una vez terminó en el chat de Claude Code.

**Estado del entorno.** `run/config` volvió a la config normal. La de prueba quedó guardada en
`babyneeds-common.toml.test`. `build.gradle` sin el `--quickPlaySingleplayer`.

**Seguir por.** Pendientes de prioridad baja en el PLAN.

## 2026-12-05: los arreglos, probados en el juego

**Cómo.** Claude manejó el cliente solo: lo lanzó directo al mundo `Test` (argumento
`--quickPlaySingleplayer` puesto en `build.gradle` solo para la sesión, no commiteado), tipeó
comandos pegándolos en el chat, leyó los resultados en `run/logs/latest.log` y sacó capturas con F2.
Un servidor dedicado manejado por RCON quedó descartado porque pedía aceptar el EULA. El datapack de
pruebas quedó en `tools/bntest` (ver su README).

**Resultados**
- Lobo: mató al conejo que lastimó a su dueño. Anda.
- Gallina cruzada: no hubo pollito al instante, se puso clueca y a los 30 s nacieron 2. Anda.
- Ajolote: la cría sigue a la madre a ~3 bloques/s, el mismo ritmo al que nadan las madres. Anda.
- Manada: 4 vacas pegadas al trigo; a los 3 s del golpe quedaba 1 cerca y después ninguna durante 40 s.
  Anda.
- Comer de la mano: el ternero comió hasta llenarse, después "It is not hungry", y siguió destetado
  con 12,5 de 96 de progreso. Anda.
- Echarse: vaca, oveja, cabra, mooshroom y ternero con las patas plegadas; desde abajo del vidrio ya
  no atraviesan el suelo. Anda.
- Revolcón: va y viene de flanco a flanco, unos ±70-90°, sin vueltas completas. Anda.
- Camello: **seguía sin comer puntas.** Tres causas: no buscaba 2 bloques arriba de sus patas (la punta
  de un cactus de 3), el alcance era corto, y con 1,7 de ancho ningún camino llega pegado a la columna.
  Arreglado en `BlockConsumingGoal` y `BrowseGoal`; después comió dos puntas en un minuto.
- De paso: el camello salta un cerco de un bloque (sube escalones de 1,5). La arena le pone doble
  cerco a su corral.

**Por dónde seguir.** No queda nada de prioridad alta. Pendientes: #3 (patas de caballo y llama), #6
(tercera tanda de especies) y #9 (miedo de la cabra).

## 2026-12-05: primera prueba en el juego y sus arreglos

**Entorno de prueba.** Datapack `bntest` en el mundo llano `run/saves/Test` (no está en git, `run/` se
ignora). Parado en el suelo, `/function bntest:setup` arma 12 corrales numerados con cartel hacia
+X/+Z (vaca, oveja y cabra, chancho, gallina, caballo y llama, conejo, camello en arena, lobo y gato,
ajolote y tortuga, hambre, poses y hitbox, huérfanos), con las parejas en celo para que nazcan crías
con madre; `/function bntest:kit` da los items. La config de `run/` tiene valores de prueba
(clueca siempre a los 30 s, echarse seguido, muerte por hambre a los ~2 min de `drain`); el original
quedó en `run/config/babyneeds-common.toml.pretest`. Para lanzar el cliente hace falta JDK 17
(`JAVA_HOME` al de `~/.gradle/jdks`); Gradle 8.5 no corre con el Java 25 del sistema.

**Lo que Facu probó y anda:** casi todo el #8. Fallaron nueve cosas; el lobo comiendo del piso
estaba bien.

**Arreglado (rama `pruebas-en-juego`)**
- Lobo que no atacaba lo que golpea el dueño: `Motherhood.tickDefending` le borraba el blanco a
  cualquier animal que no estuviera defendiendo.
- Revolcón con una vuelta de más: `animation.wallowRollAngle` de 270 a 90.
- Gallina cruzada con semillas: ahora se pone clueca (se cancela el `BabyEntitySpawnEvent`).
  `Brooding.tick` corre aunque `broodChance` sea 0, para que una clueca por cruce siempre empolle.
- Camello sin punta de cactus: buscaba pararse en el aire al lado de la punta.
- Bebé ajolote muy rápido: `FollowMotherGoal` usaba el mismo multiplicador que para una vaca.
- Etapas al instante comiendo de la mano: **decisión de Facu**, limitar la comida de la mano en vez
  de volver al tiempo mínimo que se sacó en septiembre. Lleno la rechaza; solo 10% cuenta para crecer.
- Comida en mano y golpes: **decisión de Facu**, la manada huye y le teme a la comida 1 min.
- Bedded enterrado: **decisión de Facu**, plegar las patas. Vaca, oveja (y su lana) y cabra tienen
  modelo propio; caballo y llama quedan en el #3.

**Probado:** compila y pasan los tests. **Sin probar en el juego** lo arreglado: es el #8 nuevo.

**Por dónde seguir.** Reprobar el #8 en la arena. Si el revolcón o las patas se ven mal, se ajustan
`animation.wallowRollAngle` (en vivo) y las constantes de `LegFold`.

## 2026-11-14: morir de hambre es raro

**Hecho.** Facu pidió que todos los animales puedan morir de hambre, pero que sea raro: un descuido
no puede matarlos. Se sacó `Species.starves` (las cinco especies de la segunda tanda ya no son una
excepción). `HungerCalculator.starvationDamage` deja al animal en medio corazón hasta que pasa
`hunger.starvationDeathTicks` en cero (72000 ticks, 3 días de juego); recién ahí puede morir. Bien
alimentado, el animal recupera medio corazón por minuto, así un descuido no lo deja débil para
siempre. `HungerCalculatorTest` cubre las dos cosas.

**Probado:** compila y pasan los tests. **Sin probar en el juego.**

## 2026-11-14: el camello ramonea en el desierto

**Hecho.** Facu avisó que el camello vive en el desierto y ahí no hay pasto. Ahora tiene dieta propia
(`Diet.BROWSER`): pasta donde hay pasto y, si no, ramonea con `BrowseGoal`. Los arbustos secos no se
arrancan (no vuelven a crecer): se agotan y se recuperan, como el picoteo de la gallina. De un cactus
de 2 bloques o más se come la punta, y el cactus la vuelve a crecer; uno de un solo bloque solo se
mordisquea. Las espinas no lo lastiman. `BlockConsumingGoal` ganó `reachSq()` para el cuello largo y
nunca elige pararse dentro de un cactus.

**Probado:** compila y pasan los tests. **Sin probar en el juego.**

## 2026-11-14: segunda tanda de especies

**Hecho**
- Camello, lobo, gato, ajolote y tortuga. Cada especie tiene su dieta (`Species.Diet`) y con eso se
  elige su goal de comida; `installGoals` pasó a un `switch` por dieta.
- Cazar alimenta (`onPreyKilled`). `ScavengeGoal` ahora sirve también para carnívoros: el chancho
  come cualquier cosa, el lobo y el gato solo lo que aceptarían de la mano.
- `Species.starves`: estas cinco no mueren de hambre. `BeddingTest` cubre dieta, defensa y hambre.

**Decisiones tomadas sin Facu (revisables)**
- No mueren de hambre porque el juego no les asegura comida (desierto, caza, cueva, playa). El
  hambre igual corta la leche y frena el crecimiento.
- El loro no entra: en vanilla no se cruza. El gato, el camello, el ajolote y la tortuga no
  defienden a la cría. Ninguna mascota ataca a su dueño, aunque le pegue a la cría.

**Probado:** compila y pasan todos los tests. **Sin probar en el juego** (ver pendiente #8).

**Por dónde seguir.** Probar en el juego el #8, que ya es largo. Quedan #3 (patas plegadas) y una
tercera tanda posible de especies (#6), las dos de prioridad baja.

## 2026-11-14: caballos, llamas y conejos

**Hecho**
- Pendiente #6, primera tanda, con las especies que eligió Facu: caballo (con burro y mula), llama y
  conejo. Detalle en el plan, sección "Caballo, llama y conejo". El README raíz lo cuenta en inglés y
  corrige la embestida de la vaca (ahora escarba, y el empujón no es tan corto).

**Decisiones tomadas sin Facu (revisables)**
- Caballo adulto: con hambre come la comida de la mano por el mod; lleno, vanilla (cura, doma, y no
  la come si no le sirve). Así no se puede dar el mismo trigo gratis para siempre.
- La coneja no defiende a las crías. La yegua se encabrita y la llama escupe.
- Quedan afuera los caballos esqueleto y zombi, el camello y las llamas del comerciante.

**Riesgo para probar.** Un caballo de establo sin pasto pasa hambre como cualquier vaca de establo.
Si se le da heno o trigo de la mano no debería morir, pero hay que verlo en el juego.

**Probado:** compila y pasan todos los tests. **Sin probar en el juego** (ver pendiente #8).

**Por dónde seguir.** Probar en el juego el #8. Quedan #3 (patas plegadas) y la segunda tanda de
especies (#6), los dos de prioridad baja.

## 2026-11-14: simulación de las animaciones y tres pendientes chicos

**Hecho**
- Simulación 3D de las animaciones nuevas, publicada como artifact privado:
  https://claude.ai/artifact/Em8JqPKz8g3mhEGMqHC23H . Usa las medidas de los modelos vanilla y las
  mismas cuentas del mod (`PawStroke`, hundimiento al echarse, tiempos, regla de seguir a la madre).
- Pendiente #7: el pasto comido no volvía nunca con `pasture.degradation` apagado. Ahora la ventana
  de recuperación corre siempre; el interruptor solo apaga la compactación.
- Pendiente #4 (pollitos sin madre): la gallina adulta más cercana los adopta siempre.
- Pendiente #5: el hitbox sigue la etapa (`StageSize`).

**Decisiones de Facu**
- La simulación mostró que la embestida de la vaca, con la física vanilla de jugador, lanza unos 8
  bloques y 2 de alto (la cabra, unos 21). Facu decidió dejarlo así.

**Probado:** compila y pasan todos los tests. **Sin probar en el juego**: lo de esta entrada y lo
anterior (ver pendiente #8).

**Por dónde seguir.** Quedan #3 (patas plegadas) y #6 (más especies), los dos de prioridad baja, y
probar en el juego el #8.

## 2026-11-14: la gallina empolla y se da baños de polvo

**Hecho**
- Pendiente #4 del plan. Gallina clueca (`Brooding`, números en `BroodCalculator`): justo antes de
  que vanilla ponga el huevo, con 15% de probabilidad la gallina adulta se echa a empollarlo. Cinco
  minutos después nacen de 1 a 3 pollitos con ella como madre, así que `FollowMotherGoal` los hace
  seguirla. Con 12 gallinas o más cerca no empolla. Abandona si la golpean, si cae al agua o si
  tiene hambre.
- Baño de polvo en `RestGoal`: es el único descanso de la gallina, y solo en suelo seco y suelto.
- `BroodCalculatorTest`: el tope de gallinas, la probabilidad y el reparto parejo del tamaño de la
  nidada.

**Decisiones tomadas sin Facu (revisables)**
- La nidada sale del huevo que la gallina iba a poner: no hace falta nido ni que el jugador haga
  nada. El tope de 12 gallinas es para que el gallinero no se multiplique solo.
- Los pollitos de huevo tirado seguían sin madre (se resolvió en la entrada siguiente).

**Probado:** compila y pasan todos los tests. **Sin probar en el juego** (ver pendiente #8).

**Por dónde seguir.** Los pendientes de prioridad baja (#3 a #7) o, mejor, probar en el juego lo
acumulado en el #8 antes de seguir agregando.

## 2026-11-14: vaca, oveja y cabra se echan a descansar

**Hecho**
- Pendiente #3 del plan. Pose nueva `BEDDED` (índice 6): echada sobre el pecho, como descansa un
  rumiante. `RestGoal` ahora también corre para vaca, oveja y cabra; ellas se echan en vez de
  sentarse y nunca se revuelcan.
- Se levantan si tienen hambre, si las golpean o si tienen un blanco (defender a la cría). Esto
  último vale también para el chancho, que antes seguía sentado mientras su cría estaba en peligro.
- `BeddingTest`: solo los rumiantes se echan, y bajarlos nunca entierra el cuerpo.

**Decisión tomada sin Facu (revisable).** No hay modelo con patas plegadas. Toda la figura baja
hasta apoyar la panza y el bloque de abajo tapa las patas. Así la lana de la oveja (otra capa con su
propio modelo) y los hongos de la mooshroom bajan solos. Límite: sobre vidrio o losas se ven las
patas atravesando el suelo. Quedó como pendiente #3, prioridad baja.

**Probado:** compila y pasan todos los tests. **Sin probar en el juego** (ver pendiente #8).

## 2026-11-14: la vaca escarba antes de embestir

**Hecho**
- La tarea en curso del plan: vaca y mooshroom tienen modelo propio (`PosedCowModel`, con
  `PosedCowRenderer` y `PosedMooshroomRenderer`). Pose nueva `PAWING` (índice 5, los anteriores no
  cambian). La preparación de la vaca dura dos pasadas de pata (32 ticks en vez de 14); la cabra
  sigue igual.
- `PawStroke`: la curva de la pata (adelante y arriba, raspa hacia atrás, vuelve), leída del reloj
  del juego desde que empezó la pose, igual que `WallowRoll`. Servidor y cliente coinciden sin
  paquetes extra: el servidor tira tierra y el sonido del bloque justo cuando la pezuña baja.
- Simulación de la animación en `PawStrokeTest`: recorre la pasada en 400 cuadros contra la
  geometría real de la pata de vaca (pivote a 12, pata de 12, pezuña de 4) y verifica que no salte
  entre cuadros, que la pezuña suba más de 1 unidad y que no se entierre más de 0.25.
- `/babyneeds pose pawing` deja a la vaca escarbando 30 s para mirarla.

**Decisiones tomadas sin Facu (revisables)**
- Escarba la pata delantera derecha siempre. Resoplido: partículas `POOF` en la nariz y
  `HORSE_BREATHE` grave, porque vanilla no tiene resoplido de vaca.

**Probado:** compila y pasan todos los tests. **Sin probar en el juego**: todo lo visual (ver
pendiente #8).

**Por dónde seguir.** Probarla en el juego y ajustar `animation.pawLift`, `pawScrape` y
`pawHeadDrop`.

## 2026-11-13/14: plan escrito, embestida por especie, defensa sin pánico

**Contexto.** No había ningún plan escrito y no sabíamos qué faltaba. Se armó `Docs/` a partir del
código y del historial de git.

**Hecho**
- `16cd716`: `Docs/README.md` y `Docs/PLAN.md` con lo implementado y los pendientes.
- `ad95403`: la embestida tiene un estilo por especie. La cabra también embiste. La vaca gira hacia
  el blanco antes y durante la carga; antes cargaba para donde mirara, a veces de culata. Cada madre
  usa su propio sonido de alarma.
- `75d6e1a`: el cerdo afloja la tierra infértil de una hozada. Queda como pasto recién comido, con
  una ventana de recuperación nueva.
- `0e5bbe8`: el README raíz quedó al día.
- `e2b694e`: mientras defiende, la madre no entra en pánico al recibir golpes y cada golpe le
  renueva el enojo. La cría sigue a su propia madre (`FollowMotherGoal`).
- `bdcd93f`: el plan, actualizado.

**Decisiones de Facu**
- El pasto comido sigue siendo `grazed_dirt`, pero se describe como tierra. No hay mixin. El césped
  queda bloqueado durante la ventana de recuperación y después vuelve al ritmo vanilla.
- La tierra infértil se recupera con azada o con una sola hozada de cerdo.
- **Cabra:** estilo cabra (retrocede, baja la cabeza, lanza lejos), con un multiplicador fijo que la
  hace más agresiva que la vaca. No suelta cuernos.
- **Vaca:** estilo propio. No retrocede. Escarba con la pata y resopla. Usa sonidos de vaca. El
  golpe es un empujón corto y fuerte. La mooshroom, igual.
- El README sigue en inglés y solo se corrige lo desactualizado.

**Probado en el juego (por Facu)**
- La defensa sin pánico y la cría que sigue a su madre: funcionan.
- En la primera prueba aparecieron tres bugs: la animación de la pata no existía todavía, la vaca
  entraba en pánico y la cría se quedaba atrás. Los dos últimos quedaron arreglados en `e2b694e`.

**Sin probar:** ver el pendiente #8 del plan (cabra, sonidos de oveja y chancho, cerdo y tierra
infértil, lechones y pollitos).

**Por dónde seguir.** El modelo con poses de vaca y mooshroom para escarbar con la pata (la tarea en
curso del plan). Tomar como base `PosedPigModel` y `PosedPigRenderer`. Los valores de la pose se
ajustan mirando en el juego.
