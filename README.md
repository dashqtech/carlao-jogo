# Carlão

Jogo 2D em Java/Swing desenvolvido para o trabalho de Programação Orientada a
Objetos.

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

O projeto usa somente recursos da biblioteca padrão do Java, principalmente
Swing e AWT. Não é necessário instalar bibliotecas externas.

## Compilar e executar

O bytecode do projeto tem como alvo o Java 8. Com um JDK 9 ou mais recente, no
PowerShell, execute a partir da raiz do projeto:

```powershell
$fontes = Get-ChildItem src -Recurse -Filter *.java |
    Select-Object -ExpandProperty FullName
javac --release 8 -encoding UTF-8 -d bin $fontes
java -cp bin nucleo.Main
```

Caso a compilação seja feita com o próprio JDK 8, troque a linha do `javac`
por:

```powershell
javac -source 8 -target 8 -encoding UTF-8 -d bin $fontes
```

## Regras de progressão

- os golpes começam no nível 1 e chegam ao nível 4;
- cada nível acrescenta 2 pontos ao poder do golpe;
- golpes mais fortes custam mais pontos nos níveis avançados;
- é possível remover níveis e recuperar o custo da última melhoria;
- os indicadores de nível no mapa orientam a ordem dos desafios, mas não
  bloqueiam nenhuma batalha;
- o progresso é reiniciado quando uma nova partida é iniciada.

Consulte [CONTRIBUTING.md](CONTRIBUTING.md) para o padrão de branches e commits.
