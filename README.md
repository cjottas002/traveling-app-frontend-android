# TravelingApp - Android

Aplicacion nativa Android para la gestion de viajes: busqueda y reserva de hoteles, alquiler de coches, gestion de transportes y catalogo de destinos. Soporta sesion con roles (administrador / cliente) y modo offline con sincronizacion en background.

## Stack tecnologico

| Tecnologia | Version | Uso |
|---|---|---|
| Kotlin | 2.4.21 | Lenguaje principal (100%) |
| Jetpack Compose (BOM) | 2026.12.00 | UI declarativa |
| Material 3 | via BOM | Sistema de diseño (envuelto en wrappers `Travel*`) |
| Navigation Compose | 2.10.2 | Navegacion entre pantallas con rutas tipadas (kotlinx-serialization) |
| Hilt | 2.61 | Inyeccion de dependencias |
| Hilt Work | 1.4.0 | Workers inyectables con Hilt |
| KSP | 2.3.16 | Procesador de anotaciones (Hilt, Room) |
| Room | 2.8.5 | Cache offline y outbox de operaciones pendientes |
| WorkManager | 2.12.0 | Sincronizacion offline -> online en background |
| Retrofit | 3.0.0 | Cliente HTTP contra la API y mocks |
| Gson Converter | 3.0.0 | Serializacion JSON para Retrofit |
| OkHttp MockWebServer | 5.5.1 | Tests de capa de red |
| DataStore Preferences | 1.3.0 | Estado de onboarding y token de sesion |
| Coil | 3.7.0 | Carga de imagenes |
| Material Icons Extended | 1.7.8 | Iconografia |
| MockK | 1.14.13 | Mocks en unit tests |
| JaCoCo | 0.8.16 | Cobertura de tests |
| SonarQube | 7.6.0 | Analisis estatico y calidad |
| Gradle AGP | 9.5.3 | Build system |

Arquitectura: **un unico modulo `:app` organizado por capas** (`data`, `di`, `domain` y `ui`), con MVVM, casos de uso y una carpeta por pantalla.

## Estructura del proyecto

```
app/src/main/java/org/example/travelingapp/
├── MainActivity.kt, TravelingApp.kt
├── data/
│   ├── local/            # Room (AppDatabase, daos, entities, DatabaseSeeder, migraciones), DataStore y PasswordHasher
│   ├── mapper/           # Conversion entre DTOs, entidades de Room y entidades de dominio
│   ├── remote/
│   │   ├── api/          # Interfaces de Retrofit
│   │   ├── dto/          # Peticiones y respuestas, agrupadas por funcionalidad
│   │   └── network/      # AndroidNetworkChecker, TokenInterceptor y TokenAuthenticator
│   ├── repository/       # Implementaciones de los repositorios
│   └── sync/             # SyncManager y SyncWorker (outbox)
├── di/                   # NetworkModule, DatabaseModule, RepositoryModule
├── domain/
│   ├── entities/
│   ├── exceptions/
│   ├── repositories/     # Contratos
│   └── usecases/
└── ui/
    ├── components/       # Wrappers reutilizables
    ├── model/            # UiMessage
    ├── navigation/       # Route, TravelingNavHost, AppStateViewModel
    ├── screens/          # Una carpeta por pantalla
    ├── testtags/
    └── theme/
```

Los recursos y las traducciones estan en `app/src/main/res`, y los tests replican estas rutas en `app/src/test` y `app/src/androidTest`.

### Reglas de dependencia

Al haber un solo modulo, Gradle no impide saltarse estas reglas: hay que respetarlas al escribir y revisar el codigo.

- `domain` no depende de `data`, `ui`, Android, Retrofit ni Gson.
- `data` implementa los contratos de `domain/repositories`. Los DTOs y las entidades de Room no salen de `data`.
- `ui` usa casos de uso y contratos de `domain`, nunca clases de `data`.
- `di` conecta los contratos con sus implementaciones.

### Estructura de una pantalla

- `XxxScreen`: obtiene el ViewModel, atiende los eventos y delega el dibujo en un `XxxContent` sin estado, que es el que se previsualiza.
- `XxxViewModel`: expone `state: StateFlow<XxxUiState>` y, si hace falta, `events: SharedFlow<XxxUiEvent>`.
- `XxxUiState`: estado inmutable con sus valores derivados.
- `XxxUiEvent`: avisos de un solo uso, como navegar o mostrar un error.

Las pantallas reciben la navegacion como funciones; solo `TravelingNavHost` conoce el `NavController`.

### Flujo de datos

```
Screen -> ViewModel -> UseCase -> Repository (domain) -> implementacion (data) -> Api (Retrofit) | DAO (Room)
                                                                              \
                                                                               -> SyncManager + WorkManager (outbox)
```

## Componentes UI propios

En `app/src/main/java/.../ui/components/` viven los wrappers que las pantallas deben consumir en lugar de Material 3 directamente:

- Botones: `TravelPrimaryButton`, `TravelSecondaryButton`, `TravelTextButton`, `TravelLinkButton`, `TravelIconButton`, `TravelFab`
- Texto y entradas: `TravelText`, `TravelTextField`, `TravelDropdown`, `TravelCheckbox`, `TravelFilterChip`
- Estructura: `TravelScaffold`, `TravelToolBar`, `TravelBottomBar`, `TravelHairlineRow`, `TravelVerticalSpacer`
- Contenido: `TravelEditorialBlock`, `TravelBrandMark`, `TravelPagerIndicator`
- Destinos: `DestinationForm`, comun a la creacion y la edicion, y `DestinationImage`
- Estado y avisos: `TravelLoader`, `TravelEmptyState`, `TravelInlineBanner`, `TravelDialog`

