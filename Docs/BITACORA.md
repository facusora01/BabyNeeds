# Bitácora de desarrollo

Una entrada por sesión o por sección terminada, la más nueva arriba. Para retomar, leer la última
entrada y después [PLAN.md](PLAN.md).

## 2026-12-18: multi-loader en 26.3

**Qué.** Se mergeó #104 (26.1.2) y se armó `feat/multiloader-26.3` con el árbol de 26.1.2 y el diff
propio de 26.3. Un solo conflicto (`ClientRenderEvents`: la capa de barro ya vive en cada loader).
Cambios de API en PLAN, sección Hecho.

**Probado.** `./gradlew build` en los tres loaders, 123 tests en verde. Servidor dedicado, `t_sp` y
`t_frog` en los tres: el osezno toma madre con leche, nace el cachorro de zorro y el husk queda en 0.8
(NeoForge) y 2.7 (Fabric y Forge) de 20, el bacalao desaparece, las bases del bambú quedan y la rana
pasa de 20 a 47.9, 35.9 y 41.9. En NeoForge el panda de `t_sp` no comió en 100 s; seis pandas con
hambre comieron todos en el primer minuto, así que era azar.

**Mundos.** NeoForge y Fabric abrieron un mundo guardado con su jar de 26.1.2; Forge, el de Fabric. Se
conservan etapa, madre, progreso y nutrición de la vaca de prueba, `grazed_dirt` y la config
cambiada (`muddyWater = false`). En NeoForge también el registro de pasto comido (`pasture.dat`).
Límite: Forge no lee `NeoForgeData`, así que un mundo que pasa de NeoForge a Forge pierde el estado
de los animales.

