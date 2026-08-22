# Carlão

Jogo 2D em Java/Swing para o trabalho de Programação Orientada a Objetos.

## Estado atual

A base comum já compila e possui um fluxo navegável de integração:

`Menu → Mapa provisório → Batalha provisória → Vitória/Derrota`

Mapa e batalha são esqueletos com botões de simulação. Cada integrante pode
abrir sua branch e trabalhar apenas na parte do próprio módulo.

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
├── nucleo/          (Main, janela, menu e tela final — Adão)
├── mapa/            (mapa e movimentação — Rossi)
├── batalha/         (tela e resultado da batalha — Silva)
└── personagens/     (personagens e banco de professores — Daniel)

assets/
└── images/          (sprites usados pelo jogo)

docs/
└── refs/            (fotos e folhas de sprites de referência)
```

Existem somente quatro pacotes, um para cada parte do grupo. Assim os arquivos
ficam organizados sem criar uma estrutura desnecessariamente complexa.

## Compilar e executar

Requisito: JDK 8 ou mais recente. No PowerShell, a partir da raiz do projeto:

```powershell
$fontes = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d bin $fontes
java -cp bin nucleo.Main
```

## Branches de trabalho

Cada pessoa parte da `master` atualizada:

```powershell
git switch master
git pull origin master
git switch -c daniel/poo       # Daniel
git switch -c rossi/mapa       # Rossi
git switch -c silva/batalha    # Silva
git switch -c adao/menus       # Adão
```

Execute somente o último comando correspondente à sua branch. Consulte
[`CONTRIBUTING.md`](CONTRIBUTING.md) antes do primeiro commit.
