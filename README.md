GPS_360

Aplicación Android para registrar trayectos con GPS, consultarlos en una lista y visualizarlos sobre un mapa.

Versión 2.0

Esta versión incorpora mejoras de diseño y usabilidad, incluyendo el rediseño completo de todas las pantallas y la incorporación de botones adicionales clave para optimizar la navegación y la experiencia de usuario.

Integrantes del equipo

- Kevyn Bote Natividad: Módulo Mapa y Módulo Gestión
- Ivan Sánchez Vázquez: Módulo Inicio y Menú
- Helio Enai Nava García: Módulo Lista de trayectos
- José Luis Torres Flores: Módulo Diseño general
- Vanessa Juárez Rufino: Módulo Captura

Lista de mejoras

- Módulo Inicio y Menú: se agregó una pantalla de bienvenida que identifica la versión 2.0 de la app, una pantalla de inicio de sesión con usuario y contraseña que confirma el acceso con un mensaje, y un menú principal que saluda al usuario y ofrece accesos directos a las secciones Rutas y Capturar.
- Módulo Captura: se agregó un botón de pausa para detener momentáneamente la captura del trayecto y reanudarla después, junto con un cronómetro que indica la duración de la captura. Además, la pantalla muestra en tiempo real la distancia recorrida, el número de puntos GPS registrados y la latitud y longitud actuales, e informa el estado de la captura (listo para iniciar, capturando, en pausa o finalizado).
- Módulo Lista de trayectos: se rediseñó la estructura y presentación de las tarjetas de trayecto en el listado principal, mostrando el nombre y la fecha en formato legible. También se incorporó un buscador en tiempo real por nombre de trayecto y un botón para ordenar los trayectos por fecha.
- Módulo Mapa: se agregó un diseño personalizado de los marcadores de inicio y fin del trayecto, una tarjeta superior con información del recorrido (distancia y duración) y controles de zoom para acercar y alejar el mapa.
- Módulo Gestión: se agregó un botón para eliminar trayectos desde la vista del mapa, con un diálogo de confirmación que evita borrados accidentales y un mensaje que confirma la eliminación. Además, tras las modificaciones anteriores el mapa presentaba fallos al renderizarse, por lo que se hicieron ajustes en el código para restablecer su correcta visualización.
- Módulo Diseño general: se amplió la paleta de colores en `colors.xml` y se rediseñaron las interfaces con tarjetas y botones con un color por acción (verde para iniciar, naranja para pausar y rojo para finalizar o eliminar). También se agregó un nuevo logo de la app.
