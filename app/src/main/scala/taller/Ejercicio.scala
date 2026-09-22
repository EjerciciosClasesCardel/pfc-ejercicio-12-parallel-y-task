package taller

import common._
import scala.util.Random

class Ejercicio() {

  // Punto 1. Repartir una suma con parallel.
  //
  // La norma-p de la sesión queda escrita como referencia.
  def power(x: Double, p: Double): Double =
    math.exp(p * math.log(math.abs(x)))

  def sumSegment(a: Array[Int], p: Double, s: Int, t: Int): Double = {
    def aux(i: Int, acc: Double): Double =
      if (i >= t) acc
      else aux(i + 1, acc + power(a(i), p))
    aux(s, 0.0)
  }

  def pNorm(a: Array[Int], p: Double): Double =
    power(sumSegment(a, p, 0, a.length), 1 / p)

  // La suma de |a(i) - b(i)|^p para i entre s incluido y t excluido.
  def distanciaSegmento(a: Array[Int], b: Array[Int], p: Double,
                        s: Int, t: Int): Double = {
    0.0 // Completar
  }

  // La distancia de Minkowski de orden p entre a y b.
  def distancia(a: Array[Int], b: Array[Int], p: Double): Double = {
    0.0 // Completar
  }

  // La misma distancia, con el arreglo partido en dos segmentos.
  def distanciaDos(a: Array[Int], b: Array[Int], p: Double): Double = {
    0.0 // Completar
  }

  // La misma distancia, con el arreglo partido en cuatro segmentos.
  def distanciaCuatro(a: Array[Int], b: Array[Int], p: Double): Double = {
    0.0 // Completar
  }

  // Punto 2. Divide y vencerás con umbral.

  // El menor y el mayor de a(s), …, a(t - 1). Con el segmento vacío, la
  // pareja (Int.MaxValue, Int.MinValue).
  def minMaxPar(a: Array[Int], s: Int, t: Int, umbral: Int): (Int, Int) = {
    (0, 0) // Completar
  }

  // Aplica f a cada elemento del segmento y combina los resultados con op,
  // que es asociativa y tiene a cero como neutro.
  def mapReducePar[A, B](a: Array[A], s: Int, t: Int, umbral: Int,
                         cero: B)(f: A => B)(op: (B, B) => B): B = {
    cero // Completar
  }

  // Punto 3. El producto punto con task.

  // Suma de x(i) * y(i) para i entre desde (incluido) y hasta (excluido).
  def dotProductSegmento(x: Array[Int], y: Array[Int],
                         desde: Int, hasta: Int): Int = {
    0 // Completar
  }

  // El producto punto completo repartido en dos, cuatro y ocho tareas.
  // Todas las tareas se lanzan antes de pedir el primer resultado.
  def dotProductTask2(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  def dotProductTask4(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  def dotProductTask8(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  // Punto 4. Monte Carlo con task.

  // Cuántos de iter puntos al azar del cuadrado unidad caen en la región
  // que describe dentro. Con la misma semilla, siempre los mismos puntos.
  def mcAciertos(iter: Int, semilla: Long)
                (dentro: (Double, Double) => Boolean): Int = {
    0 // Completar
  }

  // El área de esa región, estimada con iter puntos.
  def estimarArea(iter: Int, semilla: Long)
                 (dentro: (Double, Double) => Boolean): Double = {
    0.0 // Completar
  }

  // Pi, a partir del área del cuarto de círculo de radio 1.
  def piMonteCarlo(iter: Int, semilla: Long): Double = {
    0.0 // Completar
  }

  // El área de la región, con los iter puntos repartidos entre tareas
  // tareas. Cada una recibe su propia semilla, derivada de semilla.
  def areaTask(iter: Int, tareas: Int, semilla: Long)
              (dentro: (Double, Double) => Boolean): Double = {
    0.0 // Completar
  }
}
