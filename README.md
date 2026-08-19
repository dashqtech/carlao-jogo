# Carlão

Jogo em Java puro (sem Maven/Gradle) feito para a disciplina de Programação
Orientada a Objetos. O jogador anda pelo mapa da faculdade e, ao esbarrar em
um professor, entra numa batalha por turnos estilo Pokémon.

**Equipe:** Daniel Augusto Silva, Felipe Correia Adão, Gabriel Silva, Leonardo Rossi

## Divisão do trabalho

| Parte | Responsável | O que é |
|---|---|---|
| Base de Dados e POO | Daniel | Classes `Jogador`, `Professor`, `Boss` (atributos e métodos atacar/defender/fugir) |
| Mapa e Movimentação | Rossi | Cenário da facul em Swing/AWT, boneco andando com o teclado, colisão com professores |
| Sistema de Batalha | Gabriel | Tela de combate (jogador de um lado, professor do outro), barra de vida, botões de ação |
| Menus e Integração | Felipe Adão | Tela inicial, tela de vitória/derrota, transição entre o mapa e a batalha |

## Estrutura de pastas

```
src/
├── core/         (classe principal, ponto de entrada)
├── ui/           (tela inicial, tela de fim de jogo)
├── map/          (mapa, tiles, movimentação)
├── player/       (integração do Jogador com a tela do mapa)
├── battle/       (tela de batalha e ações de combate)
├── characters/   (Personagem, Jogador, Professor, Boss)
└── util/         (carregador de imagens, funções auxiliares)
assets/
├── images/       (sprites)
└── sounds/       (se a gente usar som)
```

Cada pasta dentro de `src/` é um pacote Java (`package characters;`,
`package battle;` etc).

## Como rodar

Não usamos Maven nem Gradle — é só abrir a pasta como um projeto Java comum
em qualquer IDE (Eclipse, IntelliJ, NetBeans) e marcar `src/` como pasta de
código-fonte (source folder).

Se preferir rodar pelo terminal, depois que a classe principal existir:

```
javac -d bin $(find src -name "*.java")
java -cp bin core.Main
```

## Status atual

Só a parte de `characters` (Daniel) tem código por enquanto — as classes
`Personagem`, `Jogador`, `Professor` e `Boss`. As outras pastas (`core`,
`ui`, `map`, `player`, `battle`, `util`) ainda estão vazias, esperando cada
responsável começar a sua parte.
