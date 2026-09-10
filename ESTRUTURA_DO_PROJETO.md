# Estrutura e funcionamento do projeto

Este documento explica como nós organizamos o jogo, o que existe em cada pasta
e como as classes trabalham juntas. Também registramos as decisões que tomamos
durante o desenvolvimento. A intenção é facilitar tanto a leitura do código
quanto a apresentação do trabalho.

O projeto é um jogo 2D feito em Java. A interface usa Swing e AWT, o mapa foi
montado no Tiled e os dados da partida ficam na memória enquanto o programa está
aberto.

## Visão geral das pastas

```text
carlao-jogo/
├── assets/
│   └── images/
│       ├── mapa/
│       └── professores/
├── bin/
│   ├── batalha/
│   ├── mapa/
│   ├── nucleo/
│   ├── personagens/
│   └── util/
├── docs/
│   └── refs/
│       └── personagens/
│           ├── andrea/
│           ├── carlão/
│           ├── clayton/
│           ├── exemplo/
│           ├── herculão/
│           ├── paiola/
│           ├── papa/
│           └── perea/
├── src/
│   ├── batalha/
│   ├── mapa/
│   ├── nucleo/
│   ├── personagens/
│   └── util/
├── .git/
├── .gitignore
├── ESTRUTURA_DO_PROJETO.md
└── README.md
```

## Por que o projeto foi dividido assim

No começo seria possível colocar todas as classes na mesma pasta, mas isso
ficaria confuso conforme o jogo crescesse. Nós separamos o código pelo assunto
de cada classe:

- `nucleo` controla a janela e a troca de telas;
- `mapa` cuida do campus, movimento, câmera e colisões;
- `batalha` controla as rodadas e a interface do combate;
- `personagens` guarda as regras dos personagens e golpes;
- `util` contém uma operação de imagem que é usada fora da classe onde foi
  criada.

Essa separação também acompanha os pacotes do Java. Por exemplo, uma classe que
começa com `package mapa;` fica dentro de `src/mapa` e, depois da compilação, seu
arquivo `.class` fica dentro de `bin/mapa`.

## Pasta `src`

`src` contém todo o código-fonte Java. Alterações nas regras, nas telas ou no
mapa são feitas aqui.

### Pacote `nucleo`

Esse pacote liga as partes do jogo. Ele não calcula colisão nem dano por conta
própria. Sua função principal é criar as telas e decidir qual delas deve aparecer
em cada momento.

#### `Main.java`

É o ponto de entrada do programa. O método `main` usa
`SwingUtilities.invokeLater` para criar a janela na fila de eventos do Swing.
Nós fizemos isso porque os componentes do Swing devem ser criados e atualizados
na própria fila de interface.

O fluxo inicial é curto:

```text
Main.main()
  -> cria JanelaDoJogo
  -> deixa a janela visível
```

#### `JanelaDoJogo.java`

É a classe que coordena a partida. Ela cria um único `JFrame` e mantém dentro
dele as telas do menu, mapa, batalha, recompensa, habilidades e resultado.

Nós usamos `CardLayout` para trocar essas telas. Com isso, o jogo não precisa
abrir uma janela nova em cada etapa. O mesmo objeto `Jogador` continua existindo
durante a partida, então vida, pontos, golpes e vitórias não se perdem quando a
tela muda.

As principais responsabilidades dessa classe são:

- iniciar uma partida e criar o Carlão;
- abrir o mapa;
- localizar o professor escolhido no `BancoDeProfessores`;
- preparar a tela de batalha;
- receber o resultado do combate;
- entregar pontos e abrir a escolha de golpe;
- verificar se todos os professores foram vencidos;
- restaurar a vida antes de voltar ao mapa ou tentar novamente;
- apagar o progresso quando o jogador volta ao menu.

Quando uma tela diferente do mapa aparece, `JanelaDoJogo` manda o mapa pausar o
timer. Isso evita que o Carlão continue andando escondido durante uma batalha ou
enquanto a tela de habilidades está aberta.

#### `TelaInicial.java`

Monta o menu principal, carrega o fundo da portaria e cria os botões. Ela também
tem pequenas animações visuais feitas com um `Timer`. Ao começar, chama
`JanelaDoJogo.iniciarJogo()`.