**Cliente.** Los tres loaders, con capturas: vaca acostada y escarbando, chancho sentado, capa de
barro y agua turbia con su degradé, iguales en los tres; el agua limpia sigue azul. La niebla marrón
a ras de un piso de barro anda en Forge y NeoForge; Fabric no la tiene (#97).

**Para probar el cliente.** El servidor de 26.3 crea `server.properties` con `white-list=true` y echa
al cliente de prueba: ponerlo en `false`. En Forge 26.3 la tecla F2 enviada a la ventana no saca
captura; se capturó la ventana con `PrintWindow`.

**Ojo.** `carry.sh` compara las dos ramas de Forge: si la versión anterior ya tiene mergeado el
multi-loader, usar el commit de antes del merge (`<merge>^1`). Y la primera vez que Gradle prepara
Forge en una carpeta nueva no pueden correr dos a la vez.

## 2026-12-17: versión 0.2.0

**Qué.** `mod_version=0.2.0` y la sección Unreleased del changelog pasa a 0.2.0 con fecha: barro
del chancho, miedo de manada de cabra y camello, escarbado de toro y zorro, panda, oso polar y rana.
Se publica en Modrinth y CurseForge como `0.2.0+26.3`, con el tag `v0.2.0+26.3`.

## 2026-12-17: escarbado de toro y especies nuevas en 26.3

**Qué.** Port desde 1.20.1 del escarbado de toro (#72) y de zorro, panda, oso polar y rana (#74),
con el mismo parche de código. Mismo parche que 1.21.4, con los imports nuevos de 1.21.11. En `tools/bntest`, las escenas de 1.20.1 usan los nombres de 26.x (`advance_time`, `spawn_mobs`, feature `grass`). Probado en servidor dedicado (`world-server`): osezno con madre y leche; cachorro de zorro y la zorra deja al husk en 2.7 de 20; la osa se come el bacalao; el panda pasa de 30 a 51 cortando una caña, con las bases intactas; la rana sin slimes pasa de 20 a 41.9 en 2 minutos. Ojo: desde 1.21.2 el servidor se pausa tras 60 s sin jugadores (`pause-when-empty-seconds`), así que las pruebas largas necesitan un cliente conectado. Con cliente: la vaca de `s_ref` escarba con la cabeza baja y la pata derecha arrastrando hacia atrás (render de 1.21.4 en adelante).

## 2026-12-15: ramas con el nombre de la versión

**Qué.** Facu pidió que en GitHub queden solo las ramas de versión, con el nombre de la versión y
nada más. Se borraron 48 ramas de trabajo ya mergeadas, `port/<versión>` pasó a `<versión>`
(`1.20.4`, ..., `26.3`) y `main` pasó a `1.20.1`, que es la rama por defecto. Al renombrar, GitHub
cerró sin mergear los PRs de la cadena de ports (#8 a #17), que nunca se iban a mergear. Los docs
vivos (PLAN, PORTS, README, PUBLICAR) usan los nombres nuevos; la bitácora anterior queda como se
escribió. Una feature se lleva a cada versión con una rama temporal y un PR a la rama de la
versión, que se borra al mergear.

## 2026-12-15: miedo de la cabra en 26.3 (#17)

**Qué.** `feat/miedo-26.3` desde `port/26.3` con `port/26.1.2` mergeado. Compila sin cambios. **Probado** en juego, servidor dedicado + cliente, mundo de 26.1.2, tres cabras y trigo en la mano: sin golpe se acercan; golpeada una, las tres huyen y ninguna vuelve al trigo. `./gradlew build` en verde. Con esto #17 queda hecha en todas las versiones.

## 2026-12-15: miedo de la cabra en 26.1.2 (#17)

**Qué.** `feat/miedo-26.1.2` desde `port/26.1.2` con `port/1.21.11` mergeado. Compila sin cambios. **Probado:** solo `./gradlew build`, en verde; probado en juego en 1.21.1, con el mismo `AnimalPanic`.

## 2026-12-15: miedo de la cabra en 1.21.11 (#17)

**Qué.** `feat/miedo-1.21.11` desde `port/1.21.11` con `port/1.21.10` mergeado. Compila sin cambios. **Probado:** solo `./gradlew build`, en verde; probado en juego en 1.21.1, con el mismo `AnimalPanic`.

## 2026-12-15: miedo de la cabra en 1.21.10 (#17)

**Qué.** `feat/miedo-1.21.10` desde `port/1.21.10` con `port/1.21.8` mergeado. Compila sin cambios. **Probado:** solo `./gradlew build`, en verde; probado en juego en 1.21.1, con el mismo `AnimalPanic`.

## 2026-12-15: miedo de la cabra en 1.21.8 (#17)

**Qué.** `feat/miedo-1.21.8` desde `port/1.21.8` con `port/1.21.5` mergeado. Compila sin cambios. **Probado:** solo `./gradlew build`, en verde; probado en juego en 1.21.1, con el mismo `AnimalPanic`.

## 2026-12-15: miedo de la cabra en 1.21.5 (#17)

**Qué.** `feat/miedo-1.21.5` desde `port/1.21.5` con `port/1.21.4` mergeado. Un cambio: `AnimalState.afraidTicks` lee `getLongOr`, porque desde 1.21.5 `CompoundTag.getLong` devuelve `Optional`. **Probado:** solo `./gradlew build`, en verde; probado en juego en 1.21.1, con el mismo `AnimalPanic`.

## 2026-12-15: miedo de la cabra en 1.21.4 (#17)

**Qué.** `feat/miedo-1.21.4` desde `port/1.21.4` con `port/1.21.1` mergeado. Compila sin cambios: `Brain`, `MemoryModuleType.HURT_BY` y `TEMPTATION_COOLDOWN_TICKS` siguen iguales. **Probado:** solo `./gradlew build`, en verde; no se probó en el juego (sí en 1.21.1, con el mismo `AnimalPanic`).

## 2026-12-15: miedo de la cabra en 1.21.1 (#17)

**Qué.** `feat/miedo-1.21.1` desde `port/1.21.1` con `port/1.20.6` mergeado. Compila sin cambios. Desde 1.21.1 `AnimalPanic` arranca si el daño de `HURT_BY` está en el tag `panic_causes`, que incluye el ataque del jugador. **Probado** en juego, servidor dedicado + cliente, con tres cabras y trigo en la mano: sin golpe se acercan; golpeada una, las tres huyen y ninguna se queda junto al trigo (una pasó cerca del jugador y siguió de largo). `./gradlew build` en verde.

## 2026-12-15: miedo de la cabra en 1.20.6 (#17)

**Qué.** `feat/miedo-1.20.6` desde `port/1.20.6` con `port/1.20.4` mergeado. Compila sin cambios; `AnimalPanic` todavía arranca con `getLastHurtByMob`, igual que en 1.20.1. **Probado:** solo `./gradlew build`, en verde; no se probó en el juego.

## 2026-12-15: miedo de la cabra en 1.20.4 (#17)

**Qué.** `feat/miedo-1.20.4` desde `port/1.20.4` con `main` mergeado. Compila sin cambios: el brain de la cabra (`AnimalPanic` con `HURT_BY`, `FollowTemptation` con `TEMPTATION_COOLDOWN_TICKS`) es el mismo que en 1.20.1. **Probado:** solo `./gradlew build`, en verde; no se probó en el juego.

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

## 2026-12-15: patas plegadas en 26.3 (#16 terminada)

**Qué.** `feat/patas-26.3` desde `port/26.3` con `port/26.1.2` mergeado: es la primera vez que la
cadena de ports llega a 26.3, que tenía el barro con textura propio desde `feat/barro-textura`.
Conflictos: `MudLayer` y `CHANGELOG.md` quedan como en 26.3 (`submitModel` sin el último `null` y
la sección de la 0.1.0 para 26.3); `tools/mud/mud.js`, `README.md` y `Docs/README.md` toman la
versión genérica de la cadena, que lee todas las texturas `pig*.png` de cualquier versión. En
`PLAN.md` se sacaron una entrada de barro duplicada y las filas #15 y #16, ya hechas en todas las
versiones. **Probado** en juego, servidor dedicado + cliente, mundo de 26.1.2, piso de vidrio:
igual que en 26.1.2 (adultos con armadura, potrillo, burrito, cría de llama y pollito echados;
gallina sin patas de frente ni de costado, visibles desde abajo). `./gradlew build` en verde.
**Sigue:** #12 (publicar, depende de Facu), #9 (miedo de la cabra) y al final #6 (especies).

## 2026-12-15: patas plegadas en 26.1.2 (#16)

**Qué.** `feat/patas-26.1.2` desde `port/26.1.2` con `port/1.21.11` mergeado. Compila y los mixins
aplican sin cambios, pero desde 26.1 el potrillo, la cría de llama, el burrito y el pollito tienen
modelo propio (`BabyHorseModel`, `BabyLlamaModel`, `BabyDonkeyModel`, `BabyChickenModel`, hijos de
los modelos mixeados) con las patas a su largo real, sin la malla del adulto achicada. Por eso:
el potrillo pliega las patas a la mitad como el adulto (antes un cuarto); la cría de llama baja las
patas 2 unidades (antes 8,5) y se hunde 9/16 de bloque (antes 3/16), porque su panza queda a 7
unidades del suelo y no a 3. El pollito no cambia.

**Probado** en juego, servidor dedicado + cliente, piso de vidrio: adultos igual que en 1.21.11;
potrillo y burrito echados con las patas plegadas como el adulto; cría de llama echada sin patas a
la vista de costado; desde abajo, a través del vidrio, las patas plegadas de las crías se ven.
Primer intento con la cría de llama a 7/16: las patas plegadas asomaban de costado. `./gradlew
build` en verde. **Sigue:** 26.3.

## 2026-12-15: patas plegadas en 1.21.11 (#16)

**Qué.** `feat/patas-1.21.11` desde `port/1.21.11` con `port/1.21.10` mergeado. Solo cambian los
imports de los mixins: los modelos pasan a `client.model.animal.chicken`, `animal.equine` y
`animal.llama`. **Ojo:** el primer `runServer` falló con "has mods that were not found" por clases
viejas en `build/`; `./gradlew compileJava processResources --rerun-tasks` lo arregla. **Probado**
en juego, servidor dedicado + cliente, piso de vidrio: caballo con armadura de diamante, burro,
llama, potrillo y cría de llama echados con las patas plegadas; gallina sin patas de frente ni de
costado y visibles desde abajo; vaca y ternero echados. `./gradlew build` en verde.
**Sigue:** 26.1.2.

## 2026-12-15: patas plegadas en 1.21.10 (#16)

**Qué.** `feat/patas-1.21.10` desde `port/1.21.10` con `port/1.21.8` mergeado. Compila y los
mixins aplican sin cambios de código. **Probado** en juego, servidor dedicado + cliente, piso de
vidrio: caballo con armadura de diamante, burro, llama, potrillo y cría de llama echados con las
patas plegadas; gallina sin patas de frente ni de costado y visibles desde abajo; vaca y ternero
echados. `./gradlew build` en verde. **Sigue:** 1.21.11.

## 2026-12-15: patas plegadas en 1.21.8 (#16)

**Qué.** `feat/patas-1.21.8` desde `port/1.21.8` con `port/1.21.5` mergeado (mixins en
`AbstractEquineModel`, `LlamaModel` y `ChickenModel`, más el arreglo de los dedos de la gallina).
Compila sin cambios de código. **Probado** en juego, servidor dedicado + cliente, piso de vidrio:
caballo con armadura de diamante (`equipment:{body:...}`) echado con las patas plegadas y la
armadura plegada con él; burro, llama, potrillo y cría de llama bien; gallina sin patas de frente
ni de costado y visibles desde abajo; vaca y ternero echados. `./gradlew build` en verde.
**Sigue:** 1.21.10.

## 2026-12-15: la gallina echada ya no muestra los dedos de frente

**Qué.** Mirada de frente, a la gallina echada le asomaban los dedos amarillos bajo la pechuga (se
vio al portar a 1.21.5). Las patas plegadas quedan ahora una décima de píxel bajo la panza y medio
píxel más atrás del pecho. **Probado** en 1.20.1, servidor dedicado + cliente: de frente, de
costado y a ras del vidrio no se ven; desde abajo, a través del vidrio, sí. `./gradlew build` en
verde.

## 2026-12-15: patas plegadas en 1.21.5 (#16)

**Qué.** `feat/patas-1.21.5` desde `port/1.21.5` con `port/1.21.4` mergeado. Compila sin cambios:
las gallinas fría y cálida usan `ChickenModel` (la fría suma plumas), así que el mixin las cubre.

**Arreglo de la gallina.** Mirada de frente (no se había hecho en 1.20.1), le asomaban los dedos
amarillos bajo la pechuga: las patas plegadas quedaban un píxel y medio bajo la panza y con la cara
delantera al ras del pecho. Ahora quedan una décima de píxel bajo la panza y medio píxel más atrás:
de frente y de costado no se ven, desde abajo sí. Hay que llevar el mismo ajuste a `main` y a las
ramas anteriores.

**Probado.** `legtest.sh` más gallinas fría y cálida, de frente, de costado, a ras del vidrio y
desde abajo; caballo con armadura de oro (en 1.21.5 el NBT es `equipment:{body:{...}}`): se pliega.
`./gradlew build` con 14 tests en verde.

**Sigue.** El ajuste de la gallina en `main`, 1.20.4, 1.20.6, 1.21.1 y 1.21.4; después 1.21.8.

## 2026-12-15: patas plegadas en 1.21.4 (#16)

**Qué.** `feat/patas-1.21.4` desde `port/1.21.4` con `port/1.21.1` mergeado. Con
`EntityRenderState` no hacen falta renderers propios: se borraron `PosedChickenRenderer`,
`PosedLlamaRenderer` y `PosedHorseRenderer`, y los pliegues van en mixins al final de `setupAnim`
de `AbstractEquineModel` (caballo, burro, mula), `LlamaModel` y `ChickenModel`, con el cuerpo en
`ModelPoses.equine/llama/chicken`. La armadura y la manta usan esas mismas clases de modelo, así que
se pliegan solas. `LegFold.tuck` ahora mueve el pivote relativo al cuadro de vanilla (el modelo
vuelve cada parte a su pose de reposo antes de animar) y multiplica por la escala que la malla de la
cría trae horneada en su pose de reposo.

**Probado.** `legtest.sh` en servidor dedicado + cliente: igual que 1.21.1, caballo con armadura,
burro, llama, gallina, vaca y crías, de costado y desde abajo. `./gradlew build` con 14 tests.

**Sigue.** 1.21.5.

## 2026-12-15: patas plegadas en 1.21.1 (#16)

**Qué.** `feat/patas-1.21.1` desde `port/1.21.1` con `port/1.20.6` mergeado.
- `ResourceLocation.withDefaultNamespace` y `renderToBuffer` con color empaquetado
  (`FastColor.ARGB32.opaque` del teñido de la armadura).
- Arreglo que venía de antes: el hundimiento al echarse no tomaba la escala de la etapa. Desde 1.21.1
  la etapa achica con el atributo `scale`, que vanilla aplica después del evento; ahora el hundimiento
  y el eje del vuelco se multiplican por `entity.getScale()`, como el rolo del barro.

**Probado.** `legtest.sh` (sumé vaca y ternero) en servidor dedicado + cliente: caballo con armadura,
burro, llama, gallina y crías como en 1.20.1; vaca y ternero echados sobre las patas, sin hundirse
de más. `./gradlew build` con 14 tests en verde.

**Sigue.** 1.21.4, donde los modelos pasan a `EntityRenderState`.

## 2026-12-15: patas plegadas en 1.20.6 (#16)

**Qué.** `feat/patas-1.20.6` desde `port/1.20.6` con `port/1.20.4` mergeado. Único cambio: la capa
de armadura del caballo sigue a vanilla 1.20.5+, `getBodyArmorItem()`, `AnimalArmorItem` de tipo
`EQUESTRIAN` y color de `DyedItemColor` (por defecto -6265536) si el ítem es teñible.

**Probado.** `legtest.sh` en servidor dedicado + cliente, ahora con el caballo adulto con armadura
de diamante: la armadura se pliega con las patas, de costado y desde abajo. Gallina, llama, burro y
crías igual que en 1.20.1. `./gradlew build` con 14 tests en verde.

**Sigue.** 1.21.1.

## 2026-12-15: patas plegadas en 1.20.4 (#16)

**Qué.** `feat/patas-1.20.4` desde `port/1.20.4` con `main` mergeado. Sin cambios de código: las
clases de modelo, renderer y capa son las mismas que en 1.20.1.

**Probado.** Servidor dedicado + cliente, piso de vidrio, con `legtest.sh` (adultos y crías de
caballo, llama, gallina y burro con `NoAI`, de costado y desde abajo): igual que en 1.20.1. Gallina
sin patas de costado y con patas desde abajo; llama sin patas de costado; caballo y burro con las
patas plegadas bajo el vientre. `./gradlew build` con 14 tests en verde.

**Sigue.** 1.20.6.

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
## 2026-12-15: barro con textura en 26.1.2 (cierra #15)

**Qué.** Rama `feat/barro-26.1.2` desde `port/26.1.2`, con `port/1.21.11` mergeado. Desde 26.1 la cría
tiene modelo y textura propios y las texturas se llaman `pig_<variante>[_baby].png`, como en 26.3,
así que: `MudLayer`, `MudPrints` y las seis capas de `pig_mud/` salen de `port/26.3`; el rolo mide el
cuerpo con `state.scale` y las cajas del modelo de cría (como en 26.3). Único ajuste de API: el
`submitModel` largo de 26.1.2 lleva un argumento más al final. Fuera las capas `*_pig.png` de 1.21.x.

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.11): las tres variantes y
la cría (con su modelo) ruedan y se embarran con su capa; agua embarrada sin ahogarse; pisadas que se
desvanecen. `./gradlew build` pasa.

**Con esto #15 queda hecho**: el barro está en todas las ramas. Sigue #3, las patas plegadas.

## 2026-12-15: barro con textura en 1.21.11

**Qué.** Rama `feat/barro-1.21.11` desde `port/1.21.11`, con `port/1.21.10` mergeado. Solo nombres:
`ResourceLocation` pasa a `Identifier`, `RenderTypes` vive en `renderer.rendertype` y `Pig` en
`entity.animal.pig`.

**Ojo.** Un `./gradlew clean` falló a mitad (el servidor de Java de VS Code tenía tomada la carpeta
`build`) y borró las clases sin que Gradle lo notara: los tests no compilaban ("package Species does
not exist"). Se arregla con `./gradlew compileJava --rerun-tasks`.

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.10): las tres variantes y
la cría ruedan y se embarran con su capa; agua embarrada sin ahogarse; pisadas que se desvanecen. Un
adulto se levantó en la prueba con partículas verdes junto a la cría: la adopta (la cría invocada es
huérfana), no es el revolcón. `./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.21.10

**Qué.** Rama `feat/barro-1.21.10` desde `port/1.21.10`, con `port/1.21.8` mergeado. Esta versión ya
dibuja por nodos (`submit`) y las partículas cambiaron de API, así que:
- `MudLayer` toma el `submitModel` largo que ya tenía la rama y le suma las capas por variante.
- `MudPrints` sale de la de 26.3 (`SingleQuadParticle` con `extractRotatedQuad`), con los nombres de
  1.21.10: `Pig` en `entity.animal`, el sprite de `getBlockModelShaper().getParticleIcon` y la capa
  `Layer.TERRAIN` (en 1.21.10 no hay `TRANSLUCENT_TERRAIN`; `TERRAIN` ya usa el pipeline
  translúcido sobre el atlas de bloques).

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.8): las tres variantes y
la cría ruedan y se embarran con su capa; agua embarrada sin ahogarse; pisadas marrones que se
desvanecen. Un chancho se levantó en la primera prueba: el `kill` de los anteriores lo asustó (pánico
de la manada); repetido, los cuatro se revolcaron los 8 s. `./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.21.8

**Qué.** Rama `feat/barro-1.21.8` desde `port/1.21.8`, con `port/1.21.5` mergeado. `MudLayer` sale
igual que en 1.21.5 (mismas texturas de chancho). `MudPrints` pasa al EventBus 7 de Forge:
`eventbus.api.listener.SubscribeEvent` y `TickEvent.ClientTickEvent.Post` en vez de mirar la fase.

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.5): las tres variantes y
la cría ruedan y se embarran con su capa; agua embarrada sin ahogarse; pisadas que se desvanecen.
`./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.21.5

**Qué.** Rama `feat/barro-1.21.5` desde `port/1.21.5`, con `port/1.21.4` mergeado. Desde 1.21.5 el
chancho tiene variantes (`temperate_pig.png`, `warm_pig.png`, `cold_pig.png`; la cría usa la del
adulto) y el frío tiene modelo propio con pelaje (`ColdPigModel`). Cambios:
- `MudLayer` como en 26.3: le pide al renderer la textura del chancho y dibuja la capa de barro del
  mismo nombre en `pig_mud/`; un chancho de otro mod recibe el tinte marrón.
- `tools/mud/mud.js` acepta también los nombres `*_pig.png` de 1.21.5. Las tres capas salen del
  `client.jar` de 1.21.5; se borró `pig_mud/pig.png`, que ya no se usa.

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.4): chancho templado,
cálido, frío y cría ruedan y se embarran (1,0), cada uno con su capa; el frío con barro en patas y
pelaje. Agua embarrada: se embarra y sale con el aire lleno. Pisadas marrones que se desvanecen.
`./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.21.4

**Qué.** Rama `feat/barro-1.21.4` desde `port/1.21.4`, con `port/1.21.1` mergeado. El rolo de
`ClientRenderEvents` entró sin conflictos (en 1.21.4 sigue leyendo la entidad); en `MudLayer` el
color va con `ARGB.color`. Conflictos solo en `Docs/`.

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.21.1): adultos y cría
ruedan y se embarran (1,0); el agua embarrada embarra y el chancho sale con el aire lleno; las
pisadas salen marrones sobre pasto y a los 17 s no están. `./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.21.1

**Qué.** Rama `feat/barro-1.21.1` desde `port/1.21.1`, con `port/1.20.6` mergeado. Tres arreglos
propios de esta versión:
- `MudLayer`: `ResourceLocation.fromNamespaceAndPath` y el color empaquetado en un `int`
  (`FastColor.ARGB32.color`), que es lo que pide `renderToBuffer` desde 1.21.
- `MudPrints`: los vértices van con `addVertex`/`setUv`/`setColor`/`setLight`, sin `endVertex`.
- El rolo: en 1.21.1 la etapa achica al animal con el atributo de escala, que vanilla aplica
  *después* del evento de render, así que las medidas del cuerpo se multiplican por
  `entity.getScale()` y la distancia a la superficie del barro ya no se divide por la etapa (en
  1.20.x la escala la ponía el mod antes, en la misma pila).

**Probado en el juego** (servidor dedicado y cliente, mundo copiado de 1.20.6): adultos y cría
ruedan y se embarran (1,0); vista baja de costado: adulto y cría apoyan el flanco en la superficie
del barro, sin hundirse ni flotar. Agua embarrada: se embarra y sale con el aire lleno. Pisadas
marrones sobre pasto que a los 17 s ya no están. `./gradlew build` pasa.

## 2026-12-15: barro con textura en 1.20.6

**Qué.** Rama `feat/barro-1.20.6` desde `port/1.20.6`, con `port/1.20.4` mergeado (trae lo de `main`
y el arreglo de `getU`). Sin cambios de código: compila con JDK 21 tal cual.

**Probado en el juego** (servidor dedicado y cliente, mundo de prueba copiado de 1.20.4): adultos y
cría ruedan hasta el lomo y se embarran (1,0); el agua embarrada embarra y el chancho que se revolcaba
ahí sale con el aire lleno; las pisadas salen marrones sobre pasto y a los 17 s no queda ninguna.

## 2026-12-15: barro con textura en 1.20.4

**Qué.** Rama `feat/barro-1.20.4` desde `port/1.20.4`, con `main` mergeado: el código del barro
entró sin conflictos (solo en `Docs/`). Un arreglo propio de esta versión: desde 1.20.2
`TextureAtlasSprite.getU`/`getV` reciben una fracción de 0 a 1, no píxeles de 0 a 16, así que
`MudPrints` dejó de multiplicar por 16. Con el `* 16` las pisadas salían de colores, con trozos de
otras texturas del atlas.

**Probado en el juego** (servidor dedicado con una copia del mundo de prueba de 1.20.1, y cliente):
adultos y crías ruedan hasta el lomo y se embarran; en agua embarrada se embarra, la pose se corta y
el chancho flota con el aire lleno; las pisadas salen marrones sobre pasto. `./gradlew build` pasa.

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
## 2026-12-15: barro con textura (Codixel), agua embarrada y pisadas

**Qué.** Facu pidió que el chancho embarrado se vea embarrado de verdad, usando la skill Codixel
(https://github.com/mankidev/codixel). La instalé en `~/.claude/skills/codixel` y borré la copia
vieja de `Projects/codixel` (mismo contenido). En la rama `feat/barro-textura`, desde `port/26.3`:
- Seis capas de barro, una por textura vanilla de 26.3, generadas por `tools/mud/mud.js`. La
  primera versión eran manchas parejas por todo el cuerpo; Facu pidió barro más húmedo, más abajo y
  con relieve. La segunda calcula la altura de cada píxel con las cajas de `PigModel`,
  `ColdPigModel` y `BabyPigModel`: barro en patas, panza y hocico, salpicaduras en el lomo, borde de
  arriba con luz y de abajo con sombra.
- `MudLayer` dibuja la capa de cada chancho con opacidad igual a la suciedad.
- Facu decidió que solo hay dos formas de embarrarse: revolcarse sobre barro o meterse en agua
  embarrada. Antes el agua embarrada solo no lo lavaba; ahora lo embarra (en ~4 s).
- Pisadas de barro durante 5 s después de salir, que se borran solas (`MudPrints`, partículas del
  cliente con la textura del bloque de barro, sin red).

**Probado en el juego** (servidor dedicado + cliente, RCON y `PrintWindow`): las seis capas sobre
los chanchos (`Docs/capturas/barro-textura.png`); un chancho limpio en el agua turbia del borde se
embarra y uno en el pasto no; en el centro del estanque de `shots:mud` el agua está limpia (el
barro queda a más de 3 bloques) y no embarra. Pisadas alternadas al salir
(`Docs/capturas/pisadas-barro.png`), desaparecidas a los 15 s.

**No probado.** El brillo de humedad casi no aparece (pocos píxeles). Chancho revolcándose con la
IA normal saliendo solo del barro: las pisadas se probaron moviéndolo con `tp`.

**Revolcón, después de que Facu lo probó.** Dos errores:
- El chancho se corría unos 2 bloques para cada lado, como una pincelada: el goal lo movía de
  costado al girar (con la config local en 270° y radio -0.45). Ahora gira en el lugar sobre el
  centro del cuerpo, y el eje sube y baja para que apoye la cara de abajo. Facu pidió que toque
  el barro con cada cara: el ángulo por defecto pasa a 180 (flanco, lomo, el otro flanco). En
  `run/config` puse 180 a mano.
- Revolcándose en agua se ahogaba: `HoldPoseGoal` tiene la bandera JUMP y no dejaba correr el goal
  de flotar. Ahora la pose termina donde vanilla lo haría nadar, y no empieza a revolcarse ahí.
Segunda vuelta: Facu pidió que ruede como un rolo y llegue al lomo. No llegaba porque el cliente
lee su propio `babyneeds-common.toml` (`runs/client/config`), que tenía 90°: el default nuevo no
pisa un archivo viejo, y a un jugador que actualiza le pasaría lo mismo. El ángulo queda fijo en
180° en el código. El avance hacia el lado del giro es solo del dibujo (`WallowRoll.travel`, un
radio por radián), así no se desfasa del giro como cuando lo movía el servidor. Probado con cuadros:
panza arriba al llegar a cada extremo, avance de ~1,2 bloques para cada lado.
Tercera vuelta: Facu vio el giro muy cuadrado (salta de cara en cara) y el chancho enterrado más
de la mitad con el lomo abajo. Enterrado: el barro se pisa a 14/16 (ya 0,125 abajo de lo que se
ve) más `wallowSink` 0,18. Ahora se gira contra la superficie visible y se hunde 1/16 fijo; se sacó
`wallowSink` por el mismo problema de archivos viejos. Cuadrado: las esquinas se redondean
(0,75 del menor entre medio ancho y lomo). Probado con cuadros: lomo abajo con el cuerpo entero
arriba del barro.
Cuarta vuelta: con el corral de prueba (18 chanchos, los tres colores, adultos y crías) Facu vio
que no se embarraban. El barro lo sumaba `RestGoal`, y el revolcón forzado con
`/babyneeds pose wallowing` no pasa por ahí. Ahora lo suma `HoldPoseGoal`, que sostiene cualquier
revolcón. Probado: a los 8 s la mayoría tenía la suciedad en 1.0.
Probado: posición fija de la entidad durante el revolcón (cuadros con `PrintWindow`); en el estanque la pose
vuelve a parado en menos de 1 s y el chancho flota. Test nuevo: `WallowRollTest`.

**Sigue.** Que Facu mire el PR. Después, llevar el barro a las otras versiones (PLAN #15).

## 2026-12-10: comentarios en CurseForge y aviso de bugs en la descripción

**Qué.** Facu pidió activar los comentarios en CurseForge: estaban apagados. Tildé "Allow
Comments" en General. Después pidió avisar en la descripción que reporten los bugs: agregué a la
descripción de CurseForge una sección "Found a bug?" que
pide reportar bugs, cuelgues y conflictos en los issues de GitHub o en los comentarios, con la
versión de Minecraft y de BabyNeeds. La misma sección quedó en la descripción de
[PUBLICAR.md](PUBLICAR.md).

**Probado.** El tilde de comentarios sigue puesto después de recargar; CurseForge confirmó el
guardado de la descripción. No miré la página pública.

**Sigue.** La descripción de Modrinth no tiene la sección todavía.

## 2026-12-08: todas las versiones publicadas, galería en inglés y barro arreglado (0.1.1)

**Qué.** Facu vio dos cosas: la galería de Modrinth tenía capturas de prueba en castellano
("cabra parada", "cabra echada") y faltaban versiones (solo 1.20.1, 1.21.1 y 26.3).
- Borré esas dos capturas y subí tres en inglés, sacadas en 26.3 con un datapack de escenas
  (`run/world-server/datapacks/shots`, fuera del repo): manada echada con crías (destacada),
  chanchos embarrados junto al revolcadero y un corral sobrepastoreado.
- Subí la 0.1.0 de las ocho versiones intermedias a Modrinth y CurseForge: 1.20.4, 1.20.6,
  1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11 y 26.1.2. Ids de Modrinth: `uQzrq0NK`, `frmqTaJi`,
  `VIIVk05W`, `6OAoQrcS`, `Zuvj3wge`, `k5tuHo8M`, `w8jBBlsh`, `mpnqsi0E`; CurseForge 10151725 a
  10151732 y 10151734.
- Al sacar la captura del barro apareció un bug: desde 1.21.10 el barro no se veía, solo un
  contorno marrón. La forma corta de `submitModel` toma el color del contorno, no un tinte. Ahora
  usa la forma larga, se dibuja después del cuerpo (`order(1)`) y con la textura que el renderer da
  a cada chancho (variantes desde 1.21.5, cría propia desde 26.1). Commits: 690dff8 (1.21.10),
  890b31e (1.21.11), 2a7f53b (26.1.2), e7e5b09 y c3c0d9b (26.3). Las ramas 1.21.5 y 1.21.8 ya
  tenían la textura arreglada (762877c, bcd3c3f) y usan `render`, que no tiene el problema.
- Publiqué la 0.1.1 para esas cuatro versiones. Modrinth: `uK4BqopK` (1.21.10), `iJ3KRbDI`
  (1.21.11), `bQMtKveI` (26.1.2), `jFtoWBPD` (26.3). CurseForge: 10152012, 10152014, 10152017,
  10152018. Las 0.1.0 de esas versiones siguen subidas; la 0.1.1 es la más nueva.

**Probado.** Barro visible en 26.3 y en 1.21.10, con distintos niveles de barro y en crías.
1.21.11 y 26.1.2 compilan y comparten el código con esas dos; no los abrí en el juego.

**Sigue.** Galería de CurseForge (PLAN #14). Esperar la aprobación de los moderadores.

## 2026-12-08: publicado en CurseForge

**Qué.** Facu pidió publicar. Creé el proyecto en CurseForge desde la web con su cuenta: id
**1862386** (la variable `CF_PROJECT_ID` del entorno es de Mob Level, no de BabyNeeds). Clase Mods,
categoría World Gen > Mobs y Technology > Farming, licencia LGPLv3, distribución a terceros
permitida, ícono `Docs/icon.gif` y la descripción de `PUBLICAR.md` con las versiones actualizadas.
Subí por API tres archivos release, Forge, cliente y servidor: 0.1.0 para 1.20.1 (el mismo jar que
Modrinth), 1.21.1 y 26.3 (ids 10151626, 10151627 y 10151628).

**Estado.** CurseForge y Modrinth tienen el proyecto en revisión de moderadores; no es visible
hasta que lo aprueben. Justo después de subir, la página de archivos todavía no los listaba
(los procesa antes de mostrarlos).

**Sigue.** Esperar la aprobación. Para las próximas versiones, subir con
`https://minecraft.curseforge.com/api/projects/1862386/upload-file`.

