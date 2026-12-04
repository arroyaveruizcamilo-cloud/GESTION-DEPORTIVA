# Sistema de Gestión del Club “Atlético Deportivo FC”

Proyecto universitario completo de POO convertido en una **aplicación full-stack**:

- **Frontend:** HTML, CSS y JavaScript en `webroot/`.
- **Backend:** API REST desarrollada en Java con `com.sun.net.httpserver.HttpServer`.
- **Base de datos:** H2 embebida en `data/club.mv.db`, accedida por JDBC.
- **Consola:** el programa original `Main` continúa disponible.
- **Gestión deportiva:** módulo completo para administrar partidos y entrenamientos, respetando la arquitectura OOP existente.

## 1. Estructura del proyecto

```text
poofinal/
├── README.md
├── lib/
│   └── h2-2.3.232.jar
├── scripts/
│   ├── ejecutar-consola.sh
│   └── ejecutar-web.sh
├── data/                       # Se crea automáticamente al ejecutar
│   └── club.mv.db              # Base de datos H2 persistente
├── webroot/
│   ├── index.html              # Frontend
│   ├── styles.css
│   └── app.js
└── src/
    └── com/
        └── clubfutbol/
            ├── Bonificable.java
            ├── Competitivo.java
            ├── IntegranteClub.java
            ├── Jugador.java
            ├── CuerpoTecnico.java
            ├── PlantillaClub.java
            ├── EventoDeportivo.java
            ├── Partido.java
            ├── Entrenamiento.java
            ├── GestionDeportiva.java
            ├── Main.java                       # Aplicación de consola
            ├── WebMain.java                    # Aplicación web
            ├── persistencia/
            │   ├── ClubRepository.java
            │   └── GestionDeportivaRepository.java
            └── servidor/
                ├── ApiHandler.java
                └── ServidorWeb.java
```

## 2. Cómo ejecutar la aplicación web

Desde la raíz del proyecto:

```bash
./scripts/ejecutar-web.sh 8080
```

Luego abre en el navegador:

```text
http://localhost:8080
```

El script compila automáticamente todas las clases, crea las carpetas necesarias y levanta el backend junto con el frontend.

Si se omite el puerto, se usa `8080`:

```bash
./scripts/ejecutar-web.sh
```

### Ejecutar solo la consola

```bash
./scripts/ejecutar-consola.sh
```

## 3. Arquitectura de la aplicación

```text
Navegador
   │
   ├── HTML / CSS / JavaScript  (webroot/)
   │
   ▼
API REST Java                   (ApiHandler + ServidorWeb)
   │
   ▼
ClubRepository                  (JDBC)
   │
   ▼
Base de datos H2                (data/club.mv.db)
```

La lógica de negocio sigue usando las clases POO originales: `IntegranteClub`, `Jugador`, `CuerpoTecnico` y `PlantillaClub`. El repositorio persiste esos objetos en H2 y la API los expone como JSON.

## 4. Funcionalidades del frontend

- Panel principal con indicadores: total de integrantes, jugadores, cuerpo técnico y nómina.
- Tabla completa de la plantilla con ID, nombre, tipo, detalle, edad, salario base, bono y salario total.
- Búsqueda instantánea por ID, nombre, cargo o posición.
- Registro de jugadores y miembros del cuerpo técnico mediante formularios dinámicos.
- Edición y eliminación de integrantes.
- Vista de detalle por integrante.
- Módulo de gestión deportiva con KPIs de eventos, partidos, entrenamientos y puntos competitivos.
- CRUD completo de partidos y entrenamientos con estado, marcador, intensidad y detalle.
- Búsqueda instantánea de eventos deportivos.
- Notificaciones emergentes y validación de formularios.
- Diseño responsive para escritorio y móvil.

