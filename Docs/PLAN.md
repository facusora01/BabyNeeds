# Plan de desarrollo

Fuente de verdad sobre qué falta. Al terminar algo, pasarlo a **Hecho** en el mismo commit que
lo implementa. Lo que surja nuevo va a **Pendiente**.

## En curso

- Nada. Lo próximo sale de la tabla de pendientes.

## Pendiente

Prioridad: **alta** = lo próximo, **media** = después, **baja** = algún día.

| # | Prioridad | Tarea | Notas |
|---|---|---|---|
| 3 | baja | Patas plegadas al echarse | Hoy la vaca, la oveja y la cabra echadas se hunden hasta apoyar la panza y el suelo tapa las patas. Sobre vidrio, losas o bloques no llenos se ven las patas atravesando. Si molesta, plegarlas en cada modelo (la oveja necesita también su capa de lana). |
| 6 | baja | Más especies, tercera tanda | Rana (renacuajo en agua), zorro, oso panda, oso polar, abejas: siguen con crecimiento vanilla. El loro queda afuera: no se cruza. |
| 8 | media | Probar en juego lo que falta | Hambre: con `/babyneeds drain`, que el animal baje hasta medio corazón y no muera antes de 3 días, y que al darle de comer se cure. Cabra (carga y pánico del brain vanilla), sonidos de alarma de oveja y chancho, cerdo aflojando tierra infértil, que lechones y pollitos sigan a su madre. Gallina clueca (`chicken.broodChance` en 1.0 y `broodTicks` bajo para verla rápido): que se eche, que abandone si la golpean y que los pollitos la sigan. Baño de polvo en arena o tierra. Pollito de huevo tirado al lado de una gallina: que la adopte y la siga. Caballo, burro y llama: que el potrillo mame y coma de la mano, que la yegua se encabrite y la llama escupa al defender, que un caballo establo no se muera de hambre si se le da heno. Conejo: camadas, gazapos mamando y la coneja huyendo en vez de pelear. Camello, lobo, gato, ajolote y tortuga: que el camello coma arbustos secos y puntas de cactus en el desierto sin lastimarse, que el lobo coma lo que caza y la carne del piso (y no ataque a su dueño al defender), que el ajolote devuelva el balde de agua, que la tortuga coma pasto marino sin arrancarlo y que las crías de tortuga crezcan y suelten la escama. Hitbox por etapa: clic y colisión de un ternero chico coinciden con lo que se ve (F3+B). Vaca, oveja y cabra echándose solas (`/babyneeds pose bedded` las echa 30 s): que apoyen la panza, que se levanten si atacan a la cría y que la cría pueda mamar igual. Vaca escarbando antes de embestir (`/babyneeds pose pawing` la deja escarbando 30 s): altura de la pata, tierra que salta, resoplido y mooshroom con sus hongos. |

## Hecho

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
  levantan si tienen hambre o si su madre (o ellas) tiene un blanco. Toda la figura baja la altura
  de la panza (`Species.beddedDepth`), así la lana y los hongos bajan con el cuerpo; el bebé baja la
  mitad.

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

### Carcasa
- Bebé y destetado no dan nada, el juvenil da 45% y el adulto rinde completo.
- Rinde según condición: el animal muerto de hambre da 25%, con escala continua; las fracciones
  se sortean.
- Corre en prioridad HIGHEST para que otros mods de loot multipliquen la carcasa real.

### Documentación
- README raíz al día: gallinas, regeneración del pasto, el cerdo que afloja la tierra infértil y
  la embestida por especie.

### Herramientas
- Comandos `/babyneeds info | stage | feed | drain | uninstall`.
- Shift + clic derecho con la mano vacía muestra el estado.
- Config completa en `babyneeds-common.toml`.
- Tests de los calculadores y de `PigPose`.
