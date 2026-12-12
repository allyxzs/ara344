package ara344

/** JSON mínimo, escrito à mão (sem dependências). */
object Json:
  def codificar(valor: Any): String = valor match
    case null           => "null"
    case b: Boolean     => b.toString
    case n: Int         => n.toString
    case n: Long        => n.toString
    case n: Double      =>
      if n == n.toLong.toDouble then n.toLong.toString + ".0"
      else n.toString
    case s: String      => "\"" + escapar(s) + "\""
    case lista: List[?] =>
      lista.map(codificar).mkString("[", ", ", "]")
    case mapa: scala.collection.immutable.ListMap[?, ?] =>
      mapa.map((k, v) => codificar(k.toString) + ": " + codificar(v))
        .mkString("{", ", ", "}")
    case outro => codificar(outro.toString)

  private def escapar(s: String): String =
    s.flatMap {
      case '"'  => "\\\""
      case '\\' => "\\\\"
      case '\n' => "\\n"
      case '\r' => "\\r"
      case '\t' => "\\t"
      case c if c < 0x20 => f"\\u${c.toInt}%04x"
      case c => c.toString
    }
