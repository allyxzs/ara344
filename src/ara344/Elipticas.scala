package ara344

/** Ponto de uma curva elíptica: afim (x, y) ou o ponto no infinito O,
  * que é o elemento neutro do grupo.
  */
enum Ponto:
  case Infinito
  case Afim(x: Racional, y: Racional)

  override def toString: String = this match
    case Infinito     => "O"
    case Afim(x, y)   => s"($x, $y)"

/** Curva elíptica y² = x³ + ax + b sobre Q, com aritmética exata.
  * A soma é a regra da corda-tangente: a reta por P e Q encontra a
  * cúbica num terceiro ponto R, e P + Q é o reflexo de R.
  */
final case class Eliptica(a: Racional, b: Racional):
  /** Δ = -16(4a³ + 27b²). A curva é lisa (elíptica de verdade)
    * se, e somente se, Δ ≠ 0.
    */
  def discriminante: Racional =
    Racional(-16) * (Racional(4) * a.pow(3) + Racional(27) * b.pow(2))

  def lisa: Boolean = !discriminante.isZero

  /** j = 1728 · 4a³ / (4a³ + 27b²); classifica a curva a menos de
    * isomorfismo sobre o fecho algébrico.
    */
  def jInvariante: Racional =
    require(lisa, "curva singular não tem j-invariante")
    Racional(1728) * Racional(4) * a.pow(3) /
      (Racional(4) * a.pow(3) + Racional(27) * b.pow(2))

  def equacao: String =
    val coefA = if a.abs == Racional.um then "" else a.abs.toString
    val ta = if a.isZero then "" else if a.num < 0 then s" - ${coefA}x" else s" + ${coefA}x"
    val tb = if b.isZero then "" else if b.num < 0 then s" - ${-b}" else s" + $b"
    s"y² = x³$ta$tb"

  def contem(p: Ponto): Boolean = p match
    case Ponto.Infinito   => true
    case Ponto.Afim(x, y) => y * y == x.pow(3) + a * x + b

  def negar(p: Ponto): Ponto = p match
    case Ponto.Infinito   => Ponto.Infinito
    case Ponto.Afim(x, y) => Ponto.Afim(x, -y)

  def somar(p: Ponto, q: Ponto): Ponto = (p, q) match
    case (Ponto.Infinito, _) => q
    case (_, Ponto.Infinito) => p
    case (Ponto.Afim(x1, y1), Ponto.Afim(x2, y2)) =>
      if x1 == x2 && y1 == -y2 then Ponto.Infinito
      else
        val lambda =
          if p == q then (Racional(3) * x1 * x1 + a) / (Racional(2) * y1)
          else (y2 - y1) / (x2 - x1)
        val x3 = lambda * lambda - x1 - x2
        val y3 = lambda * (x1 - x3) - y1
        Ponto.Afim(x3, y3)

  def multiplo(n: Int, p: Ponto): Ponto =
    require(n >= 0, "múltiplo negativo não suportado")
    var resultado: Ponto = Ponto.Infinito
    var parcela = p
    var k = n
    while k > 0 do
      if k % 2 == 1 then resultado = somar(resultado, parcela)
      parcela = somar(parcela, parcela)
      k = k / 2
    resultado

  /** Pontos racionais com numerador/denominador pequenos: varre x = p/q
    * com |p| ≤ limite e 1 ≤ q ≤ limite e testa se x³+ax+b é quadrado
    * racional.
    */
  def pontosRacionaisPequenos(limite: Int): List[Ponto] =
    val xs = (for
      q <- 1 to limite
      p <- -limite * q to limite * q
    yield Racional(p, q)).distinct
    xs.flatMap { x =>
      val rhs = x.pow(3) + a * x + b
      raizQuadradaRacional(rhs).map(y => Ponto.Afim(x, y))
    }.toList

  private def raizQuadradaRacional(r: Racional): Option[Racional] =
    if r.num < 0 then None
    else
      def raizInteira(n: BigInt): Option[BigInt] =
        var k = BigInt(math.sqrt(n.toDouble).toLong)
        while (k + 1) * (k + 1) <= n do k += 1
        while k * k > n do k -= 1
        if k * k == n then Some(k) else None
      for
        rn <- raizInteira(r.num)
        rd <- raizInteira(r.den)
      yield Racional(rn, rd)

object Eliptica:
  def apply(a: Long, b: Long): Eliptica = Eliptica(Racional(a), Racional(b))

/** A mesma curva reduzida módulo um primo p: contagem de pontos,
  * soma no grupo finito E(F_p) e a cota de Hasse.
  */
object ElipticaModP:
  def mod(n: Long, p: Long): Long = ((n % p) + p) % p

  def pontosAfins(a: Long, b: Long, p: Long): List[(Long, Long)] =
    (for
      x <- 0L until p
      y <- 0L until p
      if mod(y * y - (x * x * x + a * x + b), p) == 0
    yield (x, y)).toList

  /** #E(F_p), incluindo o ponto no infinito. */
  def contagem(a: Long, b: Long, p: Long): Long =
    pontosAfins(a, b, p).size.toLong + 1

  /** |#E(F_p) - (p+1)| ≤ 2√p (Hasse, 1933). */
  def hasseOk(a: Long, b: Long, p: Long): Boolean =
    val desvio = math.abs(contagem(a, b, p) - (p + 1)).toDouble
    desvio <= 2.0 * math.sqrt(p.toDouble) + 1e-9

  private def inversoMod(n: Long, p: Long): Long =
    var (t, novoT, r, novoR) = (0L, 1L, p, mod(n, p))
    while novoR != 0 do
      val quociente = r / novoR
      val tmpT = t - quociente * novoT; t = novoT; novoT = tmpT
      val tmpR = r - quociente * novoR; r = novoR; novoR = tmpR
    mod(t, p)

  /** Soma em E(F_p); None é o ponto no infinito. */
  def somar(
      a: Long,
      p: Long,
      p1: Option[(Long, Long)],
      p2: Option[(Long, Long)]
  ): Option[(Long, Long)] = (p1, p2) match
    case (None, _) => p2
    case (_, None) => p1
    case (Some((x1, y1)), Some((x2, y2))) =>
      if x1 == x2 && mod(y1 + y2, p) == 0 then None
      else
        val lambda =
          if p1 == p2 then
            mod((3 * x1 * x1 + a) * inversoMod(2 * y1, p), p)
          else mod((y2 - y1) * inversoMod(x2 - x1, p), p)
        val x3 = mod(lambda * lambda - x1 - x2, p)
        val y3 = mod(lambda * (x1 - x3) - y1, p)
        Some((x3, y3))

  /** Ordem de um ponto afim em E(F_p). */
  def ordem(a: Long, p: Long, ponto: (Long, Long)): Long =
    var atual: Option[(Long, Long)] = None
    var n = 0L
    var continuar = true
    while continuar do
      atual = somar(a, p, atual, Some(ponto))
      n += 1
      continuar = atual.isDefined
    n