Cada wrapper consume tokens centralizados de `ui/theme/Dimens.kt` (espaciado, radios, tamaños) y la paleta de `ui/theme/Color.kt`. La regla es: **si necesitas un componente nuevo, primero se crea el wrapper con su `@Preview` y despues se usa en la pantalla**.

> Estado actual: algunas pantallas todavia usan directamente `Text`, `Icon`, `Surface` y `PullToRefreshBox` de Material 3.

## Modo offline y sincronizacion

El proyecto implementa un **Outbox Pattern** para garantizar que las operaciones del usuario no se pierdan sin conexion:

1. `OfflineFirstDestinationRepository` escribe primero en la base de datos local (Room).
2. Cada cambio se guarda ademas como `PendingOperationEntity` en la cola de outbox, haya o no conexion.
3. `SyncManager` programa un `SyncWorker` (WorkManager) con restriccion de red.
4. Con conexion, el worker envia la cola a la API en orden. Reintenta los errores temporales y descarta lo que la API nunca aceptaria.

La pantalla de perfil muestra los cambios pendientes y, mediante `NetworkChecker`, si hay conexion.

## Autenticacion y roles

- Login y registro contra la API via `AccountApi`.
- Token persistido en DataStore (`SessionDataStore`).
- Roles: `Admin`, que puede crear, editar y borrar destinos, y `Customer`, que solo los consulta.
- `TokenInterceptor` añade el token a las peticiones que lo necesitan.
- El token caducado se renueva solo (`TokenAuthenticator`), con las credenciales del ultimo login, que se guardan unicamente en memoria.
- Cerrar sesion, desde el perfil, borra el token y esas credenciales. Los cambios pendientes siguen en cola.
- `PasswordHasher` (`data/local`) guarda el hash de la password para poder entrar sin conexion.

## Navegacion

`Route.kt` define las rutas como `sealed interface Route` con `@Serializable` (kotlinx-serialization), de forma que Navigation Compose las consume tipadas:

```
Splash -> Onboarding -> Login | Register | ForgotPassword -> Home -> { RentCar, DestinationDetail(id), CreateDestination }
```

Un unico `NavHost` vive en `ui/navigation/TravelingNavigation.kt`.

## Calidad

```bash
./gradlew qualityCheck                # lint + unit tests + cobertura + verificacion de threshold
./gradlew :app:jacocoTestReport       # informe HTML/XML de cobertura
./gradlew :app:jacocoTestCoverageVerification
./gradlew sonar                       # analisis SonarQube (requiere SONAR_HOST_URL, SONAR_TOKEN)
```

El umbral minimo de cobertura de linea esta en `gradle.properties` bajo `quality.minLineCoverage` (0.90). La regla rompe el build si no se cumple.

Las exclusiones de cobertura (UI, Hilt generado, datastore, DAOs, etc.) estan documentadas en `app/build.gradle.kts` -> `jacocoExclusions`.

## Testing

| Capa | Donde | Herramientas |
|---|---|---|
| Unit | `app/src/test` | JUnit 4, MockK, kotlinx-coroutines-test |
| Red | `app/src/test/.../data/remote/api` | OkHttp MockWebServer |
| Integracion | `app/src/androidTest` | AndroidX Test, Room in-memory |
| UI | `app/src/androidTest` | Compose UI Test (`ui-test-junit4`) |

Estructura de tests siempre con patron **AAA** (Arrange / Act / Assert) en bloques visualmente separados.

## Requisitos

- Una version de Android Studio compatible con **AGP 9.5**.
- JDK **21** para Gradle, que lo descarga si no esta instalado. El codigo se compila para Java 11.
- Android SDK **37.2** instalado.
- Dispositivo fisico o emulador con **API 29+** (Android 10).
- API accesible. Las URLs se separan por tipo de build:

`debug` lee las URLs locales desde `local.properties`, que no se versiona:

```properties
traveling.debug.backend.baseUrl=http://192.168.1.66:5090/
traveling.debug.mock.baseUrl=https://01394d44-8918-4a1d-8059-629c50c25e87.mock.pstmn.io/
```

`release` lee las URLs versionadas desde `gradle.properties`:

```properties
traveling.release.backend.baseUrl=http://192.168.1.66:5090/
traveling.release.mock.baseUrl=https://01394d44-8918-4a1d-8059-629c50c25e87.mock.pstmn.io/
```

Si no defines `traveling.debug.backend.baseUrl`, Gradle usa `http://10.0.2.2:5090/`, que apunta al host desde un emulador Android.

## Compilar y ejecutar

```bash
./gradlew assembleDebug          # APK debug (con suffix .dev)
./gradlew installDebug           # instala en el dispositivo conectado
./gradlew :app:assembleRelease   # APK release
```

Tambien se puede ejecutar directamente desde Android Studio con el run config `app`.

### Build types

| Tipo | applicationId | versionName |
|---|---|---|
| `debug` | `org.example.travelingapp.dev` | `1.0-dev` |
| `release` | `org.example.travelingapp` | `1.0` |

Esto permite tener instaladas a la vez la app de desarrollo y la de produccion en el mismo dispositivo.

## Internacionalizacion

| Idioma | Recurso |
|---|---|
| Ingles (por defecto) | `app/src/main/res/values/strings.xml` |
| Español | `app/src/main/res/values-es/strings.xml` |

Todos los textos estan en un `strings.xml` por idioma. El idioma se selecciona desde los ajustes del sistema operativo.

## Permisos declarados

- `INTERNET` y `ACCESS_NETWORK_STATE`, para llamar a la API y saber si hay conexion.

## Autor

Jose Luis Ortega.
