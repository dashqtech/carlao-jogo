package personagens;

import java.util.Random;

// Lista dos professores com seus ataques e sprites
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    public static Professor[] todos() {
        return new Professor[] {
            new Professor(
                    "Andrea", 100, 8, 4,
                    "docs/refs/personagens/andrea/andrea sprites.png",
                    new Ataque[] {
                        new Ataque("Lista de 100 exercícios", 20, ""),
                        new Ataque("Fingir que passei função", 25, ""),
                        new Ataque("Cris desliga a net", 20, "", true),
                        new Ataque("Correção Rápida", 7,
                                "assets/images/ataques/andrea_correcao.png")
                    }),
            new Professor(
                    "Clayton", 100, 8, 3,
                    "docs/refs/personagens/clayton/Clayton redimensionado.png",
                    new Ataque[] {
                        new Ataque("Ataque de Linux", 18, ""),
                        new Ataque("Thevenin", 22, ""),
                        new Ataque("Norton", 25, ""),
                        new Ataque("Quadro Cheio", 8,
                                "assets/images/ataques/clayton_quadro.png")
                    }),
            new Professor(
                    "Herculão", 100, 10, 5,
                    "docs/refs/personagens/herculão/hercules sprites.png",
                    new Ataque[] {
                        new Ataque("Modus tollens", 18, ""),
                        new Ataque("Modus ponens", 22, ""),
                        new Ataque("De Morgan", 25, "", true),
                        new Ataque("Demonstração", 9,
                                "assets/images/ataques/herculao_demonstracao.png")
                    }),
            new Professor(
                    "Paiola", 100, 9, 4,
                    "docs/refs/personagens/paiola/paiola sprites.png",
                    new Ataque[] {
                        new Ataque("Ataque de boina", 16, ""),
                        new Ataque("Ataque de Objeto", 24, ""),
                        new Ataque("Herança", 20, "", true),
                        new Ataque("Pergunta Direta", 8,
                                "assets/images/ataques/paiola_pergunta.png")
                    }),
            new Professor(
                    "Papa", 100, 9, 4,
                    "docs/refs/personagens/papa/papa sprites.png",
                    new Ataque[] {
                        new Ataque("Yes sir", 15, ""),
                        new Ataque("Cafungada lendária", 25, ""),
                        new Ataque("Aula cancelada", 20, "", true),
                        new Ataque("Segunda Chamada", 8,
                                "assets/images/ataques/papa_segunda_chamada.png")
                    }),
            new Professor(
                    "Perea", 100, 7, 2,
                    "docs/refs/personagens/perea/perea sprites.png",
                    new Ataque[] {
                        new Ataque("Golpe de karatê", 18, ""),
                        new Ataque("Esqueceu o nome no trabalho", 26, ""),
                        new Ataque("Xingar a Unesp", 20, "", true),
                        new Ataque("Revisão Final", 7,
                                "assets/images/ataques/perea_revisao.png")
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

    public static Boss sortearBoss() {
        Professor[] professores = todos();
        Random sorteio = new Random();
        int indice;

        do {
            indice = sorteio.nextInt(professores.length);
        } while (indice == ultimoBoss);

        ultimoBoss = indice;
        Professor escolhido = professores[indice];

        return new Boss(
                escolhido.getNome(),
                escolhido.getVidaMaxima() + 30,
                escolhido.getAtaque() + 5,
                escolhido.getDefesa(),
                escolhido.getCaminhoImagem(),
                escolhido.getAtaques()
        );
    }
}
