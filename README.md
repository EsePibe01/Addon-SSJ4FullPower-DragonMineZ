# DMZ: Super Saiyan 4 Full Power (`dmz_ssj4fullpower`) — v1.5.0

Addon para **DragonMineZ** en **Minecraft Forge 1.20.1** enfocado en las formas **SSJ4 (GT) Limit Breaker** y **SSJ4 (Daima) Full Power**, con ritual cooperativo de Ki, maestría independiente al 100%, HUD personalizable en vivo y música sincronizada con *fade-out*.

## Características principales

* **Ritual cooperativo de Ki:** requiere aliados cercanos (o donantes simulados con comandos de prueba), mantiene al jugador del centro en el suelo, se corta tácticamente si recibe golpes de un atacante real y aporta regeneración gradual de Ki durante la canalización.
* **Aviso de cooldown al donador:** si un donador intenta aportar Ki a un SSJ4 GT o Daima teniendo enfriamiento activo, recibe el aviso en su *action bar* junto con el tiempo restante.
* **Maestría al 100% y rueda radial:** desbloquea de forma independiente **SSJ4(GT) Limit Breaker** y **SSJ4(D) Full Power** en la rueda de transformaciones (1 clic para marcar, doble clic para transformar al instante, y ascenso natural desde SSJ4 normal al pulsar la tecla de transformación).
* **HUD personalizable (`DbzFullPowerHud`):** compatible con orientación **horizontal** y **vertical** (doble pilar de Ki + Maestría), escala ajustable (`0.6` a `1.8`) y 4 estilos visuales (`DBZ_CLASSIC`, `DB_SUPER`, `DB_GT`, `SCOUTER`). La tecla para abrir el editor viene **sin asignar** por defecto para que cada jugador la configure en *Opciones > Controles > Teclas*.
* **Audio del ritual:** soporta `ost_ssj4.ogg` y `ost_daimassj4.ogg` en `src/main/resources/assets/dmz_ssj4fullpower/sounds/`, audibles para jugadores cercanos con atenuación por distancia y *fade-out* suave al des-transformarse o morir.

## Compilación con Gradle

1. Coloca `dragonminez-2.2.1.jar` dentro de `libs/` y verifica que `ost_ssj4.ogg` y `ost_daimassj4.ogg` estén en `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
2. Ejecuta `build` en Gradle (desde IntelliJ IDEA o con `./gradlew build` / `gradlew.bat build`).
3. Copia el `.jar` resultante de `build/libs/` a la carpeta `mods` del host y de los jugadores conectados (protocolo de red `v9`).
