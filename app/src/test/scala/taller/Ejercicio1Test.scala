package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class Ejercicio1Test extends AnyFunSuite {
  val obj = new Ejercicio1()

  // El valor de referencia se calcula aquí, no se le pide al ejercicio: así
  // una implementación vacía no puede coincidir consigo misma.
  def esperado(x: Array[Int], y: Array[Int]): Int =
    x.zip(y).map { case (a, b) => a * b }.sum

  // Tres parejas de arreglos de tamaño 50: positivos, negativos y mixtos.
  val positivos1 = Array.tabulate(50)(i => i + 1)
  val positivos2 = Array.tabulate(50)(i => 2 * i + 3)
  val negativos1 = Array.tabulate(50)(i => -(i + 1))
  val negativos2 = Array.tabulate(50)(i => -(2 * i + 3))
  val mixtos1 = Array.tabulate(50)(i => if (i % 2 == 0) i + 1 else -(i + 1))
  val mixtos2 = Array.tabulate(50)(i => if (i % 3 == 0) -(i + 2) else i + 2)

  test("Secuencial: el caso pequeño del enunciado") {
    assert(obj.dotProductSecuencial(Array(1, 2, 3), Array(4, 5, 6)) == 32)
  }

  test("Secuencial: los tres arreglos de tamaño 50") {
    assert(obj.dotProductSecuencial(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductSecuencial(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductSecuencial(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Un segmento cubre solo el rango pedido") {
    assert(obj.dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 1, 3) == 33)
  }

  test("Dos hilos: positivos, negativos y mixtos") {
    assert(obj.dotProductParallel2(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductParallel2(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductParallel2(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Cuatro hilos: positivos, negativos y mixtos") {
    assert(obj.dotProductParallel4(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductParallel4(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductParallel4(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Ocho hilos: positivos, negativos y mixtos") {
    assert(obj.dotProductParallel8(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductParallel8(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductParallel8(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Un arreglo cuyo tamaño no es múltiplo de ocho") {
    val a = Array.tabulate(53)(i => i + 1)
    val b = Array.tabulate(53)(i => 3 * i + 1)
    assert(obj.dotProductParallel8(a, b) == esperado(a, b))
  }
}