## 2026-12-08: P6b, Forge 26.3

**Qué.** Rama `port/26.3` desde `port/26.1.2`, salteando 26.2. Una docena de cambios de API (ver
PLAN, Hecho, P6b). Con esto la cadena de ports de Forge llega a la última versión. Facu pidió
dejar NeoForge y Fabric para más adelante: quedan en PLAN como P7 y P8.

**Probado.** Build y tests. Servidor dedicado con el mundo de 26.1.2: vaca, oveja y cabra echadas,
chancho revolcándose.

**No probado.** Agua turbia de cerca, embestida, clueca.

**Publicado.** Modrinth, proyecto `nmT4jpB9` (sigue en revisión): versión `0.1.0+26.3`
(id `HJZoo821`), `client_and_server`, con el jar de esta rama. Ya hay 1.20.1, 1.21.1 y 26.3.
Minecraft ya tiene 26.4, pero Forge todavía no: cuando salga, es un port más.

**Sigue.** CurseForge espera que Facu cree el proyecto. Mergear la cadena de PRs de ports es
decisión de Facu.

## 2026-12-08: P6a, Forge 26.1.2

**Qué.** Rama `port/26.1.2` desde `port/1.21.11`. Java 25 y juego sin ofuscar. Lo más delicado:
26.1 cambia dónde se guardan los datos de cada dimensión y vanilla no mueve los de los mods. En
la primera prueba el pasto y los revolcaderos arrancaban vacíos. Agregué `LegacyDataFiles`, que
mueve los archivos viejos al cargar cada nivel; probado con un mundo restaurado de 1.21.11. El
resto, cambios de API (ver PLAN, Hecho, P6a).

