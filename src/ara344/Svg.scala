package ara344

/** grafico.svg montado à mão, determinístico byte a byte: a grade de
  * pontos de E: y² = x³ - x sobre F_17 (mais o ponto no infinito,
  * que não cabe na grade).
  */
object Svg:
  val A: Long = -1
  val B: Long = 0
  val P: Long = 17

  def gerarGraficoSvg(): String =
    val pontos = ElipticaModP.pontosAfins(A, B, P).toSet
    val total = ElipticaModP.contagem(A, B, P)
    val origemX = 244
    val origemY = 360
    val passo = 17
    val sb = new StringBuilder
    sb ++= "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"760\" height=\"430\" viewBox=\"0 0 760 430\">\n"
    sb ++= "  <rect width=\"760\" height=\"430\" fill=\"#0d1117\"/>\n"
    sb ++= "  <text x=\"380\" y=\"40\" fill=\"#e6edf3\" font-family=\"monospace\" font-size=\"21\" font-weight=\"bold\" text-anchor=\"middle\">E: y² = x³ - x sobre F₁₇</text>\n"
    sb ++= s"  <text x=\"380\" y=\"66\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"14\" text-anchor=\"middle\">${pontos.size} pontos afins + o ponto no infinito = #E(F₁₇) = $total</text>\n"
    for x <- 0L until P do
      val px = origemX + x.toInt * passo
      sb ++= s"  <line x1=\"$px\" y1=\"${origemY - 16 * passo}\" x2=\"$px\" y2=\"$origemY\" stroke=\"#21262d\" stroke-width=\"1\"/>\n"
    for y <- 0L until P do
      val py = origemY - y.toInt * passo
      sb ++= s"  <line x1=\"$origemX\" y1=\"$py\" x2=\"${origemX + 16 * passo}\" y2=\"$py\" stroke=\"#21262d\" stroke-width=\"1\"/>\n"
    for (x, y) <- pontos.toList.sorted do
      val px = origemX + x.toInt * passo
      val py = origemY - y.toInt * passo
      val cor = if y == 0 then "#3fb950" else "#58a6ff"
      sb ++= s"  <circle cx=\"$px\" cy=\"$py\" r=\"7\" fill=\"$cor\"/>\n"
    sb ++= s"  <text x=\"$origemX\" y=\"${origemY + 26}\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"13\" text-anchor=\"middle\">0</text>\n"
    sb ++= s"  <text x=\"${origemX + 16 * passo}\" y=\"${origemY + 26}\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"13\" text-anchor=\"middle\">x = 16</text>\n"
    sb ++= s"  <text x=\"${origemX - 18}\" y=\"${origemY + 4}\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"13\" text-anchor=\"middle\">0</text>\n"
    sb ++= s"  <text x=\"${origemX - 18}\" y=\"${origemY - 16 * passo + 4}\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"13\" text-anchor=\"middle\">16</text>\n"
    sb ++= "  <text x=\"380\" y=\"414\" fill=\"#8b949e\" font-family=\"monospace\" font-size=\"13\" text-anchor=\"middle\">ARA 344 — Geometria Algébrica em Scala · verde: pontos de ordem 2 (y = 0)</text>\n"
    sb ++= "</svg>\n"
    sb.toString
