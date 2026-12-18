## [1.6.3]
- **Capa con peso oculta visualmente en SSJ4 (`DMZWeightCapeLayerMixin`):** la capa pesada de Piccolo también se oculta visualmente al transformarte en cualquier SSJ4 cuando `hideChestplateInSsj4 = true`, sin quitarla de Curios ni perder sus efectos.
- **Integración cooperativa (Party y World Boss):** los donadores del ritual respetan `PartyManager` y la tregua de World Boss (`WorldBossManager.areTruceAllies`), suman participación en World Boss (`WorldBossContribution.touch`) y la Party recibe aviso al despertar SSJ4 Full Power / Daima Máximo.
- **Limpieza técnica e idiomas:** eliminada la carpeta `data/` duplicada de la raíz, eliminado el archivo muerto `RadialFormsMixin.java`, limpiado import sin usar en `FullPowerTracker.java` y ampliada la localización a **10 idiomas** (`en_us`, `es_es`, `es_cl`, `es_mx`, `es_ar`, `es_uy`, `es_ve`, `es_ec`, `pt_br`, `pt_pt`).

## [1.6.2]
- **Fix definitivo de pechera oculta en SSJ4:** enganchados `DMZPlayerArmorLayerMixin` y `DMZCustomArmorLayerMixin` directamente a las capas GeckoLib de DragonMineZ para ocultar visualmente tanto pecheras vanilla/cosméticas como armaduras texturizadas de DBZ (`DbzArmorTextured`) en todas las variantes de SSJ4, sin desequiparlas ni perder defensa.

## [1.6.1]
- **Pechera oculta visualmente en SSJ4:** al transformarte en cualquier variante de SSJ4 (GT, Full Power, Limit Breaker o Daima), la pechera equipada se oculta solo de manera visual para lucir el pelaje, sin quitarla del inventario ni perder su defensa (`HumanoidArmorLayerMixin`).
- **Configuración de cliente:** agregada la opción `hideChestplateInSsj4 = true` en `dmz_ssj4fullpower-client.toml`.

# Changelog

## 1.6.0 (Definitiva)
* Corregido bug de auto-activación: al salir de SSJ 4 se suprime el estado permanente para que al transformarte entres primero en SSJ 4 normal y luego asciendas manteniendo `G` o con doble `G`.
* Cierre de exploits en `FormModeHandlerMixin`, `ExecuteActionC2SMixin` y `FullPowerEvents`: bloqueo de ascenso y ritual bajo aturdimiento, derribo, congelación o Ritual Divino, y requisito mínimo de 5% de Ki en supervivencia.
* Eliminado código muerto (`LAST_G_TAP_TICK` / `tryHandleDoubleGTapAscend`) en `FullPowerEvents`.
* Restaurado el outline permanente de Limit Breaker (`#FF2A6D`) y Daima Full Power (`#FFD633`) en `AuraBorderRendererMixin`, respetando espectador e invisibilidad.
* Añadido `FormModeHandlerMixin` para ascender desde SSJ 4 GT o SSJ 4 Daima manteniendo la tecla `G` (además del doble toque en `G`) al tener 100% de maestría.
* Eliminadas las clases sin uso de la rueda radial (`Ssj4FullPowerRadialNode` y `FullPowerSelectFormC2S`) y silenciados los warnings de MixinGradle usando `@Mixin(value = ...)`.
* Corrección en `AuraBorderRendererMixin` para respetar `cir.getReturnValue() == null` (espectador, invisible o sin Surge activo).
* Limpieza de `ExecuteActionC2SMixin` eliminando lógica duplicada en el ascenso instantáneo.
* Eliminación del mixin inactivo `RadialFormsMixin` de `dmz_ssj4fullpower.mixins.json`.
* Revisión con `CharacterStatsScreen`, `GodRitualService`, `KiShareService` y `ClientPacketHandler` para multijugador (`e4mc`/Essential) y sincronización de atributos.
* Versión actualizada a `1.6.0` y protocolo de red `9`.
* Mantenimiento del buff compartido entre SSJ 4 GT y SSJ 4 Daima con `RES` incluida y `VIT`/`ENE` sin modificador extra.

## 1.5.5
* Revisión profunda de `TransformationsHelper`, `StatsEvents`, `TickHandler` y `HairStyleResolver` para alinear el ascenso/descenso, la regeneración/consumo de Ki y la publicación del color base del cabello en SSJ 4.
* Versión actualizada a `1.5.5` en `build.gradle` y auditoría completa de paquetes, Mixins y recursos.

## 1.5.0
* Protocolo de red actualizado a `8` y versión `1.5.0` en `build.gradle`.
* Reinicio de contadores transitorios de canalización y caché de variante al cambiar de dimensión.
* Validaciones extra contra nulos en la rueda radial (`Ssj4FullPowerRadialNode`) y auditoría completa de Mixins y recursos.

## 1.3.7
* Regeneración gradual de Ki de apoyo durante la canalización del ritual.
* Limpieza completa de cachés por jugador al desconectarse en `FullPowerTracker.clearSession`.
* Requisitos mínimos de Ki para el doble clic instantáneo y para donantes fuera de creativo.
* Selección excluyente en la rueda radial entre `SSJ4(GT) Limit Breaker` y `SSJ4(D) Full Power`.

## 1.3.6
* Rediseño completo de barras horizontales y verticales (doble pilar vertical de Ki + Maestría) y 4 estilos (`DBZ_CLASSIC`, `DB_SUPER`, `DB_GT`, `SCOUTER`).
* Tecla del editor de HUD configurada en **Ninguna** (`InputConstants.UNKNOWN`) por defecto.
