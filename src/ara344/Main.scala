package ara344

// Linguagem principal: Scala.

/** ARA 344 — Geometria Algébrica em Scala.
  * "Onde as equações viram forma."
  */
object Main:
  val Versao = "ARA 344 1.0.0"

  private val ajuda: String =
    """ARA 344 — Geometria Algébrica em Scala
      |"Onde as equações viram forma."
      |
      |Uso: ./bin/ara344 <comando> [argumentos]
      |
      |Comandos:
      |  --version                     mostra a versão
      |  demo                          demonstração determinística
      |  curva <nome>                  curva clássica e seus pontos inteiros
      |                                (circulo, elipse, hiperbole, parabola,
      |                                 fermat, cuspide, nodo)
      |  eliptica <a> <b>              Δ, j e pontos racionais de y² = x³ + ax + b
      |  somar <a> <b> <x1> <y1> <x2> <y2>
      |                                soma dois pontos da curva (use O para o
      |                                ponto no infinito: somar -1 0 O O)
      |  modp <a> <b> <p>              #E(F_p) e a cota de Hasse
      |  bezout [exemplo]              teorema de Bézout (reta-cubica,
      |                                reta-circulo, dois-circulos, tangente)
      |  serve [--port 3440]           servidor web em 127.0.0.1
      |
      |Números aceitos: inteiros ou frações, ex.: -1, 3/4.
      |""".stripMargin

  def main(args: Array[String]): Unit =
    val codigo = executar(args.toList)
    if codigo != 0 then System.exit(codigo)

  private def executar(args: List[String]): Int = args match
    case List("--version") | List("versao") =>
      println(Versao); 0
    case List("demo") =>
      print(Demo.demoTexto()); 0
    case List("curva", nome) =>
      Curvas.buscar(nome) match
        case None =>
          println(s"Erro: curva desconhecida: $nome")
          println("Curvas: " + Curvas.catalogo.map(_.nome).mkString(", "))
          1
        case Some(curva) =>
          println(s"${curva.titulo}: ${curva.equacao}")
          println(s"grau ${curva.grau}; gênero ${curva.genero}")
          println(s"pontos inteiros na caixa [-${curva.caixa}, ${curva.caixa}]²: " +
            curva.pontosInteiros.size)
          println("  " + curva.pontosInteiros
            .map((x, y) => s"($x, $y)").mkString(" "))
          if curva.singularesNaCaixa.nonEmpty then
            println("pontos singulares: " + curva.singularesNaCaixa
              .map((x, y) => s"($x, $y)").mkString(" "))
          println(curva.nota)
          0
    case List("eliptica", aTexto, bTexto) =>
      (Racional.parse(aTexto), Racional.parse(bTexto)) match
        case (Some(a), Some(b)) =>
          val e = Eliptica(a, b)
          println(s"E: ${e.equacao}")
          println(s"Δ = ${e.discriminante} (${if e.lisa then "lisa" else "singular!"})")
          if e.lisa then println(s"j = ${e.jInvariante}; gênero 1")
          val pontos = e.pontosRacionaisPequenos(5)
          println(s"pontos racionais pequenos (${pontos.size}): " +
            pontos.map(_.toString).mkString(" "))
          0
        case _ =>
          println("Erro: a e b devem ser inteiros ou frações (ex.: -1, 3/4).")
          1
    case List("somar", aTexto, bTexto, x1, y1, x2, y2) =>
      val parsed = for
        a <- Racional.parse(aTexto)
        b <- Racional.parse(bTexto)
        p <- lerPonto(x1, y1)
        q <- lerPonto(x2, y2)
      yield (Eliptica(a, b), p, q)
      parsed match
        case None =>
          println("Erro: argumentos inválidos (use inteiros, frações ou O).")
          1
        case Some((e, p, q)) =>
          if !e.contem(p) || !e.contem(q) then
            println(s"Erro: os pontos precisam estar em ${e.equacao}.")
            1
          else
            val soma = e.somar(p, q)
            println(s"em ${e.equacao}: $p + $q = $soma")
            println(s"o resultado está na curva? ${e.contem(soma)}")
            0
    case List("modp", aTexto, bTexto, pTexto) =>
      (aTexto.toLongOption, bTexto.toLongOption, pTexto.toLongOption) match
        case (Some(a), Some(b), Some(p)) if p > 3 =>
          val total = ElipticaModP.contagem(a, b, p)
          println(s"E: ${Eliptica(a, b).equacao} sobre F_$p")
          println(s"pontos afins: ${total - 1}; com o infinito: #E(F_$p) = $total")
          println(s"Hasse: |#E - (p+1)| = ${math.abs(total - (p + 1))} " +
            f"≤ 2√p = ${2.0 * math.sqrt(p.toDouble)}%.4f? " +
            ElipticaModP.hasseOk(a, b, p).toString)
          0
        case _ =>
          println("Erro: use inteiros a, b e um primo p > 3 (ex.: modp -1 0 5).")
          1
    case List("bezout") =>
      Intersecoes.exemplos.foreach { exemplo =>
        println(s"${exemplo.nome}: ${exemplo.descricao}")
        println(s"  graus ${exemplo.graus._1} e ${exemplo.graus._2} → " +
          s"${exemplo.graus._1 * exemplo.graus._2} interseções contadas")
        println(s"  pontos reais: ${exemplo.pontosReais.mkString(", ")}")
        println(s"  ${exemplo.conta}")
      }
      0
    case List("bezout", nome) =>
      Intersecoes.buscar(nome) match
        case None =>
          println(s"Erro: exemplo desconhecido: $nome")
          println("Exemplos: " +
            Intersecoes.exemplos.map(_.nome).mkString(", "))
          1
        case Some(exemplo) =>
          println(s"${exemplo.descricao}")
          println(s"pontos reais: ${exemplo.pontosReais.mkString(", ")}")
          println(exemplo.conta)
          0
    case "serve" :: resto =>
      lerPorta(resto) match
        case Some(porta) =>
          Web.servir(porta); 0
        case None =>
          println("Erro: use serve ou serve --port <porta>.")
          1
    case _ =>
      print(ajuda)
      1

  private def lerPonto(x: String, y: String): Option[Ponto] =
    if x == "O" && y == "O" then Some(Ponto.Infinito)
    else
      for
        xr <- Racional.parse(x)
        yr <- Racional.parse(y)
      yield Ponto.Afim(xr, yr)

  private def lerPorta(args: List[String]): Option[Int] = args match
    case Nil                     => Some(3440)
    case List("--port", numero)  => numero.toIntOption.filter(p => p > 0 && p < 65536)
    case _                       => None