**Probado.** Build y tests. Servidor dedicado con el mundo de 1.21.11: archivos migrados en
overworld, nether y end; vaca, oveja y cabra echadas, chancho revolcándose.

**No probado.** Agua turbia de cerca (el tinte cambió de API), embestida, clueca.

**Sigue.** 26.3 y publicar la última en Modrinth.

## 2026-12-08: P5d, Forge 1.21.11

**Qué.** Rama `port/1.21.11` desde `port/1.21.10`. ForgeGradle 6 no arma el entorno de 1.21.11
("duplicate entry: mcp/client/Start.class"), así que el build pasó a ForgeGradle 7 y Gradle 9.3.1
siguiendo el MDK. Vanilla movió muchas clases de paquete (animales, modelos, `Identifier`,
`RenderTypes`) y cambió permisos de comandos y nombres de reglas de juego. Lo hice con un script
que busca cada import roto en el jar de 1.21.11.

**Probado.** Build y tests (el jar lleva `MixinConfigs` y `mods.toml`). Servidor dedicado con el
mundo de 1.21.10: las reglas de juego se migraron solas; vaca, oveja y cabra echadas, chancho
revolcándose.

**No probado.** Agua turbia de cerca, embestida, clueca.

**Sigue.** P6: 26.x (Java 25, juego sin ofuscar).

