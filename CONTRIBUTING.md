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
- **pasta** — qual parte do jogo (o nome do pacote: `personagens`, `mapa`,
  `batalha`, `telas`, `nucleo`, `jogador`, `utilitarios`)

## Exemplos

```
feat(personagens): adiciona classe Boss com ataque especial
feat(mapa): adiciona movimentação do personagem com o teclado
feat(batalha): adiciona barra de vida na tela de combate
fix(batalha): corrige cálculo de dano do ataque
docs(readme): atualiza divisão do trabalho
chore(mapa): remove import que não estava sendo usado
```

## Antes de começar a trabalhar

Atualize a base e só então entre na sua branch:

```
git switch master
git pull origin master
git switch nome-da-sua-branch
```

Não faça desenvolvimento direto na `master`. Ao terminar uma parte funcional,
envie a branch e abra um Pull Request para `master`.

## Compilando pelo terminal

Se for compilar fora da IDE, use sempre `-encoding UTF-8` — sem isso o
`javac` no Windows lê errado as letras com acento (`ã`, `ç`, `õ`) e
troca por caracteres estranhos, mesmo o arquivo estando certo:

```
$fontes = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d bin $fontes
java -cp bin nucleo.Main
```

Se estiver usando Eclipse/IntelliJ/NetBeans, garanta que o encoding do
projeto está como UTF-8 (normalmente em Project Settings/Preferences).

## Branches

Cada um trabalha na própria branch e só manda pra `master` quando a
parte já funciona:

```
git checkout -b daniel/poo
git checkout -b rossi/mapa
git checkout -b silva/batalha
git checkout -b adao/menus
```
