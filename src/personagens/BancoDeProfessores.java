package personagens;

import java.util.Random;

// Lista dos professores com seus ataques e sprites
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    public static Professor[] todos() {
        return new Professor[] {
            new Professor(
                    "Andrea", 95, 10, 3,
                    "docs/refs/personagens/andrea/andrea sprites.png",
                    new Ataque[] {
                        new Ataque("Lista de 100 exercícios", 8, ""),
                        new Ataque("Fingir que passei função", 10, ""),
                        new Ataque("Cris desliga a net", 16, "", true),
                        new Ataque("Correção Rápida", 9,
                                "assets/images/ataques/andrea_correcao.png")
                    }),
            new Professor(
                    "Clayton", 105, 11, 4,
                    "docs/refs/personagens/clayton/Clayton redimensionado.png",
                    new Ataque[] {
                        new Ataque("Faltar Aula", 8, ""),
                        new Ataque("Thevenin", 10, ""),
                        new Ataque("Norton", 12, ""),
                        new Ataque("Quadro Cheio", 9,
                                "assets/images/ataques/clayton_quadro.png")
                    }),
            new Professor(
                    "Herculão", 110, 11, 4,
                    "docs/refs/personagens/herculão/hercules sprites.png",
                    new Ataque[] {
                        new Ataque("Modus tollens", 8, ""),
                        new Ataque("Modus ponens", 10, ""),
                        new Ataque("De Morgan", 16, "", true),
                        new Ataque("Demonstração", 11,
                                "assets/images/ataques/herculao_demonstracao.png")
                    }),
            new Professor(
                    "Paiola", 110, 11, 4,
                    "docs/refs/personagens/paiola/paiola sprites.png",
                    new Ataque[] {
                        new Ataque("Ataque de boina", 8, ""),
                        new Ataque("Ataque de Objeto", 11, ""),
                        new Ataque("Herança", 16, "", true),
                        new Ataque("Pergunta Direta", 10,
                                "assets/images/ataques/paiola_pergunta.png")
                    }),
            new Professor(
                    "Papa", 100, 10, 3,
                    "docs/refs/personagens/papa/papa sprites.png",
                    new Ataque[] {
                        new Ataque("Yes Sir", 8, ""),
                        new Ataque("Cafungada Lendária", 11, ""),
                        new Ataque("Aula Cancelada", 18, "", true),
                        new Ataque("Segunda Chamada", 9,
                                "assets/images/ataques/papa_segunda_chamada.png")
                    }),
            new Professor(
                    "Perea", 110, 11, 4,
                    "docs/refs/personagens/perea/perea sprites.png",
                    new Ataque[] {
                        new Ataque("Golpe de karatê", 9, ""),
                        new Ataque("Esqueceu o nome no trabalho", 12, ""),
                        new Ataque("Xingar a Unesp", 16, "", true),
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
                escolhido.getVidaMaxima() + 30,
                escolhido.getAtaque() + 5,
                escolhido.getDefesa(),
                escolhido.getCaminhoImagem(),
                escolhido.getAtaques()
        );
    }
}