## 2026-12-08: P5c, Forge 1.21.10

**Qué.** Rama `port/1.21.10` desde `port/1.21.8`. Render por nodos (`submit` en vez de `render`
en la capa de barro), `AddLayers` fuera del bus del mod, ticks como interfaces y `pack.mcmeta`
con `min_format`/`max_format`. Seguí con ForgeGradle 6 aunque el MDK trae el 7.

**Problemas.** El cliente no cargaba: "BusGroup requires all events on it to inherit from
IModBusEvent" por `AddLayers`. Además el barro apuntaba a `pig/pig.png`, que no existe desde
1.21.5 (ahora `temperate_pig.png`); las ramas 1.21.5 y 1.21.8 tienen ese error, no se publican.

**Probado.** Build y tests. Servidor dedicado con el mundo de 1.21.8: vaca, oveja y cabra echadas,
chancho revolcándose y cría con barro. Para ver la escena de `v_bed` desde RCON:
`tp Developer 65 -57 74 facing 65 -60 82`.

**No probado.** Agua turbia de cerca, embestida, clueca.

**Sigue.** 1.21.11, después 26.x (P6).

## 2026-12-08: P5b, Forge 1.21.8

**Qué.** Rama `port/1.21.8` desde `port/1.21.5`. Salteé 1.21.6 y 1.21.7: Forge solo tiene builds
tempranos. El cambio grande es EventBus 7 (ver PLAN, Hecho, P5b): imports nuevos, `BusGroup`,
cancelación devolviendo `true` y ticks en `.Post` porque los eventos ya no se heredan. La niebla
del agua turbia usa `FogData`.

