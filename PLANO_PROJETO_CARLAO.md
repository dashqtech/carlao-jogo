# Plano de Projeto — Carlão (Trabalho de POO)

**Equipe:** Daniel Augusto Silva, Felipe Correia Adão, Gabriel Silva, Leonardo Rossi
**Disciplina:** Programação Orientada a Objetos
**Hoje:** 19/08/2026 · **Entrega (código + vídeo):** assumindo **10/09/2026** (~3 semanas) — confirmem o horário exato com o professor, o edital de semestres anteriores pedia até 14h.

> Este documento pode ir direto pro repositório GitHub como `PLANO_PROJETO.md` ou virar a base do `README.md`.

---

## 1. É fazível fazer um jogo bem feito nesse prazo?

Sim, dá pra fazer um jogo **bom de verdade**, não só "o mínimo pra passar" — mas isso depende de três coisas:

1. **Definir os "contratos" entre módulos logo no início** (como as classes de cada pessoa vão conversar entre si), pra ninguém ficar esperando ninguém.
2. **Integrar o código toda semana**, em vez de cada um sumir por 3 semanas e tentar juntar tudo no fim (isso é o que mais quebra prazo em trabalho de POO em grupo — conflito de merge gigante + descoberta tardia de que os módulos não se encaixam).
3. **Controlar o escopo**: o jogo já está bem dimensionado na proposta de vocês (mapa 2D + batalha por turnos + poucos inimigos + 1 boss). O risco não é a ideia ser grande demais, é deixar ela **crescer** no meio do caminho (professores demais, ataques demais, sprites desenhados do zero). Prefiram **poucos inimigos bem feitos** a muitos rasos.

Com 4 pessoas e ~3 semanas, dividindo por módulo desde o dia 1, é um cronograma apertado mas realista.

---

## 2. Divisão em 4 módulos (mapeados aos conceitos de POO exigidos)

Como vocês já decidiram quem pega o quê, aqui vai a **divisão técnica** — encaixem cada pessoa na área que já foi combinada.

### Módulo A — Núcleo do jogo e Telas (Core/UI)
- `Main` (ponto de entrada) e `GameWindow` (JFrame principal)
- Gerenciador de telas (`ScreenManager`) — controla a troca entre Menu → Mapa → Batalha → Fim
- Tela inicial (nome do jogo, botão Iniciar, botão Sair) e tela final (vitória/derrota)
- **Esse módulo é a "cola" de tudo — precisa ficar com um esqueleto funcional primeiro**, pois os outros três dependem dele pra testar suas partes dentro do jogo.

### Módulo B — Mapa e Personagem
- Classe `Player` (posição, sprite, vida, movimentação)
- `Map`/`Tile` representando o campus
- Movimentação por teclado, colisão com cenário e com professores
- Detecção de encontro → decide entre fuga ou início da batalha

### Módulo C — Sistema de Batalha
- Classe `Battle` (turnos, estado da luta)
- Interface/classe abstrata comum (ex: `Personagem` ou `Combatente`) com vida/ataque/defesa, implementada tanto por `Player` quanto por `Professor` — isso é o que garante o uso de **polimorfismo**
- Ações Atacar / Defender / Fugir, cálculo de dano, barra de vida
- Retorna resultado (vitória/derrota) pro Módulo A trocar de tela

### Módulo D — Professores, Boss e conteúdo
- Classe abstrata `Professor` (ou `Inimigo`) com atributos e comportamento padrão
- Subclasses para cada professor — cada um sobrescrevendo seu ataque especial (**herança + polimorfismo**, que é justamente o que a disciplina cobra)
- `Boss extends Professor` com mecânica um pouco mais forte/especial
- Curadoria de sprites/imagens (ver seção de assets abaixo) e balanceamento de dificuldade

**Combinado que precisa acontecer ANTES de codar em paralelo (façam isso juntos, dia 1 ou 2):** o nome e os métodos da interface/classe abstrata de combatente, como o `ScreenManager` expõe as telas, e os nomes dos pacotes. É rápido de decidir e evita retrabalho grande depois.

---

## 3. Cronograma — 3 semanas (19/08 → 10/09)

### Semana 1 (19–25/08) — Fundação
- **19–20/08:** reunião de kickoff (pode ser 30–40 min): fechar os "contratos" entre módulos, criar o repositório GitHub com a estrutura de pastas (seção 4) e adicionar todos como colaboradores.
- **21–25/08:** cada um monta o esqueleto do seu módulo (classes que já compilam e conversam com os contratos definidos, mesmo sem lógica completa). Módulo A é prioridade pra existir uma "casca" jogável cedo.
- **Checkpoint rápido no fim de semana (~15 min):** cada um mostra o que já compila; confirmar que os contratos estão sendo respeitados.

