package ara344

/** Curva plana clássica f(x, y) = 0, com busca exata de pontos
  * inteiros numa caixa [-caixa, caixa]².
  */
final case class Curva(
    nome: String,
    titulo: String,
    equacao: String,
    polinomio: Polinomio2,
    caixa: Int,
    genero: String,
    nota: String
):
  def grau: Int = polinomio.grauTotal

  def pontosInteiros: List[(Int, Int)] =
    (for
      x <- -caixa to caixa
      y <- -caixa to caixa
      if polinomio.avaliar(Racional(x), Racional(y)).isZero
    yield (x, y)).toList

  def singularesNaCaixa: List[(Int, Int)] =
    pontosInteiros.filter((x, y) =>
      polinomio.singularEm(Racional(x), Racional(y))
    )

object Curvas:
  import Polinomio2.{constante, termo, x, y}

  val catalogo: List[Curva] = List(
    Curva(
      "circulo", "Círculo", "x² + y² = 25",
      x * x + y * y - constante(25), 6,
      "0 (cônica lisa)",
      "Os pontos inteiros são os trios pitagóricos com hipotenusa 5."
    ),
    Curva(
      "elipse", "Elipse", "x²/25 + y²/9 = 1",
      termo(9, 2, 0) + termo(25, 0, 2) - constante(225), 6,
      "0 (cônica lisa)",
      "Semieixos 5 e 3; só os vértices têm coordenadas inteiras."
    ),
    Curva(
      "hiperbole", "Hipérbole", "xy = 12",
      x * y - constante(12), 12,
      "0 (cônica lisa)",
      "Pontos inteiros = pares de divisores de 12."
    ),
    Curva(
      "parabola", "Parábola", "y = x² - 4",
      y - x * x + constante(4), 5,
      "0 (cônica lisa)",
      "Gráfico de função: um ponto para cada x."
    ),
    Curva(
      "fermat", "Cúbica de Fermat", "x³ + y³ = 9",
      termo(1, 3, 0) + termo(1, 0, 3) - constante(9), 5,
      "1 (cúbica lisa, é uma curva elíptica disfarçada)",
      "9 = 1³ + 2³ = 2³ + 1³; o teorema de Fermat diz que expoentes " +
        "maiores que 2 não têm soluções inteiras positivas para somas " +
        "de duas potências iguais a uma terceira."
    ),
    Curva(
      "cuspide", "Cúspide", "y² = x³",
      y * y - termo(1, 3, 0), 5,
      "0 geométrico (singular, racional: t ↦ (t², t³))",
      "A origem é singular: as duas derivadas parciais se anulam nela."
    ),
    Curva(
      "nodo", "Nodo", "y² = x³ + x²",
      y * y - termo(1, 3, 0) - x * x, 5,
      "0 geométrico (singular, racional)",
      "Na origem a curva se cruza: duas tangentes, y = x e y = -x."
    )
  )

  def buscar(nome: String): Option[Curva] =
    catalogo.find(_.nome == nome.toLowerCase)