#### `TelaHabilidades.java`

Mostra todos os golpes que o Carlão aprendeu, os quatro espaços equipados, o
nível de cada golpe e os pontos disponíveis.

Nessa tela o jogador pode:

- selecionar um golpe aprendido;
- melhorar o golpe até o nível 4;
- remover o último nível e recuperar os pontos gastos nele;
- equipar golpes de ataque nos espaços 1, 2 e 3;
- equipar uma cura somente no espaço 4;
- voltar ao mapa apertando `Tab`.

A tela apenas recebe os cliques e atualiza os textos. As verificações de pontos,
nível e tipo do espaço ficam em `Jogador` e `Ataque`. Assim, a regra não depende
do botão usado para chamá-la.

#### `TelaRecompensa.java`

Aparece na primeira vitória contra cada professor. Ela mostra os quatro golpes
do adversário e permite escolher um deles.

O golpe escolhido é copiado no nível 1. Depois disso, a tela pergunta se o
jogador quer equipá-lo naquele momento ou apenas guardá-lo na lista. Se for uma
cura, só oferece o espaço 4. Se for um ataque, oferece os três primeiros
espaços.

Nas revanches essa tela não aparece, porque cada professor só libera um golpe.
Mesmo assim, a revanche continua entregando pontos de melhoria.

#### `TelaFinal.java`

Mostra o resultado depois da batalha. Existem estados diferentes para derrota,
vitória comum e conclusão da jornada. Cada estado troca textos, cores, imagem de
fundo e ação do botão principal.

Depois de uma derrota, o botão inicia outra batalha contra o mesmo professor.
Depois de uma vitória, o botão devolve o jogador ao mapa. Quando os seis
professores já foram vencidos, aparece a tela de graduação.

#### `Tema.java`

Guarda cores e um painel com fundo em degradê que são reaproveitados em outras
telas. A classe tem construtor privado porque nós não precisamos criar um objeto
`Tema`. Ela existe apenas para reunir essas partes visuais.

### Pacote `mapa`

O pacote `mapa` lê o cenário feito no Tiled, movimenta o Carlão e detecta quando
há um professor perto dele.

#### `MapaTiled.java`

Lê `assets/images/mapa/mapa.tmx` como um arquivo XML. Primeiro carrega os
tilesets e depois percorre as camadas do mapa. As camadas de tiles usam dados em
CSV, e cada número indica qual pedaço do tileset deve ser desenhado.

O cenário é montado uma vez em uma `BufferedImage`. Durante o jogo, a classe
desenha essa imagem já pronta na posição da câmera. Essa escolha deixou a
renderização mais simples, porque não precisamos interpretar todo o arquivo TMX
a cada quadro.

As camadas de objetos do Tiled têm outras funções:

- `telhados e arvores`, `limite` e `colisoes` viram áreas que bloqueiam o
  jogador;
- `professores` e `camada de objetos 1` viram áreas de interação;
- `spawn` informa onde o Carlão começa.

As colisões podem ser retângulos ou polígonos. Se o objeto tiver rotação, o
código mantém essa rotação ao criar a forma no Java.

O arquivo do mapa também possui imagens dos professores. `MapaTiled` relaciona
o nome de cada imagem ao professor correspondente e mostra acima dele o nível ou
a palavra `VENCIDO`.

#### `TelaMapa.java`

É o painel onde o jogador explora o campus. Um `Timer` de 16 milissegundos chama
a atualização do movimento e redesenha a tela.

As teclas `W`, `A`, `S` e `D` possuem ações separadas para o momento de apertar e
soltar. Isso permite segurar uma tecla e andar continuamente. Quando duas teclas
são usadas ao mesmo tempo, o vetor do movimento é normalizado. Sem essa conta, o
Carlão andaria mais rápido na diagonal.

A colisão usa apenas um pequeno retângulo nos pés do personagem. Usar o corpo
inteiro faria a cabeça ou os braços prenderem nas paredes. Antes de aceitar uma
posição, a tela verifica os limites do mapa, as áreas de colisão e os próprios
professores.

Quando o movimento completo encontra uma parede, cada eixo é testado separado.
Isso deixa o personagem deslizar pela parede em vez de parar completamente.

