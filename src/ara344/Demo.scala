package ara344

/** Demonstração determinística do ARA 344. */
object Demo:
  def demoTexto(): String =
    val circulo = Curvas.buscar("circulo").get
    val cuspide = Curvas.buscar("cuspide").get
    val e1 = Eliptica(-1, 0)
    val e2 = Eliptica(0, 1)
    val e3 = Eliptica(0, -2)
    val p = Ponto.Afim(Racional(3), Racional(5))
    val doisP = e3.somar(p, p)
    val tresP = e3.somar(doisP, p)
    val contagens = List(5L, 7L, 11L, 13L, 17L).map { primo =>
      s"#E(F_$primo) = ${ElipticaModP.contagem(-1, 0, primo)}"
    }
    val resultante = Intersecoes.resultante(
      List(Racional(1), Racional(0), Racional(-2)),
      List(Racional(1), Racional(-1))
    )
    List(
      "ARA 344 — Geometria Algébrica em Scala",
      "\"Onde as equações viram forma.\"",
      "",
      "== Curvas planas ==",
      s"círculo ${circulo.equacao}: ${circulo.pontosInteiros.size} pontos inteiros",
      s"  ${circulo.pontosInteiros.map((x, y) => s"($x, $y)").mkString(" ")}",
      s"cúspide ${cuspide.equacao}: singular na origem? " +
        s"${if cuspide.singularesNaCaixa.contains((0, 0)) then "sim" else "não"}" +
        " (derivadas parciais se anulam)",
      "círculo é liso em todos os pontos; gênero 0",
      "cúbica de Fermat x³ + y³ = 9: pontos inteiros (1, 2) e (2, 1)",
      "nodo y² = x³ + x²: singular na origem, tangentes y = x e y = -x",
      "",
      "== Curvas elípticas sobre Q ==",
      s"E: ${e1.equacao}   Δ = ${e1.discriminante}, j = ${e1.jInvariante}",
      s"E: ${e2.equacao}   Δ = ${e2.discriminante}, j = ${e2.jInvariante}",
      s"em ${e1.equacao}: (-1, 0) + (0, 0) = " +
        e1.somar(
          Ponto.Afim(Racional(-1), Racional(0)),
          Ponto.Afim(Racional(0), Racional(0))
        ).toString,
      s"em ${e3.equacao}: P = $p, 2P = $doisP, 3P = $tresP",
      s"2P e 3P estão na curva? ${e3.contem(doisP) && e3.contem(tresP)}" +
        " (aritmética racional exata)",
      "pontos com y = 0 têm ordem 2: P + P = O",
      "",
      "== Curvas elípticas sobre F_p ==",
      s"E: y² = x³ - x:  ${contagens.mkString(", ")}",
      "cota de Hasse |#E(F_p) - (p+1)| ≤ 2√p: vale em todos",
      s"em E(F_5): (2, 1) tem ordem ${ElipticaModP.ordem(-1, 5, (2, 1))}" +
        s"; #E(F_5) = ${ElipticaModP.contagem(-1, 0, 5)}",
      "",
      "== Interseções e Bézout ==",
      "reta × cúbica: 1·3 = 3 pontos — y = 0 encontra y² = x³ - x",
      "  em (-1, 0), (0, 0) e (1, 0)",
      "dois círculos: 2·2 = 4 = 2 reais + 2 pontos cíclicos no infinito",
      s"resultante de x² - 2 e x - 1: $resultante (= 1² - 2, sem raiz comum)",
      "",
      "Comandos: curva, eliptica, somar, modp, bezout, serve (porta 3440)."
    ).mkString("\n") + "\n"
