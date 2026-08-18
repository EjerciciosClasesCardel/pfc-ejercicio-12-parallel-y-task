package taller

import common._

/** El mismo producto punto, ahora con la abstracción `task`.
  *
  * La diferencia con `parallel` es que aquí usted decide cuándo lanzar cada
  * tarea y cuándo esperar su resultado. Lance todas antes de esperar la
  * primera: si espera enseguida, el cálculo vuelve a ser secuencial.
  *
  * Tal como está todo devuelve 0 y las pruebas quedan en rojo.
  */
class Ejercicio2 {

  def dotProductSegmento(x: Array[Int], y: Array[Int],
                         desde: Int, hasta: Int): Int = {
    0 // Completar
  }

  def dotProductTask2(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  def dotProductTask4(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }

  def dotProductTask8(x: Array[Int], y: Array[Int]): Int = {
    0 // Completar
  }
}
