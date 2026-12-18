# Publicar una versión

Cómo se subió la 0.1.0. Para las siguientes, lo mismo con la versión y el changelog nuevos.

## Pasos

1. `CHANGELOG.md`: cambiar `(unreleased)` por la fecha. `mod_version` en `gradle.properties`.
2. `./gradlew build` desde la rama de la versión, ya mergeado. El jar queda en `build/libs/babyneeds-<versión>.jar`.
3. Crear el proyecto la primera vez (Modrinth y CurseForge, con la cuenta de Facu) con los datos de
   abajo. Ícono: `Docs/images/icon.gif`.
4. Subir el jar como versión **release**, Forge, Minecraft 1.20.1, lado servidor y cliente
   (requerido en los dos: el cliente dibuja las poses). Notas de la versión: la sección del
   changelog.
5. Tag en git: `git tag v<versión>` sobre el merge en la rama de la versión y `git push origin v<versión>`.

## Por API (como se hizo la 0.1.0)

- Tokens en el entorno: `MODRINTH_TOKEN` y `CURSEFORGE_TOKEN`. `CF_PROJECT_ID` es de Mob Level, no
  de BabyNeeds.
- Modrinth: proyecto `babyneeds`, ID `nmT4jpB9`. Versión nueva: `POST /v2/version` multipart con
  `data` (JSON con `project_id`, `game_versions`, `loaders`, `file_parts`) y el jar. El entorno
  (`client_and_server`) va por `PATCH /v3/version/<id>`, la v2 no lo tiene.
- CurseForge: proyecto `babyneeds`, ID `1862386`. Versión nueva:
  `POST https://minecraft.curseforge.com/api/projects/1862386/upload-file` con `X-Api-Token`, multipart
  con `metadata` (JSON: `changelog`, `changelogType: markdown`, `displayName`, `releaseType`,
  `gameVersions`) y el jar. IDs de `gameVersions` (de `/api/game/versions`): Forge 7498, NeoForge 10150,
  Fabric 7499, Client 9638, Server 9639; 1.20.1 9990, 1.20.4 10407, 1.20.6 11198, 1.21.1 11779, 1.21.4 12281, 1.21.5 12934,
  1.21.8 13620, 1.21.10 13964, 1.21.11 14406, 26.1.2 16082, 26.3 17045.
- Nombre de cada versión (desde la 0.2.0): `0.2.0+<versión de Minecraft>`, archivo
  `babyneeds-0.2.0+<versión>.jar`, tag `v0.2.0+<versión>` en la rama de esa versión. Notas: la
  sección de esa versión en el `CHANGELOG.md` de su rama (cambia un poco entre ramas).
- NeoForge y Fabric: versión `0.2.0+<versión>-<loader>`, archivo
  `babyneeds-<loader>-0.2.0+<versión>.jar` (de `<loader>/build/libs/`). Fabric lleva Fabric API como
  dependencia requerida (Modrinth `P7dR8mSH`, CurseForge `fabric-api`). En 1.20.1 el archivo de Forge
  va marcado también como NeoForge.
- Antes de publicar Fabric, probar el jar con el Fabric Loader mínimo que declara `fabric.mod.json`.
- Galería y descripción de CurseForge: solo por la web (authors.curseforge.com, pestañas Media y
  Description). Imágenes de hasta 2 MB cada una. El carrusel bajo la descripción muestra solo las
  destacadas (con estrella), así que van todas destacadas. La descripción guardada está en modo WYSIWYG.

## Datos del proyecto

- Nombre: BabyNeeds
- Slug: `babyneeds`
- Resumen (corto): Baby animals grow by nursing from their mother, mothers need pasture to make
  milk, and overgrazed land turns to dirt.
- Categorías: Mobs, Game Mechanics (CurseForge); `mobs`, `game-mechanics` (Modrinth).
- Licencia: LGPL-3.0-only.
- Código fuente: <https://github.com/facusora01/BabyNeeds>
- Issues: <https://github.com/facusora01/BabyNeeds/issues>
- Capturas sugeridas: ternero mamando, chancha echada con lechones, vaca y oveja echadas de
  costado, corral pastoreado hasta la tierra, chancho en el barro.
- Galería (igual en Modrinth y CurseForge, en este orden; título y descripción de cada imagen):

  | Archivo en `Docs/images/` | Título | Descripción |
  |---|---|---|
  | `MuddyPig.jpeg` (destacada, arriba en la descripción) | Muddy pig | A pig caked in mud after a wallow, leaving muddy footprints on the grass. |
  | `RestingHerd.png` | A resting herd | Cows, sheep and goats lie down to rest, and calves stay close to their mothers. |
  | `OvergrazedPasture.png` | Overgrazed pasture | Animals eat the grass for real. A crowded pen wears down to bare dirt, which grows back when it gets a rest. |
  | `ProtectiveMother.gif` | Protective mother | Hit a calf and its mother paws the ground, then charges. |
  | `SowLitter.png` | Sow and her litter | A sow lies on her side so her piglets can nurse. |
  | `CalfNursing.png` | Calf nursing | A calf drinks from its mother until it is old enough to graze. |

  `GoatLying.png` y `GoatStanding.png` (antes `cabra-echada.png` y `cabra-parada.png`) son capturas viejas que ya no van en la galería.

## Descripción (pegar tal cual, Markdown)

```markdown
# BabyNeeds

![A pig caked in mud after a wallow, leaving muddy footprints](<URL de MuddyPig en cada sitio>)

In vanilla, a baby animal turns into an adult on a timer, whether or not it ever eats.
BabyNeeds replaces that with a food chain:

**grass → mother → milk → baby**

A newborn depends on its mother, its mother depends on the pasture, and the pasture depends on how
many animals you crammed into it.

## Four life stages

| Stage | Eats | Breeds |
|---|---|---|
| Baby | milk only | no |
| Weanling | milk and grass | no |
| Juvenile | grass | no |
| Adult | grass | yes |

An animal moves on when it has eaten enough, not when a clock runs out. An underfed calf stays a calf.
Hand feeding is a rescue, not a shortcut: a full animal turns food down, and only part of it counts
towards growing.

## Nursing

- The baby walks to **its own mother** and nurses from her. It will not drink from another cow.
- Mothers make milk only when they are well fed. A hungry mother has no milk to give.
- A sow lies down to feed her litter, and the whole litter shares one udder.
- You can still milk a cow, but not while her calf needs the milk.
- Orphans can be bottle fed while they are newborns, or adopted by another mother.

## Pasture

- Animals graze on their own, and each bite leaves bare dirt.
- Grass comes back after a while, so a crowded pen gets eaten down to soil.
- Ground left bare and trampled for too long turns to coarse dirt. Hoe it, or let a pig root it up.
- Rotate your herds between pastures, or they starve.

## Animals with a life

- Cows, sheep and goats lie down to rest. Pigs sit, lie down and wallow in mud.
- Mothers defend their young. Cows and goats charge.
- Hens brood their own chicks.

## Species

Cow (and mooshroom), sheep, pig, goat, chicken, horse (and donkey and mule), llama, rabbit, camel,
wolf, cat, axolotl and turtle.

## Good to know

- Forge 1.20.1. Install it on both the server and the client.
- Everything is tunable in `config/babyneeds-common.toml`.
- Removing the mod: run `/babyneeds uninstall` first, so animals go back to vanilla ages.
- A mod that also replaces the pig renderer will conflict with the pig poses.
- Ports to newer versions, NeoForge and Fabric are planned.

Licensed under the LGPL-3.0. You can include it in modpacks.
```
