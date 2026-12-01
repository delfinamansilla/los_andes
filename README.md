# Club Los Andes
 
## Propuesta
Proponemos el desarrollo de un sistema de gestión para un club deportivo, orientado tanto a los socios como a los administradores. Los socios pueden acceder con su cuenta para inscribirse en actividades (fútbol, básquet, tenis, hockey, etc.), alquilar canchas y salones para eventos, pagar sus cuotas, consultar los partidos del club y gestionar su cuenta y su credencial digital.
Por su parte, los administradores cuentan con herramientas para centralizar la administración: aprobación de socios, gestión de cuotas sociales, control de morosidad, gestión de actividades, profesores y partidos, mantenimiento de canchas y salones, control del cupo de socios y monitoreo del club mediante informes de ocupación y recaudación. Este sistema optimiza la organización interna mediante un entorno digital accesible, seguro y con trazabilidad de datos.
 
---
 
## Modelo de Dominio
Puede consultar el modelo de dominio en el siguiente enlace:
🔗 [Ver modelo de dominio](https://app.diagrams.net/#G1u3OEWpqnE02TRypaX-TFQbBMNAMUOwi_)
 
---
 
## Casos de uso
 
| CU | Nombre | Actor |
|---|---|---|
| 01 | Registrar usuario | Socio / Administrador |
| 02 | Habilitar usuario | Administrador |
| 03 | Acceso de usuario | Socio / Administrador |
| 04 | Registrar cuotas | Administrador |
| 05 | Registrar actividad | Administrador |
| 06 | Registrar profesor | Administrador |
| 07 | Pagar cuota con Mercado Pago | Socio |
| 08 | Pagar cuota en efectivo | Administrador |
| 09 | Recuperar contraseña | Socio / Administrador |
| 10 | Inscripción a actividad | Socio |
| 11 | Registrar partidos | Administrador |
| 12 | Reservar salón | Socio |
| 13 | Reservar cancha | Socio |
| 14 | Consultar partidos | Socio |
| 15 | Generar reporte financiero | Administrador |
| 16 | Generar reporte de ocupación | Administrador |
| 17 | Actualizar cupo del club | Administrador |
| 18 | Gestionar canchas | Administrador |
| 19 | Gestionar salones | Administrador |
| 20 | Gestionar cuenta | Socio / Administrador |
 
---
 
### Entidades del sistema
 
#### Entidades Simples
- **Usuario**
- **Cuota**
- **Actividad**
- **Cancha**
- **Profesor**
- **Salón**
- **Partido**
- **Configuracion**
#### Entidades Dependientes y de Proceso
- **MontoCuota**
- **PagoCuota**
- **Inscripción**
- **Horario**
- **Alquiler_cancha**
- **Alquiler_salon**
- **Reserva_pendiente**
- **Prereserva_cancha**
- **Recuperacion_pass**
#### Entidades de Reporte
- **InformeRecaudacion**: consolida datos de pagos, usuarios y montos para el análisis financiero.
- **InformeOcupacion**: unifica los alquileres de canchas y salones para medir el uso del club.
---
 
### ABMC (Altas, Bajas, Modificaciones y Consultas)
- **Usuario**:
  - Alta (registro) con validación de DNI único y aprobación del administrador.
  - Modificación de datos personales.
  - Cambio de contraseña, verificando la contraseña actual.
  - Consulta de perfil y credencial digital con QR y foto.
- **Actividad**: ABMC completa (el administrador puede crear, modificar, eliminar y consultar actividades). No se puede eliminar una actividad con inscriptos o partidos.
- **Horario**: ABMC completa de los horarios de cada actividad.
- **Partido**: ABMC completa (el administrador puede crear, modificar, eliminar y consultar partidos).
- **Profesor**: ABMC completa, con DNI único. No se puede eliminar un profesor con actividades asignadas.
- **Cuota**: alta y consulta de cuotas, con su monto.
- **Cancha** y **Salón**: modificación y consulta. Las instalaciones del club son fijas, por lo que no se contemplan altas ni bajas.
- **Configuración del Club**: actualización y consulta del cupo máximo de socios, con historial de cambios.
---
 
### Casos de Uso No-ABMC y Lógica de Negocio
 
#### Gestión de Accesos y Usuarios
- **Registro de usuario**: se valida que el DNI y el email no existan ya en el sistema. El usuario queda pendiente hasta que un administrador lo aprueba.
- **Aprobación de socios**: se valida que no se haya alcanzado el cupo máximo de socios. Al aprobarlo, se registra su fecha de alta.
- **Login socio**: no se permite el acceso si el socio adeuda las dos últimas cuotas vencidas emitidas desde su fecha de alta.
- **Recuperación de contraseña**:
  - Se valida que el mail ingresado exista en la base de datos.
  - Se envía un correo con un enlace de un solo uso que vence a los 60 minutos y deriva al formulario de cambio de contraseña.
- **Cumpleaños en el inicio**: al ingresar, si es el cumpleaños del socio, el sistema muestra una animación de globos y un mensaje durante 15 segundos.
#### Gestión de Alquileres (Salón y Cancha) - Caso de Uso Complejo
Este flujo involucra eventos en momentos distintos:
1. El socio consulta la disponibilidad por fecha.
2. El sistema bloquea los turnos ya reservados y los ocupados por partidos de local, y solo permite seleccionar turnos libres.
3. Se crea una pre-reserva que vence a los 30 minutos y se envía un mail de confirmación al socio. Mientras tanto, la reserva aparece como "Pendiente de confirmación".
4. El alquiler se registra efectivamente en la base de datos solo tras la confirmación por correo.
#### Gestión de Actividades y Horarios
- **Creación de Horario**: se valida que ni el profesor ni la cancha asignada estén ocupados en ese momento.
- **Inscripción a actividad**: se valida que el período de inscripción esté vigente, que haya cupo disponible y que el socio no esté ya inscripto. El socio puede anular su inscripción.
#### Gestión de Cuotas y Pagos
- **Cuotas visibles**: cada socio ve solo las cuotas emitidas desde su fecha de alta.
- **Pago con Mercado Pago**: si la cuota no está paga, el socio es redirigido al checkout de Mercado Pago (Checkout Pro). Al volver, el sistema registra el pago con su número de transacción.
- **Pago en Efectivo (Administración)**:
  - El administrador ingresa al listado de socios y deja constancia del pago.
  - Una vez registrado, el sistema envía automáticamente un mail con el comprobante de pago en PDF.
- **Registro de cuotas**: no se permite registrar dos cuotas para el mismo período.
#### Inteligencia de Negocio e Informes
El sistema recolecta datos de múltiples tablas para generar conocimiento:
- **Procesamiento de Estadísticas**: agrupa pagos y alquileres por período y calcula la ocupación de cada cancha y salón.
- **Gráficos Dinámicos**: integración de Recharts en el frontend para visualizar tendencias.
- **Exportación en PDF**: generación de informes en PDF con el logo del club y gráficos estadísticos.
#### Gestión de Socios y Cupo Dinámico
- **Validación de Capacidad**: antes de cada registro o aprobación de socio, el sistema consulta el cupo máximo actual y lo contrasta con los socios activos. Los administradores no ocupan cupo.
- **Auditoría de Configuración**: los cambios en el cupo del club no se sobrescriben, sino que generan un nuevo registro en el historial con su fecha.
- **Seguridad**: contraseñas almacenadas con hash SHA-256 y recuperación de contraseña mediante tokens de un solo uso con expiración.
### Listados
 
#### Listados Simples
- **Historial de alquileres de salón (Admin)**: muestra reservas pasadas y futuras.
- **Listado de Socios**: muestra todos los socios e incluye botones para ver sus cuotas y sus alquileres.
- **Listado de Actividades**: listado general con botón de inscripción.
- **Listado de Profesores**.
- **Historial de Cupos**: valores del cupo con su fecha de aplicación.
- **Listado de todos los Partidos**: vista general de partidos.
#### Listados Complejos
- **Mis Alquileres (Socio)**: alquileres confirmados y pendientes de confirmación, con datos del salón o cancha.
- **Mis Actividades**: actividades en las que el socio está inscripto, con sus horarios.
- **Mis Cuotas filtrable**: permite filtrar por estado: "pagas", "pendientes" o "todas".
- **Estado de cuenta de un socio (Admin)**: cuotas del socio con filtro por fecha de vencimiento e indicación de intereses si corresponde.
- **Buscador de socios por DNI**: filtra dinámicamente el listado mientras se escribe.
- **Alquileres de salón y de cancha de un socio**: historial específico por usuario.
- **Horarios de una actividad**: detalle de días y horas.
- **Partidos Semanales**: partidos de la semana en curso.
- **Inscriptos por actividad**: listado de socios inscriptos a una determinada actividad.
---
 
## Cómo ejecutar el sistema
 
1. **Base de datos**: MySQL en el puerto 3306, con la base `los_andes`. Los scripts están en la carpeta `db`.
2. **Backend**: importar el proyecto en Eclipse y ejecutarlo en Apache Tomcat (puerto 8080).
3. **Frontend**: desde la carpeta `client`, ejecutar `pnpm install` y luego `pnpm start` (puerto 3000).
4. **Mercado Pago** (solo para pagar cuotas online): ejecutar `tunel.ps1`, que inicia Cloudflare Tunnel y guarda la URL pública de retorno en `los_andes.properties`, en la carpeta del usuario. Ese archivo también contiene el token de acceso de Mercado Pago.
---
 
## Integrantes
- María de los Ángeles Arfuso, 51454
- Delfina Mansilla, 50353
- Francesca Maurutto, 51752
 
