# Flappy Dog

Juego arcade en Java con interfaz gráfica, inspirado en Flappy Bird pero
protagonizado por un perro que trota entre tuberías. El objetivo es sobrevivir
el mayor tiempo posible: pasa entre las tuberías, esquiva el piso y recolecta
**huesos**, que funcionan como monedas. Cada partida tiene su **cronómetro de
supervivencia** y los 10 mejores puntajes se guardan en un **archivo binario**.

![Menú principal](docs/screenshot-menu.png)

![Partida en curso](docs/screenshot-juego.png)

## Características

- Perro, tuberías, huesos y nubes dibujados 100% con Java2D (sin imágenes externas).
- Cronómetro de supervivencia visible durante toda la partida (formato `mm:ss`).
- Huesos coleccionables: cada hueso vale **5 puntos**; pasar una tubería, **10 puntos**.
- Dificultad progresiva: la velocidad aumenta y el hueco entre tuberías se achica.
- Tabla de los 10 mejores puntajes guardada en `scores.dat` (archivo binario propio).
- Efectos de sonido generados por código (sin archivos de audio), silenciables con `M`.
- Pausa automática si la ventana pierde el foco en mitad de una partida.
- Cero dependencias externas: solo se necesita el JDK (Java 8 o superior).

## Cómo jugar

| Tecla | Acción |
| --- | --- |
| `ESPACIO`, `W`, `↑` o clic | Saltar (mantener el perro en el aire) |
| `ENTER` o clic | Empezar / reintentar |
| `P` o `ESC` | Pausa / continuar |
| `ESC` en Game Over | Volver al menú |
| `M` | Silenciar / activar sonido |

Si el perro toca una tubería o el piso, termina la partida. Si el puntaje entra
al top 10, el juego pide el nombre y lo guarda en `scores.dat`.

## Compilar y ejecutar

**Requisitos:** JDK 8 o superior (incluye `javac` y `java`). No requiere
librerías externas ni conexión a internet.

### Linux / macOS

```bash
chmod +x compile.sh run.sh    # solo la primera vez
./compile.sh
./run.sh
```

### Windows

Doble clic en `compile.bat` y, cuando termine, en `run.bat`.

### Compilación manual (si prefieres no usar los scripts)

Linux / macOS:

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out flappydog.FlappyDogApp
```

Windows (`cmd`):

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out flappydog.FlappyDogApp
```

> Importante: usar `-encoding UTF-8` para que los acentos del español se
> compilen bien. Los scripts ya lo incluyen.

## Repositorio Git

El ZIP entregado ya incluye el repositorio Git inicializado, con su historial.
Para publicarlo en GitHub o GitLab:

```bash
cd flappy-dog
git remote add origin https://github.com/TU_USUARIO/flappy-dog.git
git push -u origin main
```

`scores.dat` y `out/` están en `.gitignore` porque se generan al jugar o al
compilar.

## Estructura del proyecto (arquitectura MVC)

```
flappy-dog/
├── src/flappydog/
│   ├── FlappyDogApp.java          # main: arma el MVC y abre la ventana
│   ├── controller/
│   │   └── GameController.java    # bucle a 60 FPS, entrada, guardado de scores
│   ├── model/
│   │   ├── GameModel.java         # estado, física, colisiones, puntaje, cronómetro
│   │   ├── Dog.java               # física del perro (gravedad e impulso)
│   │   ├── Pipe.java              # tuberías y colisión círculo-rectángulo
│   │   ├── Bone.java              # huesos coleccionables
│   │   └── GameState.java         # MENU / PLAYING / PAUSED / GAME_OVER
│   ├── view/
│   │   ├── GamePanel.java         # panel Swing, escala 480x720 y entrada
│   │   ├── MenuScreen.java        # menú y tabla de puntajes
│   │   ├── GameScreen.java        # mundo, HUD y cronómetro
│   │   ├── GameOverScreen.java    # pantalla final y top 5
│   │   ├── DogSprite.java         # perro dibujado con Java2D
│   │   └── DrawUtils.java        # utilidades de dibujo compartidas
│   ├── persistence/
│   │   ├── ScoreEntry.java        # una fila de la tabla de puntajes
│   │   └── ScoreRepository.java  # lectura/escritura del archivo binario
│   └── sound/
│       └── SoundManager.java      # tonos generados por código
├── compile.sh / compile.bat       # compilación en un comando
├── run.sh / run.bat               # ejecución
├── docs/                          # capturas usadas en este README
├── README.md
└── .gitignore
```

