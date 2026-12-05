# fishtramp

Trampas de pesca submarinas para **Minecraft Java 1.21.1** y **NeoForge 21.1.172 o posterior de la rama 21.1**.

| Trampa | Botín | Tiempo por captura |
|---|---|---|
| Normal | 6 slots (2×3) | 90 segundos |
| Diamante | 16 slots (4×4) | 45 segundos |

Ambas incluyen un slot para semillas de trigo. La mejorada tiene las ocho esquinas de diamante. Los tiempos suponen 20 TPS.

## Instalación

Pon `fishtramp-1.21.1-1.2.1.jar` en `mods` del cliente y del servidor. Requiere Java 21 y NeoForge; no necesita otros mods. Sustituye las versiones anteriores y deja un solo JAR del proyecto.

Las dos trampas aparecen en la pestaña de creativo **Reinaldo utility's**.

## Recetas

| Izquierda | Centro | Derecha |
|---|---|---|
| Tablas | Palo | Tablas |
| Tronco | Hilo | Tronco |
| Tablas | Palo | Tablas |

La normal acepta las maderas de las etiquetas `minecraft:planks` y `minecraft:logs`, incluso mezcladas.

Para la mejorada, coloca **diamante arriba, trampa normal al centro y cofre abajo**, en una columna. Vacía primero la trampa que vas a romper para usarla como ingrediente.

## Uso

Coloca la trampa en un bloque fuente de agua, con agua encima. Ábrela con clic derecho y mete semillas de trigo. Mantén la zona cargada y retira el botín de la derecha. Consume una semilla por captura almacenada. Si falta agua, carnada o espacio, se pausa.

Usa las tablas vanilla de pesca: 85% peces, 10% basura y 5% tesoros. Puede sacar peces, palos, botas, cañas, arcos y libros encantados. No necesita peces nadando cerca y no recoge entidades del agua. Puede dar tesoros sin exigir la comprobación de aguas abiertas de una caña. No entrega experiencia ni pesca con el mundo apagado o la zona sin ticks.

Conserva inventario y progreso al guardar. Al romperla suelta lo almacenado; una captura pendiente todavía no pagada con una semilla se descarta.

## Código y pruebas

Con JDK 21 instalado ejecuta `gradlew.bat build` en Windows o `./gradlew build` en Linux/macOS. En Windows también puedes abrir `COMPILAR.bat`, que prepara las herramientas automáticamente. El código mantiene el namespace interno `fishtrap` para los mundos existentes.

La versión 1.2.1 compila. La trampa básica fue probada por Reinaldo; aún falta comprobar completamente la mejorada, la pestaña nueva y el servidor dedicado dentro del juego. Detalle: [TESTING.md](TESTING.md).

Diseño y comentarios de pruebas: Reinaldo Monge. Código, modelos y documentación generados con ChatGPT. El mod no utiliza IA mientras juegas. Licencia [MIT](LICENSE); las texturas vanilla se referencian desde el juego y no vienen incluidas en el archivo.
