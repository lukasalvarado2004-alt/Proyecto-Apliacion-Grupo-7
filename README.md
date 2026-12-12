# Kaiju Inventory — Equipo 7

**Asignatura:** Desarrollo de Aplicaciones Móviles · DSY1105 · Duoc UC

Kaiju Inventory es una aplicación Android para administrar productos, controlar existencias y registrar ventas en pesos chilenos. El personal de inventario puede fotografiar un producto, actualizar su stock y consultar sus movimientos. El vendedor puede registrar una venta y el administrador puede gestionar cuentas y categorías.

La aplicación usa **Kotlin, Jetpack Compose, Material Design 3 y MVVM**. Los datos comerciales se guardan en el dispositivo con **Room**. La gestión de cuentas se conecta mediante **Retrofit** al microservicio propio `api-usuario`, desarrollado en **Spring Boot** y conectado a **Oracle**.

## Integrantes

| Nombre | Usuario de GitHub | Aporte principal |
|---|---|---|
| Lukas Tirapegui | [Completar usuario] | [Indicar aporte real] |
| [Nombre del integrante] | [Completar usuario] | [Indicar aporte real] |

## Enlaces del proyecto

| Recurso | Ubicación |
|---|---|
| Repositorio del backend | [Agregar enlace al repositorio del equipo] |
| Planificación en Trello | [Agregar enlace al tablero] |
| APK firmado | [Agregar enlace a la versión publicada en GitHub Releases] |
| Informe de cobertura | [Agregar enlace al informe generado] |

## Funcionalidades

| Módulo | Funciones |
|---|---|
| Autenticación | Registro de clientes, inicio de sesión con correo y contraseña, autenticación mediante JWT y cierre de sesión. |
| Catálogo | Consulta de productos, búsqueda, filtro por categoría y visualización del detalle. |
| Inventario | Creación, edición y eliminación de productos. Validación de código, nombre, categoría, stock y precio. |
| Fotografías | Captura con la cámara o selección desde la galería. La imagen se copia al almacenamiento interno y queda asociada al producto. |
| Ventas | Registro de cantidades, cálculo del total en CLP, validación de existencias y descuento de stock. |
| Movimientos | Consulta del historial de cambios del inventario. |
| Administración | Gestión de usuarios y categorías. Habilitación del operador de inventario local. |
| Perfil | Consulta de la cuenta autenticada y actualización de nombre, teléfono y dirección en el backend. |
| Divisas | Consulta de la tasa de cambio y visualización de precios en USD. Las ventas se registran en CLP. |

## Roles y accesos

| Acceso | Origen de la cuenta | Permisos principales |
|---|---|---|
| Administrador | Backend | Administra usuarios y categorías, accede a inventario y ventas y habilita al operador local. |
| Vendedor | Backend | Registra ventas y consulta la información comercial habilitada para su rol. |
| Inventario | Dispositivo | Gestiona productos, fotografías, stock y movimientos mediante la cuenta `inventario.local`. |
| Cliente | Backend | Consulta el catálogo y edita los datos de su perfil. |
| Invitado | Acceso público | Consulta el catálogo sin iniciar sesión. |

### Habilitar el operador de inventario

1. Iniciar sesión con una cuenta administradora real del backend.
2. Entrar en **Administrar → Habilitar operador de inventario local**.
3. Definir la contraseña y guardar el código de recuperación que muestra la aplicación.
4. Cerrar sesión e ingresar con el usuario `inventario.local` y la contraseña definida.

La cuenta de inventario pertenece al dispositivo donde se habilitó. Desde **Olvidé mi contraseña** se puede recuperar el acceso con el código entregado al crearla. Después de usarlo, la aplicación genera un código nuevo. La recuperación de contraseñas de cuentas remotas depende de una funcionalidad pendiente en `api-usuario`.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Kotlin | Desarrollo de la aplicación Android. |
| Jetpack Compose y Material Design 3 | Pantallas, formularios, navegación visual y componentes interactivos. |
| ViewModel, StateFlow y corrutinas | Gestión del estado, observación de datos y operaciones asíncronas. |
| Room y SQLite | Persistencia local de productos, movimientos, categorías, ventas y detalles. |
| Retrofit, OkHttp y Gson | Solicitudes HTTP, envío del JWT y conversión entre JSON y objetos Kotlin. |
| Spring Boot y Oracle | Autenticación y persistencia remota de las cuentas de usuario. |
| JUnit, MockK y Coroutines Test | Pruebas de validaciones, ViewModels y repositorios. |
| Gradle | Gestión de dependencias, ejecución de pruebas y generación del APK. |

## Arquitectura y estructura

El código Android se encuentra en `app/src/main/java/com/example/proyecto_apliacion/`.

