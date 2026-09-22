# Ejercicio 12 — Las abstracciones parallel y task

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Cuatro puntos sobre repartir un cálculo sin estado mutable. Primero con
`parallel`, que lanza dos cómputos y espera a los dos, sobre la distancia
entre dos vectores; después el mismo reparto con un umbral que decide cuándo
dejar de partir; luego con `task`, que deja en sus manos cuándo lanzar y
cuándo esperar; y al final la estimación de un área por Monte Carlo, repartida
entre varias tareas.

## Las dos abstracciones

Las dos vienen en `common`, que ya está en el proyecto:

```scala
import common._
```

`parallel(e1, e2)` evalúa los dos cómputos y devuelve la pareja de
resultados, el mismo valor que daría `(e1, e2)`; solo cambia el tiempo. Sus
parámetros se pasan por nombre: si se pasaran por valor, las expresiones se
evaluarían antes de entrar y no quedaría nada que repartir.

```scala
val (s1, s2) = parallel(sumSegment(a, p, 0, m), sumSegment(a, p, m, n))
power(s1 + s2, 1 / p)
```

`common` trae dos versiones de `parallel`: la de dos argumentos y una de
cuatro. Con la de dos también se pueden lanzar cuatro cosas, anidándola:

```scala
val (r1, r2, r3, r4)     = parallel(t1, t2, t3, t4)
val ((r1, r2), (r3, r4)) = parallel(parallel(t1, t2), parallel(t3, t4))
```

`task(e)` lanza el cómputo en segundo plano y devuelve enseguida algo que
representa esa tarea. El resultado se pide después con `join`, y
`task(e).join()` vale lo mismo que `e`:

```scala
val t1 = task(sumSegment(a, p, 0, m))
val t2 = task(sumSegment(a, p, m, n))
t1.join() + t2.join()
```

El orden importa. Lance **todas** las tareas antes de esperar la primera: si
escribe `task(a).join()` y solo entonces lanza la siguiente, el cómputo
vuelve a ser secuencial y no gana nada. Lanzar es barato; lo que cuesta es
`join`.

Partir hasta segmentos de un elemento tampoco sirve: lanzar una tarea cuesta
más que sumar dos números. Por eso el reparto recursivo lleva un **umbral**:
un segmento más corto que el umbral se calcula directamente y uno más largo
se parte por la mitad.

## Lo que hay que resolver

Todo va en `app/src/main/scala/taller/Ejercicio.scala`.

Las pruebas comparan los flotantes con una tolerancia de 10⁻⁶ y las tablas
traen el valor que afirma cada prueba. `power`, que ya está escrita, eleva
con `exp` y `log`, así que cuatro de los valores del Punto 1 llegan a la
consola con una cola de decimales: 13 sale como `13.000000000000002`, 24
como `23.999999999999993`, 5 como `4.999999999999999` y 2 como
`1.9999999999999998`. Los cuatro caen dentro de la tolerancia, igual que una
potencia calculada de otra forma.

### Punto 1: repartir una suma con `parallel`

```scala
def power(x: Double, p: Double): Double                      // ya escrita
def sumSegment(a: Array[Int], p: Double, s: Int, t: Int): Double   // ya escrita
def pNorm(a: Array[Int], p: Double): Double                  // ya escrita
def distanciaSegmento(a: Array[Int], b: Array[Int], p: Double,
                      s: Int, t: Int): Double
def distancia(a: Array[Int], b: Array[Int], p: Double): Double
def distanciaDos(a: Array[Int], b: Array[Int], p: Double): Double
def distanciaCuatro(a: Array[Int], b: Array[Int], p: Double): Double
```

La norma-p de la sesión viene escrita en el archivo: sirve de referencia,
porque lo que hay que hacer es llevar ese mismo esquema a **dos vectores**.

La distancia de Minkowski de orden `p` entre `a` y `b`, los dos de `n`
elementos, es

```
d(a, b) = ( |a(0) − b(0)|^p + |a(1) − b(1)|^p + … + |a(n−1) − b(n−1)|^p )^(1/p)
```

Con `p = 2` es la distancia de siempre, la del teorema de Pitágoras: de
`(0, 0)` a `(3, 4)` hay 5. Con `p = 1` se suman las diferencias sin
elevarlas, que es lo que recorre alguien que solo puede ir por calles
perpendiculares: 3 + 4 = 7. Y la distancia de un vector al vector de ceros
es su norma-p, así que `pNorm` es el caso `b = 0`.

