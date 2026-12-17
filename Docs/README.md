# BabyNeeds: documentación del proyecto

Mod de Minecraft Forge 1.20.1. Reemplaza el crecimiento por timer de vanilla por una cadena real:
la cría depende de la madre, la madre del pasto, y el pasto de cuántos animales hay encima.

- Diseño completo, mecánicas y config: [../README.md](../README.md)
- Plan de desarrollo (hecho, en curso, pendiente): [PLAN.md](PLAN.md)
- Bitácora de sesiones, para retomar: [BITACORA.md](BITACORA.md)

## Decisiones que importan

- **Un `common/` y un módulo por loader** (decisión de Facu, 2026-12-17; sin Architectury). En
  `common/` va todo lo que es Minecraft vanilla: la lógica, los goals, los renderers. Lo que pide el
  loader pasa por `Platform` (datos persistentes de la entidad, red, config), que cada módulo
  implementa y registra en `META-INF/services`. Los eventos del juego entran por una clase puente
  por loader (`ForgeEvents`/`ForgeClientEvents`, `NeoForgeEvents`/`NeoForgeClientEvents`) que llama a métodos comunes con argumentos
  planos. `Mob.goalSelector` se abre con un access transformer en `common`. Gradle corre con JDK 21
  (`JAVA_HOME`); los jars salen de `./gradlew build` (`forge/`, `neoforge/` y `fabric/build/libs`).
- **En Fabric, lo que Fabric API no da entra por mixins** (`fabric/.../mixin`): nacimientos
  (`Animal.spawnChildFromBreeding` y el `FoxBreedGoal` del zorro), el tick de las entidades vivas,
  el botín (escalado a medida que sale de la tabla), el daño de ataque de todos los animales, el
  render antes y después del cuerpo, y los datos guardados de la entidad. Esos datos se guardan
  bajo `ForgeData`, igual que en Forge, así un mundo pasa entre Fabric y Forge sin perder crías; un
  mundo de NeoForge (`NeoForgeData`) también se lee. La config usa Forge Config API Port (va
  adentro del jar) y es el mismo `babyneeds-common.toml`.
- **Un mundo de Forge abre en NeoForge sin perder nada.** Forge guarda el estado en
  `ForgeData.BabyNeeds` y NeoForge lee solo `NeoForgeData`; un mixin en `Entity.load`
  (`neoforge/.../EntityMixin`) copia el primero al segundo si falta. El bloque `babyneeds:grazed_dirt`
  y el archivo `babyneeds-common.toml` tienen el mismo nombre en los dos loaders.

- **La edad vanilla es una salida, no un dato.** El estado real (etapa, nutrición, leche) vive en
  `AnimalState`; la edad vanilla se fija según la etapa para que el render y el cruce de vanilla
  sigan funcionando.
- **La lógica de balance no conoce Minecraft.** `*Calculator`, `Species` y `GrowthStage` no
  usan tipos de Minecraft, así se testean con JUnit y se pueden portar a otra versión sin cambios.
- **El agua embarrada es agua vanilla teñida, no un fluido propio.** Dos fluidos distintos nunca
  forman fuentes entre sí ni unen la malla de superficie. El costo es un acceso por reflexión a un
  campo privado de Forge, solo en el cliente, que falla sin romper nada.
- **El pasto comido es un bloque propio (`grazed_dirt`).** Vanilla elige dónde propagar el pasto
  comparando contra `Blocks.DIRT` por identidad, así que un bloque distinto no se repone solo y
  el campo no parpadea.
- **El barro del chancho es una textura, no un tinte.** La capa
  `textures/entity/pig_mud/pig.png` sale de `tools/mud/mud.js` (skill Codixel), que calcula la
  altura de cada texel con las cajas del modelo para que el barro caiga abajo (patas, panza,
  hocico) y salpique el lomo. El mismo script sirve para las variantes de 1.21.5+: lee todas las
  texturas `pig*.png` que encuentre. Un chancho de otro mod recibe la misma capa. Las pisadas son
  partículas del cliente: no mandan paquetes.
- **Las poses son del modelo, no de la entidad entera.** El chancho usa su propio renderer
  (`PosedPigRenderer`) porque el evento de render llega antes de que `setupAnim` pise la pose.
  El servidor solo manda la pose objetivo; el cliente interpola.
