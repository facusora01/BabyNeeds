# Estudio de grabación

Graba el video del mod dentro del juego, con cámara externa, actores-jugador y shaders. Es solo de
desarrollo: vive en un source set aparte (`fabric/src/film`) y no entra en ningún jar publicado.

## Cómo funciona

1. `./gradlew :fabric:runFilm` abre el cliente, crea el mundo, arma el set y filma las tomas.
2. El juego avanza a paso fijo: cada cuadro es 1/60 s de película, tarde lo que tarde en dibujarse. El
   servidor integrado hace exactamente un tick cada 3 cuadros. Por eso el video no tiene tirones.
3. Cada toma sale a `run-film/film/<toma>.mp4`, con `<toma>.sounds.json` (qué sonó, cuándo y dónde).
4. `node tools/film/post.mjs` une las tomas según `tools/film/edit.json`, mezcla los sonidos, pone los
   carteles y deja `run-film/film/out/`.

## Contrato entre el juego y la postproducción

`<toma>.sounds.json`:

```json
{
  "fps": 60, "frames": 480, "width": 1920, "height": 1080,
  "sounds": [
    {"t": 1.25, "event": "minecraft:entity.pig.ambient", "file": "minecraft:mob/pig/say1",
     "volume": 1.0, "pitch": 1.0, "pan": -0.3, "gain": 0.8}
  ]
}
```

`t` en segundos desde el primer cuadro de la toma. `gain` ya incluye la atenuación por distancia a la
cámara; `pan` va de -1 (izquierda) a 1 (derecha). `file` es el sonido ya elegido, sin `sounds/` ni `.ogg`.

## Uso

```
./gradlew :fabric:runFilm                        # todas las tomas, calidad final
./gradlew :fabric:runFilm -Pshots=hen,bed -Pdraft # solo esas, borrador rápido
node tools/film/post.mjs                         # video final, inglés y español
node tools/film/post.mjs --preview               # corte rápido en 720p
node tools/film/post.mjs --selftest              # autotest de la postproducción
```

Las tomas están en `Storyboard.java` y el set en `Farm.java`. El guion, en `GUION.md`.

## Configuración del mod para filmar

`run-film/` no está en git. En `run-film/config/babyneeds-common.toml` hay que poner estos valores, para que lo que
normalmente depende del azar pase siempre en la toma:

| Opción | Valor | Para qué |
|---|---|---|
| `ramChanceNear`, `ramChanceFar` | 1.0 | La vaca siempre embiste (`charge`) |
| `clutchMin` / `clutchMax` | 3 / 4 | Nacen varios pollitos (`hen`) |

Además, `MudPrintsMixin` y `MudPrintMixin` alargan el barro solo en el rodaje: el chancho ensucia durante 40 segundos (en
el mod, 5) y cada huella dura un minuto (en el mod, 15 segundos). Así el rastro llega hasta la cama.

El momento exacto del golpe en `charge` puede variar entre rodajes. Buscar el primer `entity.player.hurt` en
`charge.sounds.json` y ajustar el cartel en `edit.json`.
