# Clase 12 — Las abstracciones parallel y task

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

El mismo cálculo repartido de dos maneras. Primero con `parallel`, que lanza
dos cómputos y espera a los dos. Después con `task`, que deja en sus manos
cuándo lanzar y cuándo esperar.

## El problema

El producto punto de dos arreglos del mismo tamaño es la suma de los
productos posición a posición:

```
dotProduct(x, y) = x₁·y₁ + x₂·y₂ + … + xₙ·yₙ
```

Con `Array(1, 2, 3)` y `Array(4, 5, 6)` da **32**, porque 1·4 + 2·5 + 3·6 =
4 + 10 + 18.

Es un buen candidato para repartir: cada producto es independiente de los
demás y los resultados parciales se combinan sumando, que es una operación
asociativa.

## Las dos abstracciones

Las dos vienen en `common`, que ya está en el proyecto:

```scala
import common._
```

`parallel(e1, e2)` evalúa los dos cómputos y devuelve la pareja de
resultados. Sus parámetros se pasan por nombre: si se pasaran por valor, las
expresiones se evaluarían antes de entrar y no quedaría nada que repartir.

```scala
val (izq, der) = parallel(sumaSegmento(0, mitad), sumaSegmento(mitad, n))
izq + der
```

`task(e)` lanza el cómputo en segundo plano y devuelve enseguida algo que
representa esa tarea. El resultado se pide después con `join`:

```scala
val t1 = task(sumaSegmento(0, mitad))
val t2 = task(sumaSegmento(mitad, n))
t1.join() + t2.join()
```

El orden importa. Lance **todas** las tareas antes de esperar la primera: si
escribe `task(a).join()` y solo entonces lanza la siguiente, el cómputo
vuelve a ser secuencial y no gana nada.

## Lo que hay que resolver

### Ejercicio 1, con `parallel`

En `app/src/main/scala/taller/Ejercicio1.scala`:

```scala
def dotProductSecuencial(x: Array[Int], y: Array[Int]): Int
def dotProductSegmento(x: Array[Int], y: Array[Int], desde: Int, hasta: Int): Int
def dotProductParallel2(x: Array[Int], y: Array[Int]): Int
def dotProductParallel4(x: Array[Int], y: Array[Int]): Int
def dotProductParallel8(x: Array[Int], y: Array[Int]): Int
```

`dotProductSegmento` calcula la suma de los productos entre `desde`
(incluida) y `hasta` (excluida). Es la pieza que cada rama va a resolver, y
las tres versiones paralelas se arman repartiendo el rango completo en dos,
cuatro u ocho segmentos.

Para cuatro y ocho segmentos hay que anidar `parallel`: cada mitad se parte
otra vez. `parallel` solo sabe lanzar dos cosas a la vez.

### Ejercicio 2, con `task`

En `app/src/main/scala/taller/Ejercicio2.scala`, lo mismo con `task` y
`join`:

```scala
def dotProductSegmento(x: Array[Int], y: Array[Int], desde: Int, hasta: Int): Int
def dotProductTask2(x: Array[Int], y: Array[Int]): Int
def dotProductTask4(x: Array[Int], y: Array[Int]): Int
def dotProductTask8(x: Array[Int], y: Array[Int]): Int
```

Aquí no hace falta anidar: con `task` se pueden lanzar las ocho de una vez y
después pedir los ocho resultados.

## Lo que comprueban las pruebas

Las pruebas usan tres parejas de arreglos de tamaño 50 —positivos, negativos
y mixtos— y comparan contra un valor de referencia que calculan ellas mismas.
Comparar su versión paralela con su propia versión secuencial no sirve: si
las dos están vacías, coinciden en cero y la prueba pasaría sin que nada
funcione.

Hay además un caso con un arreglo de tamaño 53, que no es múltiplo de ocho.
Es el que descubre las divisiones que pierden o repiten elementos en el
último segmento.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel y task
app/src/main/scala/taller/
    App.scala          programa de arranque
    Ejercicio1.scala   con parallel
    Ejercicio2.scala   con task

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    Ejercicio1Test.scala  ejercicio 1
    Ejercicio2Test.scala  ejercicio 2
```

Su código va en `main`. Las pruebas viven aparte y no se tocan.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
./gradlew test --tests taller.Ejercicio1Test   # solo el ejercicio 1
./gradlew test --tests taller.Ejercicio2Test   # solo el ejercicio 2
```

Las pruebas arrancan en rojo y su trabajo es ponerlas en verde. El informe
completo queda en `app/build/reports/tests/test/index.html`.

## Cómo se entrega

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. En la tarea de la sesión en el campus, pegue la dirección de su fork y el
   hash del último commit, que sale con `git rev-parse HEAD`.

La calificación se hace sobre el commit reportado, no sobre lo que esté en el
fork el día de la revisión.

## Restricciones

Este curso trabaja sin estado mutable. Usar `var`, `while`, `return` o
cualquier variable que cambie deja la nota en 3.0 como máximo, aunque todas
las pruebas pasen. Y las versiones paralelas tienen que usar de verdad
`parallel` y `task`: una que calcule el resultado correcto de forma
secuencial no resuelve el ejercicio.
