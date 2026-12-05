# Fashotf en Spring Boot

Aplicación Java para pedidos y domicilios, organizada en capas MVC con Spring Boot, Thymeleaf, Spring Security, Spring Data JPA y vistas Bootstrap.

## Requisitos

- Java 25 (LTS)
- MySQL 8 o MariaDB (XAMPP) iniciado localmente
- Maven (se puede usar el wrapper incluido)

## Ejecutar localmente

La aplicación usa **MySQL por defecto** para que los registros se guarden en la misma base que puedes revisar en MySQL Workbench o XAMPP.

1. Inicia el servicio MySQL desde XAMPP (botón **Start**) o inicia tu servidor MySQL local.
2. Crea la base de datos `fashotf` una sola vez. Puedes ejecutar `db/mysql/create-database.sql` desde Workbench o con:

```powershell
Get-Content .\db\mysql\create-database.sql | mysql -u root
```

3. Desde esta carpeta (`demo`), inicia Fashotf:

```powershell
.\mvnw.cmd spring-boot:run
```

Abre `http://localhost:8080`. Hibernate crea o actualiza las tablas al iniciar; los registros se guardan en la base `fashotf`. Para verificarlo en Workbench, selecciona esa base de datos y refresca el panel **Schemas** después de registrar una cuenta. XAMPP y Workbench deben apuntar al mismo servidor y puerto. **Workbench es un cliente; no inicia por sí solo el servicio MySQL.**

Después de reinstalar XAMPP, la base puede estar vacía aunque conserve sus tablas. En ese caso, ejecuta `db/mysql/create-database.sql` solo si `fashotf` todavía no existe; luego inicia la aplicación para que Hibernate cree o actualice las tablas. Las cuentas antiguas solo se recuperan desde un respaldo SQL o una copia de los datos anteriores de MySQL; este proyecto no puede reconstruirlas.

La guía de la Sesión 6 usa una API de tareas (`GET /tareas`), mientras que este repositorio es una aplicación de pedidos Fashotf: no existe una entidad `Tarea` ni ese endpoint. El equivalente de persistencia aquí son las entidades `Usuario`, `Cliente`, `Pedido`, `Producto` y demás modelos JPA, con sus repositorios `JpaRepository`. Registra una cuenta o crea un pedido desde la aplicación para guardar datos en la base.

Para comprobar la conexión y las tablas desde MySQL Workbench, ejecuta:

```sql
SELECT VERSION(), DATABASE();
SHOW TABLES;
SELECT id_Usuario, correo FROM usuario ORDER BY id_Usuario DESC;
```

Para verificar que los datos persisten, registra una cuenta, detén y vuelve a iniciar la aplicación, e inicia sesión con esa misma cuenta. También puedes revisar `usuario` y `pedido` en Workbench. En XAMPP, el servicio local puede ser MariaDB en lugar de MySQL; la aplicación admite ambos motores compatibles.

Hibernate puede mostrar el SQL generado durante la práctica. En PowerShell, antes de iniciar la aplicación, configura:

```powershell
$env:JPA_SHOW_SQL = "true"
.\mvnw.cmd spring-boot:run
```

Al terminar, puedes desactivar esa salida con `Remove-Item Env:JPA_SHOW_SQL`. El esquema se crea/actualiza con `ddl-auto=update` para desarrollo; antes de producción se recomienda reemplazarlo por migraciones controladas.