A câmera acompanha o Carlão e transforma coordenadas do mapa em coordenadas da
tela. As classes guardam a posição real no mapa; na hora de desenhar, subtraem a
posição da câmera.

Ao apertar `E`, a tela cria uma área pequena na frente do Carlão. A direção em
que ele está olhando decide onde essa área fica. Se ela encostar no gatilho de
um professor, `TelaMapa` pede para `JanelaDoJogo` iniciar a batalha.

A tecla `H` ativa as formas de teste. As colisões aparecem em vermelho, as áreas
dos professores em azul e a área do jogador também pode ser conferida. Esse modo
foi mantido porque ajuda a entender problemas no mapa.

#### `PersonagemMapa.java`

Cuida somente da versão do Carlão usada no campus. A folha de sprites tem quatro
direções e quatro quadros para cada direção. Os recortes ficam na constante
`RECORTES`.

Quando o personagem está andando, o quadro muda a cada 120 milissegundos. Quando
ele para, volta ao primeiro quadro. Na hora de desenhar, o sprite usa tamanho de
52 por 92 pixels.

#### `TriggerProfessor.java`

Liga o nome do professor à forma de interação carregada do TMX. O método
`intersecta` informa se a área do Carlão encostou nessa forma.

Nós mantivemos essa classe pequena porque ela representa apenas essa ligação.
Os atributos do professor ficam em `Professor`, e a parte visual do mapa fica em
`MapaTiled`.

### Pacote `batalha`

Esse pacote monta o combate e controla a ordem das ações.

#### `TelaBatalha.java`

Mostra o fundo da sala, os dois personagens, as barras de vida, a rodada atual e
os botões de ação. O Carlão aparece maior e mais próximo. O professor fica um
pouco menor e mais alto para acompanhar a profundidade desenhada no cenário.

Antes de cada batalha, a tela recebe os objetos `Jogador` e `Professor`, atualiza
os nomes e imagens, zera a contagem de curas e volta para a rodada 1.

O jogador sempre começa escolhendo uma ação:

1. usar um dos quatro golpes equipados;
2. defender;
3. fugir.

Os botões são desativados enquanto a rodada está sendo resolvida. Isso evita que
dois cliques rápidos executem duas ações no mesmo turno.

Se o jogador atacar, o professor pode decidir se defender antes de receber o
golpe. Quando ele se defende, não ataca naquela rodada. Caso continue vivo e não
tenha defendido, escolhe um golpe aleatório.

O professor só pode sortear uma cura quando está com 70% da vida máxima ou
menos. Jogador e professor podem curar no máximo três vezes em cada batalha. O
jogador também não pode usar cura com a vida cheia.

Quando alguém chega a zero de vida, a tela cria um `ResultadoBatalha` e devolve
o controle para `JanelaDoJogo`.

#### `ResultadoBatalha.java`

É um `enum` com três respostas possíveis: `VITORIA`, `DERROTA` e `FUGA`. Usar um
enum evita representar o resultado com números ou textos soltos, que seriam
mais fáceis de digitar errado.

### Pacote `personagens`

Aqui ficam os dados da partida e as regras que jogador e professores têm em
comum.

#### `Personagem.java`

É uma classe abstrata com nome, vida, ataque e defesa. `Jogador` e `Professor`
herdam dela.

Ela concentra as regras usadas pelos dois lados:

- calcular e aplicar dano;
- receber dano sem deixar a vida ficar negativa;
- recuperar vida sem passar da vida máxima;
- defender e voltar ao estado normal depois do golpe;
- sortear ataque crítico;
- informar se o personagem ainda está vivo.

O método `fugir` é abstrato. Isso obriga cada tipo de personagem a decidir o que
acontece: o Carlão pode fugir, enquanto um professor não foge.

#### `Jogador.java`

Representa o Carlão durante toda a partida. Ele começa com 100 de vida, 9 de
ataque e 5 de defesa. Também guarda:

- quatro golpes equipados;
- lista de golpes aprendidos;
- nomes dos professores vencidos;
- pontos de melhoria.

Os golpes iniciais são:

| Golpe | Tipo | Valor inicial |
|---|---|---:|
| Caju sem Kopo | ataque | 5 |
| Costas Curvas | ataque | 7 |
| Foguinho | ataque | 6 |
| Sucão | cura | 13 |

