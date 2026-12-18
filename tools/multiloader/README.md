# Scripts del port multi-loader

Lo que se usó para llevar cada versión a `common/` + `forge/` + `neoforge/` + `fabric/` y para
probarla. Corren en Git Bash, en Windows, desde la raíz del repo. Gradle corre con el JDK 21 de
`~/.gradle/jdks`; para 26.x hay que pasarle el JDK 25 con la variable `JDK` (ver abajo).

## Armar una versión

```
bash tools/multiloader/carry.sh <versión anterior> <versión>
```

Crea `feat/multiloader-<versión>` desde la rama `<versión>`, borra el `build.gradle` y el `src/`
de Forge, trae `buildSrc`, `common`, `forge`, `neoforge`, `fabric`, `settings.gradle` y el wrapper
de `feat/multiloader-<versión anterior>`, y aplica encima el diff entre las dos ramas de Forge
(`src/`), mapeado a la estructura nueva. Lo que no entra limpio queda como conflicto: en `common/`
va solo código de vanilla; lo que el diff traiga de Forge (`@SubscribeEvent`, eventos) va a
`forge/src/main/java/com/babyneeds/forge/ForgeEvents.java` o `ForgeClientEvents.java`. Después,
`grep -rl net.minecraftforge common/src` tiene que dar vacío.

```
bash tools/multiloader/props.sh <neoform> <neoforge> <rango loader neo> <fabric api> <fcap> [fabric loader]
```

Agrega al final de `gradle.properties` el bloque `## Multi-loader`. Las versiones salen de
`maven.neoforged.net` (neoform, neoforge), `maven.fabricmc.net` (fabric-api, loader, loom) y
`raw.githubusercontent.com/Fuzss/modresources` (forgeconfigapiport-fabric).

Compilar: `./gradlew build -q --continue` con `JAVA_HOME` apuntando al JDK 21 (25 en 26.x).
Errores típicos al subir de versión: Loom que pide uno más nuevo ("Mod was built with a newer
version of Loom"), Loom que pide Gradle más nuevo, y renombres de API.

## Probar

```
bash tools/multiloader/lt.sh <forge|neoforge|fabric> <mundo>    # servidor + t_sp + t_frog
bash tools/multiloader/lc.sh <forge|neoforge|fabric> <mundo> <carpeta de capturas>   # cliente
```

`<mundo>` es una carpeta de `run/` (`world-1218`, `world-2612`...). Los dos trabajan sobre una
copia del mundo con el datapack `tools/bntest`, y al terminar dejan `level-name=world-server`.
`lt.sh` imprime los resultados por RCON (`rcon.py`, contraseña local del `server.properties` de
prueba). `lc.sh` edita un momento el `build.gradle` del loader para entrar directo al servidor,
saca dos capturas con F2 (`shot2.py`) y cierra el cliente; `pair.py <carpeta>` las junta en `ab.png`.

Para 26.x:

```
export JDK="C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot"
```

Qué mirar en `lt.sh`: el osezno tiene `Mother` igual al `UUID` de la osa y hay `Milk`; existe
`foxcub`; el husk queda con poca vida (la zorra defiende); el bacalao desaparece (la osa lo come);
algunas cañas de bambú caen; la rana tiene `Nutrition`. `log errors` debería ser 0, salvo el ruido
de netty de Forge 61+.

## Cerrar el PR

Actualizar `Docs/` (PLAN: hecho y pendiente; BITACORA: qué se hizo y qué se probó), commitear sin
firma, pushear y `gh pr create --base <versión>`. El merge lo hace Facu.
