# Padrão de commits

Um commit = uma funcionalidade (não misture duas coisas diferentes no
mesmo commit — mais fácil de revisar e de achar bug depois).

## Formato

```
tipo(pasta): o que foi feito
```

- **tipo** — o que esse commit faz:
  - `feat` — funcionalidade nova
  - `fix` — correção de bug
  - `docs` — só documentação (README, comentários grandes, etc)
  - `chore` — organização/configuração (mover arquivo, ajustar .gitignore)
- **pasta** — qual parte do jogo (o nome do pacote: `characters`, `map`,
  `battle`, `ui`, `core`, `player`, `util`)

## Exemplos

```
feat(characters): adiciona classe Boss com ataque especial
feat(map): adiciona movimentação do personagem com o teclado
feat(battle): adiciona barra de vida na tela de combate
fix(battle): corrige cálculo de dano do ataque
docs(readme): atualiza divisão do trabalho
chore(map): remove import que não estava sendo usado
```

## Branches

Cada um trabalha na própria branch e só manda pra `master` quando a
parte já funciona:

```
git checkout -b daniel/poo
git checkout -b rossi/mapa
git checkout -b silva/batalha
git checkout -b adao/menus
```
