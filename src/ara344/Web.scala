package ara344

import java.io.{BufferedReader, InputStreamReader, OutputStream}
import java.net.{InetAddress, ServerSocket, Socket, URLDecoder}
import java.nio.charset.StandardCharsets
import scala.collection.immutable.ListMap

/** Servidor HTTP próprio, somente em 127.0.0.1. */
object Web:
  def servir(porta: Int): Unit =
    val servidor = new ServerSocket(porta, 50, InetAddress.getByName("127.0.0.1"))
    println(s"ARA 344 ouvindo em http://127.0.0.1:$porta/ (Ctrl+C para parar)")
    var rodando = true
    while rodando do
      val cliente = servidor.accept()
      try atender(cliente)
      catch case _: Exception => ()
      finally cliente.close()

  private def atender(cliente: Socket): Unit =
    val entrada = new BufferedReader(
      new InputStreamReader(cliente.getInputStream, StandardCharsets.UTF_8)
    )
    val linha = entrada.readLine()
    if linha == null then return
    var cabecalho = entrada.readLine()
    while cabecalho != null && cabecalho.nonEmpty do
      cabecalho = entrada.readLine()
    val partes = linha.split(" ")
    val (status, tipo, corpo) =
      if partes.length < 2 then (400, "application/json", erro("requisição inválida"))
      else if partes(0) != "GET" then
        (405, "application/json", erro("método não permitido: use GET"))
      else rotear(partes(1))
    responder(cliente.getOutputStream, status, tipo, corpo)

  private def responder(
      saida: OutputStream,
      status: Int,
      tipo: String,
      corpo: String
  ): Unit =
    val bytes = corpo.getBytes(StandardCharsets.UTF_8)
    val textoStatus = status match
      case 200 => "200 OK"
      case 400 => "400 Bad Request"
      case 404 => "404 Not Found"
      case 405 => "405 Method Not Allowed"
      case _   => s"$status"
    val cabecalho =
      s"HTTP/1.1 $textoStatus\r\n" +
        s"Content-Type: $tipo; charset=utf-8\r\n" +
        s"Content-Length: ${bytes.length}\r\n" +
        "Connection: close\r\n\r\n"
    saida.write(cabecalho.getBytes(StandardCharsets.UTF_8))
    saida.write(bytes)
    saida.flush()

  private def erro(mensagem: String): String =
    Json.codificar(ListMap("erro" -> mensagem))

  private def parametros(consulta: String): Map[String, String] =
    if consulta.isEmpty then Map.empty
    else
      consulta.split("&").flatMap { par =>
        par.split("=", 2) match
          case Array(k, v) =>
            Some(URLDecoder.decode(k, "UTF-8") -> URLDecoder.decode(v, "UTF-8"))
          case _ => None
      }.toMap

  private def rotear(alvo: String): (Int, String, String) =
    val (caminho, consulta) = alvo.split("\\?", 2) match
      case Array(c, q) => (c, q)
      case Array(c)    => (c, "")
    val params = parametros(consulta)
    caminho match
      case "/" =>
        (200, "text/html", paginaInicial())
      case "/api/grafico.svg" =>
        (200, "image/svg+xml", Svg.gerarGraficoSvg())
      case "/api/curva" =>
        params.get("nome").flatMap(Curvas.buscar) match
          case None =>
            (400, "application/json",
              erro("parâmetro nome inválido; curvas: " +
                Curvas.catalogo.map(_.nome).mkString(", ")))
          case Some(curva) =>
            (200, "application/json", Json.codificar(ListMap(
              "nome" -> curva.nome,
              "titulo" -> curva.titulo,
              "equacao" -> curva.equacao,
              "grau" -> curva.grau,
              "genero" -> curva.genero,
              "pontos_inteiros" -> curva.pontosInteiros.map((x, y) =>
                List(x, y)),
              "singulares" -> curva.singularesNaCaixa.map((x, y) =>
                List(x, y)),
              "nota" -> curva.nota
            )))
      case "/api/eliptica" =>
        (for
          a <- params.get("a").flatMap(Racional.parse)
          b <- params.get("b").flatMap(Racional.parse)
        yield (a, b)) match
          case None =>
            (400, "application/json",
              erro("parâmetros a e b racionais são obrigatórios (ex.: a=-1&b=0)"))
          case Some((a, b)) =>
            val e = Eliptica(a, b)
            (200, "application/json", Json.codificar(ListMap(
              "equacao" -> e.equacao,
              "a" -> a.toString,
              "b" -> b.toString,
              "discriminante" -> e.discriminante.toString,
              "lisa" -> e.lisa,
              "j" -> (if e.lisa then e.jInvariante.toString else null),
              "pontos_racionais_pequenos" ->
                e.pontosRacionaisPequenos(5).map(_.toString)
            )))
      case "/api/modp" =>
        (for
          a <- params.get("a").flatMap(_.toLongOption)
          b <- params.get("b").flatMap(_.toLongOption)
          p <- params.get("p").flatMap(_.toLongOption)
          if p > 3 && p < 100000
        yield (a, b, p)) match
          case None =>
            (400, "application/json",
              erro("parâmetros inteiros a, b e p (primo > 3) são obrigatórios"))
          case Some((a, b, p)) =>
            val total = ElipticaModP.contagem(a, b, p)
            (200, "application/json", Json.codificar(ListMap(
              "equacao" -> s"${Eliptica(a, b).equacao} sobre F_$p",
              "p" -> p,
              "pontos_afins" -> ElipticaModP.pontosAfins(a, b, p)
                .map((x, y) => List(x, y)),
              "total_com_infinito" -> total,
              "hasse" -> ListMap(
                "desvio" -> math.abs(total - (p + 1)),
                "cota_2_raiz_p" ->
                  math.round(2.0 * math.sqrt(p.toDouble) * 1000000) / 1000000.0,
                "ok" -> ElipticaModP.hasseOk(a, b, p)
              )
            )))
      case _ =>
        (404, "application/json", erro(s"rota não encontrada: $caminho"))

  private def paginaInicial(): String =
    val itens = Curvas.catalogo.map(c =>
      s"<li><a href=\"/api/curva?nome=${c.nome}\">${c.titulo}</a> — ${c.equacao}</li>"
    ).mkString("\n")
    s"""<!DOCTYPE html>
<html lang="pt-BR">
<head><meta charset="utf-8"><title>ARA 344 — Geometria Algébrica</title></head>
<body style="background:#0d1117;color:#e6edf3;font-family:monospace;max-width:760px;margin:40px auto;padding:0 20px">
<h1>ARA 344 — Geometria Algébrica em Scala</h1>
<p><em>Onde as equações viram forma.</em></p>
<img src="/api/grafico.svg" alt="Pontos de y² = x³ - x sobre F₁₇" style="max-width:100%">
<h2>Curvas clássicas</h2>
<ul>
$itens
</ul>
<h2>API</h2>
<ul>
<li><a href="/api/eliptica?a=-1&amp;b=0">/api/eliptica?a=-1&amp;b=0</a></li>
<li><a href="/api/modp?a=-1&amp;b=0&amp;p=5">/api/modp?a=-1&amp;b=0&amp;p=5</a></li>
<li><a href="/api/grafico.svg">/api/grafico.svg</a></li>
</ul>
</body>
</html>
"""
