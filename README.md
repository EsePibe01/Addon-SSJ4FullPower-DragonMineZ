# DMZ: Super Saiyan 4 Full Power (`dmz_ssj4fullpower`) — v1.6.3

Addon completo para **DragonMineZ (Minecraft Forge 1.20.1)** centrado en las formas **SSJ4 (GT) Limit Breaker** y **SSJ4 (Daima) Full Power**, diseñado para ofrecer una progresión épica, ritual cooperativo de Ki, maestría independiente al 100%, ocultación visual de pecheras y capas pesadas en SSJ4, HUD personalizable en tiempo real, audio sincronizado con *fade-out* y un equilibrio sólido tanto para jugar en solitario como en **cooperativo (`Essential` y `e4mc`)**.

---

## Características principales

### 1. Ritual cooperativo de Ki, Party y World Boss
* **Canalización con aliados:** Requiere jugadores aliados cercanos (o donantes simulados mediante comandos de prueba de operador) para canalizar el despertar hacia las formas superiores.
* **Integración con Party y World Boss:** Si estás en Party, el ritual respeta `PartyManager` y la tregua de World Boss (`WorldBossManager.areTruceAllies`) para evitar interferencias de jugadores ajenos en PvP. Además, los donadores suman participación en el World Boss activo (`WorldBossContribution.touch`) y tu Party recibe un aviso breve en pantalla al despertar **SSJ4 Full Power** o **SSJ4 Daima Máximo**.
* **Postura en tierra y regeneración:** Mantiene al jugador receptor firme en el suelo durante la canalización y aporta regeneración gradual de Ki mientras los aliados comparten energía.
* **Interrupción táctica y protecciones:** La canalización se interrumpe si el receptor recibe daño de un atacante real o entra en estados bloqueados (derribo, congelación en combate o Ritual Divino), evitando abusos o canalizaciones seguras en situaciones inválidas.
* **Aviso de cooldown al donador:** Si un donador intenta aportar Ki a un jugador en SSJ4 GT o SSJ4 Daima teniendo enfriamiento activo, recibe un aviso claro en su *action bar* con el tiempo restante.

### 2. Maestría independiente al 100% y ascenso directo con `G`
* **Progresión separada por variante:** **SSJ4(GT) Limit Breaker** y **SSJ4(D) Full Power** manejan su propia maestría (`0% – 100%`) y desbloqueo independiente, además de logros (`advancements`) dedicados para cada hito y para alcanzar el 100% en ambas rutas.
* **Ascenso manteniendo `G` o con doble `G`:** Al entrar en **SSJ4 normal** (GT o Daima) con el **100% de maestría** en esa variante, puedes ascender a **SSJ4 Limit Breaker** o **SSJ4 (D) Full Power** tanto **manteniendo `G`** (cargando progresivamente) como dando **doble toque en `G`** para transformarte de inmediato.
* **Reglas y bloqueos antiesploit:** Al salir de SSJ4 se suprime el estado permanente para que al transformarte entres primero en SSJ4 base y decidas cuándo ascender. Además, el ascenso se bloquea si estás aturdido (`STUN`), derribado, congelado, dentro de un Ritual Divino o sin el Ki mínimo requerido en supervivencia (libre en creativo).
* **Descenso escalonado de 1 paso:** Permite bajar un escalón sin sacarte de golpe de SSJ4 ni perder el control de tu transformación.
* **Equilibrio compartido entre GT y Daima:** Ambas variantes comparten el mismo multiplicador adicional configurable y la misma reducción de drenaje de Ki, incluyendo **`RES`** (`DEF`/`RESISTANCE`) y respetando **`VIT`** y **`ENE`** sin alterarlas.

