# Sistema de Gestión del Club “Atlético Deportivo FC”

Proyecto universitario completo de POO convertido en una **aplicación full-stack**:

- **Frontend:** HTML, CSS y JavaScript en `webroot/`.
- **Backend:** API REST desarrollada en Java con `com.sun.net.httpserver.HttpServer`.
- **Base de datos:** H2 embebida en `data/club.mv.db`, accedida por JDBC.
- **Consola:** el programa original `Main` continúa disponible.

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
            ├── IntegranteClub.java
            ├── Jugador.java
            ├── CuerpoTecnico.java
            ├── PlantillaClub.java
            ├── Main.java                       # Aplicación de consola
            ├── WebMain.java                    # Aplicación web
            ├── persistencia/
            │   └── ClubRepository.java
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

La primera vez que se ejecuta el sistema se precargan 3 jugadores y 2 miembros del cuerpo técnico. Los cambios posteriores se conservan en `data/club.mv.db`. Para reiniciar los datos de ejemplo, detén el servidor y elimina el archivo `data/club.mv.db`.

## 7. Reglas de negocio

| Integrante | Fórmula del salario total |
|---|---|
| Jugador | `salarioBase + ($150.000 × goles) + ($300.000 si es titular)` |
| Cuerpo técnico | `salarioBase + (salarioBase × 0,03 × años de experiencia) + ($500.000 si tiene licencia pro)` |

Nómina mensual inicial: **`$19.508.000,00`**.

## 8. Diagrama de clases UML

```mermaid
classDiagram
    class Bonificable {
        <<interface>>
        +calcularBonoRendimiento() double
    }

    class IntegranteClub {
        <<abstract>>
        -String id
        -String nombre
        -int edad
        -double salarioBase
        +getId() String
        +setId(String) void
        +getNombre() String
        +setNombre(String) void
        +getEdad() int
        +setEdad(int) void
        +getSalarioBase() double
        +setSalarioBase(double) void
        +mostrarInformacion() String
        +calcularSalarioTotal()* double
        +formatearMoneda(double)$ String
    }

    class Jugador {
        -String posicion
        -int golesMarcados
        -boolean esTitular
        +getPosicion() String
        +getGolesMarcados() int
        +isTitular() boolean
        +calcularBonoRendimiento() double
        +calcularSalarioTotal() double
        +mostrarInformacion() String
    }

    class CuerpoTecnico {
        -String cargo
        -int aniosExperiencia
        -boolean tieneLicenciaPro
        +getCargo() String
        +getAniosExperiencia() int
        +isTieneLicenciaPro() boolean
        +calcularSalarioTotal() double
        +mostrarInformacion() String
    }

    class PlantillaClub {
        -String nombreClub
        -ArrayList~IntegranteClub~ integrantes
        +agregarIntegrante(IntegranteClub) void
        +mostrarPlantilla() void
        +calcularNominaTotal() double
        +buscarPorId(String) void
    }

    class ClubRepository {
        -String URL
        +listarTodos() List~IntegranteClub~
        +buscarPorId(String) IntegranteClub
        +guardar(IntegranteClub) void
        +actualizar(IntegranteClub) void
        +eliminar(String) void
        +calcularNominaTotal() double
    }

    class ApiHandler {
        -ClubRepository repositorio
        +handle(HttpExchange) void
    }

    class ServidorWeb {
        -HttpServer servidor
        -Path raizWeb
        +iniciar() void
        +detener() void
    }

    class WebMain {
        +main(String[])$ void
    }

    class Main {
        +main(String[])$ void
    }

    Bonificable <|.. Jugador : implementa
    IntegranteClub <|-- Jugador : hereda
    IntegranteClub <|-- CuerpoTecnico : hereda
    PlantillaClub "1" o-- "0..*" IntegranteClub : contiene
    ClubRepository ..> IntegranteClub : persiste
    ApiHandler --> ClubRepository : usa
    ServidorWeb --> ApiHandler : publica
    WebMain --> ServidorWeb : inicia
    Main --> PlantillaClub : usa
```

## 9. Explicación de las clases

### Dominio

- **`Bonificable`**: interfaz con `calcularBonoRendimiento()`, implementada por `Jugador`.
- **`IntegranteClub`**: clase abstracta con datos comunes, validación, getters/setters y el contrato `calcularSalarioTotal()`.
- **`Jugador`**: añade posición, goles y titularidad; calcula su bono y su salario total.
- **`CuerpoTecnico`**: añade cargo, experiencia y licencia profesional; calcula incrementos salariales.
- **`PlantillaClub`**: gestiona colecciones de integrantes y aplica polimorfismo. Se usa en la versión de consola.

### Backend y persistencia

- **`ClubRepository`**: capa de acceso a datos con JDBC/H2. Convierte filas de la tabla en objetos del dominio.
- **`ApiHandler`**: controlador REST. Valida las entradas, llama al repositorio y responde JSON.
- **`ServidorWeb`**: servidor HTTP embebido. Publica `/api` y los archivos estáticos del frontend.
- **`WebMain`**: arranca el servidor en el puerto indicado y mantiene la aplicación activa.

### Frontend

- **`index.html`**: estructura del panel administrativo y los formularios.
- **`styles.css`**: diseño visual, tarjetas, tabla, modal y adaptación móvil.
- **`app.js`**: consume la API, renderiza la tabla y gestiona altas, ediciones, eliminación y búsquedas.

## 10. Pilares de POO aplicados

| Pilar | Evidencia en el proyecto |
|---|---|
| Encapsulamiento | Atributos privados y acceso controlado con getters/setters y validaciones. |
| Herencia | `Jugador` y `CuerpoTecnico` extienden `IntegranteClub`. |
| Polimorfismo | La API, la consola y el repositorio tratan a los objetos como `IntegranteClub` y ejecutan los métodos sobrescritos. |
| Abstracción | `IntegranteClub` define `calcularSalarioTotal()` como método abstracto. |
| Interfaz | `Bonificable` define la capacidad de calcular un bono de rendimiento. |

## 11. Requisitos

- Java 8 o superior.
- Navegador web moderno.
- No se necesita Maven ni Gradle: el JAR de H2 ya está incluido en `lib/`.

## 12. Solución de problemas

- Si el puerto `8080` está ocupado: `./scripts/ejecutar-web.sh 8081`.
- Si la página no actualiza datos, recarga con `Ctrl+F5`; el frontend usa `no-cache`.
- Para reiniciar la base de datos: elimina `data/club.mv.db` con el servidor detenido.
- Para volver a la versión de consola: `./scripts/ejecutar-consola.sh`.