`distanciaSegmento(a, b, p, s, t)` suma `|a(i) − b(i)|^p` para `i` entre `s`
incluido y `t` excluido; con `s == t` da 0. `distancia` la usa sobre todo el
arreglo y eleva a `1 / p`.

`distanciaDos` parte en `m = n / 2` y calcula las dos sumas con `parallel`.
Las sumas se combinan **antes** de elevar a `1 / p`: la raíz de cada mitad
sumada no es la distancia. `distanciaCuatro` hace lo mismo con cuatro
segmentos cortados en `n / 4`, `n / 2` y `3n / 4`; puede usar el `parallel`
de cuatro argumentos o anidar dos veces el de dos.

| Llamada | Resultado |
|---|---|
| `distanciaSegmento(Array(1, 2, 3, 4), Array(0, 0, 0, 0), 2, 1, 3)` | 13.0 |
| `distanciaSegmento(Array(5, 5, 5), Array(1, 2, 3), 2, 0, 3)` | 29.0 |
| `distanciaSegmento(Array(1, 2), Array(4, 6), 1, 0, 2)` | 7.0 |
| `distanciaSegmento(Array(1, 2, 3), Array(9, 9, 9), 2, 1, 1)` | 0.0 |
| `distanciaSegmento(Array(1, 2, 3), Array(9, 9, 9), 2, 1, 2)` | 49.0 |
| `distancia(Array(0, 0), Array(3, 4), 2)` | 5.0 |
| `distancia(Array(1, 2, 3), Array(4, 6, 3), 2)` | 5.0 |
| `distancia(Array(1, 2, 3), Array(4, 6, 3), 1)` | 7.0 |
| `distancia(Array(7, 7, 7), Array(7, 7, 7), 2)` | 0.0 |
| `distancia(Array(), Array(), 2)` | 0.0 |
| `distanciaDos(Array(0, 0), Array(3, 4), 2)` | 5.0 |
| `distanciaCuatro(Array(0, 0), Array(3, 4), 2)` | 5.0 |

Con `mil = Array.tabulate(1000)(i => i + 1)` y mil ceros, las tres versiones
dan 18271.111077; con 999 elementos, 18243.724949. Ese caso impar es el que
delata un corte mal calculado.

Los valores llegan a la consola con cola decimal, porque `power` pasa por
`exp` y `log`: 13 aparece como 13.000000000000002 y 5 como
4.999999999999999. Las pruebas comparan con una tolerancia de 1e-6.

### Punto 2: divide y vencerás con umbral

```scala
def minMaxPar(a: Array[Int], s: Int, t: Int, umbral: Int): (Int, Int)
def mapReducePar[A, B](a: Array[A], s: Int, t: Int, umbral: Int, cero: B)(f: A => B)(op: (B, B) => B): B
```

`minMaxPar` devuelve la pareja formada por el menor y el mayor de `a(s)`,
…, `a(t − 1)`. Si `t − s < umbral`, el segmento se recorre directamente;
si no, se parte en `m = s + (t − s) / 2`, las dos mitades se calculan con
`parallel` y las dos parejas se combinan tomando el menor de los dos menores
y el mayor de los dos mayores.

Con el segmento vacío devuelve `(Int.MaxValue, Int.MinValue)`, que es el
neutro de esa combinación: el primer elemento que aparezca gana a la vez
como menor y como mayor. Con `(0, 0)` en su lugar, un arreglo de puros
negativos daría 0 como mayor.

El umbral cambia cuántas tareas se lanzan, nunca el resultado: con 3, con
1000 y con un umbral más grande que el arreglo la pareja es la misma. Con
umbral 1 la recursión no termina, porque un segmento de un elemento se
partiría en uno vacío y él mismo; el umbral más pequeño que tiene sentido es
2.

`cienMil` es `Array.tabulate(100000)(i => i + 1)`.

| Llamada | Resultado |
|---|---|
| `minMaxPar(Array(3, 9, -2, 7), 0, 4, 2)` | `(-2, 9)` |
| `minMaxPar(Array(-5, -1, -9), 0, 3, 2)` | `(-9, -1)` |
| `minMaxPar(Array(4), 0, 1, 2)` | `(4, 4)` |
| `minMaxPar(Array(100, 7, 1, 8, -50), 1, 4, 2)` | `(1, 8)` |
| `minMaxPar(Array(1, 2, 3), 1, 1, 2)` | `(Int.MaxValue, Int.MinValue)` |
| `minMaxPar(cienMil, 0, 100000, 1000)` | `(1, 100000)` |
| `minMaxPar(cienMil, 0, 100000, 3)` | `(1, 100000)` |
| `minMaxPar(cienMil, 0, 100000, 200000)` | `(1, 100000)` |