### 3. Auras, pechera/capa oculta visualmente y transiciones limpias
* **Pechera y capa pesada ocultas en SSJ4:** Al transformarte en cualquier variante de SSJ4 (GT, Full Power, Limit Breaker o Daima), la pechera equipada (vanilla, cosmética o `DbzArmorTextured`) y la capa pesada de Piccolo (`DMZWeightCapeLayer`) se ocultan **solo de manera visual** para lucir el pelaje, sin desequiparlas ni perder su defensa o efectos. Configurable en cliente con `hideChestplateInSsj4 = true` (`dmz_ssj4fullpower-client.toml`).
* **Colores y outline característicos:** Mantiene la identidad visual de **Limit Breaker (`#FF2A6D`)** y **Daima Full Power (`#FFD633`)**, conservando el contorno brillante activo en la forma correspondiente sin pegarse en otras transformaciones ni romperse en modo espectador o invisibilidad.
* **Transiciones limpias:** Integrado con los sistemas visuales de DragonMineZ (`FormTransition`, `FormVisualTransition`, `DMZSkinLayer`, `DMZHairLayer`, `DMZPlayerArmorLayer`, `DMZCustomArmorLayer`, `DMZWeightCapeLayer` y `AuraBorderRenderer`) para que los cambios de forma, cabello, pelaje y escala se vean fluidos en primera y tercera persona.

### 4. HUD personalizable en vivo (`DbzFullPowerHud` y `DbzHudEditorScreen`)
* **Modos y diseño:** Compatible con orientación **horizontal** y **vertical** (doble pilar de Ki + Maestría), escala ajustable de `0.6` a `1.8` y **4 estilos visuales** (`DBZ_CLASSIC`, `DB_SUPER`, `DB_GT`, `SCOUTER`).
* **Editor en vivo:** Incluye pantalla de edición visual para ajustar posición, estilo y escala al instante. La tecla para abrir el editor viene **sin asignar** por defecto para que cada jugador la configure a su gusto en *Opciones > Controles > Teclas*.

### 5. Audio del ritual con atenuación y *fade-out*
* **Banda sonora integrada:** Soporta `ost_ssj4.ogg` y `ost_daimassj4.ogg` en `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
* **Inmersión en grupo:** Audible para jugadores cercanos con atenuación por distancia y *fade-out* suave al des-transformarse o caer en combate.

### 6. Cooperativo (`Essential` y `e4mc`), idiomas y comandos (`/ssj4fp`)
* **Sincronización estable:** Protocolo de red **`9`** con sincronización limpia al entrar, cambiar de dimensión, morir o reconectarse, evitando desincronizaciones en sesiones cooperativas.
* **Localización en 10 idiomas:** Soporte completo para `en_us`, `es_es`, `es_cl`, `es_mx`, `es_ar`, `es_uy`, `es_ve`, `es_ec`, `pt_br` y `pt_pt`.
* **Comandos de administración y consulta (`/ssj4fp`):** Incluye `/ssj4fp status [jugador]`, además de subcomandos de operador (`hasPermission(2)`) para activar/limpiar estados, gestionar *cooldowns* y tiempos de canalización, ajustar maestría de GT/Daima, simular donantes y configurar estilo/colores de Limit Breaker.

---

## Compilación con Gradle

1. Coloca `dragonminez-2.2.1.jar` dentro de `libs/` y verifica que `ost_ssj4.ogg` y `ost_daimassj4.ogg` estén en `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
2. Ejecuta `clean` y `build` en Gradle (desde IntelliJ IDEA o con `./gradlew clean build` / `gradlew.bat clean build`).
3. Copia el `.jar` resultante de `build/libs/` (`DMZ-SSJ4FullPower-1.6.3.jar`) a la carpeta `mods` del host y de todos los jugadores conectados (protocolo de red `9`).

---

# DMZ: Super Saiyan 4 Full Power (`dmz_ssj4fullpower`) — v1.6.3

A complete **DragonMineZ (Minecraft Forge 1.20.1)** addon focused on **SSJ4 (GT) Limit Breaker** and **SSJ4 (Daima) Full Power**, built to deliver hype progression, co-op Ki rituals, independent 100% mastery, visual chestplate & weighted cape hiding in SSJ4, live HUD customization, smooth *fade-out* soundtrack audio, and rock-solid balance for both solo play and **co-op sessions (`Essential` & `e4mc`)**.

---

## Key Features