## 5. API REST

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/health` | Comprueba que el backend esté activo. |
| `GET` | `/api/club` | Devuelve resumen del club y nómina total. |
| `GET` | `/api/integrantes` | Lista toda la plantilla. |
| `GET` | `/api/integrantes/{id}` | Devuelve un integrante por ID. |
| `POST` | `/api/integrantes/jugador` | Registra un jugador. |
| `POST` | `/api/integrantes/cuerpo-tecnico` | Registra un miembro del cuerpo técnico. |
| `PUT` | `/api/integrantes/{id}` | Actualiza un integrante. |
| `DELETE` | `/api/integrantes/{id}` | Elimina un integrante. |
| `GET` | `/api/nomina` | Devuelve la nómina mensual total. |
| `GET` | `/api/gestion-deportiva` | Devuelve el resumen de la gestión deportiva. |
| `GET` | `/api/eventos` | Lista todos los eventos deportivos. |
| `GET` | `/api/eventos/{id}` | Devuelve un evento deportivo por ID. |
| `POST` | `/api/eventos/partido` | Registra un partido. |
| `POST` | `/api/eventos/entrenamiento` | Registra un entrenamiento. |
| `PUT` | `/api/eventos/{id}` | Actualiza un evento deportivo. |
| `DELETE` | `/api/eventos/{id}` | Elimina un evento deportivo. |

Los formularios se envían como `application/x-www-form-urlencoded`. Las respuestas son JSON.

Ejemplo de integrante devuelto por la API:

```json
{
  "id": "J001",
  "nombre": "Carlos Andrés Rojas",
  "edad": 25,
  "salarioBase": 2500000.00,
  "tipo": "JUGADOR",
  "detalle": "Delantero",
  "golesMarcados": 14,
  "esTitular": true,
  "bono": 2400000.00,
  "salarioTotal": 4900000.00
}
```

## 6. Base de datos

La tabla `integrantes` contiene los datos comunes y los campos específicos de cada tipo:

```sql
CREATE TABLE integrantes (
    id VARCHAR(30) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    edad INTEGER NOT NULL,
    salario_base DECIMAL(15,2) NOT NULL,
    posicion VARCHAR(80),
    goles_marcados INTEGER,
    es_titular BOOLEAN,
    cargo VARCHAR(120),
    anios_experiencia INTEGER,
    tiene_licencia_pro BOOLEAN,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

La tabla `eventos_deportivos` gestiona el calendario deportivo:

```sql
CREATE TABLE eventos_deportivos (
    id VARCHAR(30) PRIMARY KEY,
    tipo_evento VARCHAR(20) NOT NULL,
    fecha VARCHAR(10) NOT NULL,
    hora VARCHAR(5) NOT NULL,
    lugar VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    rival VARCHAR(120),
    competicion VARCHAR(120),
    es_local BOOLEAN,
    goles_favor INTEGER,
    goles_contra INTEGER,
    tipo_entrenamiento VARCHAR(120),
    duracion_minutos INTEGER,
    intensidad VARCHAR(20),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

La primera vez que se ejecuta el sistema se precargan 3 jugadores, 2 miembros del cuerpo técnico, 2 partidos y 2 entrenamientos. Los cambios posteriores se conservan en `data/club.mv.db`. Para reiniciar los datos de ejemplo, detén el servidor y elimina el archivo `data/club.mv.db`.

## 7. Reglas de negocio

| Integrante | Fórmula del salario total |
|---|---|
| Jugador | `salarioBase + ($150.000 × goles) + ($300.000 si es titular)` |
| Cuerpo técnico | `salarioBase + (salarioBase × 0,03 × años de experiencia) + ($500.000 si tiene licencia pro)` |

Reglas de gestión deportiva:

| Evento | Regla |
|---|---|
| Partido | Si está `FINALIZADO`: victoria = 3 puntos, empate = 1 punto, derrota = 0 puntos. El resultado se calcula con `golesFavor` y `golesContra`. |
| Entrenamiento | Debe registrar tipo, duración (1-600 min) e intensidad (`BAJA`, `MEDIA`, `ALTA`). |
| Evento deportivo | Estados válidos: `PROGRAMADO`, `FINALIZADO`, `CANCELADO`. Fecha `AAAA-MM-DD` y hora `HH:MM`. |

Nómina mensual inicial: **`$19.508.000,00`**.

## 8. Diagrama de clases UML

```mermaid
classDiagram
    class Bonificable {
        <<interface>>
        +calcularBonoRendimiento() double
    }

    class Competitivo {
        <<interface>>
        +calcularPuntosObtenidos() int
        +obtenerResultado() String
    }

    class IntegranteClub {
        <<abstract>>
        -String id
        -String nombre
        -int edad
        -double salarioBase
        +mostrarInformacion() String
        +calcularSalarioTotal()* double
    }

    class Jugador {
        -String posicion
        -int golesMarcados
        -boolean esTitular
        +calcularBonoRendimiento() double
        +calcularSalarioTotal() double
    }

    class CuerpoTecnico {
        -String cargo
        -int aniosExperiencia
        -boolean tieneLicenciaPro
        +calcularSalarioTotal() double
    }

    class EventoDeportivo {
        <<abstract>>
        -String id
        -String fecha
        -String hora
        -String lugar
        -String descripcion
        -String estado
        +getTipo()* String
        +getDetalle()* String
        +mostrarResumen() String
    }

    class Partido {
        -String rival
        -String competicion
        -boolean esLocal
        -int golesFavor
        -int golesContra
        +calcularPuntosObtenidos() int
        +obtenerResultado() String
    }

    class Entrenamiento {
        -String tipoEntrenamiento
        -int duracionMinutos
        -String intensidad
    }

    class PlantillaClub {
        -ArrayList~IntegranteClub~ integrantes
        +agregarIntegrante(IntegranteClub) void
        +calcularNominaTotal() double
    }

    class GestionDeportiva {
        -ArrayList~EventoDeportivo~ eventos
        +agregarEvento(EventoDeportivo) void
        +calcularPuntosCompetitivos() int
    }

    class ClubRepository {
        +listarTodos() List~IntegranteClub~
        +guardar(IntegranteClub) void
    }

    class GestionDeportivaRepository {
        +listarTodos() List~EventoDeportivo~
        +guardar(EventoDeportivo) void
        +calcularPuntosCompetitivos() int
    }

    class ApiHandler {
        -ClubRepository repositorio
        -GestionDeportivaRepository gestionRepository
    }

    Bonificable <|.. Jugador : implementa
    Competitivo <|.. Partido : implementa
    IntegranteClub <|-- Jugador : hereda
    IntegranteClub <|-- CuerpoTecnico : hereda
    EventoDeportivo <|-- Partido : hereda
    EventoDeportivo <|-- Entrenamiento : hereda
    PlantillaClub "1" o-- "0..*" IntegranteClub : contiene
    GestionDeportiva "1" o-- "0..*" EventoDeportivo : contiene
    ClubRepository ..> IntegranteClub : persiste
    GestionDeportivaRepository ..> EventoDeportivo : persiste
    ApiHandler --> ClubRepository : usa
    ApiHandler --> GestionDeportivaRepository : usa
```

## 9. Explicación de las clases

### Dominio

- **`Bonificable`**: interfaz con `calcularBonoRendimiento()`, implementada por `Jugador`.
- **`Competitivo`**: interfaz con `calcularPuntosObtenidos()` y `obtenerResultado()`, implementada por `Partido`.
- **`IntegranteClub`**: clase abstracta con datos comunes, validación, getters/setters y el contrato `calcularSalarioTotal()`.
- **`Jugador`**: añade posición, goles y titularidad; calcula su bono y su salario total.
- **`CuerpoTecnico`**: añade cargo, experiencia y licencia profesional; calcula incrementos salariales.
- **`PlantillaClub`**: gestiona colecciones de integrantes y aplica polimorfismo. Se usa en la versión de consola.
- **`EventoDeportivo`**: clase abstracta base para la gestión deportiva, con fecha, hora, lugar, descripción, estado y contratos `getTipo()`/`getDetalle()`.
- **`Partido`**: extiende `EventoDeportivo` e implementa `Competitivo`; calcula resultado y puntos competitivos.
- **`Entrenamiento`**: extiende `EventoDeportivo`; gestiona tipo, duración e intensidad.
- **`GestionDeportiva`**: administra eventos deportivos polimórficamente y calcula estadísticas.

### Backend y persistencia

- **`ClubRepository`**: capa de acceso a datos con JDBC/H2 para la plantilla.
- **`GestionDeportivaRepository`**: capa de acceso a datos con JDBC/H2 para partidos y entrenamientos.
- **`ApiHandler`**: controlador REST. Valida entradas, coordina repositorios y responde JSON.
- **`ServidorWeb`**: servidor HTTP embebido. Publica `/api` y los archivos estáticos del frontend.
- **`WebMain`**: arranca el servidor en el puerto indicado y mantiene la aplicación activa.

### Frontend

- **`index.html`**: estructura del panel administrativo y los formularios.
- **`styles.css`**: diseño visual, tarjetas, tabla, modal y adaptación móvil.
- **`app.js`**: consume la API, renderiza la tabla y gestiona altas, ediciones, eliminación y búsquedas.

## 10. Pilares de POO aplicados

| Pilar | Evidencia en el proyecto |
|---|---|
| Encapsulamiento | Atributos privados y acceso controlado con getters/setters y validaciones en integrantes y eventos deportivos. |
| Herencia | `Jugador` y `CuerpoTecnico` extienden `IntegranteClub`; `Partido` y `Entrenamiento` extienden `EventoDeportivo`. |
| Polimorfismo | Repositorios, API y gestores trabajan con `IntegranteClub` y `EventoDeportivo`, ejecutando métodos sobrescritos según el tipo real. |
| Abstracción | `IntegranteClub` define `calcularSalarioTotal()`; `EventoDeportivo` define `getTipo()` y `getDetalle()`. |
| Interfaz | `Bonificable` define bono de rendimiento; `Competitivo` define resultado y puntos para eventos competitivos. |

## 11. Requisitos

- Java 8 o superior.
- Navegador web moderno.
- No se necesita Maven ni Gradle: el JAR de H2 ya está incluido en `lib/`.

## 12. Solución de problemas

- Si el puerto `8080` está ocupado: `./scripts/ejecutar-web.sh 8081`.
- Si la página no actualiza datos, recarga con `Ctrl+F5`; el frontend usa `no-cache`.
- Para reiniciar la base de datos: elimina `data/club.mv.db` con el servidor detenido.
- Para volver a la versión de consola: `./scripts/ejecutar-consola.sh`.