### Semana 2 (26/08–01/09) — Construção das mecânicas
- Implementação da lógica principal de cada módulo: mapa navegável, batalha funcionando com pelo menos 1 professor de teste, telas conectadas.
- **Meio de semana (ex: 29/08):** merge parcial de tudo que já está pronto no branch principal, mesmo incompleto — testar o jogo rodando de ponta a ponta.
- **Fim da semana:** meta de ter uma "vertical slice" — o jogo jogável do início ao fim, mesmo que feio ou com só 1 professor.

### Semana 3 (02–08/09) — Integração, conteúdo e polimento
- Adicionar os professores restantes e o boss.
- Balancear dificuldade, ajustar telas de vitória/derrota.
- Polimento visual e, se sobrar tempo, som (ver seção de opcionais).
- Teste cruzado: cada um joga o jogo completo tentando quebrar/achar bug.
- **08/09 (sexta):** *code freeze* — parar de adicionar funcionalidade nova, só corrigir bug.

### Reta final (09–10/09)
- **09/09:** testes finais, gravação do vídeo demonstrando o jogo funcionando, revisão do código (organização, comentários), README do repositório.
- **10/09:** entrega.

**Sugestão de sincronização:** 2 encontros curtos por semana (ex: segunda e quinta, 15–20 min) só pra dizer o que está travado e o que já pode ser mergeado. Não precisa ser reunião formal — um grupo de WhatsApp com "status do dia" já resolve.

---

## 4. Estrutura do projeto (Java puro, sem Maven/Gradle)

Como vocês ainda não usam nada muito complexo, a sugestão é ir de **Java simples**, sem gerenciador de build — mais direto pra rodar em qualquer IDE (Eclipse, IntelliJ, NetBeans) sem configuração extra.

```
carlao-jogo/
├── src/
│   ├── core/         (Main, GameWindow, ScreenManager)
│   ├── ui/           (MenuScreen, EndScreen, componentes de tela)
│   ├── map/          (Map, Tile, MapScreen)
│   ├── player/       (Player)
│   ├── battle/       (Battle, BattleScreen, ações de combate)
│   ├── characters/   (interface/abstract Combatente, Professor, subclasses, Boss)
│   └── util/         (carregador de imagens, helpers)
├── assets/
│   ├── images/
│   └── sounds/       (se decidirem usar)
├── .gitignore
└── README.md
```

Cada pasta em `src/` vira um pacote Java (`package core;`, `package battle;` etc). O importante é todo mundo importar as imagens/assets pelo mesmo caminho relativo, pra não dar erro de "no meu PC funciona".

### `.gitignore` sugerido
```
*.class
/bin/
/out/
.idea/
*.iml
.vscode/
.DS_Store
```

---

## 5. Fluxo Git/GitHub (nível intermediário)

1. Uma pessoa cria o repositório no GitHub, sobe a estrutura inicial (pastas + `.gitignore` + `README.md`) e adiciona os outros 3 em **Settings → Collaborators**.
2. Todo mundo clona: `git clone <url-do-repo>`
3. Cada um trabalha na branch do seu módulo:
   ```
   git checkout -b modulo/core-telas
   git checkout -b modulo/mapa-player
   git checkout -b modulo/batalha
   git checkout -b modulo/professores-boss
   ```
4. Commits pequenos e frequentes, com mensagem clara do que mudou (ex: `git commit -m "Adiciona movimentação básica do Player"`).
5. **Antes de começar a trabalhar no dia**, sempre puxar o que os outros já integraram: `git pull origin main` — evita divergir demais e reduz conflito.
6. Quando uma parte do módulo estiver funcional (não precisa estar 100% pronta), abrir um **Pull Request** para `main`. Vale pedir pra alguém dar uma olhada rápida antes de aceitar — pega problema de integração cedo, antes de virar bola de neve.
7. **Merge pra `main` pelo menos 2x por semana** (idealmente toda vez que uma funcionalidade fecha). Não deixar acumular até o fim — é a causa mais comum de trabalho de grupo travar na reta final.
8. Conflito vai acontecer principalmente nos arquivos "de contrato" (`Main`, `ScreenManager`, a interface de combatente). Por isso a importância de fechá-los juntos na Semana 1 e, depois disso, mexer neles com cuidado (avisando o grupo).

