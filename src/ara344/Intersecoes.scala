package ara344

/** Interseções de curvas, teorema de Bézout e resultante.
  *
  * Bézout: duas curvas planas de graus d e e sem componente comum se
  * encontram em d·e pontos, contando multiplicidades e pontos no
  * infinito/complexos. Os exemplos abaixo mostram a conta fechando.
  */
object Intersecoes:

  /** Determinante exato por eliminação gaussiana com racionais. */
  def determinante(matriz: List[List[Racional]]): Racional =
    val n = matriz.size
    val m = Array.tabulate(n, n)((i, j) => matriz(i)(j))
    var det = Racional.um
    var sinal = 1
    var singular = false
    for col <- 0 until n if !singular do
      val pivo = (col until n).find(r => !m(r)(col).isZero)
      pivo match
        case None => singular = true
        case Some(r) =>
          if r != col then
            val tmp = m(r); m(r) = m(col); m(col) = tmp
            sinal = -sinal
          det = det * m(col)(col)
          for linha <- col + 1 until n do
            val fator = m(linha)(col) / m(col)(col)
            for k <- col until n do
              m(linha)(k) = m(linha)(k) - fator * m(col)(k)
    if singular then Racional.zero
    else if sinal < 0 then -det
    else det

  /** Resultante de dois polinômios em uma variável (coeficientes do
    * maior para o menor grau) via matriz de Sylvester. É zero se, e
    * somente se, eles têm raiz comum — é assim que se elimina uma
    * variável de um sistema de duas equações.
    */
  def resultante(f: List[Racional], g: List[Racional]): Racional =
    val df = f.size - 1
    val dg = g.size - 1
    val n = df + dg
    def linha(coefs: List[Racional], deslocamento: Int): List[Racional] =
      List.fill(deslocamento)(Racional.zero) ++ coefs ++
        List.fill(n - deslocamento - coefs.size)(Racional.zero)
    val linhasF = (0 until dg).map(i => linha(f, i)).toList
    val linhasG = (0 until df).map(i => linha(g, i)).toList
    determinante(linhasF ++ linhasG)

  final case class ExemploBezout(
      nome: String,
      descricao: String,
      graus: (Int, Int),
      pontosReais: List[String],
      conta: String
  )

  val exemplos: List[ExemploBezout] = List(
    ExemploBezout(
      "reta-cubica",
      "reta y = 0 × cúbica y² = x³ - x",
      (1, 3),
      List("(-1, 0)", "(0, 0)", "(1, 0)"),
      "1·3 = 3 pontos, todos reais e simples: a conta fecha sem " +
        "precisar de complexos nem do infinito."
    ),
    ExemploBezout(
      "reta-circulo",
      "reta y = x + 1 × círculo x² + y² = 25",
      (1, 2),
      List("(3, 4)", "(-4, -3)"),
      "1·2 = 2 pontos. Eliminando y: 2x² + 2x - 24 = 0, raízes " +
        "x = 3 e x = -4 (o resultante em y dá exatamente esse polinômio)."
    ),
    ExemploBezout(
      "dois-circulos",
      "círculos x² + y² = 25 e (x-3)² + y² = 16",
      (2, 2),
      List("(3, 4)", "(3, -4)"),
      "2·2 = 4: dois pontos reais afins e os dois pontos cíclicos " +
        "no infinito [1 : ±i : 0], por onde passa todo círculo. " +
        "Subtraindo as equações: x = 3, donde y = ±4."
    ),
    ExemploBezout(
      "tangente",
      "reta tangente y = -(3/4)x + 25/4 × círculo x² + y² = 25",
      (1, 2),
      List("(3, 4) com multiplicidade 2"),
      "1·2 = 2: um único ponto visível, mas contado duas vezes — " +
        "é a multiplicidade de interseção fazendo a conta fechar."
    )
  )

  def buscar(nome: String): Option[ExemploBezout] =
    exemplos.find(_.nome == nome.toLowerCase)
