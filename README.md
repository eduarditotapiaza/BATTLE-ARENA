# BATTLE ARENA

Prototipo Android vertical de supervivencia desarrollado en Kotlin y Canvas, sin dependencias gráficas externas.

## Funciones incluidas
- 12 combatientes controlados por bots.
- Movimiento automático y búsqueda del enemigo más cercano.
- Disparos con identificación del propietario del proyectil para evitar autodaño.
- Vida, eliminaciones y contador de supervivientes.
- Obstáculos básicos y zona segura que se reduce progresivamente.
- Pausa, continuar y reinicio de partida.
- Escenario y controles adaptados al tamaño de la pantalla.

## Estructura
- `MainActivity.kt`: actividad Android principal.
- `game/ArenaView.kt`: renderizado, animación y controles táctiles.
- `game/ArenaEngine.kt`: reglas, movimiento, combate y zona segura.
- `game/Fighter.kt`: modelo de combatiente.
- `game/Shot.kt`: modelo de proyectil.

## Compilar APK
GitHub Actions compila el APK automáticamente. Entra en la pestaña **Actions**, abre **Build BATTLE ARENA APK** y descarga el artefacto **BATTLE-ARENA-APK** de la ejecución completada.

## Limitaciones actuales
Esta versión es un prototipo local con bots. No incluye multijugador en red, cuentas de jugadores, conexión a TikTok LIVE, lectura de comentarios ni procesamiento de regalos. Esas funciones requieren una etapa independiente de integración y pruebas.