**Probado.** Build y tests. Servidor dedicado con el mundo de 1.21.5 (respaldo en el scratchpad):
vacas, ovejas y cabras echadas, chancho revolcándose. Ojo: las funciones de `bntest` que usan
`@s` hay que correrlas por RCON con `execute as Developer at Developer run function ...`.

**No probado.** Agua turbia de cerca, embestida, clueca.

**Sigue.** 1.21.10/11 (render por nodos desde 1.21.9).

## 2026-12-08: P5a, Forge 1.21.5

**Qué.** Rama `port/1.21.5`. NBT con `Optional` (defaults iguales a los de antes), `SavedDataType`
con el mismo formato en disco, paquetes nuevos de `Sheep` y `Wolf`, `snapTo` y `AbstractCow`
para que la mooshroom siga contando como vaca (también para el balde).

**Probado.** Servidor dedicado con el mundo de P4: datos y escala intactos, pasto y barro
registrados. Cliente: vacas cálida y fría echadas con las patas plegadas, chanchos cálido y frío
sentados y acostados. Al abrir el mundo, Forge loguea "Failed to parse saved data for
capabilities": es de Forge, no del mod.

## 2026-12-08: P4, Forge 1.21.4

**Qué.** Rama `port/1.21.4` desde `port/1.21.1`. El render cambió entero: los renderers dibujan
desde un `EntityRenderState` sin la entidad, y vaca, chancho, oveja y cabra tienen modelos de cría
aparte que el renderer guarda privados. Decidí (sin consultar, es técnico) usar mixins en vez de
copiar cinco renderers de vanilla: seis mixins chicos, `PosedState` y `ModelPoses`. Se borraron
los diez `Posed*`. Del lado servidor, una docena de cambios de API (ver PLAN, Hecho, P4).