| Carpeta o archivo | Responsabilidad |
|---|---|
| `MainActivity.kt` | Punto de entrada, navegación y destinos disponibles según el rol. |
| `funcionalidades/` | Pantallas Compose y ViewModels organizados por autenticación, catálogo, inventario, ventas, movimientos y perfil. |
| `data/local/` | Entidades, DAO, configuración de Room y gestión del operador local. |
| `data/remote/` | Interfaces Retrofit, interceptor de autenticación y gestión de sesión. |
| `data/repository/` | Coordinación de las operaciones de inventario, comercio y usuarios. |
| `data/dto/` | Modelos utilizados para enviar y recibir datos de las APIs. |
| `data/AppContainer.kt` | Configuración de los clientes HTTP, repositorios y base de datos. |
| `ui/theme/` | Tema visual, colores y tipografía. |
| `app/src/test/` | Pruebas unitarias que se ejecutan en la JVM. |
| `app/src/androidTest/` | Pruebas instrumentadas para emulador o dispositivo. |
| `docs/` | Documentación de SQLite y scripts de verificación. |

### Ejemplo de MVVM al guardar un producto

1. `InventarioScreen.kt` recoge el código, nombre, categoría, stock y precio.
2. `ValidacionProducto.kt` comprueba los campos y permite mostrar errores específicos.
3. `InventarioViewModel.kt` valida la operación y solicita el guardado.
4. `ProductoRepository.kt` coordina la escritura del producto y su movimiento.
5. Room actualiza la base local. La pantalla observa el nuevo estado y muestra el producto en la lista.

## Persistencia local y remota

| Datos | Almacenamiento | Ejemplo de comprobación |
|---|---|---|
| Productos, categorías, movimientos, ventas y detalles | Room/SQLite, en `kaiju_inventory.db` | Crear un producto, registrar una venta y revisar el stock después de reabrir la aplicación. |
| Fotografías de productos | Almacenamiento interno del dispositivo | Tomar una foto, guardar el producto y volver a abrir su ficha. |
| Usuarios y perfiles remotos | Oracle, a través de `api-usuario` | Editar la dirección del perfil y volver a consultarla desde la app. |
| Sesión autenticada | Preferencias cifradas del dispositivo | Usar el JWT en solicitudes protegidas después del login. |
| Operador `inventario.local` | Almacenamiento cifrado del dispositivo | Iniciar sesión con la cuenta habilitada por un administrador. |

El microservicio integrado en esta versión es **`api-usuario`**. Los productos y las ventas se almacenan en el dispositivo donde se registran.

## Endpoints utilizados

### Microservicio propio de usuarios

| Método | Ruta | Función |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Autenticar al usuario y obtener el JWT y el rol. |
| `GET` | `/api/v1/auth/me` | Consultar el perfil de la cuenta autenticada. |
| `POST` | `/api/v1/usuarios` | Registrar una cuenta de cliente. |
| `POST` | `/api/v1/usuarios/admin` | Crear un usuario con rol desde una cuenta administradora. |
| `GET` | `/api/v1/usuarios` | Listar usuarios para administración. |
| `GET` | `/api/v1/usuarios/{id}` | Consultar un usuario por identificador. |
| `GET` | `/api/v1/usuarios/email/{email}` | Buscar un usuario por correo. |
| `PUT` | `/api/v1/usuarios/{id}` | Actualizar nombre, teléfono y dirección. |
| `PATCH` | `/api/v1/usuarios/{id}/rol` | Cambiar el rol de un usuario con autorización administrativa. |
| `DELETE` | `/api/v1/usuarios/{id}` | Eliminar un usuario con autorización administrativa. |

Las solicitudes protegidas utilizan el encabezado `Authorization: Bearer <token>`. Los permisos se validan en el backend.

### API externa de divisas

La aplicación consulta `GET https://open.er-api.com/v6/latest/USD` mediante `IndicadoresApiService.kt`. La respuesta contiene la equivalencia de un dólar en otras monedas. Para mostrar un producto en dólares, la app divide su precio en CLP por la tasa `CLP` recibida.

Por ejemplo, si un producto cuesta **$10.000 CLP** y la tasa indica **$1.000 CLP por USD**, la pantalla muestra **US$10**. El precio original y el total de la venta se conservan en pesos chilenos.

## Cómo ejecutar el proyecto

### 1. Preparar Android Studio

1. Clonar el repositorio o descargar y descomprimir el proyecto.
2. Abrir Android Studio y seleccionar **File → Open**.
3. Elegir la carpeta que contiene `settings.gradle.kts`, `gradlew` y `gradlew.bat`.
4. Instalar la plataforma **Android SDK 37** desde **SDK Manager** y sincronizar Gradle.
5. Iniciar un emulador o conectar un celular con **Android API 24 o superior**. Para un celular físico, habilitar la depuración USB y autorizar el equipo.

La primera sincronización requiere conexión a Internet para descargar las dependencias.

### 2. Configurar la dirección del backend

La propiedad `KAIJU_API_URL` se lee en `app/build.gradle.kts`. `AppContainer.kt` utiliza su valor para configurar Retrofit. La URL debe incluir el protocolo y terminar en `/`.

Si el backend se ejecuta en el mismo PC que el **emulador de Android Studio**, agregar esta línea al `gradle.properties` local del usuario:

```properties
KAIJU_API_URL=http://10.0.2.2:8081/
```

