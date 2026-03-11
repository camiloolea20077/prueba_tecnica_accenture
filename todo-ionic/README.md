# TodoApp — Ionic + Angular

Aplicación móvil de gestión de tareas con categorías, filtros y Firebase Remote Config para feature flags. Construida con **Ionic 7**, **Angular 17** (standalone), **Capacitor 5** y **Firebase**.

---

## Tabla de contenidos

1. [Stack tecnológico](#stack-tecnológico)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Funcionalidades](#funcionalidades)
4. [Configurar Firebase](#configurar-firebase)
5. [Ejecución en web (desarrollo)](#ejecución-en-web-desarrollo)
6. [Compilar para Android](#compilar-para-android)
7. [Compilar para iOS](#compilar-para-ios)
8. [Ejecutar tests](#ejecutar-tests)
9. [Feature flag con Remote Config](#feature-flag-con-remote-config)
10. [Técnicas de optimización aplicadas](#técnicas-de-optimización-aplicadas)
11. [Preguntas técnicas de entrega](#preguntas-técnicas-de-entrega)

---

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Framework | Ionic 7 + Angular 17 |
| Arquitectura | Standalone Components |
| Persistencia | localStorage (StorageService tipado) |
| Nube | Firebase Remote Config |
| Build móvil | Capacitor 5 |
| Tests | Jasmine + Karma |
| Estado reactivo | RxJS BehaviorSubject + combineLatest |

---

## Estructura del proyecto

```
src/app/
├── core/
│   ├── models/           # Interfaces: Task, Category, TaskFilter
│   └── services/
│       ├── storage.service.ts        # Abstracción tipada de localStorage
│       ├── task.service.ts           # Estado reactivo de tareas (BehaviorSubject)
│       ├── category.service.ts       # CRUD de categorías con RxJS
│       └── remote-config.service.ts  # Firebase Remote Config (feature flags)
├── features/
│   ├── tasks/pages/task-list/        # Página principal de tareas
│   └── categories/pages/category-list/  # CRUD de categorías
├── app.routes.ts         # Lazy loading de páginas
└── app.config.ts         # Bootstrap standalone
```

---

## Funcionalidades

- ✅ Agregar, completar y eliminar tareas
- ✅ Crear, editar y eliminar categorías (swipe para editar/borrar)
- ✅ Asignar categoría a cada tarea
- ✅ Filtrar tareas por categoría (chips)
- ✅ Filtrar por estado: todas / pendientes / completadas
- ✅ Panel de estadísticas controlado por **feature flag** de Remote Config
- ✅ Descripción de tarea opcional (controlada también por feature flag)
- ✅ Soporte dark mode automático

---

## Configurar Firebase

1. Ve a [console.firebase.google.com](https://console.firebase.google.com/) y crea un proyecto.
2. Agrega una app web y copia la configuración de `firebaseConfig`.
3. Reemplaza los valores en `src/environments/environment.ts` y `environment.prod.ts`:

```typescript
export const environment = {
  production: false,
  firebase: {
    apiKey: 'TU_API_KEY',
    authDomain: 'TU_PROYECTO.firebaseapp.com',
    projectId: 'TU_PROYECTO_ID',
    storageBucket: 'TU_PROYECTO.appspot.com',
    messagingSenderId: 'TU_SENDER_ID',
    appId: 'TU_APP_ID'
  }
};
```

4. En la consola de Firebase, ve a **Remote Config** y crea los parámetros:

| Parámetro | Tipo | Valor por defecto |
|---|---|---|
| `showStatsPanel` | Boolean | `false` |
| `enableTaskDescription` | Boolean | `true` |
| `enableDarkModeToggle` | Boolean | `false` |

---

## Ejecución en web (desarrollo)

```bash
# Instalar dependencias
npm install

# Levantar servidor de desarrollo
npm start
# → http://localhost:4200
```

---

## Compilar para Android

### Prerequisitos

- [Android Studio](https://developer.android.com/studio) instalado
- JDK 17
- Variables de entorno: `ANDROID_HOME` y `JAVA_HOME` configuradas

### Pasos

```bash
# 1. Build del proyecto web
npm run build:prod

# 2. Sincronizar con Capacitor
npx cap sync android

# 3. Abrir en Android Studio
npx cap open android

# 4. En Android Studio:
#    Build → Build Bundle(s) / APK(s) → Build APK(s)
#    El APK queda en: android/app/build/outputs/apk/debug/app-debug.apk
```

### Correr en emulador (sin abrir Android Studio)

```bash
npx cap run android
```

---

## Compilar para iOS

### Prerequisitos

- macOS con Xcode 15+
- CocoaPods instalado: `sudo gem install cocoapods`
- Cuenta de desarrollador Apple (para dispositivos físicos)

### Pasos

```bash
# 1. Build del proyecto web
npm run build:prod

# 2. Sincronizar con Capacitor
npx cap sync ios

# 3. Abrir en Xcode
npx cap open ios

# 4. En Xcode:
#    - Seleccionar el target "App"
#    - Seleccionar simulador o dispositivo físico
#    - Product → Archive (para generar IPA)
#    - Window → Organizer → Distribute App
```

### Correr en simulador

```bash
npx cap run ios
```

---

## Ejecutar tests

```bash
# Ejecutar todos los tests unitarios
npm test

# Con reporte de cobertura
npm test -- --code-coverage
```

Los tests cubren:
- `TaskService`: CRUD, filtrado, persistencia, conteo de pendientes
- `CategoryService`: CRUD, defaults, persistencia

---

## Feature flag con Remote Config

La app usa **Firebase Remote Config** para controlar features en producción sin necesidad de publicar una nueva versión.

### Cómo funciona

1. Al iniciar la app, `RemoteConfigService.initialize()` descarga la configuración de Firebase.
2. Los flags se exponen como un observable `flags$` de tipo `FeatureFlags`.
3. Los componentes se suscriben reactivamente: cuando el flag cambia, la UI se actualiza sola.

### Demostración del flag `showStatsPanel`

**Flag desactivado (false):** La pantalla de tareas muestra solo la lista y los filtros.

**Flag activado (true):** Aparece automáticamente un panel de estadísticas con total de tareas, completadas y porcentaje de progreso.

Para probarlo:
1. Ve a Firebase Console → Remote Config
2. Cambia `showStatsPanel` a `true`
3. Publica los cambios
4. Reinicia la app — el panel aparecerá sin ningún cambio de código

---

## Técnicas de optimización aplicadas

### 1. Lazy loading de rutas
Cada página se carga solo cuando el usuario la navega. El bundle inicial es mínimo:
```typescript
loadComponent: () => import('./features/tasks/pages/task-list/task-list.page')
```

### 2. ChangeDetectionStrategy.OnPush
Todos los componentes usan `OnPush`. Angular solo re-renderiza cuando:
- Un `@Input()` cambia por referencia
- Un observable emite un nuevo valor
Esto reduce drásticamente los ciclos de detección de cambios en listas grandes.

### 3. TrackBy en ngFor
Evita que Angular destruya y recree el DOM de toda la lista al agregar/eliminar un elemento:
```typescript
readonly trackByTaskId: TrackByFunction<Task> = (_, task) => task.id;
```

### 4. combineLatest para estado derivado
El filtrado de tareas no se recalcula en un getter (que correría en cada ciclo de detección). En cambio, `filteredTasks$` es un observable derivado que solo emite cuando cambia alguna de sus fuentes:
```typescript
readonly filteredTasks$ = combineLatest([tasks$, filter$, categoryId$]).pipe(...)
```

### 5. Standalone Components
Sin NgModules innecesarios. Cada componente declara exactamente lo que importa, lo que permite un mejor tree-shaking en el build de producción.

### 6. Remote Config con caché
En producción, los valores se cachean 1 hora (`minimumFetchIntervalMillis: 3600000`). En desarrollo es 0 para iteración rápida. La app funciona sin conexión usando los defaults locales.

---

## Preguntas técnicas de entrega

### ¿Cuáles fueron los principales desafíos al implementar las nuevas funcionalidades?

El desafío más interesante fue mantener la consistencia reactiva entre tareas y categorías. Cuando se elimina una categoría, todas las tareas que la referenciaban deben actualizarse a `categoryId: null`. La solución fue coordinar los dos servicios desde el componente, aprovechando que ambos exponen `BehaviorSubject` que garantizan que el estado siempre esté en sincronía.

Otro punto fue el diseño de `filteredTasks$` con `combineLatest`: el filtro de estado, el filtro de categoría y la lista de tareas son tres fuentes independientes que deben combinarse reactivamente sin crear suscripciones manuales que puedan provocar memory leaks.

### ¿Qué técnicas de optimización de rendimiento aplicaste y por qué?

Las más impactantes fueron `ChangeDetectionStrategy.OnPush` junto con `trackBy`. En listas de cientos de tareas, sin `trackBy` Angular destruye y recrea cada elemento del DOM en cada cambio, lo que causa janks perceptibles. Con `OnPush`, el árbol de componentes solo se revisa donde hay cambios reales. Combinado con `async pipe` (que maneja la suscripción y la limpieza automáticamente), el manejo de memoria es eficiente por diseño.

El lazy loading de rutas reduce el bundle inicial, lo que impacta directamente en el tiempo de arranque de la app, especialmente en dispositivos de gama media.

### ¿Cómo aseguraste la calidad y mantenibilidad del código?

- **Separación de responsabilidades**: cada servicio tiene una sola razón para cambiar. `StorageService` solo sabe de persistencia; `TaskService` solo sabe de reglas de negocio de tareas.
- **TypeScript estricto**: el `tsconfig.json` tiene `strict: true`, lo que elimina una clase entera de bugs en tiempo de compilación.
- **Tests unitarios**: cubren todos los métodos públicos de los servicios, incluyendo casos borde como filtros combinados y eliminación de categorías con tareas asociadas.
- **Standalone + lazy loading**: la arquitectura de módulos de Angular clásica tiende a acumular dependencias cruzadas con el tiempo. Los standalone components son explícitos sobre sus dependencias.