---

## 6. Assets (sprites/imagens)

**Decisão do grupo:** os personagens (professores + boss) serão gerados com IA (Nano Banana / Gemini) a partir de fotos reais, com autorização de todos os retratados. O mapa/tileset do campus pode usar bancos gratuitos (OpenGameArt, Kenney.nl, itch.io) pra não gastar tempo com o que não é o diferencial do jogo.

### Prompts padrão (mantenham consistência entre os personagens)

Guardem esses prompts em `assets/PROMPTS.md` no repositório — sempre que gerar um personagem novo, reaproveitem a mesma base só trocando a foto de referência e as características entre colchetes, pra todos os personagens parecerem da mesma "família visual".

**Sprite de mapa (overworld — parado/andando)**
```
Transforme a pessoa da foto de referência em um sprite de personagem 2D estilo RPG retrô (referência visual: Pokémon SNES/GBA, Stardew Valley).
Vista de 3/4 (three-quarter top-down), corpo inteiro, proporção chibi (cabeça um pouco maior, corpo compacto).
Mantenha como caricatura estilizada os traços marcantes da pessoa: [óculos / cor e estilo de cabelo / bigode ou barba / roupa característica].
NÃO é foto realista — é arte de pixel/ilustração estilizada, cores chapadas, contorno definido.
Fundo totalmente transparente. Resolução do sprite: 64x64 px, pixel art nítido, sem antialiasing borrado.
Pose neutra, de pé, olhando para frente.
```

**Sprite de batalha (versão maior, pose de ação)**
```
Mesmo personagem da imagem anterior (mesma paleta de cor, mesmos traços marcantes: [repetir características]).
Pose de batalha por turnos: corpo inteiro, três quartos de frente, gesto de "prestes a atacar" ou reação de professor bravo/dando aula.
Estilo pixel art / RPG 2D clássico (referência: sprites de treinador nas telas de batalha de Pokémon).
Expressão facial exagerada de forma cômica, condizente com [personalidade: bravo / sonolento / animado / etc.].
Fundo transparente. Resolução 128x128 px.
```

**Boss final (versão mais dramática)**
```
Mesmo personagem de [nome], porém como "boss final": pose mais imponente, mais contraste de luz, acessório extra que remeta a autoridade (ex: capa, prancheta como "arma").
Mesmo estilo pixel art 2D e mesma paleta de cor da versão normal do personagem, só com presença visual maior.
Fundo transparente. Resolução 128x128 ou 192x192 px.
```

### Dicas
- Se o fundo não sair transparente, passem por `remove.bg` ou GIMP/Photoshop antes de colocar em `assets/images/`.
- Padronizem a resolução final de todos os sprites antes de importar no jogo (redimensionar todos pro mesmo tamanho evita sprite gigante do lado de sprite pequeno).
- Nomeiem os arquivos de forma previsível, ex: `professor_nome_mapa.png`, `professor_nome_batalha.png`, `boss_mapa.png` — facilita o `util` de carregamento de imagem no Módulo A.

---

## 7. Checklist da avaliação (baseado no enunciado da disciplina)

**Obrigatórios — não pode faltar:**
- [ ] Conceitos de POO (herança/polimorfismo já cobertos pela hierarquia `Professor`/`Boss` e pela interface de combate)
- [ ] Interação com mouse e/ou teclado (teclado no mapa, mouse nos botões de menu/batalha)
- [ ] Tratamento de eventos (`KeyListener`, `ActionListener`)
- [ ] Interface gráfica com Swing/AWT
- [ ] Uso de imagens e/ou desenho em tempo real

**Opcionais — só se sobrar tempo, nesta ordem de custo-benefício:**
1. Efeitos sonoros/música — pouco esforço, ótimo impacto na apresentação
2. Threads (ex: música em thread separada, animações)
3. Uso de arquivo (ex: salvar recorde em `.txt`)
4. Multiplayer via rede — **não recomendo** dado o prazo; é o item de maior risco e menor retorno pro tempo que sobra

**Legibilidade e apresentação:**
- [ ] Nomes de classes/métodos claros e em português ou inglês consistente (escolham um e mantenham)
- [ ] Comentários só onde a lógica não é óbvia (não precisa comentar linha por linha)
- [ ] Vídeo de demonstração mostrando o fluxo completo: menu → mapa → encontro → batalha → boss → vitória/derrota

---

*Documento gerado como plano inicial — ajustem datas e nomes de branch/pacote conforme o grupo decidir nos detalhes.*