### 1. Co-op Ki Ritual, Party & World Boss Integration
* **Ally-Powered Channeling:** Requires nearby allies (or simulated donors via operator test commands) to channel the breakthrough into higher forms.
* **Party & World Boss Support:** When in a Party, the ritual respects `PartyManager` and World Boss truce (`WorldBossManager.areTruceAllies`) so rival PvP players cannot interfere. Donors also receive World Boss participation credit (`WorldBossContribution.touch`), and Party members get a brief alert when a teammate awakens **SSJ4 Full Power** or **SSJ4 Daima Max**.
* **Grounded Stance & Ki Regen:** Keeps the recipient player grounded while channeling and grants gradual Ki regeneration as allies feed energy into the ritual.
* **Tactical Interruption & Exploit Guards:** Channeling is interrupted if the recipient takes damage from a real attacker or enters blocking states (knockdown, combat freeze, or God Ritual), keeping progression fair and reliable.
* **Donor Cooldown Alerts:** If a helper tries to donate Ki to an SSJ4 GT or SSJ4 Daima player while on cooldown, they receive an action-bar notice displaying the remaining time.

### 2. Independent 100% Mastery & Direct `G` Ascent
* **Per-Variant Mastery:** **SSJ4(GT) Limit Breaker** and **SSJ4(D) Full Power** track independent mastery (`0% – 100%`) and unlocks, complete with dedicated advancements for individual milestones and mastering both paths.
* **Hold `G` or Double-Tap `G` Ascent:** Once in **base SSJ4** (GT or Daima) with **100% mastery** in that variant, ascend to **SSJ4 Limit Breaker** or **SSJ4 (D) Full Power** either by **holding `G`** (charging up) or **double-tapping `G`** for an instant transformation.
* **Anti-Exploit State & Ki Checks:** Exiting SSJ4 suppresses permanent activation so transforming into SSJ4 always starts in base SSJ4 first, letting you choose when to ascend. Ascent is blocked while stunned (`STUN`), knocked down, frozen, in God Ritual, or below minimum survival Ki (unrestricted in Creative).
* **1-Step Descent:** Step down a tier smoothly without kicking you straight out of SSJ4.
* **Shared Balance Across GT & Daima:** Both variants share the exact same configurable bonus multiplier and Ki drain reduction, including **`RES`** (`DEF`/`RESISTANCE`) while leaving **`VIT`** and **`ENE`** untouched.

### 3. Signature Auras, Visual Armor Hiding & Smooth Visuals
* **Visual Chestplate & Weighted Cape Hiding in SSJ4:** While transformed into any SSJ4 variant (GT, Full Power, Limit Breaker, or Daima), equipped chestplates (vanilla, cosmetic, and `DbzArmorTextured`) and Piccolo's weighted cape (`DMZWeightCapeLayer`) are **visually hidden** to showcase the fur without unequipping them or losing defense/stats. Toggleable client-side via `hideChestplateInSsj4 = true` (`dmz_ssj4fullpower-client.toml`).
* **Iconic Look & Outline:** Preserves the signature **Limit Breaker (`#FF2A6D`)** and **Daima Full Power (`#FFD633`)** aesthetic and glowing outline while active, without sticking to other forms or breaking in spectator or invisible mode.
* **Seamless Transitions:** Built around DragonMineZ's visual pipeline (`FormTransition`, `FormVisualTransition`, `DMZSkinLayer`, `DMZHairLayer`, `DMZPlayerArmorLayer`, `DMZCustomArmorLayer`, `DMZWeightCapeLayer`, and `AuraBorderRenderer`) so form changes, hair, fur, and model scaling stay clean in first and third person.

### 4. Live Customizable HUD (`DbzFullPowerHud` & `DbzHudEditorScreen`)
* **Layouts & Styles:** Supports **horizontal** and **vertical** orientations (dual Ki + Mastery pillars), adjustable scale from `0.6` to `1.8`, and **4 visual themes** (`DBZ_CLASSIC`, `DB_SUPER`, `DB_GT`, `SCOUTER`).
* **In-Game Editor:** Includes a visual HUD editor screen to tune position, style, and scale live. The editor keybind starts **unbound** by default so every player sets their preferred key in *Options > Controls > Key Binds*.

