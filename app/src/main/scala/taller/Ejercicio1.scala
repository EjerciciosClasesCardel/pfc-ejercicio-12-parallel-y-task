package taller

import common._

/** Producto punto con la abstracción `parallel`.
  *
  * Tal como está todo devuelve 0 y las pruebas quedan en rojo.
  */
class Ejercicio1 {

  /** Versión secuencial, que sirve de referencia para las demás. */
  def dotProductSecuencial(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  /** Suma de los productos entre las posiciones desde (incluida) y hasta
    * (excluida). Es la pieza que cada rama del paralelismo va a calcular.
    */
  def dotProductSegmento(x: Array[Int], y: Array[Int],
                         desde: Int, hasta: Int): Int = {
    0 // Completar
  }

  /** Divide el arreglo en dos mitades y las calcula con `parallel`. */
  def dotProductParallel2(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  /** Cuatro segmentos, anidando `parallel`. */
  def dotProductParallel4(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  /** Ocho segmentos, anidando `parallel` un nivel más. */
  def dotProductParallel8(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }
}
