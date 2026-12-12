package ara344tools

import ara344.Svg
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Paths}

/** Regenera assets/grafico.svg a partir do código.
  * O gráfico é montado à mão em src/ara344/Svg.scala (determinístico
  * byte a byte); o CI regenera e confere com git diff --exit-code.
  */
object GerarSvg:
  def main(args: Array[String]): Unit =
    Files.writeString(
      Paths.get("assets/grafico.svg"),
      Svg.gerarGraficoSvg(),
      StandardCharsets.UTF_8
    )
    println("assets/grafico.svg regenerado.")
