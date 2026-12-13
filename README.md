# DogApp — Agenda de Citas para Mascotas (Entrega 2)

Aplicación móvil nativa Android para la gestión de citas veterinarias, desarrollada para el **Miniproyecto 2 (Sprint 1, Versión 2.0)** de la asignatura *Desarrollo de Aplicaciones para Dispositivos Móviles* — Universidad del Valle (Escuela de Ingeniería de Sistemas y Computación, Sede Cali).

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/status-En%20Migraci%C3%B3n-orange.svg)]()
[![Platform](https://img.shields.io/badge/platform-Android%20(minSdk%2024%20%7C%20targetSdk%2037)-green.svg)]()
[![Entrega](https://img.shields.io/badge/entrega-2%20(Miniproyecto%202)-purple.svg)]()

---

## Contexto de esta entrega

Este repositorio es la **Entrega 2** de DogApp. Parte del proyecto original de la **Entrega 1** ([github.com/Ckancord33/equipoSiete](https://github.com/Ckancord33/equipoSiete)), pero **por solicitud del profesor** se creó desde cero:

- **Repositorio nuevo** (historial de commits desde 0).
- **Jira nuevo:** proyecto `KAN` ([Tablero Jira — DogApp 2](https://dog-app-2.atlassian.net/jira/software/projects/KAN/list)).
- **Rúbrica nueva:** la definida en [`docs/HU_miniproyectoDogApp_Pro2.pdf`](docs/HU_miniproyectoDogApp_Pro2.pdf) (*DogApp Evoluciona*), que reemplaza a [`docs/HU_miniproyectoDogApp_Pro1.pdf`](docs/HU_miniproyectoDogApp_Pro1.pdf).

El proyecto se adapta lo necesario para cumplir la nueva rúbrica, usando **Firebase** (Authentication + Firestore) y **Dagger Hilt**, sin dejar código viejo sin uso (Criterio General del PDF).

> **Estado actual:** Hilt ya está aplicado (incluyendo `FirebaseAuth` y `FirebaseFirestore`), el splash (`HU 0.1`) está hecho (animación Lottie, 5 segundos), el Login y Registro (`HU 1.0`) funciona con Firebase Authentication (`LoginFragment` → `LoginViewModel` → `AuthRepository`), y la creación (`HU 3.0`), el detalle/eliminación (`HU 4.0`) y la edición de citas (`HU 5.0`) ya operan contra **Cloud Firestore** (colección `appointments`). Tanto `LoginViewModel` (`LoginViewModelTest`, 100 %) como `AppointmentViewModel` (`AppointmentViewModelTest`, 100 %) cuentan con pruebas unitarias en **JUnit + Mockito**. Siguen pendientes la migración a Firestore del listado en Home (`HU 2.0`, para luego eliminar Room por completo) y las reglas de seguridad de Firestore. Las secciones marcadas como *actual* describen lo heredado de la Entrega 1 que aún está en el código.

---

## Descripción

**DogApp** permite al administrador de una veterinaria registrarse e iniciar sesión (Firebase Authentication) y gestionar el ciclo completo de citas de pacientes caninos (listar, crear, consultar detalle, editar y eliminar), persistiendo la información en **Cloud Firestore** y enriqueciendo los datos e imágenes de razas mediante el consumo de la API REST pública **Dog CEO**.

---

## Cambios respecto a la Entrega 1

| Aspecto | Entrega 1 | Entrega 2 (objetivo) |
|---|---|---|
| Acceso | Huella dactilar (`BiometricPrompt`) | Login y Registro con **Email + Password** (Firebase Authentication) |
| Persistencia de citas | Room (SQLite) local | **Cloud Firestore** |
| Inyección de dependencias | Manual (Repository crea Dao/ApiService) | **Dagger Hilt** (ya aplicado en ViewModels, Repositories y `di/Module.kt`) |
| Pantalla inicial | Login | **Splash** de 5 segundos (`HU 0.1`) y luego Login y Registro |
| Pruebas | — | **JUnit + Mockito** (mínimo 50 % de los métodos de cada ViewModel) |
| Código obsoleto | — | Se elimina todo lo que quede sin uso (Room, biometría, etc.) |

---

## Arquitectura y Flujo

La aplicación sigue una arquitectura **MVVM con patrón Repository**, interfaz **Single-Activity + Fragments + Jetpack Navigation** y dependencias provistas por **Dagger Hilt**.

```text
[ UI: Activity + Fragments (Navigation) ]
                  ↓
         [ ViewModels (MVVM) ]   ← dependencias inyectadas con Hilt
                  ↓
            [ Repository ]
        ↙         ↓         ↘
[ Firebase Auth ] [ Firestore ] [ Retrofit (Dog CEO API) ]
(Login/Registro)  (Citas)       (Lista de razas e imágenes)
```

### Decisiones técnicas clave (según la rúbrica de la Entrega 2)

| Capa / Aspecto | Tecnología / Patrón | Uso en DogApp |
|---|---|---|
| Arquitectura | MVVM + Repository | Separación de UI, estado y fuentes de datos |
| Inyección de dependencias | Dagger Hilt | Provee Repositories, Firebase y Retrofit a los ViewModels |
| Navegación | `Fragment` + Jetpack Navigation | Flujo entre Splash, Login y Registro, Home, Nueva Cita, Detalle y Editar |
| Autenticación | Firebase Authentication (Email/Password) | Login y Registro en `HU 1.0` |
| Persistencia | Cloud Firestore | CRUD de citas (`HU 2.0` a `HU 5.0`) |
| Red / API REST | Retrofit (`dog.ceo`) | Autocompletado de razas e imagen aleatoria por raza |
| Pruebas unitarias | JUnit + Mockito | Mínimo 50 % de los métodos de cada ViewModel |
| Animaciones / UI | Material Components | Splash animado, tarjetas e inputs con foco |

---

## Historias de Usuario (Entrega 2)

Fuente: [`docs/HU_miniproyectoDogApp_Pro2.pdf`](docs/HU_miniproyectoDogApp_Pro2.pdf). No todas las historias cambiaron respecto a la Entrega 1.

| ID | Historia de Usuario | Actor | Resumen de criterios clave |
|---|---|---|---|
| **HU 0.1** | **Ventana Splash** *(nueva)* | Aplicación | Fondo azul oscuro sin toolbar, ícono animado centrado y texto blanco `DogApp` debajo. Se muestra 5 segundos y luego va a `HU 1.0`. Desde Login y Registro, el botón atrás sale al escritorio (no regresa al splash). |
| **HU 1.0** | **Ventana Login y Registro** *(modificada)* | Aplicación | Fondo gris oscuro sin toolbar, cabeza de perro arriba a la derecha, título `DogApp` (fuente externa), campo `Email` (máx. `40` chars) y `Password` (solo números, máx. `6`), botón `Login` y botón `Regístrate`, ambos inactivos hasta llenar los dos campos. Valida con **Firebase Authentication**: login exitoso → `HU 2.0`; fallido → Toast `Login incorrecto`; registro duplicado → Toast `Error en el registro`; registro exitoso → `HU 2.0`. Ícono personalizado `dogApp`. |
| **HU 2.0** | **Home Administrador de Citas** *(modificada)* | Administrador | Fondo blanco con header gris oscuro curvado, lista de tarjetas (imagen circular de la raza, nombre, síntoma y turno), FAB rosado (`#F05861`) hacia `HU 3.0`, clic en ítem hacia `HU 4.0`. Botón atrás sale al escritorio. **La lista se obtiene de Firestore.** |
| **HU 3.0** | **Ventana Nueva Cita** *(modificada)* | Administrador | Toolbar curvada con retroceso a `HU 2.0`. Campos validados: Mascota (`15` chars), Raza (`AutoCompleteTextView` desde 2 letras vía `breeds/list/all`), Propietario (`30` chars), Teléfono (`10` dígitos) y spinner de Síntomas quemados. Sin síntoma: Toast `Selecciona un síntoma`. **Guarda en Firestore** + imagen aleatoria por raza (`breeds/image/random`) y navega a `HU 2.0`. |
| **HU 4.0** | **Ventana Detalle de la Cita** *(modificada)* | Administrador | Toolbar con nombre de mascota y retorno a `HU 2.0`. Tarjeta superior con imagen superpuesta sobre tarjeta inferior con turno, raza, síntoma, propietario y teléfono. Botón eliminar (rosado, izquierda): **elimina de Firestore de inmediato** (sin diálogo de confirmación obligatorio) y vuelve a `HU 2.0`. Botón editar (azul oscuro, derecha → `HU 5.0`). **Los datos vienen de Firestore.** |
| **HU 5.0** | **Ventana Editar Cita** *(modificada)* | Administrador | Precarga datos desde `HU 4.0`. Mismas validaciones y autocompletado de raza que `HU 3.0`. **Modifica la cita en Firestore**, actualiza la imagen según la nueva raza y vuelve a `HU 2.0`. |

**Criterio General:** al modificarse varias funcionalidades, el código que quede sin funcionamiento **debe eliminarse** del proyecto por buenas prácticas.

### Endpoints externos (Dog CEO API)

- **Listado de razas:** `GET https://dog.ceo/api/breeds/list/all`
- **Imagen por raza / aleatoria:** `GET https://dog.ceo/api/breeds/image/random` (y endpoint por raza seleccionada)

### Modelo de datos

**Objetivo (Firestore):** las citas viven en Cloud Firestore dentro de la colección `appointments`, con ID de documento igual al turno incremental (`"1"`, `"2"`, `"3"`, ...) y los mismos campos de la Entrega 1 (`HU 3.0`, `HU 4.0` y `HU 5.0` ya usan esta colección).

| Campo | Tipo | Restricción | Origen (HU) |
|---|---|---|---|
| `petName` | `String` | Obligatorio, máx. 15 caracteres | `HU 3.0` criterio 2 |
| `breed` | `String` | Obligatorio | `HU 3.0` criterio 3 |
| `ownerName` | `String` | Obligatorio, máx. 30 caracteres | `HU 3.0` criterio 4 |
| `phone` | `String` | Obligatorio, solo dígitos, máx. 10 | `HU 3.0` criterio 5 |
| `symptom` | `String` | Obligatorio, valor de la lista de síntomas | `HU 3.0` criterio 6 |
| `imageUrl` | `String` | Obligatorio | Imagen de la raza para `HU 2.0` y `HU 4.0` |

> Los límites de longitud y el formato numérico se validan en la UI. `phone` se guarda como texto para conservar ceros iniciales.

**Actual (heredado de la Entrega 1):** base local Room `app_data.db` con la tabla `Appointment`. Se elimina al completar la migración a Firestore.

---

## Rúbrica de evaluación (Miniproyecto 2)

| RA | % | Ítems a calificar |
|---|---|---|
| **RA-1** Aplicaciones nativas aprovechando la plataforma | 60 | Arquitectura MVVM (con Repository) · Dagger Hilt · Funcionamiento según las HU · Firestore · Firebase Authentication · Pruebas unitarias con JUnit y Mockito (mínimo 50 % de los métodos de cada ViewModel) |
| **RA-2** Diseño de Experiencia e Interacción | 20 | Interfaz como se indica en las HU |
| **RA-3** Gestión de proyectos y control de versiones | 20 | Tareas (criterios) de las HU en Jira (`Por hacer`, `En curso`, `Hecho`) · GitHub con evidencia de trabajo en equipo durante el sprint |

- **Calificación individual:** de 0 a 1 según participación; nota definitiva = nota del equipo × nota individual.
- **Sprint 1 (Miniproyecto 2):** inicia el **1 de diciembre de 2026, 6:00 pm** y termina el **15 de diciembre de 2026, 6:00 pm**.
- **Entrega:** un solo integrante sube el PDF al campus (nombres, enlace al repositorio y al Jira). Sin commits después de la fecha y hora de entrega (penalización de 0.2). Sustentación con todos los integrantes y cámara encendida.

---

## Stack y Versiones del Proyecto

### Entorno y Build (configuración actual en el repositorio)

| Herramienta / SDK | Versión | Origen |
|---|---|---|
| Gradle | `9.9.2` | `gradle-wrapper.properties` |
| Android Gradle Plugin (AGP) | `9.3.0` | `gradle/libs.versions.toml` |
| Java Compatibility | `11` | `app/build.gradle.kts` |
| `compileSdk` / `targetSdk` | `37` | `app/build.gradle.kts` |
| `minSdk` | `24` (Android 7.0) | `app/build.gradle.kts` |
| App Version | `1.0` (`versionCode = 1`) | `app/build.gradle.kts` |
| Data Binding | Habilitado (`dataBinding = true`) | `app/build.gradle.kts` |
| KSP (Kotlin Symbol Processing) | `2.3.14` | `gradle/libs.versions.toml` (compilador de Room) |

### Dependencias configuradas actualmente (`libs.versions.toml`, heredadas de la Entrega 1)

| Librería | Versión | Uso / Estado en la Entrega 2 |
|---|---|---|
| `androidx.core:core-ktx` | `1.19.1` | Extensiones Kotlin para Android — se mantiene |
| `androidx.appcompat:appcompat` | `1.8.0` | Compatibilidad de componentes UI — se mantiene |
| `com.google.android.material:material` | `1.14.0` | Material Design — se mantiene |
| `androidx.activity:activity-ktx` | `1.13.0` | Edge-to-Edge y Activities en Kotlin — se mantiene |
| `androidx.constraintlayout:constraintlayout` | `2.2.2` | Layouts responsivos — se mantiene |
| `androidx.room:room-runtime` / `room-ktx` / `room-compiler` (KSP) | `2.8.5` | Base de datos local — **se elimina** (reemplazada por Firestore) |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | `1.11.0` | Corrutinas en el Repository — se mantiene |
| `androidx.navigation:navigation-fragment-ktx` / `navigation-ui-ktx` | `2.10.2` | Navigation Component (`nav_graph.xml`) — se mantiene |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` / `lifecycle-livedata-ktx` | `2.11.1` | ViewModels y `LiveData` — se mantiene |
| `androidx.fragment:fragment-ktx` | `1.9.1` | Extensiones para Fragments (`by viewModels()`) — se mantiene |
| `com.github.bumptech.glide:glide` | `5.0.9` | Carga de la imagen circular de la mascota (5.0.10 requiere kotlin-stdlib 2.4, incompatible con el compilador Kotlin 2.2 que trae AGP) — se mantiene |
| `com.squareup.retrofit2:retrofit` / `converter-gson` | `2.9.0` | Consumo de la API Dog CEO — se mantiene |
| `com.airbnb.android:lottie` | `6.7.1` | Animación del perro en el splash (`HU 0.1`), en `res/raw/` |
| `junit:junit` | `4.13.2` | Pruebas unitarias locales — se mantiene |
| `org.mockito:mockito-core` | `5.14.2` | Mocks para pruebas unitarias de los ViewModels — incorporado |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | `1.11.0` | Ejecución controlada de corrutinas en tests — incorporado |
| `androidx.arch.core:core-testing` | `2.2.0` | `InstantTaskExecutorRule` para probar `LiveData` — incorporado |
| `androidx.test.ext:junit` | `1.3.0` | Extensiones JUnit para instrumentación — se mantiene |
| `androidx.test.espresso:espresso-core` | `3.7.0` | Pruebas de UI — se mantiene |

### Firebase (ya incorporado en el build)

| Librería / Plugin | Versión | Uso |
|---|---|---|
| `com.google.firebase:firebase-bom` | `34.19.0` | Fija las versiones de las librerías de Firebase. Las versiones 35.x traen `firebase-auth` 25 (Kotlin 2.4), incompatible con el compilador Kotlin 2.2 de AGP 9.3.0 |
| `com.google.firebase:firebase-auth` | (BoM) | Login y Registro con Email y Password (`HU 1.0`) |
| `com.google.firebase:firebase-firestore` | (BoM) | Persistencia de las citas (`HU 2.0` a `HU 5.0`) |
| `com.google.gms.google-services` (plugin) | `4.6.0` | Lee `app/google-services.json` |

El archivo `app/google-services.json` ya está agregado al proyecto. `FirebaseAuth` y `FirebaseFirestore` se proveen con Hilt en `di/Module.kt`: `FirebaseAuth` lo usa `AuthRepository` (`HU 1.0`, login y registro con listeners `addOnCompleteListener`) y `FirebaseFirestore` lo usa `AppointmentRepository` en `HU 3.0` (`saveAppointment`), `HU 4.0` (`getAppointmentById`, `deleteAppointment`) y `HU 5.0` (`updateAppointment`); solo falta migrar `HU 2.0` (`getListAppointment`).

### Dagger Hilt (ya incorporado en el build)

| Librería / Plugin | Versión | Uso |
|---|---|---|
| `com.google.dagger:hilt-android` | `2.61` | Inyección de dependencias |
| `com.google.dagger:hilt-android-compiler` (KSP) | `2.61` | Generación de código de Hilt |
| `com.google.dagger.hilt.android` (plugin) | `2.61` | Plugin de Gradle de Hilt |

Se aplica con `DogApp` (`@HiltAndroidApp`), `@AndroidEntryPoint` en `MainActivity` y los Fragments, `@HiltViewModel` en los ViewModels y el módulo `di/Module.kt`.

### Pruebas unitarias (ya incorporadas en el build)

| Librería | Versión | Uso |
|---|---|---|
| `org.mockito:mockito-core` | `5.14.2` | Mocks de los Repositories en las pruebas de los ViewModels (incluye el *mock maker* inline, necesario para clases finales de Kotlin) |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | `1.11.0` | Ejecución controlada de corrutinas en pruebas de `AppointmentViewModel` |
| `androidx.arch.core:core-testing` | `2.2.0` | `InstantTaskExecutorRule` para que `LiveData` funcione en pruebas locales |

- `LoginViewModelTest` (en `app/src/test/`): cubre `loginUser` y `registerUser` (100 % de los métodos de `LoginViewModel`).
- `AppointmentViewModelTest` (en `app/src/test/`): cubre `saveAppointment`, `clearSaveAppointmentState`, `getListAppointment`, `getAppointmentById`, `deleteAppointment`, `clearDeleteAppointmentState`, `updateAppointment`, `clearUpdateAppointmentState` y `getBreeds` (100 % de los métodos de `AppointmentViewModel`).

---

## Requisitos previos e Inicio rápido

- **Android Studio** actualizado (compatible con AGP `9.3.0` y Gradle `9.9.2`)
- **JDK 11+**
- Dispositivo físico o emulador Android con **API 24+**
- Proyecto de **Firebase** configurado (ver [Configuración de Firebase](#configuración-de-firebase)); el `google-services.json` ya está en `app/`

### Configuración de Firebase

La app necesita un proyecto de Firebase propio. Si se usa uno distinto al actual (por ejemplo, otra cuenta):

1. Registrar una app Android con el nombre de paquete **`com.example.dogapp`** (debe coincidir con el `applicationId`; si no, el build falla con `No matching client found for package name`).
2. En **Authentication → Sign-in method**, habilitar **Correo electrónico/contraseña**. Firebase exige contraseñas de al menos 6 caracteres y el campo `Password` admite máximo 6 dígitos, así que para registrarse la contraseña debe tener **exactamente 6 dígitos**; con menos, la app muestra `Error en el registro`.
3. En **Firestore Database**, crear la base de datos y publicar las reglas de seguridad. Durante el desarrollo se usa el modo de prueba; antes de la sustentación deben exigir sesión iniciada (`request.auth != null`).
4. Descargar `google-services.json` y reemplazar el de `app/`. Luego sincronizar Gradle (y *Clean Project*).

### 1. Clonar el repositorio

```bash
git clone https://github.com/Ckancord33/equipoSiete-2.git
cd equipoSiete-2
```

### 2. Abrir y compilar el proyecto

1. Abrir la carpeta del proyecto en **Android Studio** y esperar la sincronización de Gradle.
2. También es posible compilar desde terminal:

```bash
./gradlew assembleDebug
```

En Windows (PowerShell):

```powershell
.\gradlew.bat assembleDebug
```

### 3. Ejecutar pruebas

```powershell
.\gradlew.bat test
```

---

## Estructura del repositorio (actual)

```text
equipoSiete-2/
├── app/
│   ├── build.gradle.kts              # Configuración del módulo Android, dependencias y Data Binding
│   ├── src/test/                     # Pruebas unitarias JUnit + Mockito (`viewmodel/LoginViewModelTest`, `viewmodel/AppointmentViewModelTest`)
│   └── src/main/
│       ├── AndroidManifest.xml       # Manifiesto de la aplicación
│       ├── java/com/example/dogapp/  # Código fuente Kotlin (arquitectura MVVM)
│       │   ├── DogApp.kt             # Application con `@HiltAndroidApp`
│       │   ├── data/                 # Room DAO y Database (se elimina al migrar a Firestore)
│       │   ├── di/                   # Módulo de Hilt (`Module`: Retrofit, `ApiService`, `FirebaseAuth`, `FirebaseFirestore`, Room temporal)
│       │   ├── model/                # Modelos y entidades (`Appointment`, `BreedsResponse`, `DogImageResponse`)
│       │   ├── repository/           # Repositorios de datos (`AppointmentRepository`, `AuthRepository`)
│       │   ├── utils/                # Utilidades y constantes (`Constants`)
│       │   ├── view/                 # Capa de interfaz de usuario
│       │   │   ├── adapter/          # Adaptadores de RecyclerView (`AppointmentAdapter`)
│       │   │   ├── fragment/         # Fragments de navegación (`SplashFragment`, `LoginFragment`, `HomeFragment`, `NewAppointmentFragment`, `DetailFragment`, `EditAppointmentFragment`)
│       │   │   ├── viewholder/       # ViewHolders de RecyclerView (`AppointmentViewHolder`)
│       │   │   └── MainActivity.kt   # Activity principal (aloja el NavHostFragment)
│       │   ├── viewmodel/            # ViewModels (MVVM, `AppointmentViewModel`, `LoginViewModel`)
│       │   └── webservice/           # Interfaz Retrofit (`ApiService`)
│       └── res/                      # Recursos (layouts, drawables, color, font, mipmaps, navigation, raw, values, xml)
│           ├── color/                # Selectores de color por estado (bordes de inputs y textos del login)
│           ├── font/                 # Fuentes tipográficas externas (`lilita_one_regular.ttf`)
│           ├── layout/               # Layouts XML con Data Binding
│           ├── navigation/           # nav_graph.xml (grafo de navegación)
│           └── raw/                  # Animaciones JSON
├── docs/                             # Material del curso y PDFs de las historias de usuario (Entrega 1 y 2)
├── gradle/
│   ├── libs.versions.toml            # Catálogo centralizado de versiones
│   └── wrapper/                      # Gradle Wrapper (9.9.2)
├── AGENTS.md                         # Reglas, contexto de la Entrega 2 y convenciones del proyecto (para IAs)
├── COLOR_PALETTE.md                  # Paleta de colores oficial y uso por HU
├── COURSE_STYLE_GUIDE.md             # Temas vistos en clase y estilo de código del profesor (guía para IAs)
├── build.gradle.kts                  # Configuración raíz de Gradle
├── settings.gradle.kts               # Declaración de módulos (:app)
├── LICENSE                           # Licencia MIT
└── README.md                         # Documentación principal
```

> La estructura se actualizará conforme avance la migración (por ejemplo, paquete `di/` de Hilt y eliminación de `data/`).

---

## Enlaces del proyecto

- **Repositorio de la Entrega 2:** [github.com/Ckancord33/equipoSiete-2](https://github.com/Ckancord33/equipoSiete-2)
- **Repositorio original (Entrega 1):** [github.com/Ckancord33/equipoSiete](https://github.com/Ckancord33/equipoSiete)
- **Tablero Jira (Entrega 2):** [Jira — DogApp 2 (proyecto KAN)](https://dog-app-2.atlassian.net/jira/software/projects/KAN/list)
- **Rúbrica e historias de usuario:** [`docs/HU_miniproyectoDogApp_Pro2.pdf`](docs/HU_miniproyectoDogApp_Pro2.pdf)
- **Docente:** Ing. Walter Medina

---

## Integrantes

Desarrollado para el curso de *Desarrollo de Aplicaciones para Dispositivos Móviles* — Universidad del Valle:

| Integrante | Código | GitHub |
|---|---|---|
| Nicolás Córdoba | `2343576` | [@Ckancord33](https://github.com/Ckancord33) |
| Daniel Andrade Reyes | `2343792` | [@Danicol1200](https://github.com/Danicol1200) |
| Juan Sebastián Sierra Cruz | `2343656` | [@Sebastian6174](https://github.com/Sebastian6174) |
| Samuel Arenas | `2341928` | [@samuelarenas2005](https://github.com/samuelarenas2005) |

---

## Licencia

MIT — ver [`LICENSE`](LICENSE).