Si tu instalación usa otra contraseña, puerto o base de datos, configura estas variables antes de iniciar:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/fashotf?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER = "root"
$env:DB_PASSWORD = ""
.\mvnw.cmd spring-boot:run
```

El dialecto predeterminado es el dialecto heredado de MariaDB para compatibilidad con XAMPP/MariaDB 10.4. Si te conectas a un servidor MySQL 8, configura también `$env:DB_DIALECT = "org.hibernate.dialect.MySQLDialect"` antes de iniciar.

En XAMPP normalmente el usuario local es `root` sin contraseña; si configuraste otra, reemplaza `DB_USER` y `DB_PASSWORD`. Si MySQL está en otro puerto, cámbialo en `DB_URL`. `DB_URL`, `DB_USER` y `DB_PASSWORD` se pueden definir en las variables de entorno de Windows para que sigan disponibles en futuras terminales.

Si una base de datos heredada muestra errores de columnas sin valor predeterminado al registrar, crear pedidos o enviar PQRS, aplica una sola vez `db/mysql/fix-registration-defaults.sql` sobre `fashotf`. El script conserva los valores existentes y corrige columnas duplicadas de esquemas creados con estrategias de nombres anteriores, incluidas las columnas antiguas de PQRS; puedes ejecutarlo desde MySQL Workbench o con `Get-Content .\db\mysql\fix-registration-defaults.sql | mysql -u root fashotf` (ajusta las credenciales de MySQL si corresponde).

Para desarrollo sin MySQL, inicia con el perfil alternativo: `$env:SPRING_PROFILES_ACTIVE = "h2"`; H2 guarda sus datos localmente en `data/fashotf`. No uses H2 si quieres que los datos aparezcan en Workbench/XAMPP.

En el perfil H2, configura `ADMIN_EMAIL` y `ADMIN_PASSWORD` antes de iniciar para crear el primer administrador; no hay una contraseña predeterminada en el código. Estas credenciales no se aplican al perfil MySQL.

## Crear el primer administrador

Por seguridad, no hay una contraseña administrativa predeterminada. Define credenciales de desarrollo por variables de entorno antes del primer inicio:

```powershell
$env:ADMIN_EMAIL = "admin@fashotf.local"
$env:ADMIN_PASSWORD = "CambiaEstaClave123!"
.\mvnw.cmd spring-boot:run
```

La clave se guarda con BCrypt. No uses credenciales de ejemplo en producción. Si ya hay un usuario con ese correo, el inicializador no reemplaza su contraseña.

Los clientes se registran desde `/register`. Las cuentas registradas reciben el rol Cliente. Los teléfonos de clientes y repartidores aceptan 10 dígitos o el prefijo `+57` con separadores; se guardan normalizados a 10 dígitos. El registro de restaurantes crea una solicitud pendiente y no habilita el acceso hasta que un administrador la apruebe desde `/admin` o `/restaurants`. Al aprobarla, se activa el restaurante y la cuenta con el correo y la contraseña elegidos durante el registro; una solicitud rechazada puede enviarse nuevamente con el mismo NIT y correo.
Si un formulario de registro o de inicio de sesión estuvo abierto durante un reinicio o por mucho tiempo, vuelve a cargar la página y envíalo de nuevo para renovar la protección de sesión.

## Funcionalidades implementadas

- Inicio de sesión, registro de clientes y autorización por rol.
- Formularios de contraseña con control accesible para mostrar u ocultar el texto ingresado.
- Catálogo público de restaurantes y productos disponibles.
- Administración de usuarios, clientes, roles, restaurantes, productos y vehículos desde el panel `/admin`.
- Registro de repartidores y panel para recibir, aceptar y completar entregas.
- Creación de pedidos transaccionales con verificación y descuento de stock, IVA del 19%, detalle, registro de pago y entrega.
- Historial y detalle de pedidos; los clientes solo consultan sus pedidos y el administrador puede actualizar su estado.
- Seguimiento de pedidos con ubicación compartida por repartidor y cliente.
- Página **Mi cuenta** para clientes y repartidores con sus datos de perfil, actividad reciente y accesos al historial y rastreo.
- Registros separados de cliente y repartidor, con documento y vehículo para repartidores.
- Solicitudes de restaurantes con datos fiscales y de contacto; el administrador puede aprobarlas o rechazarlas, y las contraseñas se almacenan cifradas con BCrypt.
- PQRS para todos los roles autenticados, incluida la administración, respuestas administrativas, calificaciones de pedidos entregados e informes con exportación CSV.
- Validación de formularios, autorización por roles y contraseñas cifradas con BCrypt; los errores inesperados se registran en el servidor y no exponen detalles técnicos.
- Correos asíncronos de bienvenida a clientes y repartidores al completar el registro, y a restaurantes después de que administración aprueba y crea la cuenta; también se notifican pedidos y cargas masivas.
- Importación masiva de productos CSV, solo para administradores, con validación por fila, errores numerados y límite de 5 MB.

## Correo de bienvenida y carga masiva

El SMTP predeterminado es Gmail (`smtp.gmail.com:587`). Antes de iniciar la aplicación, configura el correo de Gmail y una **contraseña de aplicación de Google** (no la contraseña normal de la cuenta). Google requiere tener activada la verificación en dos pasos para generar una contraseña de aplicación:

```powershell
$env:MAIL_USERNAME = "tu-correo@gmail.com"
$env:MAIL_PASSWORD = "TU_CONTRASENA_DE_APLICACION"
$env:MAIL_FROM = "tu-correo@gmail.com"
.\mvnw.cmd spring-boot:run
```

Define las variables en la misma terminal desde la que inicias la aplicación, o en las variables de entorno de Windows y reinicia la aplicación. No guardes la contraseña de aplicación en archivos versionados. El correo de bienvenida se envía a la dirección ingresada en el registro; `MAIL_RECIPIENT` se reserva para las notificaciones internas de pedidos y cargas. El envío es asíncrono y ocurre después de guardar el registro; si SMTP falla, el usuario se crea igualmente y el motivo queda en el log de la aplicación.

Para capturar correos localmente en lugar de enviarlos a Gmail, inicia MailHog con Docker y sobrescribe el SMTP:

```powershell
docker run --name mailhog -p 1025:1025 -p 8025:8025 -d mailhog/mailhog
$env:MAIL_HOST = "localhost"
$env:MAIL_PORT = "1025"
$env:MAIL_USERNAME = ""
$env:MAIL_PASSWORD = ""
$env:MAIL_SMTP_AUTH = "false"
$env:MAIL_SMTP_STARTTLS = "false"
$env:MAIL_SMTP_STARTTLS_REQUIRED = "false"
$env:MAIL_FROM = "tareas@fashotf.local"
.\mvnw.cmd spring-boot:run
```

Revisa los mensajes de prueba en `http://localhost:8025`.

