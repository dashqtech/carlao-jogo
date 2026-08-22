# Status do projeto

Atualizado em 22/08/2026. Este arquivo separa o que já está na base comum do
que cada integrante ainda precisa desenvolver na própria branch.

## Base compartilhada pronta

- [x] Estrutura de pacotes em português
- [x] Ponto de entrada `nucleo.Main`
- [x] Janela Swing e gerenciador de telas com `CardLayout`
- [x] Fluxo navegável de teste: menu → mapa → batalha → fim
- [x] Contrato do mapa: avisar o núcleo quando houver encontro
- [x] Contrato da batalha: receber jogador/professor e devolver um resultado
- [x] Classes de POO: `Personagem`, `Jogador`, `Professor` e `Boss`
- [x] Banco inicial de professores
- [x] Teste automatizado simples da hierarquia de personagens
- [x] Referências visuais e sprites mantidos em `docs/refs`

## Acesso ao GitHub

- [x] Repositório privado criado em `dashqtech/carlao-jogo`
- [x] Rossi (`LeoRossi37`) possui acesso de escrita
- [ ] Adicionar Silva como colaborador (é necessário o usuário dele no GitHub)
- [ ] Adicionar Adão como colaborador (é necessário o usuário dele no GitHub)

As telas de mapa e batalha ainda exibem botões de simulação de propósito. Elas
servem para que os módulos sejam desenvolvidos em paralelo sem quebrar o fluxo
completo da aplicação.

## Daniel — Base de Dados e POO

Já feito:

- [x] Atributos encapsulados de nome, vida, ataque e defesa
- [x] Ações de atacar, defender, receber dano e fugir
- [x] Herança entre `Personagem`, `Jogador`, `Professor` e `Boss`
- [x] Polimorfismo no ataque sobrescrito do `Boss`
- [x] Restauração de vida para reiniciar o jogo
- [x] Validação dos atributos recebidos pelos construtores
- [x] Banco com os quatro professores inicialmente definidos

Falta decidir ou concluir:

- [ ] Confirmar o elenco final: há sprites novos de Andrea e Paiola, mas eles
  ainda não aparecem no `BancoDeProfessores`
- [ ] Escolher oficialmente quem será o boss final
- [ ] Definir os valores finais de vida, ataque e defesa após testar a batalha
- [ ] Decidir se cada professor terá ataque especial próprio; se tiver, criar
  subclasses específicas de `Professor`
- [ ] Entregar ao módulo de batalha os nomes/efeitos finais dos ataques

## Rossi — Mapa e Movimentação

- [ ] Substituir `mapa.TelaMapa` pelo cenário do campus
- [ ] Implementar movimentação por teclado e animação do jogador
- [ ] Implementar colisões com cenário e professores
- [ ] Chamar o callback `aoEncontrarProfessor` quando ocorrer um encontro

## Silva — Sistema de Batalha

- [ ] Substituir a simulação de `batalha.TelaBatalha` pela batalha por turnos
- [ ] Mostrar sprites, vida e barras de vida
- [ ] Implementar botões Atacar, Defender e Fugir
- [ ] Ao terminar, devolver `VITORIA`, `DERROTA` ou `FUGA` ao núcleo

## Adão — Menus e Integração

- [ ] Aplicar o visual definitivo em `TelaInicial` e `TelaFinal`
- [ ] Integrar a sequência de professores e o boss no núcleo
- [ ] Garantir retorno correto ao mapa, vitória, derrota e reinício
- [ ] Fazer a revisão final do fluxo completo com os demais módulos
