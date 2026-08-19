# Carlão

## Divisão do trabalho

| Parte | Responsável | O que é |
|---|---|---|
| Base de Dados e POO | Daniel | Classes `Jogador`, `Professor`, `Boss` (atributos e métodos atacar/defender/fugir) |
| Mapa e Movimentação | Rossi | Cenário da facul em Swing/AWT, boneco andando com o teclado, colisão com professores |
| Sistema de Batalha | Silva | Tela de combate (jogador de um lado, professor do outro), barra de vida, botões de ação |
| Menus e Integração | Adão | Tela inicial, tela de vitória/derrota, transição entre o mapa e a batalha |

## Estrutura de pastas

```
src/
├── nucleo/        (classe principal, ponto de entrada)
├── telas/         (tela inicial, tela de fim de jogo)
├── mapa/          (mapa, tiles, movimentação)
├── jogador/       (integração do Jogador com a tela do mapa)
├── batalha/       (tela de batalha e ações de combate)
├── personagens/   (Personagem, Jogador, Professor, Boss, BancoDeProfessores)
└── utilitarios/   (carregador de imagens, funções auxiliares)

assets/
├── images/        (sprites)
└── sounds/        (se a gente usar som)
```