**Problemas.** "Block id not set" al registrar `grazed_dirt` (falta `setId`). Los mixins no se
aplicaban con `[[mixins]]` en `mods.toml`: en Forge van en el manifiesto y en los argumentos de las
corridas. El cliente se caía con `ClassCastException` a `PosedState` hasta eso.

**Probado.** Build y tests. Servidor dedicado con el mundo de P3 (respaldo en el scratchpad):
crías con su escala, vaca, oveja y cabra echadas, chancho con barro, sentado y acostado, vaca
escarbando y con la cabeza baja.

**No probado.** Embestida, clueca, agua turbia de cerca y crías de chancho sentadas (el modelo de
cría es otro y los offsets de la pose están medidos en el adulto).

**Sigue.** P5 (1.21.5 a 1.21.11).

## 2026-12-08: P3, Forge 1.21.1, publicada

**Qué.** Rama `port/1.21.1` desde `port/1.20.6`. Forge 52.1.21. `ResourceLocation` nuevo, carpetas
de datos en singular, colores ARGB en la lana y el barro, el modificador de escala con
`ResourceLocation` y la arena `bntest` con `function/`.

**Probado.** Build y tests. Servidor dedicado con el mundo de P2 (respaldo en el scratchpad): sin
errores, el ternero pasó a destetado mientras tanto (escala 0.85), ovejas teñidas y `jeb_` con
sus colores, vaca, oveja y cabra echadas, chancho con barro al lado de uno limpio.