Os três ataques ocupam os espaços 1, 2 e 3. O Sucão ocupa o espaço 4.

`Jogador` também impede golpes repetidos, controla a troca de espaços e registra
cada professor vencido. A lista de vitórias é usada para atualizar o mapa e para
saber quando a jornada terminou.

#### `Professor.java`

Herda as regras comuns de `Personagem` e acrescenta nível, caminho da imagem e
quatro golpes. Ao criar um professor, os golpes são ajustados para o mesmo nível
dele.

A classe também controla decisões simples do adversário:

- sorteia um dos golpes disponíveis;
- não sorteia cura quando ela não pode ser usada;
- tem 20% de chance de defender com mais da metade da vida;
- tem 35% de chance de defender com metade da vida ou menos;
- nunca foge.

Os pontos recebidos também dependem do nível. Professores de nível 1 e 2 dão 1
ponto por vitória. Professores de nível 3 e 4 dão 2 pontos.

#### `Ataque.java`

Guarda nome, dano ou cura, nível e tipo do golpe. Um ataque começa no nível 1 e
pode chegar ao nível 4. Cada melhoria acrescenta 2 ao seu valor.

Os golpes são separados em fracos, médios e fortes pelo valor inicial. Essa
categoria muda o preço das melhorias:

- ataque fraco começa com até 8 de dano;
- ataque médio começa entre 9 e 11;
- ataque forte começa com 12 ou mais;
- cura fraca começa com até 16;
- cura média começa entre 17 e 18;
- cura forte começa com 19 ou mais.

| Categoria | Nível 1 para 2 | Nível 2 para 3 | Nível 3 para 4 | Total |
|---|---:|---:|---:|---:|
| Fraco | 1 | 1 | 2 | 4 |
| Médio | 1 | 2 | 2 | 5 |
| Forte | 1 | 2 | 3 | 6 |

Ao remover um nível, o jogador recebe exatamente o custo da última melhoria.
Isso permite testar outros golpes sem perder os pontos usados.

Os golpes dos professores podem estar em níveis maiores durante o combate, mas
o golpe aprendido pelo Carlão sempre começa no nível 1. O método
`copiarNoNivelInicial` existe para fazer essa cópia sem alterar o objeto usado
pelo professor.

#### `BancoDeProfessores.java`

Reúne os nomes, níveis, atributos, imagens e golpes dos seis professores. Como
esses dados estão em um lugar só, uma tela não precisa criar sua própria versão
de cada adversário.

Os atributos atuais são:

| Professor | Nível | Vida | Ataque | Defesa | Pontos por vitória |
|---|---:|---:|---:|---:|---:|
| Andrea | 1 | 90 | 9 | 3 | 1 |
| Herculão | 1 | 95 | 9 | 3 | 1 |
| Paiola | 2 | 115 | 9 | 4 | 1 |
| Clayton | 3 | 125 | 9 | 6 | 2 |
| Perea | 3 | 130 | 9 | 6 | 2 |
| Papa | 4 | 145 | 9 | 6 | 2 |

A ordem nessa lista não bloqueia as batalhas. O jogador pode enfrentar qualquer
professor que encontrar. Os níveis aparecem no mapa como orientação de
dificuldade.

### Pacote `util`

#### `ImagemUtil.java`

Alguns arquivos de sprite possuem pixels isolados ou áreas transparentes muito
grandes. Isso muda o centro da imagem e pode deixar o personagem desalinhado.

`ImagemUtil` resolve esse problema em quatro passos:

1. procura os pixels visíveis da imagem;
2. junta pixels vizinhos em grupos;
3. escolhe o maior grupo, que deve ser o desenho do personagem;
4. recorta esse grupo com uma margem pequena.

Nós colocamos essa operação em `util` porque ela não pertence às regras do mapa
nem às regras do personagem. A classe é `final`, tem construtor privado e usa um
método estático, pois não precisa guardar estado entre um recorte e outro.

## Pasta `assets`

`assets` guarda os arquivos que o jogo realmente carrega enquanto está rodando.
Se um caminho usado no código não existir, a imagem correspondente não será
mostrada ou o mapa não conseguirá carregar.

### `assets/images`

Na raiz dessa pasta ficam:

- folhas de sprites do Carlão;
- fundo da batalha;
- fundos do menu, vitória, derrota e conclusão;
- outras imagens usadas pelas telas.

### `assets/images/mapa`

Contém `mapa.tmx`, `tileset.png` e as imagens que representam os professores no
campus. O TMX guarda as camadas visuais, colisões, gatilhos e posição inicial.

O caminho do TMX é relativo à raiz do projeto. Por isso, o comando do jogo deve
ser executado nessa raiz.

### `assets/images/professores`

Contém os retratos usados na tela de batalha. `BancoDeProfessores` guarda o
caminho do retrato de cada professor.

## Pasta `docs`

Guarda imagens que foram usadas como referência durante a criação dos sprites.
Esses arquivos não são lidos pelo jogo.

### `docs/refs`

É a pasta geral de referências.

### `docs/refs/personagens`

As imagens estão separadas nas pastas de Andrea, Carlão, Clayton, Herculão,
Paiola, Papa e Perea. A pasta `exemplo` tem uma folha de sprites usada como
modelo para comparar posições e quadros de animação.

Separar referências de `assets` evita carregar por engano uma foto original no
lugar do sprite que já foi preparado para o jogo.

## Pasta `bin`

O `javac` cria essa pasta durante a compilação. Ela contém os arquivos `.class`,
que são as classes já traduzidas para a máquina virtual Java.

As subpastas repetem os pacotes de `src`:

```text
src/personagens/Jogador.java
        ↓ compilação
bin/personagens/Jogador.class
```

`bin` não é enviada ao GitHub porque pode ser criada novamente. O que precisa
ser versionado é o código de `src`.

## Pasta `.git`

É criada pelo Git e fica oculta. Guarda commits, branches e informações usadas
para comparar versões. Nós não alteramos seus arquivos manualmente. Os comandos
`git add`, `git commit` e `git push` fazem isso.

## Arquivos da raiz

### `README.md`

Apresenta o jogo, controles, regras principais e o comando para compilar e
executar.

### `.gitignore`

Informa ao Git quais arquivos não devem entrar nos commits. No projeto ele
ignora configurações de IDE, `bin`, `out` e arquivos `.class`.

### `ESTRUTURA_DO_PROJETO.md`

É este documento. Ele explica a organização e o funcionamento com mais detalhes
que o README.

## Decisões de orientação a objetos

### Herança

`Jogador` e `Professor` são tipos de `Personagem`. Os dois possuem vida, ataque,
defesa e podem usar golpes. Colocar essas regras na classe abstrata evitou copiar
o mesmo código para os dois lados da batalha.

### Polimorfismo

`TelaBatalha` trabalha com parâmetros do tipo `Personagem` ao mostrar e aplicar
um ataque. O mesmo método atende Carlão e professor. Cada filho também fornece
sua própria resposta para `fugir`.

### Encapsulamento

Os atributos importantes são privados e são acessados por métodos. Os arrays de
golpes são devolvidos como cópias, e a lista de golpes aprendidos não pode ser
alterada diretamente fora de `Jogador`. Assim, equipar, aprender e melhorar
continuam passando pelas verificações corretas.

### Composição

Um `Jogador` possui golpes, pontos e vitórias. Um `Professor` possui golpes e
nível. `JanelaDoJogo` possui as telas, enquanto `TelaMapa` possui o mapa e o
personagem visual. Esses objetos trabalham juntos sem precisar colocar tudo em
uma classe só.

### Classes utilitárias e constantes

Classes como `BancoDeProfessores`, `ImagemUtil` e `Tema` não precisam ser
instanciadas. Elas têm construtor privado e oferecem dados ou métodos estáticos.
Valores que não mudam, como limite de cura e chance de crítico, ficam em
constantes `static final`.

## Fluxo completo do jogo

### 1. Abertura e início da partida

```text
Main
  -> JanelaDoJogo
      -> registra todas as telas no CardLayout
      -> mostra TelaInicial
          -> jogador escolhe iniciar
              -> cria Jogador
              -> reinicia posição do mapa
              -> mostra TelaMapa
```

### 2. Exploração do mapa