### 5. Ritual Audio with Falloff & *Fade-Out*
* **Built-In Soundtrack:** Supports `ost_ssj4.ogg` and `ost_daimassj4.ogg` inside `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
* **Multiplayer Immersion:** Audible to nearby players with distance falloff and a smooth *fade-out* upon detransforming or getting knocked out.

### 6. Co-op (`Essential` & `e4mc`), Localization & Commands (`/ssj4fp`)
* **Reliable Sync:** Uses network protocol **`9`** with clean state synchronization across logins, dimension changes, deaths, and reconnects.
* **10 Languages Included:** Full localization for `en_us`, `es_es`, `es_cl`, `es_mx`, `es_ar`, `es_uy`, `es_ve`, `es_ec`, `pt_br`, and `pt_pt`.
* **Commands (`/ssj4fp`):** Includes `/ssj4fp status [player]`, plus operator commands (`hasPermission(2)`) to activate/clear states, manage cooldowns and channel durations, set GT/Daima mastery, simulate donors, and customize Limit Breaker style/colors.

---

## Build with Gradle

1. Place `dragonminez-2.2.1.jar` inside `libs/` and ensure `ost_ssj4.ogg` and `ost_daimassj4.ogg` are present in `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
2. Run `clean` and `build` in Gradle (from IntelliJ IDEA or via `./gradlew clean build` / `gradlew.bat clean build`).
3. Copy the resulting jar from `build/libs/` (`DMZ-SSJ4FullPower-1.6.3.jar`) into the `mods` folder of the host and all connected players (network protocol `9`).

---

# DMZ: Super Saiyan 4 Full Power (`dmz_ssj4fullpower`) — v1.6.3

Addon completo para **DragonMineZ (Minecraft Forge 1.20.1)** focado nas formas **SSJ4 (GT) Limit Breaker** e **SSJ4 (Daima) Full Power**, com progressão empolgante, ritual cooperativo de Ki, maestria independente em 100%, ocultação visual de peitorais e capa pesada no SSJ4, HUD personalizável ao vivo, música com *fade-out* suave e ótimo equilíbrio tanto no solo quanto no **cooperativo (`Essential` e `e4mc`)**.

---

## Principais recursos

### 1. Ritual cooperativo de Ki, Party e World Boss
* **Canalização com aliados:** Exige aliados por perto (ou doadores simulados por comandos de teste de operador) para canalizar a ascensão às formas superiores.
* **Integração com Party e World Boss:** Quando você está em Party, o ritual respeita `PartyManager` e a trégua de World Boss (`WorldBossManager.areTruceAllies`), evitando interferência de rivais em PvP. Os doadores também contam participação no World Boss ativo (`WorldBossContribution.touch`) e sua Party recebe um aviso rápido ao despertar **SSJ4 Full Power** ou **SSJ4 Daima Máximo**.
* **Postura no chão e regeneração:** Mantém o jogador receptor firme no chão durante a canalização e garante regeneração gradual de Ki enquanto os aliados compartilham energia.
* **Interrupção tática e proteções:** A canalização é interrompida se o receptor levar dano de um atacante real ou entrar em estados bloqueados (caído, congelado em combate ou em Ritual Divino), evitando abusos.
* **Aviso de cooldown para o doador:** Se um aliado tentar doar Ki para um jogador em SSJ4 GT ou SSJ4 Daima estando em cooldown, ele recebe um aviso na *action bar* com o tempo restante.

### 2. Maestria independente em 100% e subida direta no `G`
* **Maestria por variante:** **SSJ4(GT) Limit Breaker** e **SSJ4(D) Full Power** têm maestria independente (`0% – 100%`) e desbloqueio próprio, além de conquistas (`advancements`) dedicadas a cada etapa e ao 100% nas duas rotas.
* **Segurar `G` ou dois toques no `G`:** Ao entrar no **SSJ4 base** (GT ou Daima) com **100% de maestria** naquela variante, você pode subir para **SSJ4 Limit Breaker** ou **SSJ4 (D) Full Power** tanto **segurando `G`** (carregando até completar) quanto dando **dois toques rápidos no `G`** para transformar na hora.
* **Proteções contra exploit:** Ao sair do SSJ4, a ativação permanente fica suprimida para que, ao transformar de novo, você entre primeiro no SSJ4 base e escolha quando subir. A subida é bloqueada se estiver atordoado (`STUN`), caído, congelado, em Ritual Divino ou sem Ki mínimo no modo sobrevivência (livre no criativo).
* **Descida de 1 nível:** Desce um estágio com suavidade sem tirar direto do SSJ4 nem perder o controle da forma.
* **Equilíbrio igual entre GT e Daima:** As duas variantes usam o mesmo bônus multiplicador configurável e a mesma redução no gasto de Ki, incluindo **`RES`** (`DEF`/`RESISTANCE`) e mantendo **`VIT`** e **`ENE`** intactas.

