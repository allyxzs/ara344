package ara344

/** Número racional exato, sempre normalizado (denominador positivo e
  * fração reduzida). Toda a aritmética do ARA 344 passa por aqui:
  * nada de ponto flutuante onde a matemática é exata.
  */
final case class Racional private (num: BigInt, den: BigInt)
    extends Ordered[Racional]:

  def +(outro: Racional): Racional =
    Racional(num * outro.den + outro.num * den, den * outro.den)
  def -(outro: Racional): Racional =
    Racional(num * outro.den - outro.num * den, den * outro.den)
  def *(outro: Racional): Racional =
    Racional(num * outro.num, den * outro.den)
  def /(outro: Racional): Racional =
    require(outro.num != 0, "divisão por zero")
    Racional(num * outro.den, den * outro.num)
  def unary_- : Racional = Racional(-num, den)
  def abs: Racional = if num < 0 then -this else this
  def isZero: Boolean = num == 0
  def isInteiro: Boolean = den == 1
  def pow(n: Int): Racional =
    if n >= 0 then Racional(num.pow(n), den.pow(n))
    else Racional(den.pow(-n), num.pow(-n))
  def toDouble: Double = num.toDouble / den.toDouble
  def compare(outro: Racional): Int =
    (num * outro.den).compare(outro.num * den)
  override def toString: String =
    if den == 1 then num.toString else s"$num/$den"

object Racional:
  val zero: Racional = new Racional(0, 1)
  val um: Racional = new Racional(1, 1)

  def apply(num: BigInt, den: BigInt): Racional =
    require(den != 0, "denominador zero")
    if num == 0 then zero
    else
      val g = num.abs.gcd(den.abs)
      val sinal = if den < 0 then -1 else 1
      new Racional(sinal * num / g, den.abs / g)

  def apply(n: Long): Racional = apply(BigInt(n), BigInt(1))
  def apply(n: Int): Racional = apply(BigInt(n), BigInt(1))

  /** Aceita "3", "-2" ou "3/4". */
  def parse(texto: String): Option[Racional] =
    val t = texto.trim
    try
      if t.contains("/") then
        val partes = t.split("/", 2)
        Some(apply(BigInt(partes(0).trim), BigInt(partes(1).trim)))
      else Some(apply(BigInt(t), BigInt(1)))
    catch case _: Exception => None