```text
Timer atualiza TelaMapa
  -> lê as teclas pressionadas
  -> calcula o movimento
  -> testa limites e colisões
  -> atualiza posição e animação
  -> atualiza câmera
  -> redesenha mapa, indicadores e Carlão
```

Ao apertar `E`:

```text
TelaMapa cria a área de interação
  -> MapaTiled procura um TriggerProfessor
      -> JanelaDoJogo busca os dados pelo nome
          -> TelaBatalha recebe Jogador e Professor
```

### 3. Rodada de batalha

```text
Jogador escolhe ataque, cura, defesa ou fuga
  -> controles são bloqueados
  -> professor pode escolher defesa
  -> ação do jogador é executada
  -> jogo verifica se alguém perdeu toda a vida
  -> professor ataca ou cura, caso não tenha defendido
  -> jogo verifica a vida novamente
  -> começa a próxima rodada
```

### 4. Cálculo de dano

A árvore mostra a faixa de dano normal que o golpe pode causar contra os
professores. Na batalha, o botão mostra o valor exato contra o professor atual:

```text
dano previsto = ataque do personagem + dano do golpe - defesa do alvo
```

O resultado mínimo é 1. Depois dessa conta ainda podem acontecer duas mudanças:

- há 20% de chance de crítico, que acrescenta 25% ao dano calculado;
- se o alvo estiver defendendo, a defesa extra reduz o dano e existe 25% de
  chance de bloqueio total.

Por isso a árvore pode mostrar, por exemplo, `8 A 11`, pois cada professor possui
uma defesa diferente. O valor exato aparece no botão da batalha. Crítico e
defesa ativa ainda podem alterar o resultado final informado depois do golpe.

### 5. Vitória, derrota e fuga

```text
Vitória pela primeira vez
  -> registra o professor como vencido
  -> entrega 1 ou 2 pontos
  -> abre TelaRecompensa
  -> jogador aprende um golpe
  -> abre TelaFinal
  -> volta ao mapa

Vitória em uma revanche
  -> entrega 1 ou 2 pontos
  -> não libera outro golpe
  -> abre TelaFinal
  -> volta ao mapa

Derrota
  -> abre TelaFinal
  -> restaura as vidas
  -> tenta o mesmo professor novamente

Fuga
  -> restaura as vidas
  -> volta direto ao mapa
```

Quando o sexto nome entra na lista de professores vencidos, o jogo espera a
última escolha de recompensa e mostra a tela de conclusão.

### 6. Evolução dos golpes

```text
Vitória entrega pontos
  -> jogador abre habilidades com Tab
  -> escolhe um golpe
  -> Jogador confere nível, custo e pontos
  -> Ataque aumenta o nível e soma 2 ao valor
  -> tela atualiza lista, detalhes e saldo
```

As revanches permitem conseguir mais pontos para evoluir outros golpes. O
jogador pode remover uma melhoria e receber o custo dela de volta.

## Relação entre os pacotes

```text
nucleo
  -> usa mapa, batalha e personagens

mapa
  -> usa personagens para mostrar o progresso
  -> usa util para tratar os sprites

batalha
  -> usa personagens para aplicar as regras do combate
  -> avisa nucleo quando a batalha termina

personagens
  -> guarda as regras e os dados da partida

util
  -> trata imagens sem conhecer as regras do jogo
```

## Onde alterar cada parte

| Alteração desejada | Arquivo principal |
|---|---|
| vida, ataque, defesa ou golpes dos professores | `BancoDeProfessores.java` |
| chance de crítico, dano e defesa | `Personagem.java` |
| nível e custo das melhorias | `Ataque.java` |
| golpes iniciais, pontos e equipamentos | `Jogador.java` |
| ordem das rodadas e limite de cura | `TelaBatalha.java` |
| posição, colisões e objetos do campus | `mapa.tmx` e `MapaTiled.java` |
| movimento, câmera e controles | `TelaMapa.java` |
| troca entre as telas | `JanelaDoJogo.java` |
| aparência das telas | classes `Tela...` do pacote `nucleo` |

## Limites atuais do projeto

O progresso não é salvo em arquivo ou banco de dados. Fechar o jogo ou iniciar
uma nova partida cria outro `Jogador` e começa tudo de novo. O jogo também não
possui dependências externas: toda a execução usa o JDK e os arquivos que já
estão no repositório.