`mapReducePar` aplica `f` a cada elemento del segmento y combina los
resultados con `op`, con el mismo reparto por umbral; con el segmento vacío
devuelve `cero`. Pide que `op` sea asociativa y que `cero` sea su neutro: 0
para la suma, `Int.MinValue` para el máximo y `""` para la concatenación.

El paso por `f` es lo que deja cambiar de tipo en el camino. Cuatro veces
`Int.MaxValue` no cabe en un `Int`, así que la suma se hace sobre `Long`:
`f` es `_.toLong` y `cero` es `0L`.

La concatenación no es conmutativa, y por eso los resultados parciales se
combinan como `op(izquierda, derecha)`: `"12345"`, no `"34512"`. Y si `op`
no fuera asociativa, el resultado dependería de dónde cayeran los cortes, es
decir, del umbral. Pruébelo en la consola con `_ - _` y umbrales 2 y 100.

| Llamada | Resultado |
|---|---|
| `mapReducePar(Array(1, 2, 3, 4), 0, 4, 2, 0)(x => x * x)(_ + _)` | 30 |
| `mapReducePar(Array("a", "bb", "ccc"), 0, 3, 2, 0)(_.length)(_ + _)` | 6 |
| `mapReducePar(Array(3, 9, -2, 7), 0, 4, 2, Int.MinValue)(x => x)(math.max)` | 9 |
| `mapReducePar(Array.fill(4)(Int.MaxValue), 0, 4, 2, 0L)(_.toLong)(_ + _)` | 8589934588 |
| `mapReducePar(Array(1, 2, 3, 4, 5), 0, 5, 2, "")(_.toString)(_ + _)` | "12345" |
| `mapReducePar(Array("x", "y", "z", "w"), 1, 3, 10, "")(s => s)(_ + _)` | "yz" |
| `mapReducePar(Array(1, 2, 3), 1, 1, 2, 42)(x => x)(_ + _)` | 42 |
| `mapReducePar(mil, 0, 1000, 2, 0L)(_.toLong)(_ + _)` | 500500 |
| `mapReducePar(mil, 0, 1000, 5000, 0L)(_.toLong)(_ + _)` | 500500 |
| `mapReducePar(mil, 0, 1000, 64, Int.MinValue)(x => x)(math.max)` | 1000 |

### Punto 3: el producto punto con `task`

```scala
def dotProductSegmento(x: Array[Int], y: Array[Int], desde: Int, hasta: Int): Int
def dotProductTask2(x: Array[Int], y: Array[Int]): Int
def dotProductTask4(x: Array[Int], y: Array[Int]): Int
def dotProductTask8(x: Array[Int], y: Array[Int]): Int
```

El producto punto de dos arreglos del mismo tamaño es la suma de los
productos posición a posición: con `Array(1, 2, 3)` y `Array(4, 5, 6)` da
32, porque 1·4 + 2·5 + 3·6 = 4 + 10 + 18. `dotProductSegmento` calcula esa
suma entre `desde` (incluido) y `hasta` (excluido).

Las otras tres reparten el arreglo en dos, cuatro y ocho segmentos. Con `k`
tareas el segmento `i` va de `i · n / k` a `(i + 1) · n / k`, de modo que
con 53 elementos los segmentos quedan de distinto largo pero ninguna
posición se pierde ni se repite. Con `task` no hace falta anidar: se lanzan
las ocho tareas y después se piden los ocho resultados. Con `Array(1, 2, 3)`
y ocho tareas varios segmentos quedan vacíos.

Las pruebas usan tres parejas de arreglos de tamaño 50 y una de tamaño 53:

```scala
val positivos1 = Array.tabulate(50)(i => i + 1)
val positivos2 = Array.tabulate(50)(i => 2 * i + 3)
val negativos1 = Array.tabulate(50)(i => -(i + 1))
val negativos2 = Array.tabulate(50)(i => -(2 * i + 3))
val mixtos1 = Array.tabulate(50)(i => if (i % 2 == 0) i + 1 else -(i + 1))
val mixtos2 = Array.tabulate(50)(i => if (i % 3 == 0) -(i + 2) else i + 2)
val a53 = Array.tabulate(53)(i => i + 1)
val b53 = Array.tabulate(53)(i => 3 * i + 1)
```