### 3. Auras, peitoral/capa ocultos visualmente e visuais fluidos
* **Peitoral e capa pesada ocultos no SSJ4:** Ao transformar em qualquer variante do SSJ4 (GT, Full Power, Limit Breaker ou Daima), o peitoral equipado (vanilla, cosmético ou `DbzArmorTextured`) e a capa pesada do Piccolo (`DMZWeightCapeLayer`) ficam **ocultos apenas visualmente** para destacar os pelos, sem desequipar nem perder defesa ou efeitos. Configurável no cliente com `hideChestplateInSsj4 = true` (`dmz_ssj4fullpower-client.toml`).
* **Visual marcante e outline ativo:** Preserva a identidade de **Limit Breaker (`#FF2A6D`)** e **Daima Full Power (`#FFD633`)** com o contorno brilhante ativo na forma correta, sem grudar em outras formas nem bugar no modo espectador ou invisível.
* **Transições limpas:** Integrado aos sistemas visuais do DragonMineZ (`FormTransition`, `FormVisualTransition`, `DMZSkinLayer`, `DMZHairLayer`, `DMZPlayerArmorLayer`, `DMZCustomArmorLayer`, `DMZWeightCapeLayer` e `AuraBorderRenderer`) para transições limpas de forma, cabelo, pelos e escala em primeira e terceira pessoa.

### 4. HUD personalizável ao vivo (`DbzFullPowerHud` e `DbzHudEditorScreen`)
* **Estilos e layout:** Suporta orientações **horizontal** e **vertical** (pilares duplos de Ki + Maestria), escala ajustável de `0.6` a `1.8` e **4 visuais** (`DBZ_CLASSIC`, `DB_SUPER`, `DB_GT`, `SCOUTER`).
* **Editor na tela:** Conta com tela visual para ajustar posição, estilo e escala em tempo real. A tecla do editor vem **sem atribuição** por padrão para cada jogador configurar em *Opções > Controles > Teclas*.

### 5. Trilha do ritual com distância e *fade-out*
* **Áudio integrado:** Suporta `ost_ssj4.ogg` e `ost_daimassj4.ogg` em `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
* **Imersão no coop:** Audível para jogadores próximos com queda de volume por distância e *fade-out* suave ao destransformar ou cair em combate.

### 6. Cooperativo (`Essential` e `e4mc`), idiomas e comandos (`/ssj4fp`)
* **Sincronização estável:** Usa protocolo de rede **`9`** com sincronia consistente ao entrar, trocar de dimensão, morrer ou reconectar.
* **10 idiomas inclusos:** Localização completa em `en_us`, `es_es`, `es_cl`, `es_mx`, `es_ar`, `es_uy`, `es_ve`, `es_ec`, `pt_br` e `pt_pt`.
* **Comandos (`/ssj4fp`):** Traz `/ssj4fp status [jogador]`, além de comandos de operador (`hasPermission(2)`) para ativar/limpar estados, ajustar cooldowns e tempo de canalização, definir maestria de GT/Daima, simular doadores e configurar estilo/cores do Limit Breaker.

---

## Compilação com Gradle

1. Coloque `dragonminez-2.2.1.jar` dentro de `libs/` e confira se `ost_ssj4.ogg` e `ost_daimassj4.ogg` estão em `src/main/resources/assets/dmz_ssj4fullpower/sounds/`.
2. Execute `clean` e `build` no Gradle (pelo IntelliJ IDEA ou via `./gradlew clean build` / `gradlew.bat clean build`).
3. Copie o `.jar` gerado em `build/libs/` (`DMZ-SSJ4FullPower-1.6.3.jar`) para a pasta `mods` do host e de todos os jogadores (protocolo de rede `9`).
