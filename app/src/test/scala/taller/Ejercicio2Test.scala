package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class Ejercicio2Test extends AnyFunSuite {
  val obj = new Ejercicio2()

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

  test("El caso pequeño del enunciado, con dos tareas") {
    assert(obj.dotProductTask2(Array(1, 2, 3), Array(4, 5, 6)) == 32)
  }

  test("Un segmento cubre solo el rango pedido") {
    assert(obj.dotProductSegmento(Array(1, 2, 3, 4), Array(5, 6, 7, 8), 1, 3) == 33)
  }

  test("Dos tareas: positivos, negativos y mixtos") {
    assert(obj.dotProductTask2(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductTask2(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductTask2(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Cuatro tareas: positivos, negativos y mixtos") {
    assert(obj.dotProductTask4(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductTask4(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductTask4(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Ocho tareas: positivos, negativos y mixtos") {
    assert(obj.dotProductTask8(positivos1, positivos2) == esperado(positivos1, positivos2))
    assert(obj.dotProductTask8(negativos1, negativos2) == esperado(negativos1, negativos2))
    assert(obj.dotProductTask8(mixtos1, mixtos2) == esperado(mixtos1, mixtos2))
  }

  test("Un arreglo cuyo tamaño no es múltiplo de ocho") {
    val a = Array.tabulate(53)(i => i + 1)
    val b = Array.tabulate(53)(i => 3 * i + 1)
    assert(obj.dotProductTask8(a, b) == esperado(a, b))
  }
}
