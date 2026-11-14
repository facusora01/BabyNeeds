# Bitácora de desarrollo

Una entrada por sesión o por sección terminada, la más nueva arriba. Para retomar, leer la última
entrada y después [PLAN.md](PLAN.md).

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
