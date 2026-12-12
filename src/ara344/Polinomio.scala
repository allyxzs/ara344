package ara344

/** Polinômio em duas variáveis x e y com coeficientes racionais exatos.
  * Representado como mapa (expoente de x, expoente de y) -> coeficiente,
  * sem coeficientes nulos.
  */
final case class Polinomio2(termos: Map[(Int, Int), Racional]):

  private def limpo(m: Map[(Int, Int), Racional]): Polinomio2 =
    Polinomio2(m.filter((_, c) => !c.isZero))

  def +(outro: Polinomio2): Polinomio2 =
    limpo(outro.termos.foldLeft(termos) { case (acc, (e, c)) =>
      acc.updated(e, acc.getOrElse(e, Racional.zero) + c)
    })

  def unary_- : Polinomio2 =
    Polinomio2(termos.map((e, c) => e -> -c))

  def -(outro: Polinomio2): Polinomio2 = this + (-outro)

  def *(outro: Polinomio2): Polinomio2 =
    limpo(
      (for
        ((i1, j1), c1) <- termos.toList
        ((i2, j2), c2) <- outro.termos.toList
      yield (i1 + i2, j1 + j2) -> (c1 * c2))
        .groupMapReduce(_._1)(_._2)(_ + _)
    )

  def avaliar(x: Racional, y: Racional): Racional =
    termos.foldLeft(Racional.zero) { case (acc, ((i, j), c)) =>
      acc + c * x.pow(i) * y.pow(j)
    }

  def grauTotal: Int =
    if termos.isEmpty then -1 else termos.keys.map((i, j) => i + j).max

  def derivadaX: Polinomio2 =
    limpo(termos.collect {
      case ((i, j), c) if i > 0 => (i - 1, j) -> (c * Racional(i))
    })

  def derivadaY: Polinomio2 =
    limpo(termos.collect {
      case ((i, j), c) if j > 0 => (i, j - 1) -> (c * Racional(j))
    })

  /** Um ponto da curva f = 0 é singular quando as duas derivadas
    * parciais também se anulam nele (não há reta tangente única).
    */
  def singularEm(x: Racional, y: Racional): Boolean =
    avaliar(x, y).isZero &&
      derivadaX.avaliar(x, y).isZero &&
      derivadaY.avaliar(x, y).isZero

  override def toString: String =
    if termos.isEmpty then "0"
    else
      val ordenados = termos.toList.sortBy { case ((i, j), _) =>
        (-(i + j), -i, -j)
      }
      ordenados.zipWithIndex.map { case (((i, j), c), idx) =>
        val variaveis =
          List(
            if i == 0 then "" else if i == 1 then "x" else s"x^$i",
            if j == 0 then "" else if j == 1 then "y" else s"y^$j"
          ).filter(_.nonEmpty).mkString
        val modulo = c.abs
        val corpo =
          if variaveis.isEmpty then modulo.toString
          else if modulo == Racional.um then variaveis
          else s"$modulo$variaveis"
        if idx == 0 then (if c.num < 0 then "-" else "") + corpo
        else (if c.num < 0 then " - " else " + ") + corpo
      }.mkString

object Polinomio2:
  def constante(c: Long): Polinomio2 =
    if c == 0 then Polinomio2(Map.empty)
    else Polinomio2(Map((0, 0) -> Racional(c)))
  def termo(coef: Long, i: Int, j: Int): Polinomio2 =
    Polinomio2(Map((i, j) -> Racional(coef)))
  val x: Polinomio2 = termo(1, 1, 0)
  val y: Polinomio2 = termo(1, 0, 1)
