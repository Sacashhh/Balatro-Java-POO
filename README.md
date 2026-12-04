# Balatro — Implementación en Java

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-19-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205-25A162)
![Licencia](https://img.shields.io/badge/Licencia-MIT-yellow)

Implementación en **Java** del juego de cartas *roguelike* **Balatro**, desarrollada
como Trabajo Práctico N.º 2 de la materia **Algoritmos y Programación III /
Paradigmas de Programación** de la **Facultad de Ingeniería de la Universidad de
Buenos Aires (FIUBA)**.

El proyecto pone el foco en el **diseño orientado a objetos**: separación entre
modelo y vista, jerarquías polimórficas para las jugadas y los efectos, patrones de
diseño aplicados de forma concreta, datos de juego externos en JSON y una batería de
pruebas automatizadas.

---

## Índice

- [Descripción](#descripción)
- [Características del juego](#características-del-juego)
- [Stack tecnológico](#stack-tecnológico)
- [Arquitectura y diseño](#arquitectura-y-diseño)
  - [Estructura de paquetes](#estructura-de-paquetes)
  - [Principios SOLID](#principios-solid)
  - [Patrones de diseño](#patrones-de-diseño)
  - [Flujo de una partida](#flujo-de-una-partida)
- [Diagramas](#diagramas)
- [Requisitos previos](#requisitos-previos)
- [Compilar, probar y ejecutar](#compilar-probar-y-ejecutar)
  - [1. Clonar el repositorio](#1-clonar-el-repositorio)
  - [2. Verificar el entorno](#2-verificar-el-entorno)
  - [3. Compilar](#3-compilar)
  - [4. Ejecutar las pruebas](#4-ejecutar-las-pruebas)
  - [5. Ejecutar el juego en modo desarrollo](#5-ejecutar-el-juego-en-modo-desarrollo)
  - [6. Empaquetar y ejecutar el JAR](#6-empaquetar-y-ejecutar-el-jar)
  - [Ejecutar desde un IDE](#ejecutar-desde-un-ide)
- [Capturas de pantalla](#capturas-de-pantalla)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Estado del proyecto](#estado-del-proyecto)
- [Solución de problemas](#solución-de-problemas)
- [Equipo](#equipo)
- [Licencia](#licencia)

---

## Descripción

**Balatro** es un juego de construcción de mazos (*deck-building*) con mecánicas
*roguelike*: en cada partida se deben superar rondas con un puntaje objetivo usando
manos de póker, comodines (*jokers*) y cartas de tarot que modifican las reglas y el
puntaje.

Esta implementación reproduce el núcleo del juego:

- 8 rondas con objetivos de puntaje crecientes.
- Manos de póker clásicas (hasta 5 cartas) evaluadas de forma polimórfica.
- Descartes limitados por ronda.
- Comodines con distintos disparadores y efectos.
- Tarots que mejoran una jugada o una carta puntual.
- Tienda entre rondas para comprar y vender comodines, tarots y cartas.
- Interfaz gráfica en **JavaFX** con dos vistas (partida y tienda), imágenes y música.

El contenido (rondas, mazo, comodines y tarots) se carga desde archivos JSON, por lo
que el balance del juego se puede ajustar sin recompilar la lógica.

---

## Características del juego

| Característica | Detalle |
| --- | --- |
| Rondas | 8 rondas con puntaje objetivo, manos y descartes configurables. |
| Mano | Hasta 5 cartas seleccionadas de una mano de 8. |
| Jugadas | *Royal Flush*, *Straight Flush*, *Four of a Kind*, *Full House*, *Flush*, *Straight*, *Three of a Kind*, *Two Pair*, *Pair* y *High Card*. |
| Puntaje | `chips × multiplicador`, con mejoras por cartas, jugadas, jokers y tarots. |
| Comodines | Activación por jugada, por descarte o con probabilidad (`1 en N`). |
| Tarots | Mejoran una jugada completa (`MejoraJugada`) o una carta (`MejoraCarta`). |
| Tienda | Compra/venta de jokers, tarots y cartas entre rondas. |
| Persistencia | Datos de juego en `src/main/resources/JsonFiles/*.json`. |

---

## Stack tecnológico

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java | 15 (compilación) · JDK 17+ recomendado | Lenguaje y runtime. |
| JavaFX | 19 | Interfaz gráfica, FXML, imágenes y audio. |
| Maven | 3.9+ | Build, dependencias, tests y empaquetado. |
| Gson | 2.11.0 | Parseo de los JSON de rondas, mazo, comodines y tarots. |
| json-simple | 1.1.1 | Soporte JSON heredado de la plantilla de la cátedra. |
| JUnit Jupiter | 5.10.2 | Pruebas unitarias. |
| JUnit Vintage | 5.10.2 | Ejecución de los tests heredados de JUnit 4. |
| Mockito | 3.3.0 | Dobles de prueba. |
| ArchUnit | 0.21.0 | Verificación de reglas de arquitectura. |
| JaCoCo | 0.8.12 | Reporte de cobertura. |
| SLF4J Simple | 1.7.30 | Logging. |

> El `pom.xml` fija `maven.compiler.release=15`, por lo que el bytecode generado es
> compatible con Java 15 o superior. El proyecto fue verificado con **JDK 23**.

---

## Arquitectura y diseño

El código se organiza en dos grandes áreas:

- **`Modelo`**: contiene la implementación real del juego (dominio, vistas y
  controladores JavaFX).
- **`edu.fiuba.algo3`**: base/plantilla original de la cátedra, conservada para
  compatibilidad con los tests de infraestructura y de arquitectura.

La UI sigue una variante de **MVC** con **FXML**: las vistas se declaran en archivos
`.fxml`, los controladores (`MenuController`, `ModeloController`, `TiendaController`) coordinan la
interacción y el modelo (`Juego`, `Jugador`, `Mano`, `Tienda`, etc.) concentra las
reglas.

### Estructura de paquetes

```text
src/main/java
├── Modelo/                          # Dominio e interfaz del juego
│   ├── Main.java                    # Application JavaFX (carga el menú principal)
│   ├── Launcher.java                # Entry point para ejecutar el JAR sombreado
│   ├── MenuController.java          # Controlador del menú principal
│   ├── ModeloController.java        # Controlador de la vista de partida
│   ├── TiendaController.java        # Controlador de la vista de tienda
│   ├── Juego/                       # Juego (Singleton), Ronda, Tienda
│   ├── Usuario/                     # Jugador, Mano, Mazo, PilaDescarte
│   ├── SistemaCartas/
│   │   ├── Cartas/                  # Carta, Palo y Figura (+ subclases)
│   │   ├── Jugadas/                 # Jugada + 10 jugadas concretas
│   │   └── Activables/              # Activable, ActivableEnCarta, Joker, Tarot, Efectos
│   ├── SistemaPuntaje/              # Chip, Multiplicador, Puntaje
│   ├── Factories/                   # CartaFactory, JokerFactory
│   └── Parser/                      # JSONReader (Gson)
├── edu/fiuba/algo3/                 # Plantilla base de la cátedra (Hello JavaFX + mensajes)
└── module-info.java                 # Módulo Java "Modelo"
```

Las vistas FXML viven en `src/main/resources/Modelo/` y comparten la hoja de estilos
`src/main/resources/styles/balatro.css` (paneles oscuros, botones azul/rojo/naranja y
cajas de puntaje).

Los tests se ubican en un directorio no estándar, configurado explícitamente en el
`pom.xml`:

```text
src/main/test
├── Modelo/...                       # Tests unitarios y de casos de uso del dominio
└── edu/fiuba/algo3/...              # Tests de arquitectura y de la plantilla base
```

### Principios SOLID

| Principio | Aplicación concreta en el proyecto |
| --- | --- |
| **S** — Responsabilidad única | `JSONReader` solo parsea datos; `CartaFactory`/`JokerFactory` solo construyen objetos; `Puntaje` solo calcula; los controladores solo coordinan la UI. |
| **O** — Abierto/cerrado | Se agrega una nueva jugada creando una subclase de `Jugada` y registrándola en `Mano.jugadasPosibles`, sin modificar los algoritmos existentes. Lo mismo ocurre con nuevos efectos que implementan `Efecto`. |
| **L** — Sustitución de Liskov | Cualquier `Jugada` (`Pair`, `Flush`, `RoyalFlush`, …) puede usarse donde se espera una `Jugada`; cualquier `Joker` (`PorJugada`, `UnoEn`, `Descarte`) puede usarse como `Activable`. |
| **I** — Segregación de interfaces | `Activable` (efecto a nivel mano) y `ActivableEnCarta` (efecto a nivel carta) separan responsabilidades; `Efecto` y `EfectoEnCarta` hacen lo propio en el sistema de efectos. |
| **D** — Inversión de dependencias | Los controladores trabajan con las abstracciones `Activable`/`ActivableEnCarta`; el parser delega la creación concreta en las factories en lugar de instanciar cartas y comodines directamente. |

### Patrones de diseño

| Patrón | Implementación |
| --- | --- |
| **Singleton** | `Modelo.Juego.Juego#getInstance()` mantiene una única instancia del estado de la partida compartida entre las vistas de juego y tienda. |
| **Strategy** | `Modelo.SistemaCartas.Jugadas.Jugada` y sus subclases encapsulan el algoritmo de validación y puntaje de cada jugada. `Modelo.SistemaCartas.Activables.SistemaDeEfecto.Efecto` y sus implementaciones (`SumarPuntaje`, `AumentarChips`, `MultiplicacionMult`, `SumarMultiplicador`, …) encapsulan efectos intercambiables. |
| **Factory** | `Modelo.Factories.CartaFactory` y `Modelo.Factories.JokerFactory` centralizan la creación de cartas y comodines a partir de los datos del JSON. |
| **Composite** | `Modelo.SistemaCartas.Activables.Joker.Combinacion` implementa `Activable` y contiene una lista de `Activable`, permitiendo tratar un grupo de comodines como uno solo. |
| **MVC** | Vistas FXML (`Balatro.view.menu.fxml`, `Balatro.view.1.fxml`, `Balatro.view.tienda.fxml`), controladores (`MenuController`, `ModeloController`, `TiendaController`) y modelo (`Juego`, `Jugador`, `Mano`, `Tienda`). |
| **Value Object** | `Chip`, `Multiplicador` y `Puntaje` encapsulan valores y operaciones del sistema de puntaje. |
| **Template Method (parcial)** | `Jugada` define el esqueleto de cálculo (`calcularPuntaje`, `ordenarCartas`) y delega en las subclases los pasos variables (`esJugadaValida`, `cartasJugadas`). |
| **Repository** | En la plantilla base, `MessageRepository` y `JsonMessageRepository` desacoplan la carga de mensajes de su origen. |

### Flujo de una partida

1. `Juego.getInstance()` carga las 8 rondas desde `JsonFiles/balatro.json`.
2. `Ronda.comenzar(jugador)` reinicia el puntaje, prepara el mazo, reparte 8 cartas y
   fija la cantidad de manos y descartes.
3. El jugador selecciona hasta 5 cartas; `Mano` determina la jugada recorriendo sus
   estrategias (`RoyalFlush`, `FourOfAKind`, …, `HighCard`).
4. Al jugar la mano, `Jugador.jugarMano()` activa los jokers y suma el puntaje
   calculado; las cartas usadas pasan a `PilaDescarte`.
5. Si se supera el objetivo, se pasa a la tienda (`TiendaController`), donde se
   compran/ventas cartas, jokers y tarots antes de la siguiente ronda.
6. El juego termina en victoria al superar las 8 rondas, o en derrota si no quedan
   jugadas y no se alcanzó el puntaje.

---

## Diagramas

El repositorio incluye diagramas de clases, secuencia y paquetes generados con
PlantUML:

| Diagrama | Archivo |
| --- | --- |
| Clases generales | [`diagrams/classes/general/General.png`](diagrams/classes/general/General.png) |
| Juego / rondas / tienda | [`diagrams/classes/general/Juego.png`](diagrams/classes/general/Juego.png) |
| Sistema de cartas | [`diagrams/classes/SistemaDeCartas/CartaClases.png`](diagrams/classes/SistemaDeCartas/CartaClases.png) |
| Jugadas | [`diagrams/classes/jugada/Jugada.png`](diagrams/classes/jugada/Jugada.png) |
| Jokers y efectos | [`diagrams/classes/SistemaDeCartas/JokerClases.png`](diagrams/classes/SistemaDeCartas/JokerClases.png) |
| Tarots | [`diagrams/classes/SistemaDeCartas/TarotClases.png`](diagrams/classes/SistemaDeCartas/TarotClases.png) |
| Paquetes del modelo | [`diagrams/packages/paquete_modelo.png`](diagrams/packages/paquete_modelo.png) |
| Secuencia: jugar mano | [`diagrams/sequences/Jugador_jugarMano.png`](diagrams/sequences/Jugador_jugarMano.png) |

Las fuentes `.puml` están junto a cada imagen y pueden regenerarse siguiendo
[`docs/PlantUML.md`](docs/PlantUML.md).

Documentación adicional: [guía de desarrollo](docs/Desarrollo.md),
[configuración nativa](docs/Nativo.md), [Docker](docs/Docker.md) y
[PlantUML](docs/PlantUML.md).

---

## Requisitos previos

- **JDK 17 o superior** (probado con JDK 23). Verificar con:

  ```bash
  java -version
  javac -version
  ```

- **Apache Maven 3.9 o superior**. Verificar con:

  ```bash
  mvn -version
  ```

- Conexión a Internet la primera vez, para descargar dependencias de Maven.

> En Windows, si `mvn` no está en el `PATH`, se puede usar una instalación local de
> Maven o el Maven integrado del IDE. Asegurarse de que `JAVA_HOME` apunte al JDK.

---

## Compilar, probar y ejecutar

Todos los comandos se ejecutan desde la **raíz del repositorio** (donde está
`pom.xml`).

### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd Balatro-Java-POO
```

### 2. Verificar el entorno

```bash
java -version
mvn -version
```

### 3. Compilar

```bash
mvn clean compile
```

Esto compila las fuentes de `src/main/java` y las copia, junto con los recursos, a
`target/classes`.

### 4. Ejecutar las pruebas

```bash
mvn clean test
```

- Los tests se encuentran en `src/main/test` (configurado en el `pom.xml`).
- El proyecto combina tests de **JUnit 5** y tests heredados de **JUnit 4**, por lo
  que se ejecutan con JUnit Platform + Vintage Engine.
- Para generar el reporte de cobertura:

  ```bash
  mvn test
  ```

  El reporte HTML queda en `target/site/jacoco/index.html`.

### 5. Ejecutar el juego en modo desarrollo

```bash
mvn javafx:run
```

El plugin de JavaFX usa `Modelo.Launcher` como clase principal, que a su vez inicia
`Modelo.Main` y carga el menú principal. Desde ahí, **Jugar / Continuar** abre la
tienda y luego la partida; **Menú / Salir** permite volver al menú o cerrar la
aplicación.

> Ejecutar siempre desde la raíz del repositorio: `Modelo.Juego.Juego` carga
> `src/main/resources/JsonFiles/balatro.json` con una ruta relativa.

### 6. Empaquetar y ejecutar el JAR

```bash
mvn clean package -DskipTests -Ppackage
java -jar target/tp2-0.0.1.jar
```

El plugin **Maven Shade** genera un JAR ejecutable con `Modelo.Launcher` como
`Main-Class`. El perfil `package` agrega classifiers de `javafx-graphics` para Linux y
macOS; el JAR incorpora las dependencias de JavaFX de la plataforma donde se compila.
Para distribuir en otro sistema operativo, conviene empaquetar en ese SO.

- JAR generado: `target/tp2-0.0.1.jar`.
- Ejecutar desde la raíz del repositorio para que se encuentren los JSON de
  `src/main/resources/JsonFiles`.

### Ejecutar desde un IDE

**IntelliJ IDEA**

1. `File → Open…` y seleccionar la carpeta del proyecto (Maven lo detecta por
   `pom.xml`).
2. Esperar a que Maven importe las dependencias.
3. Crear una *Run Configuration* de tipo **Application**:
   - *Main class*: `Modelo.Launcher`
   - *Working directory*: la raíz del repositorio
   - *Use classpath of module*: el módulo Maven del proyecto
4. Ejecutar la configuración.

**Eclipse / VS Code**

- Importar como proyecto Maven existente.
- Ejecutar `Modelo.Launcher` como aplicación Java, con el directorio de trabajo en la
  raíz del repositorio.

> Si el IDE se queja por JavaFX, verificar que el JDK configurado sea 17+ y que se
> usen las dependencias de Maven (no un classpath manual).

---

## Capturas de pantalla

> Espacio reservado para las capturas del juego. Guardar las imágenes en
> [`docs/screenshots/`](docs/screenshots/) con los nombres indicados y descomentar
> las referencias.

| Captura | Archivo esperado |
| --- | --- |
| Pantalla de partida | `docs/screenshots/01-partida.png` |
| Selección de mano y jugada detectada | `docs/screenshots/02-mano.png` |
| Tienda entre rondas | `docs/screenshots/03-tienda.png` |
| Jokers, tarots y tooltips | `docs/screenshots/04-jokers.png` |
| Victoria / derrota | `docs/screenshots/05-victoria.png` |

<!--
Cuando las imágenes estén disponibles, descomentar:

![Pantalla de partida](docs/screenshots/01-partida.png)
![Selección de mano](docs/screenshots/02-mano.png)
![Tienda](docs/screenshots/03-tienda.png)
![Jokers y tarots](docs/screenshots/04-jokers.png)
![Victoria](docs/screenshots/05-victoria.png)
-->

---

## Estructura del repositorio

```text
Balatro-Java-POO/
├── diagrams/                 # Diagramas PlantUML (clases, secuencia, paquetes)
├── docker/                   # Dockerfile y docker-compose para desarrollo
├── docs/                     # Guías de desarrollo, Docker, PlantUML y capturas
├── lib/                      # Dependencias locales versionadas (JARs)
├── scripts/                  # Scripts de build, packaging y diagramas
├── src/
│   ├── main/
│   │   ├── java/             # Código fuente (Modelo + plantilla edu.fiuba.algo3)
│   │   ├── resources/        # JSON, FXML, CSS, imágenes y sonidos
│   │   └── test/             # Pruebas automatizadas
│   └── module-info.java
├── pom.xml                   # Configuración Maven
└── README.md
```

---

## Estado del proyecto

Verificación realizada sobre el repositorio:

| Verificación | Resultado |
| --- | --- |
| `mvn clean compile` | ✅ Compila correctamente. |
| `mvn clean test` | ✅ **313 tests**, 0 fallos, 0 errores. |
| `mvn clean package -DskipTests -Ppackage` | ✅ Genera `target/tp2-0.0.1.jar`. |
| `java -jar target/tp2-0.0.1.jar` | ✅ Inicia la interfaz JavaFX. |
| `mvn javafx:run` | ✅ Inicia la interfaz JavaFX. |

---

## Solución de problemas

**`JavaFX runtime components are missing`**

Esto ocurre al ejecutar una clase que extiende `Application` sin los módulos de
JavaFX en el classpath. Usar `mvn javafx:run` o el JAR sombreado generado con
`mvn package` (que usa `Modelo.Launcher`).

**`Unsupported class file major version`**

Actualizar el JDK a 17+ y usar las versiones de Surefire/JaCoCo declaradas en el
`pom.xml`. El proyecto ya incluye versiones compatibles con JDK modernos.

**No se encuentran los JSON de rondas/comodines**

El juego carga `src/main/resources/JsonFiles/balatro.json` con ruta relativa. Ejecutar
siempre desde la raíz del repositorio, no desde `target/` ni desde otra carpeta.

**Advertencia de versión de FXML (`23.0.1` vs JavaFX `19`)**

Es un *warning* benigno: los FXML fueron guardados con una versión más nueva de Scene
Builder que el runtime. La aplicación funciona igual; para eliminarlo, volver a
guardar los FXML con Scene Builder 19 o actualizar la versión de JavaFX.

**Los tests no se descubren**

Verificar que se esté usando Maven (no un runner externo) y que el directorio de tests
sea `src/main/test`, tal como lo configura el `pom.xml`.

---

## Equipo

| Integrante | Legajo | GitHub |
| --- | --- | --- |
| Basterra Sebastián Nahuel | 110428 | [Cbonchan](https://github.com/Cbonchan) |
| Camilo Ignacio Campos Durán | 109368 | [CCamposD](https://github.com/CCamposD) |
| Andy Bruno Ames Berrospi | 105366 | [AndyAmes](https://github.com/AndyAmes) |
| Franco Gabriel Boggia | 109175 | [Gabynose](https://github.com/Gabynose) |
| Martin Facundo Limardo | 110780 | [Lemonchelo](https://github.com/Lemonchelo) |

---

## Licencia

Este repositorio se encuentra bajo la **Licencia MIT**. Ver [`LICENSE.md`](LICENSE.md).
