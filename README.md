<p align="center">
  <img src="assets/logo.svg" alt="ARA 344" width="180">
</p>

<h1 align="center">ARA 344 — Geometria Algébrica em Scala</h1>

<p align="center"><em>Onde as equações viram forma.</em></p>

<p align="center">
  <img src="assets/demo.gif" alt="Demonstração do ARA 344" width="820">
</p>

Agente de **geometria algébrica elementar e computacional** da família ARA,
escrito em **Scala 3** com **zero dependências externas** (só a biblioteca
padrão do Scala e o JDK). Toda a aritmética é **racional exata** — frações
com `BigInt`, normalizadas — então somas de pontos em curvas elípticas,
discriminantes e resultantes saem exatos, sem erro de ponto flutuante.

## O que ele faz

- **Polinômios em duas variáveis** com coeficientes racionais: soma,
  produto, avaliação, grau total e derivadas parciais.
- **Curvas planas clássicas** (círculo, elipse, hipérbole, parábola,
  cúbica de Fermat, cúspide, nodo) com busca exata de pontos inteiros e
  detecção de **singularidades** pelas derivadas parciais.
- **Curvas elípticas sobre ℚ**: discriminante Δ = −16(4a³ + 27b²),
  j-invariante, soma de pontos pela regra da corda-tangente, duplicação
  e múltiplos nP, tudo exato.
- **Curvas elípticas sobre 𝔽_p**: contagem #E(𝔽_p) por enumeração, soma
  no grupo finito, ordem de pontos e verificação da **cota de Hasse**
  |#E(𝔽_p) − (p+1)| ≤ 2√p.
- **Interseções**: teorema de **Bézout** em exemplos (reta × cúbica,
  dois círculos, tangente com multiplicidade) e **resultante** via
  matriz de Sylvester para eliminar variável.

## Como rodar

Requer **JDK 17+** e **Scala 3** (testado com 3.5.2). Aponte `SCALA_HOME`
para a pasta do Scala (a que contém `bin/scalac` e `lib/`), ou deixe
`scalac` no `PATH`:

```sh
export SCALA_HOME="$HOME/scala3"   # ajuste para a sua instalação
./bin/ara344 demo
./bin/ara344 curva circulo
./bin/ara344 eliptica -1 0
./bin/ara344 somar 0 -2 3 5 3 5
./bin/ara344 modp -1 0 5
./bin/ara344 bezout
./bin/ara344 serve                 # http://127.0.0.1:3440/
make test
```

O lançador compila para `build/classes` na primeira execução (ou quando
alguma fonte muda) e depois roda direto com o `java`. Variáveis aceitas:
`SCALA_HOME`, `SCALAC`, `JAVA` e `SCALA_LIB`. Não há download de
dependências: o projeto não usa nenhuma biblioteca externa.

## Demonstração

```text
ARA 344 — Geometria Algébrica em Scala
"Onde as equações viram forma."

== Curvas planas ==
círculo x² + y² = 25: 12 pontos inteiros
  (-5, 0) (-4, -3) (-4, 3) (-3, -4) (-3, 4) (0, -5) (0, 5) (3, -4) (3, 4) (4, -3) (4, 3) (5, 0)
cúspide y² = x³: singular na origem? sim (derivadas parciais se anulam)
círculo é liso em todos os pontos; gênero 0
cúbica de Fermat x³ + y³ = 9: pontos inteiros (1, 2) e (2, 1)
nodo y² = x³ + x²: singular na origem, tangentes y = x e y = -x

== Curvas elípticas sobre Q ==
E: y² = x³ - x   Δ = 64, j = 1728
E: y² = x³ + 1   Δ = -432, j = 0
em y² = x³ - x: (-1, 0) + (0, 0) = (1, 0)
em y² = x³ - 2: P = (3, 5), 2P = (129/100, -383/1000), 3P = (164323/29241, -66234835/5000211)
2P e 3P estão na curva? true (aritmética racional exata)
pontos com y = 0 têm ordem 2: P + P = O

== Curvas elípticas sobre F_p ==
E: y² = x³ - x:  #E(F_5) = 8, #E(F_7) = 8, #E(F_11) = 12, #E(F_13) = 8, #E(F_17) = 16
cota de Hasse |#E(F_p) - (p+1)| ≤ 2√p: vale em todos
em E(F_5): (2, 1) tem ordem 4; #E(F_5) = 8

== Interseções e Bézout ==
reta × cúbica: 1·3 = 3 pontos — y = 0 encontra y² = x³ - x
  em (-1, 0), (0, 0) e (1, 0)
dois círculos: 2·2 = 4 = 2 reais + 2 pontos cíclicos no infinito
resultante de x² - 2 e x - 1: -1 (= 1² - 2, sem raiz comum)

Comandos: curva, eliptica, somar, modp, bezout, serve (porta 3440).
```

<p align="center">
  <img src="assets/print.png" alt="Saída do demo do ARA 344" width="820">
</p>

## Comandos

| Comando | O que faz |
| --- | --- |
| `--version` | mostra `ARA 344 1.0.0` |
| `demo` | demonstração determinística |
| `curva <nome>` | curva clássica, pontos inteiros e singularidades |
| `eliptica <a> <b>` | Δ, j e pontos racionais pequenos de y² = x³ + ax + b |
| `somar <a> <b> <x1> <y1> <x2> <y2>` | soma dois pontos (`O O` = ponto no infinito) |
| `modp <a> <b> <p>` | #E(𝔽_p) e a cota de Hasse |
| `bezout [exemplo]` | teorema de Bézout em exemplos |
| `serve [--port 3440]` | servidor web somente em 127.0.0.1 |

