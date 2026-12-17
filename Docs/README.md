# BabyNeeds: documentación del proyecto

Mod de Minecraft Forge 1.20.1. Reemplaza el crecimiento por timer de vanilla por una cadena real:
la cría depende de la madre, la madre del pasto, y el pasto de cuántos animales hay encima.

- Diseño completo, mecánicas y config: [../README.md](../README.md)
- Plan de desarrollo (hecho, en curso, pendiente): [PLAN.md](PLAN.md)
- Bitácora de sesiones, para retomar: [BITACORA.md](BITACORA.md)

## Decisiones que importan

- **Un `common/` y un módulo por loader** (decisión de Facu, 2026-12-17; sin Architectury). En
  `common/` va todo lo que es Minecraft vanilla; lo que pide el loader pasa por `Platform` (datos
  de la entidad, red, config), que cada módulo implementa en `META-INF/services`. Los eventos entran
  por una clase puente por loader; en Fabric, lo que Fabric API no trae entra por mixins. Un mundo
  de Forge abre en NeoForge (un mixin copia `ForgeData.BabyNeeds` a `NeoForgeData`) y en Fabric
  (que guarda bajo `ForgeData`). Gradle corre con JDK 21; los jars salen de `./gradlew build`.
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
- **Las poses son del modelo, no de la entidad entera.** Desde 1.21.4 se aplican con mixins al
  final de `setupAnim` (`mixin/`, `ModelPoses`), porque vanilla resetea las partes al principio y
  pisaría cualquier cosa puesta antes. Otro mixin guarda la entidad en el estado de render, que
  desde 1.21.2 no la trae. En 1.20.1 era un renderer propio por especie. El servidor solo manda la
  pose objetivo; el cliente interpola.
