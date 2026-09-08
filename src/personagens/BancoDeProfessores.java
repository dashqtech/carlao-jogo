package personagens;

import java.util.Random;

// Lista dos professores com seus ataques e sprites
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    public static Professor[] todos() {
        return new Professor[] {
            new Professor(
                    "Andrea", 1, 90, 9, 3,
                    "docs/refs/personagens/andrea/andrea sprites.png",
                    new Ataque[] {
                        new Ataque("Lista de 100 exercícios", 7, ""),
                        new Ataque("Fingir que passei função", 9, ""),
                        new Ataque("Cris desliga a net", 15, "", true),
                        new Ataque("Correção Rápida", 8,
                                "assets/images/ataques/andrea_correcao.png")
                    }),
            new Professor(
                    "Clayton", 3, 115, 7, 5,
                    "docs/refs/personagens/clayton/Clayton redimensionado.png",
                    new Ataque[] {
                        new Ataque("Faltar Aula", 9, ""),
                        new Ataque("Thevenin", 10, ""),
                        new Ataque("Norton", 12, ""),
                        new Ataque("Quadro Cheio", 10,
                                "assets/images/ataques/clayton_quadro.png")
                    }),
            new Professor(
                    "Herculão", 1, 95, 9, 3,
                    "docs/refs/personagens/herculão/hercules sprites.png",
                    new Ataque[] {
                        new Ataque("Modus tollens", 7, ""),
                        new Ataque("Modus ponens", 9, ""),
                        new Ataque("De Morgan", 15, "", true),
                        new Ataque("Demonstração", 8,
                                "assets/images/ataques/herculao_demonstracao.png")
                    }),
            new Professor(
                    "Paiola", 2, 115, 9, 4,
                    "docs/refs/personagens/paiola/paiola sprites.png",
                    new Ataque[] {
                        new Ataque("Ataque de boina", 8, ""),
                        new Ataque("Ataque de Objeto", 10, ""),
                        new Ataque("Herança", 14, "", true),
                        new Ataque("Pergunta Direta", 9,
                                "assets/images/ataques/paiola_pergunta.png")
                    }),
            new Professor(
                    "Papa", 4, 120, 5, 5,
                    "docs/refs/personagens/papa/papa sprites.png",
                    new Ataque[] {
                        new Ataque("Yes Sir", 9, ""),
                        new Ataque("Cafungada Lendária", 12, ""),
                        new Ataque("Aula Cancelada", 12, "", true),
                        new Ataque("Segunda Chamada", 11,
                                "assets/images/ataques/papa_segunda_chamada.png")
                    }),
            new Professor(
                    "Perea", 3, 110, 7, 5,
                    "docs/refs/personagens/perea/perea sprites.png",
                    new Ataque[] {
                        new Ataque("Golpe de karatê", 9, ""),
                        new Ataque("Esqueceu o nome no trabalho", 11, ""),
                        new Ataque("Xingar a Unesp", 14, "", true),
                        new Ataque("Revisão Final", 10,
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
                escolhido.getNivel(),
                escolhido.getVidaMaxima() + 30,
                escolhido.getAtaque() + 5,
                escolhido.getDefesa(),
                escolhido.getCaminhoImagem(),
                escolhido.getAtaques()
        );
    }
}