Separación de responsabilidades:

- **Modelo** (`model`): contiene las reglas del juego y no importa Swing. Se
  puede probar sin abrir una ventana.
- **Vista** (`view`): solo lee el modelo y lo dibuja; también captura la entrada
  y la delega al controlador.
- **Controlador** (`controller`): une entrada, modelo, vista, sonido y
  persistencia; es dueño del bucle de animación.
- **Persistencia** (`persistence`): formato binario independiente de las clases,
  para que cambiar el código no rompa el archivo.

## La tabla de puntajes y el archivo binario

El archivo se llama `scores.dat` y se crea automáticamente en la carpeta desde
la que se ejecuta el juego (con los scripts, la raíz del proyecto). No se sube al
repositorio a propósito: es un dato del jugador.

**Formato** (big-endian, como lo escribe `DataOutputStream`):

| Campo | Tipo | Valor / significado |
| --- | --- | --- |
| Magic | `int` | `0x46445343` (bytes `FDSC`, "Flappy Dog Scores") |
| Versión | `int` | `1` |
| Cantidad | `int` | número de entradas guardadas |
| Por cada entrada | | |
| Nombre | UTF | 2 bytes de largo + caracteres (máx. 16) |
| Puntos | `int` | puntaje de la partida |
| Segundos | `int` | tiempo sobrevivido |
| Huesos | `int` | huesos recolectados |
| Fecha | `long` | `epochMillis` (para desempatar) |

Comienzo del archivo en hexadecimal: `46 44 53 43 00 00 00 01 00 00 00 02 ...`

![Pantalla final con el top 5](docs/screenshot-gameover.png)

El formato incluye número mágico y versión: si el archivo está corrupto o es de
otra versión, el juego lo ignora, avisa por consola y empieza una tabla vacía en
lugar de cerrarse. Al guardar se escribe en un archivo temporal y se reemplaza,
para no dejar el archivo a medias si el programa se cierra.

## Criterios de evaluación

| Criterio | Cómo se cumple |
| --- | --- |
| Cumplimiento de requisitos | Repositorio Git, estructura MVC, tabla en archivo binario y README con instrucciones. |
| Funcionamiento | Se compila con `compile.sh`/`compile.bat` y corre con `run.sh`/`run.bat`; validado con pruebas de lógica y render. |
| Cantidad de bugs | Colisiones círculo-rectángulo, `dt` limitado, pausa por pérdida de foco, validación del archivo de scores y recursos cerrados siempre. |
| Diversión | Dificultad progresiva, huesos como monedas, sonidos, animaciones y tabla de récords. |

## Solución de problemas

| Problema | Solución |
| --- | --- |
| `javac: command not found` | Falta el JDK (no basta el JRE). Instala JDK 8+ y vuelve a compilar. |
| `scores.dat` corrupto o de otra versión | Bórralo; el juego crea uno nuevo la siguiente vez que guardes. |
| No se escuchan sonidos | El sistema no tiene audio disponible (p. ej. servidor sin tarjeta). El juego sigue funcionando en silencio. |
| Acentos raros al compilar a mano | Añade `-encoding UTF-8` al comando `javac`. |
| Ventana más grande que la pantalla | Redimensiona la ventana: el lienzo se reescala y se centra solo. |

## Notas técnicas

- Lienzo lógico de 480x720; el panel lo escala manteniendo la proporción.
- Bucle con `javax.swing.Timer` de ~16 ms y avance por **delta time**, para que la
  física sea estable aunque el equipo vaya lento.
- La caja de colisión del perro es más pequeña que el dibujo (radio 17 px), para
  que las colisiones se sientan justas.
- El hueco entre tuberías se reduce de 188 a 158 px y la velocidad sube de 190 a
  340 px/s según avanzan las tuberías.
- `scores.dat` se guarda atómicamente (archivo temporal + reemplazo) y se ordena
  por puntos, tiempo y fecha.

Hecho con Java + Swing, sin dependencias externas.