**Publicado.** Modrinth, versión `0.1.0+1.21.1` en el mismo proyecto. Tag `v0.1.0+1.21.1`.

**Sigue.** P4 (1.21.4): el cliente pasa a `EntityRenderState`, el salto más grande.

## 2026-12-08: P2, Forge 1.20.6

**Qué.** Rama `port/1.20.6` desde `port/1.20.4`. Forge 50.2.15, Java 21. Comida por componentes,
`SavedData` con `HolderLookup.Provider` y el tamaño por etapa con el atributo `scale`
(transitorio, no se guarda). Se sacó el escalado del render: ahora lo hace vanilla.

**Probado.** Build y tests. Servidor dedicado con el mundo que dejó P1 (respaldo en el scratchpad):
sin errores de NBT, datos del mod intactos, crías con `scale` 0.62 y adultos 1.0, vaca, oveja y
cabra echadas, chancho acostado.

**Visto.** La consola y RCON muestran claves en vez de texto (PLAN #13). Avisos de atributos
`forge:entity_gravity` y `forge:step_height_addition` desconocidos al abrir el mundo viejo: los
quitó Forge, no son del mod.

**Sigue.** P3 (1.21.1, se publica).

## 2026-12-08: P1, Forge 1.20.4

**Qué.** Rama `port/1.20.4` desde `main`. Forge 49.2.13 y mappings 1.20.4. Cambió: la red
(`ModMessages` con `ChannelBuilder`), `SavedData.Factory` en `PastureData` y `WallowData`,
`Blocks.SHORT_GRASS`, `Properties.ofFullCopy`, `pack_format` 26, el CI a "1.20.4" y el bloque
`sourceSets.each` del MDK en `build.gradle`. Se borró `StageSize`: Forge sacó `EntityEvent.Size`.

**Probado.** Build y tests pasan. Servidor dedicado sobre una copia de `world-server` de 1.20.1
(respaldo en el scratchpad de la sesión): carga sin errores de NBT, las crías siguen crías, las
madres conservan la leche y la nutrición sigue corriendo. En el cliente: vaca, oveja y cabra se echan
y se paran, el chancho se sienta y se revuelca. La mooshroom otra vez quedó parada en el primer
`v_bed`, igual que en 1.20.1.

**No probado.** Embestida, clueca, agua turbia de cerca y el hitbox (no sigue la etapa en esta
versión, a propósito).

**Sigue.** P2 (1.20.6, Java 21): hitbox con el atributo `scale`.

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
