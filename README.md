# Pokémon TCG Pocket — Versión Java

Simulación con **interfaz gráfica** del juego de cartas **Pokémon TCG Pocket** (expansión *Genetic Apex*) para **dos jugadores** que comparten el mismo computador y se turnan el mouse y la pantalla al momento de hacer sus jugadas. Cada jugador arma su campo, juega cartas, evoluciona y ataca con sus Pokémon, y trata de ser el primero en conseguir **3 puntos de premio**.

Mini Proyectos · Universidad del Valle · Java 21

Este proyecto continúa el [Mini Proyecto 1](https://github.com/Herreron/PokemonTCG-Java-Version), que se jugaba por consola. Esta versión ofrece una interfaz gráfica con Java Swing, evolución de Pokémon y un tutorial para practicar una partida.

## Integrantes

- Juan Herrera
- Miguel Marín
- Juan Camilo Bolaños Riascos

## Arquitectura MVC

El proyecto separa estrictamente la presentación de la lógica de negocio y la persistencia bajo el patrón **Modelo–Vista–Controlador**:

```mermaid
flowchart LR
    App["App (main)"] -->|instancia| View["GameView (ConsoleView / GuiView)"]
    App -->|inyecta vista| Controller["GameController"]
    View -->|eventos del usuario| Controller
    Controller -->|actualiza estado / mensajes| View
    Controller -->|reglas y acciones| Model["Modelo (Game, Player, Deck, Hand, Cards)"]
    Controller -->|guardar / cargar| Persistence["Persistencia (GameRepository, DeckRepository)"]
    Persistence -->|lee / escribe .txt y .csv| Files[("data/")]
```

- **Modelo (`model.battlesystem`, `model.cards`, `model.persistence`):** contiene las reglas, cartas, estructuras de datos, excepciones propias y repositorios de texto. No importa `javax.swing`, `java.awt` ni usa `System.out` o `Scanner`.
- **Vista (`view`, `view.console`, `view.panels`, `view.dialogs`, `view.components`):** ambas vistas (`ConsoleView` y `GuiView`) implementan la interfaz común `GameView`. Ninguna modifica el modelo directamente ni lee/escribe archivos de guardado.
- **Controlador (`controller.GameController`):** único intermediario que recibe intenciones de `GameView`, invoca al modelo/persistencia, atrapa las excepciones propias y ordena refrescar la vista.

## Captura del tablero

![Tablero de juego](capturas/tablero.png)

Las capturas son ilustrativas y pueden no reflejar los cambios visuales más recientes.

## Requisitos

- **Java 21** (JDK). Para comprobarlo, abre una terminal y escribe `java -version`.
- Una terminal. El juego no usa librerías externas: la interfaz está hecha solo con Java Swing.

## Cómo ejecutarlo

1. Descarga o clona el repositorio y abre una terminal **en la carpeta del proyecto** (la que contiene la carpeta `App`).
2. Compila el juego:

   ```
   javac -d out -sourcepath App/src App/src/com/pokemonJavaTCG/App.java
   ```

3. Ejecútalo. El comando cambia un poco según tu sistema:

   **Linux y macOS**

   ```
   java -cp out:App/resources com.pokemonJavaTCG.App
   ```

   **Windows**

   ```
   java -cp "out;App/resources" com.pokemonJavaTCG.App
   ```

4. En la terminal aparece la pregunta *"Deseas jugar por consola o por interfaz gráfica?"*. Escribe `2` y pulsa **ENTER** para abrir la ventana del juego, o `1` para jugar por consola.

> **Importante:** en el comando de ejecución hay que incluir `App/resources` (como aparece arriba), porque ahí están las imágenes, la música y los gritos de los Pokémon. Si solo escribes `java -cp out com.pokemonJavaTCG.App`, el juego abre pero sin imágenes ni sonido.

Para salir en cualquier momento usa el botón **X** de la esquina superior derecha de la ventana, o **Salir al escritorio** en el menú principal.

En el botón de **configuración** de la barra superior puedes activar o desactivar **Pantalla completa** en cualquier pantalla. La ventana se adapta al monitor y vuelve a su tamaño y posición anteriores al desactivarla. También puedes cambiar el tema de las barras y ajustar el sonido.

En **Configuraciones → Imagen → Fondo de batalla** puedes elegir el fondo del tablero; el cambio se aplica también durante una partida y se conserva mientras el juego esté abierto. Las imágenes compatibles añadidas directamente a `App/resources/images/backgrounds` aparecen automáticamente al abrir de nuevo la configuración. Los recursos empaquetados en un JAR también se detectan.

### Menú y tutorial

En el menú principal puedes pulsar las tres Poké Balls para revelar a Bulbasaur, Charmander y Squirtle en posiciones aleatorias, sin repetirlos. Al revelar un Pokémon o volver a pulsarlo se reproduce su grito.

El botón **Tutorial** inicia una partida de práctica para dos jugadores en el mismo equipo. Ambos eligen sus nombres y mazos, y reciben explicaciones durante la preparación y al usar las acciones del juego. La partida continúa hasta que haya un ganador; **Partida Rapida** inicia una partida sin esos diálogos.

## Guardar y cargar

- **Partida:** en la interfaz gráfica usa el botón **Guardar partida** (barra inferior del tablero); en consola, la opción **8. Guardar partida** del menú de acciones. El juego te pregunta con qué nombre guardar el archivo (sugiriendo `Jugador1_vs_Jugador2`) y pide confirmación antes de sobrescribir si ya existe uno con ese nombre. Para retomarla, elige **Cargar partida** en el menú principal (o **2. Cargar partida guardada** en consola) y selecciona el archivo de la lista. La partida vuelve en el mismo turno, con el mismo campo, manos, mazos, descartes, energías y puntos.
- **Mazos:** cada vez que empieza una partida se guarda el mazo de cada jugador con su nombre. En la siguiente partida, al elegir **Mazo guardado** (opción 5 en consola) se usa otra vez ese mismo mazo.
- Los archivos se crean en la carpeta `data/`, dentro de la carpeta desde donde se ejecuta el juego. Esa carpeta está en `.gitignore`; en `ejemplos/` hay un archivo de cada tipo para ver el formato.

## Formato de los archivos

Son archivos de texto plano. Los campos se separan con `;` y las listas de cartas con `,`. Las cartas se guardan por su nombre y al cargar se vuelven a crear con los catálogos.

### `data/mazos.csv`

Una línea por jugador:

```
nombre;carta1,carta2,...,carta20;tipoDeEnergía
```

Ejemplo (recortado):

```
Ash;Moltres ex,Poke Ball,Pocion,Arcanine,...,Charizard;Fuego
```

- `tipoDeEnergía` es el tipo de la zona de energía del mazo (`Fuego`, `Agua`, `Eléctrico` o `Psíquico`).
- Si el jugador vuelve a jugar, su línea se reemplaza (no se duplica).
- Al cargar se valida el mazo: 20 cartas, máximo 2 copias por nombre y al menos 6 Pokémon básicos.

> **Decisión de diseño:** como `;` separa los campos en los dos archivos, el juego no acepta nombres de jugador que tengan `;` (lo valida tanto la consola como la ventana). Así un nombre nunca puede partir una línea en más campos de los esperados y dañar el archivo. La `,` sí se permite en el nombre porque solo separa cartas, y el nombre va en su propio campo.

### `data/<nombre>.txt` (partidas guardadas)

Cada línea empieza con una etiqueta. Las líneas de jugador llevan después el número del jugador (`1` o `2`).

| Etiqueta | Formato | Qué guarda |
|---|---|---|
| `TURN` | `TURN;número` | Número de turno |
| `CURRENT` | `CURRENT;1` o `CURRENT;2` | Jugador que tiene el turno |
| `POINTS` | `POINTS;puntosJ1;puntosJ2` | Puntos de premio |
| `NAME` | `NAME;n;nombre` | Nombre del jugador |
| `DECKTYPE` | `DECKTYPE;n;tipo` | Tipo de mazo (para la energía de la zona) |
| `ENERGY` | `ENERGY;n;cantidad` | Energía de la zona disponible este turno |
| `FLAGS` | `FLAGS;n;yaAtacó;yaJugóSoporte;retiroReducido;turnosIniciados` | Estado del turno (`true`/`false`), reducción de Turbo Velocidad y turnos iniciados |
| `HAND` | `HAND;n;carta,carta,...` | Mano (puede quedar vacía) |
| `DECK` | `DECK;n;carta,carta,...` | Mazo en orden; la primera es la que se roba |
| `DISCARD` | `DISCARD;n;carta,carta,...` | Pila de descarte (tope primero; puede quedar vacía) |
| `ACTIVE` | `ACTIVE;n;nombre;vida;energía;puedeEvolucionar` | Pokémon activo con vida actual, energía adjunta y si puede evolucionar este turno |
| `BENCH` | `BENCH;n;nombre;vida;energía;puedeEvolucionar` | Un Pokémon de la banca por línea (máximo 2) |

Ejemplo completo en [`ejemplos/partida.txt`](ejemplos/partida.txt).

## Excepciones propias

| Excepción | Dónde se lanza | Cuándo |
|---|---|---|
| `CorruptFileException` | `GameRepository`, `DeckRepository` | El archivo no se puede leer o una línea está mal formada (faltan campos, un número no es número, carta desconocida, vida inválida). |
| `SaveGameNotFoundException` | `GameRepository.loadGame` | Se intenta cargar y no existe ninguna partida guardada en `data/` o falta el archivo seleccionado. |
| `InvalidDeckException` | `DeckFactory.createDeckFromNames` | El mazo guardado no existe o no cumple las reglas (20 cartas, máx. 2 copias, 6 básicos). |
| `InvalidActionException` | `Player` (`validateCanAttack`, `validateAttack`, `validateCanRetreat`, `validateRetreat`, `validateEvolve`, `validatePlayCard`, `validatePlaceOnBench`, `validateAttachEnergy`) | El jugador intenta una acción que no está permitida en su turno: atacar dos veces o sin energía, retirar sin banca, evolucionar en el primer turno, poner una evolución en la banca, adjuntar dos energías, etc. |

El modelo lanza las excepciones, `GameController` las atrapa y la vista (consola o ventana) le muestra al usuario el mensaje. El juego no se cierra por un archivo inexistente o dañado.

## Estructuras de datos

| Estructura | Dónde se usó | Por qué |
|---|---|---|
| `HashMap<String, Supplier<...>>` | `PokemonCatalog`, `ObjectCatalog`, `TrainerCatalog` | Asocia el nombre de cada carta con su constructor para instanciar cartas en O(1) al armar mazos y cargar archivos de guardado, en lugar de recorrer cadenas de `if`/`switch` o listas. |
| `HashMap<String, Integer>` | `Deck.validateDeck` | Cuenta las copias de cada carta por nombre en un solo recorrido. Buscar y sumar es O(1); con una lista habría que recorrerla por cada carta para contar. |
| `HashSet<String>` | `DeckFactory.createRandomDeck` | Evita procesar dos veces el mismo nombre de carta. `add` devuelve `false` si ya estaba, sin recorrer nada. |
| `HashSet<PokemonCard>` | `Player.pokemonEligibleToEvolve` | Guarda qué Pokémon pueden evolucionar este turno. Preguntar `contains` es O(1) y no puede quedar un Pokémon repetido. |
| `TreeSet<String>` | `ResourceManager`, `GameRepository.listSavedGames` | Lista los fondos de batalla y las partidas guardadas (`.txt`) sin repetir y ya ordenados alfabéticamente para mostrarlos al usuario. |
| `Queue<AbstractCard>` (`ArrayDeque`) | `Deck` | El mazo funciona como una cola FIFO: la primera carta es la siguiente que se roba. `poll()` la saca en O(1); con un `ArrayList`, `remove(0)` tenía que correr todas las demás cartas (O(n)). Para barajar se pasa a una lista temporal y se vuelve a llenar la cola. |
| `Deque<AbstractCard>` (`ArrayDeque` como pila LIFO) | `Player.discardPile` | La pila de descarte recibe cartas jugadas, descartadas y Pokémon derrotados en orden LIFO: `push()` apila en el tope y `peek()` consulta la última carta descartada en O(1). |
| `ArrayList` | `Hand`, banca de `Player` | El orden importa y se accede por posición (elegir carta de la mano, Pokémon de la banca). Tamaño variable. |

## Cómo se juega


### Objetivo

Ganas el duelo en cuanto ocurre **una** de estas tres cosas:

1. Consigues **3 puntos de premio**.
2. Tu rival **no puede robar carta** al inicio de su turno porque su mazo se quedó vacío.
3. Tu rival **se queda sin Pokémon en juego** (ni activo ni en la banca).

### Antes de empezar

1. En el menú principal pulsa **Partida Rapida**.
2. El **jugador 1** escribe su **nombre**, elige su **mazo** en la lista (Fuego, Agua, Eléctrico o Psíquico) y pulsa **Siguiente**. Luego hace lo mismo el **jugador 2**. Si falta el nombre o el mazo, el juego avisa *"Debe ingresar el nombre y seleccionar un deck."* y no deja avanzar.
3. Pulsa **Lanzar moneda**. La moneda decide quién juega primero; después pulsa **Siguiente**.
4. Se reparten **5 cartas** a cada jugador. Si en esa mano no hay ningún Pokémon básico, la mano vuelve al mazo, se baraja y se reparte otra vez (mulligan automático).
5. **Preparación:** cada jugador, por turnos, elige con botones su **Pokémon activo** y, si quiere, hasta **2 Pokémon básicos para la banca** (pulsa **Terminar** cuando no quiera poner más). Mientras uno se prepara, el otro no debe mirar la pantalla.
6. Aparece la pantalla de **cambio de turno** y empieza el primer jugador.

### El tablero

| Zona | Qué muestra |
|---|---|
| **Arriba a la izquierda y a la derecha** | El nombre de cada jugador, sus **puntos de premio** (x/3) y cuántas cartas le quedan en el **mazo**. |
| **Arriba al centro** | El **número de turno** y el jugador que está jugando. |
| **Casillas de Pokémon** | El jugador 1 juega a la **derecha** y el jugador 2 a la **izquierda**. Cada uno tiene un **Pokémon activo** (al centro) y **2 casillas de banca** (a los lados). Cada casilla muestra el **nombre**, la **etapa**, los **PS actuales/máximos**, un icono del tipo de energía del mazo con la cantidad adjunta y el **costo de retirada**. Los iconos de energía de las tarjetas usan imágenes Tera para los cuatro mazos. |
| **Registro de eventos** | El cuadro del centro narra todo lo que pasa: ataques, daño con debilidad, evoluciones, Pokémon derrotados, puntos de premio y cartas jugadas. Se puede desplazar para ver lo anterior. |
| **Mano** | Las cartas del jugador en turno. Cada carta es una imagen que se puede tocar. Si pasas el mouse por encima, aparece su nombre. |
| **Botones de acción** | **Energía**, **Evolucionar**, **Atacar** y **Retirada**. |
| **Abajo** | La **energía del campo**: muestra el tipo de energía del turno, o **Usada** si ya la adjuntaste. Al lado está el botón **Pasar turno**. |

Si tocas un Pokémon del tablero sin haber elegido ninguna acción, escucharás su grito.

### Tu turno

Al empezar tu turno, el juego hace dos cosas por ti:

- **Robas 1 carta** de tu mazo.
- **Recibes 1 energía** para adjuntar. Si no la usas en ese turno, se pierde (no se acumula).

Después puedes hacer las acciones en el orden que quieras. Cada una tiene sus límites:

| Acción | Cómo se hace | Límites |
|---|---|---|
| **Adjuntar energía** | Pulsa **Energía** y luego toca uno de tus Pokémon (el activo o uno de la banca). | Solo **1 por turno**. |
| **Jugar una carta de entrenador u objeto** | Toca la carta en tu mano y confirma. **Poción** cura al Pokémon activo. Con **Misty**, eliges en una ventana a cuál de tus Pokémon de Agua le das la energía. | Los **objetos** no tienen límite por turno; de las cartas de **soporte** solo puedes jugar **1 por turno**. |
| **Colocar un Pokémon en la banca** | Toca un Pokémon **básico** de tu mano, confirma y luego toca una casilla **vacía** de tu banca. | La banca admite **máximo 2**. Las cartas de evolución no se pueden poner en la banca. |
| **Evolucionar** | Pulsa **Evolucionar** y luego toca el Pokémon que quieres evolucionar. El juego busca en tu mano la carta de evolución que le corresponde. | Ver la sección **Evolución**. |
| **Retirar el Pokémon activo** | Pulsa **Retirada** y elige qué Pokémon de la banca pasa a ser el activo. El Pokémon retirado vuelve a tu mano conservando sus PS y las energías restantes. | Necesitas un Pokémon en la banca y pagar el **costo de retirada**: se descartan esa cantidad de energías del Pokémon que se retira. |
| **Atacar** | Pulsa **Atacar** y elige uno de los ataques de tu Pokémon activo. Cada ataque muestra su daño y su costo. | Necesitas tener adjuntas **al menos tantas energías como cuesta el ataque** (las energías no se gastan al atacar). Solo puedes atacar **1 vez por turno**, y **el jugador que empieza la partida no puede atacar en su primer turno**. |
| **Pasar turno** | Pulsa **Pasar turno**. | — |

**Turbo Velocidad** reduce en 1 el costo de retirada del activo durante el turno y la tarjeta muestra el costo reducido. Al terminar el turno o retirar al Pokémon, la reducción se elimina.

Si el Pokémon retirado es una evolución, vuelve a la mano como carta de evolución y no puede colocarse directamente en la banca. Si un Pokémon básico retirado vuelve a entrar en juego, no puede evolucionar hasta un turno posterior.

Si intentas algo que no se puede hacer en ese momento, el juego te explica por qué. Por ejemplo: *"Snorlax no tiene la energía necesaria para Golpe Cuerpo"* o *"No puedes evolucionar en tu primer turno"*.

### Cambio de turno

Al pasar el turno, la mano se oculta y aparece el mensaje *"Turno de (nombre). Pásale el computador y presiona Continuar."*. Así un jugador no ve la mano del otro. Al pulsar **Continuar**, el nuevo jugador roba su carta y ve su mano.

![Cambio de turno](capturas/cambio_turno.png)

### Evolución

Una carta de evolución se coloca sobre un Pokémon en juego (activo o de la banca) cuyo nombre coincida con el de **"Evoluciona de"**. Por ejemplo, Charmeleon se coloca sobre Charmander.

**Reglas:**

- Una **Fase 1** se coloca sobre su Pokémon **básico**, y una **Fase 2** solo sobre su **Fase 1**. No se puede saltar de básico a Fase 2.
- **Nadie puede evolucionar en su primer turno.**
- No se puede evolucionar un Pokémon que **entró en juego en ese mismo turno**.
- Cada Pokémon puede evolucionar **solo una vez por turno**: de básico a Fase 2 toma al menos dos turnos.
- Sí puedes evolucionar **varios Pokémon distintos** en el mismo turno, y puedes **atacar después de evolucionar**.

**Qué pasa al evolucionar:**

- El Pokémon **conserva sus energías y el daño** que tenía. Sus PS máximos pasan a ser los de la evolución. Por ejemplo, un Charmander con 20/60 PS (40 de daño) evoluciona a Charmeleon y queda con 50/90 PS.
- El tipo, los ataques y el costo de retirada pasan a ser los de la evolución.
- Las cartas de evolución **no cuentan como Pokémon básicos**: no evitan el mulligan, no se pueden poner en la banca desde la mano y la Poké Ball no las busca.

### Combate

- El daño del ataque se aplica al **Pokémon activo del rival**.
- **Debilidad:** si el tipo del *ataque* es al que el Pokémon defensor es débil, el ataque hace **+20 de daño**. En esta versión, los Pokémon de **Fuego** son débiles a los ataques de **Agua**, los de **Agua** a los ataques **Eléctricos** y los **Incoloros** a los ataques **Psíquicos**. Cuenta el tipo del ataque, no el del Pokémon que ataca: por ejemplo, Picotazo de Zapdos ex es un ataque Incoloro.
- Cuando un Pokémon se queda **sin PS**, sale del campo junto con sus evoluciones y sus energías, y quien lo derrotó gana **1 punto de premio** (o **2 puntos** si era un Pokémon **ex**).
- El dueño del Pokémon derrotado **elige en una ventana a otro Pokémon de su banca** como nuevo activo. Si no le queda ninguno, pierde el duelo.

![Ataque que derrota a un Pokémon ex](capturas/ataque.png)

### Fin de la partida

Cuando alguien gana, aparece un mensaje que anuncia al campeón y **cómo ganó** (por puntos de premio, porque el rival se quedó sin Pokémon o porque el rival no pudo robar carta). En ese mismo mensaje puedes elegir:

- **Nueva partida:** vuelve a la pantalla del jugador 1 para empezar otro duelo.
- **Salir:** cierra el juego.

![Fin de la partida](capturas/victoria.png)

### Cartas de entrenador

| Carta | Tipo | Efecto |
|---|---|---|
| Investigacion del Profesor | Soporte | Descartas toda tu mano y robas 2 cartas del mazo. |
| Misty | Soporte | Adjuntas hasta 3 energías a uno de tus Pokémon de tipo Agua que esté en juego. |
| Pocion | Objeto | Curas 20 PS a tu Pokémon activo. |
| Poke Ball | Objeto | Buscas en tu mazo 1 Pokémon básico y lo pones en tu mano. |
| Turbo Velocidad | Objeto | Durante este turno, el costo de retirada de tu Pokémon activo baja en 1. |

### Mazos

Cada mazo tiene exactamente **20 cartas**: 2 copias de cada una de las 10 cartas distintas que lo forman, y siempre incluye al menos 6 Pokémon básicos.

| Mazo | Pokémon | Entrenador |
|---|---|---|
| 🔥 Fuego | Charmander, Charmeleon, Charizard, Moltres ex, Growlithe, Arcanine | Pocion, Poke Ball, Turbo Velocidad, Investigacion del Profesor |
| 💧 Agua | Squirtle, Wartortle, Blastoise, Magikarp, Gyarados, Articuno ex, Psyduck, Golduck | Poke Ball, Misty |
| ⚡ Eléctrico | Pikachu, Raichu, Zapdos ex, Electabuzz, Jigglypuff, Wigglytuff, Snorlax | Pocion, Poke Ball, Investigacion del Profesor |
| 🔮 Psíquico | Mewtwo ex, Gastly, Haunter, Gengar, Jigglypuff, Wigglytuff, Snorlax | Pocion, Turbo Velocidad, Investigacion del Profesor |

### Pokémon disponibles

La columna **Etapa** es la que muestra el juego: **Básico** es el único que puedes colocar al empezar o en la banca; **Fase 1** y **Fase 2** son evoluciones. Los Pokémon **ex** valen 2 puntos de premio al ser derrotados.

| Pokémon | Tipo | Etapa | PS | Retirada | Ataques: nombre (energías) → daño | Evoluciona de |
|---|---|---|---|---|---|---|
| Charmander | 🔥 Fuego | Básico | 60 | 1 | Ascuas (1) → 30 | — |
| Charmeleon | 🔥 Fuego | Fase 1 | 90 | 2 | Garra ígnea (2) → 50 | Charmander |
| Charizard | 🔥 Fuego | Fase 2 | 150 | 2 | Giro Fuego (4) → 120 | Charmeleon |
| Moltres ex | 🔥 Fuego | Básico | 130 | 2 | Aleteo (1) → 30<br>Danza Infernal (3) → 70 | — |
| Growlithe | 🔥 Fuego | Básico | 70 | 1 | Mordisco (1) → 10 | — |
| Arcanine | 🔥 Fuego | Fase 1 | 130 | 2 | Lanzallamas (3) → 90 | Growlithe |
| Squirtle | 💧 Agua | Básico | 60 | 1 | Placaje (1) → 20 | — |
| Wartortle | 💧 Agua | Fase 1 | 80 | 1 | Salpicadura (2) → 40 | Squirtle |
| Blastoise | 💧 Agua | Fase 2 | 150 | 3 | Hidrobomba (3) → 100 | Wartortle |
| Magikarp | 💧 Agua | Básico | 30 | 1 | Chapoteo (1) → 10 | — |
| Gyarados | 💧 Agua | Fase 1 | 150 | 4 | Hiperrayo (4) → 100 | Magikarp |
| Articuno ex | 💧 Agua | Básico | 130 | 2 | Viento Helado (1) → 30<br>Ventisca (3) → 100 | — |
| Psyduck | 💧 Agua | Básico | 60 | 1 | Dolor de Cabeza (1) → 20 | — |
| Golduck | 💧 Agua | Fase 1 | 90 | 1 | Rayo Aurora (2) → 60 | Psyduck |
| Pikachu | ⚡ Eléctrico | Básico | 60 | 1 | Mordisco (1) → 20 | — |
| Raichu | ⚡ Eléctrico | Fase 1 | 100 | 1 | Trueno (2) → 60 | Pikachu |
| Zapdos ex | ⚡ Eléctrico | Básico | 130 | 2 | Picotazo (1) → 30<br>Tormenta Electrica (3) → 100 | — |
| Electabuzz | ⚡ Eléctrico | Básico | 80 | 1 | Puño Trueno (2) → 40 | — |
| Mewtwo ex | 🔮 Psíquico | Básico | 150 | 2 | Ataque Psiquico (2) → 50<br>Psicorrayo (3) → 150 | — |
| Gastly | 🔮 Psíquico | Básico | 50 | 1 | Lengüetazo (1) → 10 | — |
| Haunter | 🔮 Psíquico | Fase 1 | 70 | 1 | Tinieblas (2) → 40 | Gastly |
| Gengar | 🔮 Psíquico | Fase 2 | 130 | 2 | Bola Sombra (3) → 80 | Haunter |
| Jigglypuff | ⭐ Incoloro | Básico | 70 | 1 | Golpe (1) → 20 | — |
| Wigglytuff | ⭐ Incoloro | Fase 1 | 110 | 2 | Bofetón (2) → 50 | Jigglypuff |
| Snorlax | ⭐ Incoloro | Básico | 150 | 3 | Golpe Cuerpo (3) → 100 | — |

### Consejos para tu primera partida

- Adjunta tu energía **todos los turnos**, aunque no vayas a atacar todavía: si no la usas, se pierde.
- Mira el costo de cada ataque antes de decidir en qué Pokémon adjuntas la energía.
- Procura tener siempre al menos **un Pokémon en la banca**: si tu activo es derrotado y no te queda ninguno, pierdes el duelo.
- Guarda tus cartas de evolución para el turno siguiente a bajar el Pokémon básico: no se puede evolucionar el mismo turno en que entra en juego.
- Cuando aparezca la pantalla de **cambio de turno**, el otro jugador no debe mirar: después de pulsar **Continuar** se muestra la mano del jugador en turno.
