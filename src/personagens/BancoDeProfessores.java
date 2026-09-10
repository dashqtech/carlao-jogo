package personagens;

//Cria os professores com seus atributos, golpes e imagens
public final class BancoDeProfessores {

    private BancoDeProfessores() {}

    public static Professor[] todos() {
        return new Professor[] {
            new Professor(
                    "Andrea",
                    1,
                    90,
                    9,
                    3,
                    "assets/images/professores/andrea.png",
                    new Ataque[] {
                        new Ataque("Lista de 100 exercícios", 7),
                        new Ataque("Fingir que passei função", 9),
                        new Ataque("Cris desliga a net", 15, true),
                        new Ataque("Correção Rápida", 8)
                    }),
            new Professor(
                    "Clayton",
                    3,
                    125,
                    9,
                    6,
                    "assets/images/professores/clayton.png",
                    new Ataque[] {
                        new Ataque("Faltar Aula", 9),
                        new Ataque("Thevenin", 10),
                        new Ataque("Norton", 12),
                        new Ataque("Quadro Cheio", 10)
                    }),
            new Professor(
                    "Herculão",
                    1,
                    95,
                    9,
                    3,
                    "assets/images/professores/herculao.png",
                    new Ataque[] {
                        new Ataque("Modus tollens", 7),
                        new Ataque("Modus ponens", 9),
                        new Ataque("De Morgan", 15, true),
                        new Ataque("Demonstração", 8)
                    }),
            new Professor(
                    "Paiola",
                    2,
                    115,
                    9,
                    4,
                    "assets/images/professores/paiola.png",
                    new Ataque[] {
                        new Ataque("Ataque de boina", 8),
                        new Ataque("Ataque de Objeto", 10),
                        new Ataque("Herança", 14, true),
                        new Ataque("Pergunta Direta", 9)
                    }),
            new Professor(
                    "Papa",
                    4,
                    145,
                    9,
                    6,
                    "assets/images/professores/papa.png",
                    new Ataque[] {
                        new Ataque("Yes Sir", 9),
                        new Ataque("Cafungada Lendária", 12),
                        new Ataque("Aula Cancelada", 12, true),
                        new Ataque("Segunda Chamada", 11)
                    }),
            new Professor(
                    "Perea",
                    3,
                    130,
                    9,
                    6,
                    "assets/images/professores/perea.png",
                    new Ataque[] {
                        new Ataque("Golpe de karatê", 9),
                        new Ataque("Esqueceu o nome no trabalho", 11),
                        new Ataque("Xingar a Unesp", 14, true),
                        new Ataque("Revisão Final", 10)
                    })
        };
    }

    public static Professor buscarPorNome(String nome) {
        if (nome == null) {
            return null;
        }
        for (Professor professor : todos()) {
            if (professor.getNome().equalsIgnoreCase(nome.trim())) {
                return professor;
            }
        }
        return null;
    }

    public static int quantidade() {
        return todos().length;
    }
}
