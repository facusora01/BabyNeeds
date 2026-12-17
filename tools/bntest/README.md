# Arena de pruebas `bntest`

Datapack para probar el mod en un mundo llano. Copiar esta carpeta a
`run/saves/<mundo>/datapacks/bntest` y correr `/reload`.

- `/function bntest:go` arma la arena con el origen fijo en `0 -60 0`: 12 corrales numerados, con las
  parejas en celo para que nazcan crías con madre. `/function bntest:kit` da los items.
- Pruebas que se corren solas y anuncian el resultado en el chat (y en `run/logs/latest.log`):
  `t_wolf` (el lobo ataca a quien lastimó al dueño), `t_hen` (gallina cruzada que se pone clueca),
  `t_camel` (camello con hambre y solo cactus), `t_axo_breed` y después `t_axo` (cría de ajolote
  siguiendo a la madre), `t_herd` (manada que huye y le teme a la comida), `t_hand` más clic derecho
  con trigo y `t_hand_r` (comer de la mano), `t_frog` (rana sin slimes que come bichos del piso), `s_frog` (escena para ver la lengua con cliente), `t_sp` (zorro, panda, oso polar y rana; el resultado se lee por
  RCON con `data get entity`, porque sin jugadores `tellraw` no se ve).
- Visuales: `v_stage` arma una fila de animales quietos sobre pasto y otra sobre vidrio; `v_bed` y
  `v_stand` los echan y los paran. `v_wallow` revuelca al chancho del corral 3.

Ojo con la config de prueba de `run/`: con `hunger.starvationDeathTicks` bajo, `/babyneeds drain`
mata al animal a los ~2 minutos. Las pruebas bajan la nutrición a mano para no matarlos.