| Llamada | Resultado |
|---|---|
| `dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 1, 3)` | 33 |
| `dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 2, 2)` | 0 |
| `dotProductTask2(Array(1, 2, 3), Array(4, 5, 6))` | 32 |
| `dotProductTask4(Array(1, 2, 3), Array(4, 5, 6))` | 32 |
| `dotProductTask8(Array(1, 2, 3), Array(4, 5, 6))` | 32 |
| `dotProductTask2(positivos1, positivos2)`, con `Task4` y con `Task8` | 87125 |
| `dotProductTask2(negativos1, negativos2)`, con `Task4` y con `Task8` | 87125 |
| `dotProductTask2(mixtos1, mixtos2)`, con `Task4` y con `Task8` | -3896 |
| `dotProductTask2(a53, b53)`, con `Task4` y con `Task8` | 150255 |

### Punto 4: Monte Carlo con `task`

```scala
def mcAciertos(iter: Int, semilla: Long)
              (dentro: (Double, Double) => Boolean): Int
def estimarArea(iter: Int, semilla: Long)
               (dentro: (Double, Double) => Boolean): Double
def piMonteCarlo(iter: Int, semilla: Long): Double
def areaTask(iter: Int, tareas: Int, semilla: Long)
            (dentro: (Double, Double) => Boolean): Double
```

El método de Monte Carlo estima un área tirando puntos al azar: si de `iter`
puntos del cuadrado unidad caen `k` dentro de una región, el área de esa
región es aproximadamente `k / iter`, porque el cuadrado mide 1.

`mcAciertos(iter, semilla)(dentro)` tira `iter` puntos con
`new Random(semilla)`, dos `nextDouble()` por punto —primero `x`, después
`y`—, y cuenta los que cumplen `dentro(x, y)`. La misma semilla da siempre
los mismos puntos, y por eso el resultado se puede comprobar con un número
exacto en lugar de una tolerancia.

`estimarArea` es esa cuenta dividida por `iter`. `piMonteCarlo` es el caso
del cuarto de círculo de radio 1, `x² + y² < 1`, cuya área es `π / 4`: de ahí
sale pi multiplicando por cuatro.

`areaTask` reparte los `iter` puntos entre `tareas` tareas lanzadas con
`task`, cada una con su propia semilla derivada de `semilla` (la `k`-ésima
recibe `semilla + k`), y suma los aciertos con `join`. Cuando `iter` no es
múltiplo de `tareas`, el residuo se reparte de a uno entre las primeras: con
1002 puntos y 4 tareas quedan 251, 251, 250 y 250, y ningún punto se pierde.
Con una sola tarea tiene que dar exactamente lo mismo que `estimarArea`.

| Llamada | Resultado |
|---|---|
| `mcAciertos(0, 42)(circulo)` | 0 |
| `mcAciertos(1000, 42)(circulo)` | 776 |
| `mcAciertos(1000, 7)(circulo)` | 775 |
| `mcAciertos(1000, 42)(bajoCuadrado)` | 335 |
| `estimarArea(1000, 42)(circulo)` | 0.776 |
| `piMonteCarlo(1000, 42)` | 3.104 |
| `areaTask(1000, 1, 42)(circulo)` | 0.776 |
| `areaTask(1000, 4, 42)(circulo)` | 0.779 |
| `areaTask(1002, 4, 42)(circulo)` | 0.779441 |
| `areaTask(100000, 4, 42)(circulo)` | 0.78447 |

donde `circulo` es `(x, y) => x * x + y * y < 1.0` y `bajoCuadrado` es
`(x, y) => y < x * x`. El área bajo `y = x²` en el cuadrado unidad vale
exactamente 1/3, y con cien mil puntos la estimación queda a menos de 0.01;
con `piMonteCarlo` y cien mil puntos, a menos de 0.01 de pi.

Dos tareas con la misma semilla producirían los mismos puntos y el reparto
no serviría de nada: contaría cuatro veces lo mismo. Por eso cada tarea
recibe una semilla distinta, y por eso `areaTask(1000, 4, 42)` no da el
mismo número que `estimarArea(1000, 42)`: son otros puntos, y las dos
estimaciones son igual de válidas.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel y task
app/src/main/scala/taller/
    App.scala          programa de arranque
    Ejercicio.scala    aquí van los cuatro puntos

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    EjercicioTest.scala   los casos de las tablas
```

Su código va en `main`. Las pruebas viven aparte y no se tocan.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
```

Las pruebas arrancan en rojo y el trabajo es ponerlas en verde. El informe
completo queda en `app/build/reports/tests/test/index.html`.

## Cómo se trabaja

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. Verifique en **Actions** que la última ejecución quedó en verde.

## Restricciones

Este curso trabaja sin estado mutable: nada de `var`, `while`, `return` ni
variables que cambien. El resultado correcto por el camino equivocado no
cuenta como resultado correcto.
