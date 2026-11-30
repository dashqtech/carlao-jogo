# Carlão

Jogo 2D em Java e Swing que fizemos em grupo de 4 para a disciplina de Programação Orientada a Objetos da UNESP Bauru, entre agosto e setembro de 2026.

Organizei o código em pacotes, juntei o mapa, os menus e a batalha feitos pelo grupo e fiz a progressão, a escolha de golpes e o balanceamento dos professores (37 dos 46 commits). O jogo vai do menu à conclusão, com 19 classes e cerca de 4,6 mil linhas de Java.

## Como funciona

O jogador controla o Carlão pelo campus da FEB e pode desafiar seis
professores. Cada professor possui nível, atributos e quatro golpes próprios.
A partida termina quando todos forem vencidos.

Fluxo principal:

`Menu → Mapa → Batalha → Recompensa/Resultado → Mapa → Conclusão`

Na primeira vitória contra cada professor, o jogador escolhe um dos golpes
dele para aprender. O golpe chega no nível 1 e pode ser equipado ou melhorado
na tela de habilidades.

## Controles

- `W`, `A`, `S` e `D`: movimentar o Carlão;
- `E`: desafiar o professor que está próximo;
- `Tab`: abrir e fechar a tela de habilidades;
- mouse: escolher ações, golpes e melhorias.

Durante a batalha, a cura pode ser usada no máximo três vezes, ocupa um turno
e não pode ser usada com a vida cheia. Somente o quarto espaço aceita um golpe
de cura. A defesa reduz o dano e possui chance de bloqueio total.

## Estrutura de pastas

```text
src/
├── nucleo/          janela, menu, resultados, recompensas e habilidades
├── mapa/            mapa, movimentação, câmera e colisões
├── batalha/         tela e regras do combate
├── personagens/     jogador, professores, ataques e atributos
└── util/            funções auxiliares para tratamento de imagens

assets/
└── images/          mapa e sprites usados durante o jogo

docs/
└── refs/            imagens originais usadas como referência
```

O arquivo [ESTRUTURA_DO_PROJETO.md](ESTRUTURA_DO_PROJETO.md) explica as pastas,
as decisões de orientação a objetos e o fluxo completo do jogo.

O projeto usa somente recursos da biblioteca padrão do Java, principalmente
Swing e AWT. Não é necessário instalar bibliotecas externas.

## Compilar e executar

Com o JDK instalado, abra o Prompt de Comando (CMD) na raiz do projeto e
execute:

```cmd
javac -encoding UTF-8 -d bin src\batalha\*.java src\mapa\*.java src\nucleo\*.java src\personagens\*.java src\util\*.java && java -cp bin nucleo.Main
```

O `javac` compila o projeto e o `java` inicia o jogo. O `&&` faz o jogo abrir
somente se a compilação terminar sem erros.

## Regras de progressão

- os golpes começam no nível 1 e chegam ao nível 4;
- cada nível acrescenta 2 pontos ao dano do golpe;
- golpes mais fortes custam mais pontos nos níveis avançados;
- é possível remover níveis e recuperar o custo da última melhoria;
- toda vitória dá pontos de melhoria, inclusive nas revanches;
- professores dos níveis 1 e 2 dão 1 ponto, enquanto os dos níveis 3 e 4 dão
  2 pontos;
- os indicadores de nível no mapa orientam a ordem dos desafios, mas não
  bloqueiam nenhuma batalha;
- o progresso é reiniciado quando uma nova partida é iniciada.

## Autores

Trabalho em grupo da disciplina de Programação Orientada a Objetos (UNESP Bauru), feito por:

- Daniel Augusto Silva ([@danidds07](https://github.com/danidds07))
- Felipe Adão
- Gabriel Silva Baptista (gsiilva)
- LeoRossi37
