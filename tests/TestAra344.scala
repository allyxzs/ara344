package ara344test

import ara344.*
import java.nio.file.{Files, Paths}
import scala.collection.immutable.ListMap

/** Testes do ARA 344, harness próprio (sem framework externo).
  * Rode com `make test`. Sai 0 se tudo passar, 1 se algo falhar.
  */
object TestAra344:
  private var total = 0
  private var falhas = 0

  private def verifica(descricao: String, condicao: Boolean): Unit =
    total += 1
    if !condicao then
      falhas += 1
      println(s"FALHOU: $descricao")

  private def r(n: Long): Racional = Racional(n)
  private def r(n: Long, d: Long): Racional = Racional(n, d)
  private def afim(x: Long, y: Long): Ponto = Ponto.Afim(r(x), r(y))

  private def testesRacionais(): Unit =
    verifica("normalização 6/8 = 3/4", r(6, 8) == r(3, 4))
    verifica("sinal no numerador", r(1, -2) == r(-1, 2))
    verifica("soma 1/2 + 1/3 = 5/6", r(1, 2) + r(1, 3) == r(5, 6))
    verifica("produto 2/3 · 9/4 = 3/2", r(2, 3) * r(9, 4) == r(3, 2))
    verifica("potência (2/3)² = 4/9", r(2, 3).pow(2) == r(4, 9))
    verifica("parse de fração", Racional.parse("-3/4").contains(r(-3, 4)))
    verifica("parse inválido", Racional.parse("abc").isEmpty)
    verifica("toString inteiro", r(5).toString == "5")
    verifica("toString fração", r(-3, 4).toString == "-3/4")

  private def testesPolinomios(): Unit =
    import Polinomio2.{constante, x, y}
    val circulo = x * x + y * y - constante(25)
    verifica("avaliação do círculo em (3,4) = 0",
      circulo.avaliar(r(3), r(4)).isZero)
    verifica("avaliação do círculo em (0,0) = -25",
      circulo.avaliar(r(0), r(0)) == r(-25))
    verifica("grau total do círculo = 2", circulo.grauTotal == 2)
    verifica("derivada em x do círculo = 2x",
      circulo.derivadaX == Polinomio2.termo(2, 1, 0))
    verifica("derivada em y do círculo = 2y",
      circulo.derivadaY == Polinomio2.termo(2, 0, 1))
    val produto = (x + y) * (x - y)
    verifica("(x+y)(x-y) = x² - y²",
      produto == x * x - y * y)
    verifica("toString do círculo",
      circulo.toString == "x^2 + y^2 - 25")
    verifica("círculo liso em (3,4)", !circulo.singularEm(r(3), r(4)))

  private def testesCurvas(): Unit =
    val circulo = Curvas.buscar("circulo").get
    verifica("círculo tem 12 pontos inteiros",
      circulo.pontosInteiros.size == 12)
    verifica("círculo contém (3,4) e (-4,-3)",
      circulo.pontosInteiros.contains((3, 4)) &&
        circulo.pontosInteiros.contains((-4, -3)))
    val elipse = Curvas.buscar("elipse").get
    verifica("elipse tem 4 pontos inteiros (os vértices)",
      elipse.pontosInteiros.toSet ==
        Set((5, 0), (-5, 0), (0, 3), (0, -3)))
    val hiperbole = Curvas.buscar("hiperbole").get
    verifica("hipérbole xy=12 tem 12 pontos inteiros",
      hiperbole.pontosInteiros.size == 12)
    val fermat = Curvas.buscar("fermat").get
    verifica("x³+y³=9 tem (1,2) e (2,1)",
      fermat.pontosInteiros == List((1, 2), (2, 1)))
    val cuspide = Curvas.buscar("cuspide").get
    verifica("cúspide singular na origem",
      cuspide.singularesNaCaixa == List((0, 0)))
    val nodo = Curvas.buscar("nodo").get
    verifica("nodo singular na origem",
      nodo.singularesNaCaixa == List((0, 0)))
    verifica("círculo sem singularidades",
      circulo.singularesNaCaixa.isEmpty)
    verifica("grau da cúbica de Fermat = 3", fermat.grau == 3)

  private def testesElipticasQ(): Unit =
    val e1 = Eliptica(-1, 0)
    verifica("Δ(y²=x³-x) = 64", e1.discriminante == r(64))
    verifica("j(y²=x³-x) = 1728", e1.jInvariante == r(1728))
    val e2 = Eliptica(0, 1)
    verifica("Δ(y²=x³+1) = -432", e2.discriminante == r(-432))
    verifica("j(y²=x³+1) = 0", e2.jInvariante == r(0))
    verifica("y²=x³ é singular", !Eliptica(0, 0).lisa)
    verifica("(-1,0) + (0,0) = (1,0) em y²=x³-x",
      e1.somar(afim(-1, 0), afim(0, 0)) == afim(1, 0))
    verifica("ponto de ordem 2: (0,0)+(0,0) = O",
      e1.somar(afim(0, 0), afim(0, 0)) == Ponto.Infinito)
    verifica("P + O = P", e1.somar(afim(1, 0), Ponto.Infinito) == afim(1, 0))
    val e3 = Eliptica(0, -2)
    val p = afim(3, 5)
    val doisP = e3.somar(p, p)
    verifica("2P = (129/100, -383/1000) em y²=x³-2",
      doisP == Ponto.Afim(r(129, 100), r(-383, 1000)))
    val tresP = e3.multiplo(3, p)
    verifica("3P = (164323/29241, -66234835/5000211) em y²=x³-2",
      tresP == Ponto.Afim(r(164323, 29241), r(-66234835, 5000211)))
    verifica("2P e 3P estão na curva",
      e3.contem(doisP) && e3.contem(tresP))
    verifica("0P = O", e3.multiplo(0, p) == Ponto.Infinito)
    verifica("associatividade num exemplo",
      e3.somar(e3.somar(p, doisP), p) == e3.somar(p, e3.somar(doisP, p)))
    val e4 = Eliptica(0, 1)
    verifica("2(2,3) = (0,1) em y²=x³+1",
      e4.somar(afim(2, 3), afim(2, 3)) == afim(0, 1))
    verifica("pontos pequenos de y²=x³-x incluem os de torção",
      e1.pontosRacionaisPequenos(5).contains(afim(0, 0)))

  private def testesElipticasModP(): Unit =
    verifica("#E(F_5) de y²=x³-x = 8",
      ElipticaModP.contagem(-1, 0, 5) == 8)
    verifica("#E(F_7) de y²=x³-x = 8",
      ElipticaModP.contagem(-1, 0, 7) == 8)
    verifica("#E(F_11) de y²=x³-x = 12",
      ElipticaModP.contagem(-1, 0, 11) == 12)
    verifica("#E(F_13) de y²=x³-x = 8",
      ElipticaModP.contagem(-1, 0, 13) == 8)
    verifica("#E(F_5) de y²=x³+1 = 6",
      ElipticaModP.contagem(0, 1, 5) == 6)
    verifica("#E(F_7) de y²=x³+1 = 12",
      ElipticaModP.contagem(0, 1, 7) == 12)
    for p <- List(5L, 7L, 11L, 13L, 17L, 19L, 23L, 29L, 31L) do
      verifica(s"Hasse vale para y²=x³-x em F_$p",
        ElipticaModP.hasseOk(-1, 0, p))
      verifica(s"Hasse vale para y²=x³+1 em F_$p",
        ElipticaModP.hasseOk(0, 1, p))
    verifica("ordem de (2,1) em E(F_5) = 4",
      ElipticaModP.ordem(-1, 5, (2, 1)) == 4)
    verifica("ordem de (0,0) em E(F_5) = 2",
      ElipticaModP.ordem(-1, 5, (0, 0)) == 2)
    verifica("(2,1)+(2,1) = (0,0) em E(F_5)",
      ElipticaModP.somar(-1, 5, Some((2L, 1L)), Some((2L, 1L)))
        .contains((0L, 0L)))
    verifica("Lagrange: ordem divide #E(F_5) = 8",
      8 % ElipticaModP.ordem(-1, 5, (2, 1)) == 0)

  private def testesIntersecoes(): Unit =
    verifica("determinante [[1,2],[3,4]] = -2",
      Intersecoes.determinante(
        List(List(r(1), r(2)), List(r(3), r(4)))) == r(-2))
    verifica("resultante(x²-2, x-1) = -1",
      Intersecoes.resultante(
        List(r(1), r(0), r(-2)), List(r(1), r(-1))) == r(-1))
    verifica("resultante(x²-1, x-1) = 0 (raiz comum)",
      Intersecoes.resultante(
        List(r(1), r(0), r(-1)), List(r(1), r(-1))).isZero)
    verifica("resultante(x²+1, x²-1) = 4",
      Intersecoes.resultante(
        List(r(1), r(0), r(1)), List(r(1), r(0), r(-1))) == r(4))
    val doisCirculos = Intersecoes.buscar("dois-circulos").get
    verifica("Bézout dois círculos: 2·2 = 4",
      doisCirculos.graus._1 * doisCirculos.graus._2 == 4)
    verifica("quatro exemplos de Bézout",
      Intersecoes.exemplos.size == 4)

  private def testesJsonSvgDemo(): Unit =
    verifica("JSON escapa aspas",
      Json.codificar("a\"b") == "\"a\\\"b\"")
    verifica("JSON objeto",
      Json.codificar(ListMap("lisa" -> true)) == "{\"lisa\": true}")
    verifica("JSON lista", Json.codificar(List(1, 2)) == "[1, 2]")
    val grafico = Svg.gerarGraficoSvg()
    verifica("grafico.svg começa com <svg", grafico.startsWith("<svg"))
    verifica("grafico.svg termina com quebra de linha",
      grafico.endsWith("</svg>\n"))
    verifica("grafico.svg determinístico",
      grafico == Svg.gerarGraficoSvg())
    val arquivo = Files.readString(
      Paths.get("assets/grafico.svg"),
      java.nio.charset.StandardCharsets.UTF_8
    )
    verifica("assets/grafico.svg é byte a byte o gerador",
      arquivo == grafico)
    val demo = Demo.demoTexto()
    verifica("demo menciona o ARA 344", demo.contains("ARA 344"))
    verifica("demo mostra j = 1728", demo.contains("j = 1728"))
    verifica("demo determinístico", demo == Demo.demoTexto())

  def main(args: Array[String]): Unit =
    testesRacionais()
    testesPolinomios()
    testesCurvas()
    testesElipticasQ()
    testesElipticasModP()
    testesIntersecoes()
    testesJsonSvgDemo()
    println(s"\n${total - falhas}/$total testes passaram")
    if falhas > 0 then
      println(s"$falhas falha(s)!")
      System.exit(1)