Números são inteiros ou frações (`-1`, `3/4`). Comando inválido mostra a
ajuda em português e sai com código 1.

## API web

Servidor HTTP próprio (só `java.net.ServerSocket`), somente em
`127.0.0.1`, JSON escrito à mão com `charset=utf-8`:

- `GET /` — página inicial
- `GET /api/curva?nome=circulo` — curva, pontos inteiros, singularidades
- `GET /api/eliptica?a=-1&b=0` — Δ, j, pontos racionais pequenos
- `GET /api/modp?a=-1&b=0&p=5` — pontos de E(𝔽_p), total e Hasse
- `GET /api/grafico.svg` — grade de pontos de y² = x³ − x sobre 𝔽₁₇

Erros: `400` para parâmetro inválido, `404` para rota desconhecida e
`405` para método diferente de GET.

```sh
curl "http://127.0.0.1:3440/api/modp?a=-1&b=0&p=5"
```

```json
{"equacao": "y² = x³ - x sobre F_5", "p": 5, "pontos_afins": [[0, 0], [1, 0], [2, 1], [2, 4], [3, 2], [3, 3], [4, 0]], "total_com_infinito": 8, "hasse": {"desvio": 2, "cota_2_raiz_p": 4.472136, "ok": true}}
```

<p align="center">
  <img src="assets/grafico.svg" alt="Pontos de y² = x³ − x sobre F₁₇" width="760">
</p>

## A matemática, passo a passo

### 1. Uma equação vira uma forma

Uma curva plana é o conjunto de pontos (x, y) com f(x, y) = 0. O círculo
x² + y² = 25 tem 12 pontos de coordenadas inteiras — são os trios
pitagóricos com hipotenusa 5: (±3, ±4), (±4, ±3), (±5, 0), (0, ±5).
Um ponto da curva é **singular** quando f e as duas derivadas parciais
se anulam nele: na cúspide y² = x³ a origem é singular (a curva tem uma
ponta); no nodo y² = x³ + x² a curva se cruza na origem, com tangentes
y = x e y = −x. Cônicas lisas e cúbicas singulares têm gênero geométrico
0; uma cúbica lisa tem gênero 1 — é uma curva elíptica.

### 2. Curvas elípticas sobre ℚ

Para E: y² = x³ + ax + b, o discriminante Δ = −16(4a³ + 27b²) decide se
a curva é lisa (Δ ≠ 0) e o j-invariante j = 1728·4a³/(4a³ + 27b²) a
classifica: y² = x³ − x tem Δ = 64 e j = 1728; y² = x³ + 1 tem Δ = −432
e j = 0. Os pontos racionais formam um **grupo**: a reta por P e Q
encontra a cúbica num terceiro ponto, e P + Q é o reflexo dele em
relação ao eixo x. Em y² = x³ − 2, o ponto P = (3, 5) gera
2P = (129/100, −383/1000) e 3P = (164323/29241, −66234835/5000211) —
frações exatas, conferíveis substituindo na equação. Pontos com y = 0
têm ordem 2.

### 3. Curvas elípticas sobre 𝔽_p e a cota de Hasse

Reduzindo os coeficientes módulo um primo p, o grupo vira finito e pode
ser contado por enumeração: para y² = x³ − x, #E(𝔽₅) = 8, #E(𝔽₇) = 8,
#E(𝔽₁₁) = 12, #E(𝔽₁₃) = 8 e #E(𝔽₁₇) = 16 (incluindo o ponto no
infinito). Hasse provou em 1933 que o total fica perto de p + 1:
|#E(𝔽_p) − (p+1)| ≤ 2√p. É essa estrutura de grupo finito — difícil de
inverter — que sustenta a criptografia de curvas elípticas.

### 4. Bézout e resultante

Duas curvas de graus d e e sem componente comum se encontram em d·e
pontos, contando multiplicidades, complexos e pontos no infinito. A
reta y = 0 encontra a cúbica y² = x³ − x em 3 = 1·3 pontos reais;
dois círculos se encontram em 4 = 2·2 pontos: dois reais e os dois
pontos cíclicos [1 : ±i : 0] no infinito. Para eliminar uma variável de
um sistema, o **resultante** (determinante da matriz de Sylvester) é
zero se, e somente se, os polinômios têm raiz comum:
resultante(x² − 2, x − 1) = −1, mas resultante(x² − 1, x − 1) = 0.

## Estrutura

```text
src/ara344/
  Racional.scala     frações exatas com BigInt
  Polinomio.scala    polinômios em x e y, derivadas, singularidades
  Curvas.scala       catálogo de curvas clássicas
  Elipticas.scala    curvas elípticas sobre ℚ e sobre 𝔽_p
  Intersecoes.scala  Bézout, resultante (Sylvester), determinante
  Json.scala         JSON mínimo, à mão
  Svg.scala          grafico.svg determinístico
  Demo.scala         demonstração
  Web.scala          servidor HTTP em 127.0.0.1
  Main.scala         CLI
tests/TestAra344.scala   harness próprio, sem framework
tools/GerarSvg.scala     regenera assets/grafico.svg
tools/make_gifs.py       gera demo.gif e print.png (PIL)
bin/ara344               lançador
assets/                  logo.svg, grafico.svg, demo.gif, print.png
```

## Testes

```sh
make test
```

Harness próprio (sem framework externo), com valores conferidos à mão:
Δ e j dos exemplos clássicos, somas de pontos verificadas na curva,
#E(𝔽_p) calculados por enumeração independente, Hasse para vários
primos, resultante com e sem raiz comum, singularidades da cúspide e do
nodo, e o `grafico.svg` byte a byte igual ao gerador (o CI regenera e
confere com `git diff --exit-code`).

## Licença

MIT © allyxzs
