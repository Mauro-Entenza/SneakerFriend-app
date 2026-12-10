# SneakerFriend · App Android

App móvil de **SneakerFriend**, la plataforma que conecta a personas que solo necesitan el zapato de un pie (izquierdo o derecho) para compartir la compra de un par del mismo modelo y talla.

Proyecto final del ciclo de **Desarrollo de Aplicaciones Multiplataforma** (Centro San Valero, curso 2026-2027).
Se conecta a la API REST del repositorio [SneakerFriend-api](https://github.com/Mauro-Entenza/SneakerFriend-api), donde también está la memoria del proyecto.

**Stack:** Kotlin 2.0 · interfaces en XML con ViewBinding · MVVM (ViewModel + LiveData + corrutinas) · Navigation Component · Retrofit + OkHttp · Coil · WorkManager · Material Design 3

Funciona a partir de **Android 8.0** (API 26).

## Funcionalidades

- Registro, inicio de sesión y perfil con pie, talla, ciudad y **foto de perfil**.
- **Mis publicaciones** con su estado y número de coincidencias, y aviso «¡Tienes pareja de par!».
- **Búsqueda** con filtros por marca, talla y pie.
- **Acuerdos**: proponer, aceptar o rechazar y marcar cada paso hasta finalizar, con historial de estados.
- **Chat** por acuerdo, pestaña Chats con contador de no leídos y **notificaciones** de mensajes nuevos.
- Tema **automático, claro u oscuro**.
- **Eliminar la cuenta** desde el perfil.

## Puesta en marcha

1. Arranca la API y su base de datos. Lo más sencillo, desde la carpeta de la API:
   `docker compose --profile completo up -d --build`
2. Abre esta carpeta en Android Studio: *File → Open*.
3. Espera a que termine el *Gradle Sync*.
4. Ejecuta la app en un **emulador** (▶).

La app llama a `http://10.0.2.2:8080/`, que desde el emulador es el `localhost` del ordenador.
Para tener datos con los que probar, ejecuta el script `scripts/datos-demo.ps1` de la API y entra con `mauro@sneakerfriend.demo` / `demo1234`.

### Probar en un móvil real

La dirección de la API se configura en `local.properties` (no se sube a git), sin tocar el código:

- **Por USB:** activa la depuración USB en el móvil, conéctalo y ejecuta
  `adb reverse tcp:8080 tcp:8080`. Después añade `api.url=http://localhost:8080/`.
  El `adb reverse` hay que repetirlo cada vez que se reconecta el móvil.
- **Por wifi:** móvil y ordenador en la misma red. Añade `api.url=http://<IP del ordenador>:8080/`
  y permite el puerto 8080 en el firewall de Windows.

Si no hay `api.url`, se usa `http://10.0.2.2:8080/` (emulador). Las conexiones HTTP sin cifrar solo se permiten en la versión de depuración (`app/src/debug`).

## Estructura (MVVM)

```
app/src/main/java/com/sneakerfriend/app/
├── MainActivity.kt         # Actividad única: barra superior, navegación y barra inferior
├── ServiceLocator.kt       # Crea las dependencias (inyección manual)
├── data/
│   ├── api/                # Retrofit: endpoints, cliente e interceptor del token
│   ├── model/              # Clases de datos (JSON de la API)
│   ├── repository/         # Acceso a la API para cada área
│   └── Resultado.kt        # Éxito / error de cada llamada
├── ui/
│   ├── auth/               # Login y registro
│   ├── perfil/             # Configurar perfil y Mi perfil
│   ├── publicaciones/      # Mis publicaciones, crear/editar y detalle con coincidencias
│   ├── buscar/             # Búsqueda con filtros
│   ├── acuerdos/           # Lista de acuerdos y detalle con sus acciones e historial
│   ├── chat/               # Pestaña Chats y chat de cada acuerdo
│   └── comun/              # Pantallas compartidas
├── notificaciones/         # Avisos de mensajes nuevos con WorkManager (sin Firebase)
└── util/                   # Sesión, formato, validación, tema y fotos
```

Flujo de datos: **Fragment** → **ViewModel** (LiveData) → **Repository** → **Retrofit** → API.

## Diseño

- Tipografías **Space Grotesk** (títulos y botones) e **Inter** (texto), en `res/font/` (Google Fonts, licencia OFL).
- Colores en `values/colors.xml` (tema claro) y `values-night/colors.xml` (tema oscuro).
- El usuario elige Automático, Claro u Oscuro en su Perfil (`util/PreferenciaTema.kt`).
- Fotos de perfil: se eligen con el selector de fotos de Android (sin permisos), se reducen a 720 px en JPG (`util/Fotos.kt`) y se muestran con **Coil**, que usa el mismo cliente HTTP con el token.

## Eliminar la cuenta

En **Perfil → Eliminar mi cuenta** se explica qué pasará y se pide la contraseña. La API cancela los acuerdos en curso, cierra las publicaciones y anonimiza los datos; después la app cierra la sesión y vuelve al login. Si hay un acuerdo con el par ya comprado, la API no lo permite y se muestra su mensaje.

## Tests unitarios (43)

En `app/src/test` (se ejecutan en el ordenador, sin emulador): clic derecho en la carpeta `test` → **Run 'Tests in ...'**, o `gradlew testDebugUnitTest`.

- **Lógica de pantalla:** `FormatoTest`, `FormatoAcuerdoTest` (textos de cada estado y avisos) y `ValidacionTest`.
- **Errores de red:** `ResultadoTest` comprueba que cualquier fallo de la API se convierte en un mensaje legible.
- **ViewModels:** `LoginViewModelTest`, `RegistroViewModelTest` y `PerfilViewModelTest` (validaciones, respuesta correcta, errores de la API y eliminar cuenta). Los repositorios se simulan con **MockK**; para ello los ViewModels reciben sus dependencias por el constructor, con valores por defecto del `ServiceLocator`.

## Autor

Mauro Entenza García
