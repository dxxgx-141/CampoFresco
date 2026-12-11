# Campo Fresco — Aplicación móvil Android

Aplicación móvil para la verdulería **Campo Fresco**. Permite a los clientes
ver las ofertas y productos con imágenes, realizar pedidos e indicar con GPS
la ubicación exacta donde retirarán su pedido.

- **Asignatura:** Taller de Nuevas Tecnologías
- **Profesor:** Pablo Calderón Cornejo
- **Fecha de entrega:** 11/12/2026

---

## 1. Análisis de requisitos y objetivos

### Objetivo general
Mejorar la relación con los clientes y ofrecer una experiencia de compra
cómoda y personalizada mediante una aplicación móvil.

### Requisitos funcionales
| ID | Requisito | Pantalla |
|----|-----------|----------|
| RF1 | Mostrar ofertas y productos agrícolas con imágenes | OfertasActivity |
| RF2 | Realizar pedidos desde la aplicación | PedidoActivity |
| RF3 | Indicar con GPS la ubicación de retiro del pedido | MapaActivity |
| RF4 | Registro e inicio de sesión seguro de clientes | LoginActivity / RegistroActivity |
| RF5 | Guardar pedidos en base de datos en la nube | Firebase Realtime Database |
| RF6 | Lectura de sensor de luz ambiental | MainActivity |

### Requisitos no funcionales
- Colores institucionales: **celeste, blanco y amarillo**.
- Mínimo SDK 24 (Android 7.0), objetivo SDK 34.
- Interfaz responsiva con ScrollView y ConstraintLayout.

### Arquitectura de Android utilizada
- **Activity:** unidad básica de pantalla (`MainActivity`, `LoginActivity`,
  `RegistroActivity`, `OfertasActivity`, `PedidoActivity`, `MapaActivity`).
- **Intents:** navegación entre pantallas y envío/recepción de información
  (coordenadas GPS de `MapaActivity` hacia `PedidoActivity` con
  `registerForActivityResult`).
- **RecyclerView + Adapter + ViewHolder:** lista eficiente de productos.
- **Fragment:** `SupportMapFragment` para el mapa de Google.

---

## 2. Elementos de la evaluación cubiertos

| Evidencia | Dónde está |
|-----------|------------|
| Creación de Activities | 6 Activities, navegación con Intents |
| Procesos | registro/login con Firebase Auth, guardado de pedidos, GPS |
| Sensores | Sensor de luz (`TYPE_LIGHT`) en `MainActivity.kt` |
| GPS y Mapas | `MapaActivity.kt` + Maps SDK + FusedLocation |
| Seguridad | Firebase Authentication, contraseñas, ProGuard, `usesCleartextTraffic=false` |
| Elementos de UI | TextViews, Buttons, EditTexts con estilos |
| Constraint / Linear / Table Layout | login, registro, inicio y pedido |
| Containers, Spinner, RecyclerView, ScrollView, CardView | `activity_pedido.xml`, `activity_ofertas.xml`, `item_producto.xml` |
| Base de datos | Firebase Realtime Database (nodo `pedidos`) |
| Módulos de UI | `themes.xml` (Theme.CampoFresco, BotonCampoFresco, BotonAmarillo) |

---

## 3. Conexión de Firebase y Google Maps

Ver el archivo **PASO_A_PASO_FIREBASE_Y_GOOGLE_MAPS.txt** (incluido en este
proyecto) con las instrucciones completas y detalladas.

---

## 4. Manejo de versiones en GIT

Historial de commits realizado durante el desarrollo:

```bash
# 1. Inicializar el repositorio
git init
git config user.name "Tu Nombre"
git config user.email "tucorreo@ejemplo.com"

# 2. Primer commit: estructura base del proyecto
git add .
git commit -m "feat: estructura inicial del proyecto Campo Fresco"

# 3. Pantalla de inicio + navegación (Activities e Intents)
git add .
git commit -m "feat: activity de inicio y navegación entre pantallas"

# 4. Login y registro con Firebase Auth (seguridad)
git add .
git commit -m "feat: autenticación con Firebase (login y registro)"

# 5. Catálogo con RecyclerView, CardView e imágenes
git add .
git commit -m "feat: catálogo de ofertas con RecyclerView y CardView"

# 6. Pedidos con Spinner, TableLayout y ScrollView + Firebase Database
git add .
git commit -m "feat: formulario de pedidos conectado a Firebase"

# 7. GPS y Google Maps para punto de retiro
git add .
git commit -m "feat: mapa GPS y selección de punto de retiro"

# 8. Sensor de luz y ajuste de brillo
git add .
git commit -m "feat: sensor de luz ambiental en pantalla principal"

# 9. Documentación final
git add .
git commit -m "docs: README y paso a paso de Firebase y Google Maps"

# Subir a GitHub (crear el repo vacío primero en github.com)
git remote add origin https://github.com/TU_USUARIO/CampoFresco.git
git branch -M main
git push -u origin main
```

Para ver el historial: `git log --oneline` y para comparar versiones:
`git diff`.

---

## 5. Estructura del proyecto

```
CampoFresco/
├── app/
│   ├── build.gradle.kts            (dependencias: Firebase, Maps, Material)
│   ├── google-services.json        (lo descargas tú de Firebase, ver paso a paso)
│   ├── proguard-rules.pro          (reglas de ofuscación)
│   └── src/main/
│       ├── AndroidManifest.xml     (permisos GPS, Activities, API Key Maps)
│       ├── java/com/campofresco/app/
│       │   ├── MainActivity.kt           (inicio + sensor de luz)
│       │   ├── LoginActivity.kt          (seguridad)
│       │   ├── RegistroActivity.kt       (seguridad)
│       │   ├── OfertasActivity.kt        (RecyclerView)
│       │   ├── PedidoActivity.kt         (Spinner/TableLayout/Firebase)
│       │   ├── MapaActivity.kt           (GPS + Google Maps)
│       │   ├── Producto.kt / Pedido.kt   (modelos de datos)
│       │   ├── ProductoAdapter.kt        (adapter del RecyclerView)
│       │   └── FirebaseHelper.kt         (Firebase opcional)
│       └── res/                        (layouts, colores, imágenes)
├── docs/
├── build.gradle.kts
├── settings.gradle.kts
└── PASO_A_PASO_FIREBASE_Y_GOOGLE_MAPS.txt
```

## 6. Paleta de colores

| Color | Hex | Uso |
|-------|-----|-----|
| Celeste | #4FC3F7 / #0288D1 | primario, botones, encabezados |
| Blanco | #FFFFFF | fondos y tarjetas |
| Amarillo | #FFD54F / #FFB300 | acentos, etiquetas de oferta, botones de acción |
