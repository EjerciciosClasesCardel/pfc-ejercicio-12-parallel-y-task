package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class EjercicioTest extends AnyFunSuite {
  val objEjer = new Ejercicio()

  // Los flotantes se comparan con una tolerancia: dos formas correctas de
  // elevar a una potencia difieren en los últimos decimales.
  def cerca(a: Double, b: Double): Boolean = math.abs(a - b) < 1e-6

  val siete = Array(1, 2, 3, 4, 5, 6, 7)
  val mil = Array.tabulate(1000)(i => i + 1)
  val cienMil = Array.tabulate(100000)(i => i + 1)

  // Tres parejas de arreglos de tamaño 50: positivos, negativos y mixtos.
  val positivos1 = Array.tabulate(50)(i => i + 1)
  val positivos2 = Array.tabulate(50)(i => 2 * i + 3)
  val negativos1 = Array.tabulate(50)(i => -(i + 1))
  val negativos2 = Array.tabulate(50)(i => -(2 * i + 3))
  val mixtos1 = Array.tabulate(50)(i => if (i % 2 == 0) i + 1 else -(i + 1))
  val mixtos2 = Array.tabulate(50)(i => if (i % 3 == 0) -(i + 2) else i + 2)
  val a53 = Array.tabulate(53)(i => i + 1)
  val b53 = Array.tabulate(53)(i => 3 * i + 1)

  // Punto 1: la norma-p con parallel

  test("distanciaSegmento suma las potencias del rango pedido y solo de ese") {
    assert(cerca(objEjer.distanciaSegmento(Array(1, 2, 3, 4), Array(0, 0, 0, 0), 2, 1, 3), 13.0))
    assert(cerca(objEjer.distanciaSegmento(Array(5, 5, 5), Array(1, 2, 3), 2, 0, 3), 29.0))
    assert(cerca(objEjer.distanciaSegmento(Array(1, 2), Array(4, 6), 1, 0, 2), 7.0))
  }

  test("distanciaSegmento con un rango vacío da 0, y el resto del arreglo no cuenta") {
    assert(cerca(objEjer.distanciaSegmento(Array(1, 2, 3), Array(9, 9, 9), 2, 1, 1), 0.0))
    assert(cerca(objEjer.distanciaSegmento(Array(1, 2, 3), Array(9, 9, 9), 2, 1, 2), 49.0))
  }

  test("distancia es la euclidiana con p = 2 y la de calles con p = 1") {
    assert(cerca(objEjer.distancia(Array(0, 0), Array(3, 4), 2), 5.0))
    assert(cerca(objEjer.distancia(Array(1, 2, 3), Array(4, 6, 3), 2), 5.0))
    assert(cerca(objEjer.distancia(Array(1, 2, 3), Array(4, 6, 3), 1), 7.0))
  }

  test("la distancia de un vector a sí mismo es 0 y a los ceros es su norma") {
    assert(cerca(objEjer.distancia(Array(7, 7, 7), Array(7, 7, 7), 2), 0.0))
    assert(cerca(objEjer.distancia(Array(-3, 4), Array(0, 0), 2), objEjer.pNorm(Array(-3, 4), 2)))
    assert(cerca(objEjer.distancia(Array(), Array(), 2), 0.0))
  }

  test("distanciaDos combina las sumas antes de sacar la raíz") {
    val ceros = Array.fill(1000)(0)
    val ceros9 = Array.fill(999)(0)
    val impar = Array.tabulate(999)(i => i + 1)
    assert(cerca(objEjer.distanciaDos(mil, ceros, 2), 18271.111077))
    assert(cerca(objEjer.distanciaDos(impar, ceros9, 2), 18243.724949))
    assert(cerca(objEjer.distanciaDos(Array(0, 0), Array(3, 4), 2), 5.0))
  }

  test("distanciaCuatro con cero, dos y un tamaño que no es múltiplo de cuatro") {
    val ceros9 = Array.fill(999)(0)
    val impar = Array.tabulate(999)(i => i + 1)
    assert(cerca(objEjer.distanciaCuatro(Array(), Array(), 2), 0.0))
    assert(cerca(objEjer.distanciaCuatro(Array(0, 0), Array(3, 4), 2), 5.0))
    assert(cerca(objEjer.distanciaCuatro(impar, ceros9, 2), 18243.724949))
  }

  test("las tres versiones de la distancia coinciden con mil elementos") {
    val ceros = Array.fill(1000)(0)
    val esperada = objEjer.pNorm(mil, 2)
    assert(cerca(objEjer.distancia(mil, ceros, 2), esperada))
    assert(cerca(objEjer.distanciaDos(mil, ceros, 2), esperada))
    assert(cerca(objEjer.distanciaCuatro(mil, ceros, 2), esperada))
    assert(cerca(objEjer.distanciaCuatro(mil, ceros, 3), objEjer.pNorm(mil, 3)))
  }

  test("minMaxPar encuentra el menor y el mayor del segmento") {
    assert(objEjer.minMaxPar(Array(3, 9, -2, 7), 0, 4, 2) == ((-2, 9)))
    assert(objEjer.minMaxPar(Array(-5, -1, -9), 0, 3, 2) == ((-9, -1)))
    assert(objEjer.minMaxPar(Array(4), 0, 1, 2) == ((4, 4)))
  }

  test("minMaxPar mira solo el segmento pedido") {
    assert(objEjer.minMaxPar(Array(100, 7, 1, 8, -50), 1, 4, 2) == ((1, 8)))
    assert(objEjer.minMaxPar(Array(1, 2, 3), 1, 1, 2) == ((Int.MaxValue, Int.MinValue)))
  }

  test("minMaxPar da lo mismo con cualquier umbral") {
    assert(objEjer.minMaxPar(cienMil, 0, 100000, 1000) == ((1, 100000)))
    assert(objEjer.minMaxPar(cienMil, 0, 100000, 3) == ((1, 100000)))
    assert(objEjer.minMaxPar(cienMil, 0, 100000, 200000) == ((1, 100000)))
  }

  test("mapReducePar transforma cada elemento antes de combinar") {
    assert(objEjer.mapReducePar(Array(1, 2, 3, 4), 0, 4, 2, 0)(x => x * x)(_ + _) == 30)
    assert(objEjer.mapReducePar(Array("a", "bb", "ccc"), 0, 3, 2, 0)(_.length)(_ + _) == 6)
    assert(objEjer.mapReducePar(Array(3, 9, -2, 7), 0, 4, 2, Int.MinValue)(x => x)(math.max) == 9)
  }

  test("mapReducePar acumula en Long y no se desborda") {
    val cuatroMaximos = Array.fill(4)(Int.MaxValue)
    assert(objEjer.mapReducePar(cuatroMaximos, 0, 4, 2, 0L)(_.toLong)(_ + _) == 8589934588L)
  }

  test("mapReducePar con concatenación conserva el orden") {
    assert(objEjer.mapReducePar(Array(1, 2, 3, 4, 5), 0, 5, 2, "")(_.toString)(_ + _) == "12345")
    assert(objEjer.mapReducePar(Array("x", "y", "z", "w"), 1, 3, 10, "")(s => s)(_ + _) == "yz")
  }

  test("mapReducePar con un rango vacío devuelve cero y no depende del umbral") {
    assert(objEjer.mapReducePar(Array(1, 2, 3), 1, 1, 2, 42)(x => x)(_ + _) == 42)
    assert(objEjer.mapReducePar(mil, 0, 1000, 2, 0L)(_.toLong)(_ + _) == 500500L)
    assert(objEjer.mapReducePar(mil, 0, 1000, 5000, 0L)(_.toLong)(_ + _) == 500500L)
    assert(objEjer.mapReducePar(mil, 0, 1000, 64, Int.MinValue)(x => x)(math.max) == 1000)
  }

  // Punto 3: el producto punto con task

  test("dotProductSegmento cubre solo el rango pedido") {
    assert(objEjer.dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 1, 3) == 33)
    assert(objEjer.dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 2, 2) == 0)
  }

  test("dotProductTask2 con el caso pequeño y con los tres arreglos de tamaño 50") {
    assert(objEjer.dotProductTask2(Array(1, 2, 3), Array(4, 5, 6)) == 32)
    assert(objEjer.dotProductTask2(positivos1, positivos2) == 87125)
    assert(objEjer.dotProductTask2(negativos1, negativos2) == 87125)
    assert(objEjer.dotProductTask2(mixtos1, mixtos2) == -3896)
  }

  test("dotProductTask4 con el caso pequeño y con los tres arreglos de tamaño 50") {
    assert(objEjer.dotProductTask4(Array(1, 2, 3), Array(4, 5, 6)) == 32)
    assert(objEjer.dotProductTask4(positivos1, positivos2) == 87125)
    assert(objEjer.dotProductTask4(negativos1, negativos2) == 87125)
    assert(objEjer.dotProductTask4(mixtos1, mixtos2) == -3896)
  }

  test("dotProductTask8 con tres elementos y con los tres arreglos de tamaño 50") {
    assert(objEjer.dotProductTask8(Array(1, 2, 3), Array(4, 5, 6)) == 32)
    assert(objEjer.dotProductTask8(positivos1, positivos2) == 87125)
    assert(objEjer.dotProductTask8(negativos1, negativos2) == 87125)
    assert(objEjer.dotProductTask8(mixtos1, mixtos2) == -3896)
  }

  test("un tamaño que no es múltiplo de ocho no pierde ni repite posiciones") {
    assert(objEjer.dotProductTask2(a53, b53) == 150255)
    assert(objEjer.dotProductTask4(a53, b53) == 150255)
    assert(objEjer.dotProductTask8(a53, b53) == 150255)
  }

  // Punto 4: estimar pi con Monte Carlo y task

  test("mcAciertos con cero puntos da 0 y con la misma semilla repite") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(objEjer.mcAciertos(0, 42)(circulo) == 0)
    assert(objEjer.mcAciertos(1000, 42)(circulo) == objEjer.mcAciertos(1000, 42)(circulo))
    assert(objEjer.mcAciertos(1000, 42)(circulo) == 776)
    assert(objEjer.mcAciertos(1000, 7)(circulo) == 775)
  }

  test("mcAciertos cuenta los puntos de la región que se le pase") {
    val bajoCuadrado = (x: Double, y: Double) => y < x * x
    assert(objEjer.mcAciertos(1000, 42)(bajoCuadrado) == 335)
  }

  test("estimarArea es la fracción de aciertos") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(cerca(objEjer.estimarArea(1000, 42)(circulo), 0.776))
  }

  test("el área bajo y = x en el cuadrado unidad se acerca a un tercio") {
    val bajoCuadrado = (x: Double, y: Double) => y < x * x
    assert(math.abs(objEjer.estimarArea(100000, 42)(bajoCuadrado) - 1.0 / 3.0) < 0.01)
  }

  test("piMonteCarlo multiplica por cuatro el área del cuarto de círculo") {
    assert(cerca(objEjer.piMonteCarlo(1000, 42), 3.104))
    assert(math.abs(objEjer.piMonteCarlo(100000, 42) - math.Pi) < 0.01)
  }

  test("areaTask con una sola tarea da lo mismo que estimarArea") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(cerca(objEjer.areaTask(1000, 1, 42)(circulo), 0.776))
    assert(cerca(objEjer.areaTask(1000, 1, 42)(circulo), objEjer.estimarArea(1000, 42)(circulo)))
  }

  test("areaTask reparte los puntos entre las tareas y no pierde ninguno") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(cerca(objEjer.areaTask(1000, 4, 42)(circulo), 0.779))
    assert(cerca(objEjer.areaTask(1002, 4, 42)(circulo), 0.779441))
  }

  test("con la misma semilla areaTask devuelve siempre el mismo valor") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(objEjer.areaTask(100000, 4, 42)(circulo) == objEjer.areaTask(100000, 4, 42)(circulo))
    assert(cerca(objEjer.areaTask(100000, 4, 42)(circulo), 0.78447))
  }

  test("con cien mil puntos las estimaciones de pi quedan a menos de 0.01") {
    val circulo = (x: Double, y: Double) => x * x + y * y < 1.0
    assert(math.abs(4.0 * objEjer.areaTask(100000, 4, 42)(circulo) - math.Pi) < 0.01)
    assert(math.abs(objEjer.areaTask(100000, 8, 42)((x, y) => y < x * x) - 1.0 / 3.0) < 0.01)
  }
}