Para usar un proveedor real, configura `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` y `MAIL_FROM` como variables de entorno. Necesitas el servidor y puerto SMTP, el usuario SMTP, la contraseña SMTP (o contraseña de aplicación exigida por el proveedor) y una dirección remitente autorizada. Por ejemplo, SMTP con STARTTLS suele usar el puerto `587`; configura `MAIL_FROM` con la dirección verificada por tu proveedor. No uses ni guardes credenciales en el repositorio.

### Verificación SMTP con Mailtrap Email Testing

La suite habitual usa valores SMTP locales por defecto y no requiere conexión externa. Para enviar un mensaje real al inbox sandbox de Mailtrap, define temporalmente en PowerShell las variables `MAIL_HOST=sandbox.smtp.mailtrap.io`, `MAIL_PORT=2525`, `MAIL_USERNAME` y `MAIL_PASSWORD` con los datos de **Email Testing → Inboxes → SMTP Settings**; también define `MAIL_FROM` y `MAILTRAP_TEST_RECIPIENT` con direcciones de prueba. Habilita explícitamente el envío y TLS:

```powershell
$env:MAIL_HOST="sandbox.smtp.mailtrap.io"
$env:MAIL_PORT="2525"
$env:MAIL_USERNAME="USUARIO_DE_SMTP"
$env:MAIL_PASSWORD="CONTRASENA_DE_SMTP"
$env:MAIL_SMTP_AUTH="true"
$env:MAIL_SMTP_STARTTLS="true"
$env:MAIL_SMTP_STARTTLS_REQUIRED="true"
$env:MAIL_FROM="pruebas@fashotf.local"
$env:MAILTRAP_TEST_RECIPIENT="destino-de-prueba@example.test"
$env:MAILTRAP_INTEGRATION_TEST="true"
.\mvnw.cmd "-Dtest=MailtrapSmtpIntegrationTest" test
```

La prueba se omite de forma predeterminada. Cuando se habilita, establece una conexión autenticada y envía el mensaje al inbox sandbox, que se debe revisar en la interfaz de Mailtrap. No envía a Gmail. Después de probar, elimina las variables de la sesión con `Remove-Item Env:MAIL_HOST,Env:MAIL_PORT,Env:MAIL_USERNAME,Env:MAIL_PASSWORD,Env:MAIL_SMTP_AUTH,Env:MAIL_SMTP_STARTTLS,Env:MAIL_SMTP_STARTTLS_REQUIRED,Env:MAIL_FROM,Env:MAILTRAP_TEST_RECIPIENT,Env:MAILTRAP_INTEGRATION_TEST`. No agregues credenciales a archivos versionados.

Para probar con MailHog, inicia la aplicación con la configuración predeterminada y registra un cliente y un repartidor; sus mensajes aparecerán en `http://localhost:8025`. Registra un restaurante y comprueba que no reciba el mensaje mientras la solicitud esté pendiente; apruébalo desde administración y entonces aparecerá su bienvenida. Si el servidor SMTP está apagado, las cuentas se crearán igualmente y el fallo se registrará en el log de la aplicación.

En **Productos → Carga masiva CSV**, sube un archivo UTF-8 de hasta 5 MB con las columnas `restauranteId,nombre,descripcion,precio,stock,estado`. Las columnas de texto pueden usar comillas dobles para incluir comas. Cada fila debe referirse a un restaurante existente; se guardan las filas válidas y el reporte indica el número de línea y el motivo de cada fila rechazada. Hay una muestra descargable en la misma pantalla; cambia `restauranteId` por el ID de un restaurante de tu base de datos.

## Validar

```powershell
.\mvnw.cmd test
```

Las pruebas usan una base H2 temporal aislada y no modifican la base `fashotf` de XAMPP.