| Entorno de prueba | Dirección que debe usar la app |
|---|---|
| Emulador y backend en el mismo PC | `http://10.0.2.2:8081/` |
| Celular físico y backend en el PC | `http://IP_LOCAL_DEL_PC:8081/`, con ambos dispositivos en la misma red. |
| Backend desplegado | Dirección vigente del servidor. Para usar credenciales reales en un despliegue público, configurar HTTPS. |

Después de cambiar la propiedad, sincronizar Gradle y recompilar. El backend se ejecuta desde su propio repositorio y requiere la configuración de Oracle y JWT correspondiente al entorno.

### 3. Iniciar la aplicación

Seleccionar el dispositivo en Android Studio y presionar **Run ▶**. Para comprobar la conexión con el backend, iniciar sesión con el correo de una cuenta registrada en el servidor.

Desde PowerShell también se puede compilar e instalar la versión de depuración:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

## Recorrido de comprobación

1. Iniciar sesión con una cuenta administradora del backend.
2. Entrar en **Inventario → Nuevo producto** y usar un código disponible.
3. Ingresar un nombre de menos de tres caracteres y un precio `0`. Comprobar la retroalimentación de cada campo.
4. Corregir los datos, asignar **5 unidades** a **$10.000 CLP**, tomar una foto o elegir una imagen y guardar.
5. Buscar el producto por código y cambiar la visualización entre CLP y USD.
6. Entrar en **Ventas** y registrar **2 unidades**. El total esperado es **$20.000 CLP** y deben quedar **3 unidades** en inventario.
7. Consultar **Movimientos** y comprobar que el producto y su stock se conservan al reabrir la app.
8. Entrar en **Mi perfil**, modificar la dirección, guardar y volver a abrir el perfil para comprobar la lectura desde el backend.

## Pruebas y cobertura

Las pruebas de negocio siguen la estructura **Arrange, Act, Assert**. Se utilizan DAO en memoria y respuestas HTTP controladas para comprobar el comportamiento ante operaciones exitosas, datos inválidos y fallos de conexión.

| Clase | Qué comprueba |
|---|---|
| `ReglasFormularioTest.kt` | Límites de stock y precio, categorías y validaciones del registro. |
| `InventarioVentasTest.kt` | Movimientos, filtros, ventas, cálculo de totales y descuento de stock vigente. |
| `UsuariosTest.kt` | Registro, edición y eliminación de usuarios, errores HTTP y conservación de datos ante fallos de red. |
| `SesionAdministracionTest.kt` | Inicio de sesión, roles y administración de usuarios y categorías. |
| `PerfilYRegistroTest.kt` | Validaciones y actualización del perfil confirmado por el servidor. |
| `RecuperacionLocalTest.kt` | Prueba instrumentada de habilitación del operador y recuperación con código de un solo uso. |

**Ejecutar todas las pruebas unitarias:**

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

**Ejecutar una prueba para la demostración:**

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.proyecto_apliacion.ReglasFormularioTest.limitesDeStockYPrecio"
```

**Ejecutar pruebas instrumentadas con un dispositivo conectado:**

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

**Generar el informe y comprobar el umbral de cobertura:**

```powershell
.\docs\verificar-entrega.ps1
```

**Estado de verificación:** durante la revisión se ejecutaron correctamente las tres pruebas de `ReglasFormularioTest`. La ejecución completa de Gradle quedó pendiente por la descarga de dependencias. El **80 % de cobertura** es el objetivo de la rúbrica; el resultado obtenido debe respaldarse con el informe de JaCoCo.

## Generación del APK firmado

Desde Android Studio:

1. Abrir **Build → Generate Signed App Bundle or APK**.
2. Elegir **APK**.
3. Seleccionar el archivo `.jks` privado del equipo y su alias.
4. Elegir la variante `release` y generar el APK.
5. Verificar la firma e instalar el APK en un dispositivo real antes de publicarlo.

La configuración de `app/build.gradle.kts` permite firmar desde Gradle con estas variables de entorno:

| Variable | Contenido |
|---|---|
| `KAIJU_KEYSTORE` | Ruta absoluta al archivo `.jks` privado del equipo. |
| `KAIJU_KEY_ALIAS` | Alias de la clave de firma. |
| `KAIJU_STORE_PASSWORD` | Contraseña del almacén. |
| `KAIJU_KEY_PASSWORD` | Contraseña de la clave. |

Con las variables configuradas, este comando ejecuta la verificación de cobertura, genera la variante de distribución y comprueba la firma:

```powershell
.\docs\verificar-entrega.ps1 -Firmar
```

**Ruta esperada del APK:** `app/build/outputs/apk/release/app-release.apk`. La clave de firma y sus contraseñas se conservan en un lugar privado del equipo. La publicación del APK queda pendiente hasta verificar la compilación firmada.

## Evidencia de colaboración

| Integrante | Tarea realizada | Tarjeta de Trello | Commit o pull request |
|---|---|---|---|
| Lukas Tirapegui | [Completar tarea] | [Agregar enlace] | [Agregar enlace] |
| [Nombre del integrante] | [Completar tarea] | [Agregar enlace] | [Agregar enlace] |
