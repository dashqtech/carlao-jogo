package personagens;

import java.util.Random;

public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    public static Professor[] todos() {
        return new Professor[] {
                new Professor("Andrea", 100, 8, 4, "docs/refs/personagens/andrea/andrea sprites.png", new Habilidade[] {
                        new Habilidade("Lista de 100 exercicios", 20, false),
                        new Habilidade("Fingir que passei funcao", 25, false),
                        new Habilidade("Cris desliga a net", 20, true)
                }),
                new Professor("Clayton", 100, 8, 3, "docs/refs/personagens/clayton/clayton redimensionado.png", new Habilidade[] {
                        new Habilidade("Ataque de linux", 18, false),
                        new Habilidade("Thevenan", 22, false),
                        new Habilidade("Norton", 25, false)
                }),
                new Professor("Herculão", 100, 10, 5, "docs/refs/personagens/herculao/hercules sprites.png", new Habilidade[] {
                        new Habilidade("Modus tolens", 18, false),
                        new Habilidade("Modus ponens", 22, false),
                        new Habilidade("De morgan", 25, true)
                }),
                new Professor("Paiola", 100, 9, 4, "docs/refs/personagens/paiola/paiola sprites.png", new Habilidade[] {
                        new Habilidade("Ataque de boina", 16, false),
                        new Habilidade("Ataque de Objeto", 24, false),
                        new Habilidade("Heranca", 20, true)
                }),
                new Professor("Papa", 100, 9, 4, "docs/refs/personagens/papa/papa sprites.png", new Habilidade[] {
                        new Habilidade("Yes sir", 15, false),
                        new Habilidade("Cafungada lendaria", 25, false),
                        new Habilidade("Aula cancelada", 20, true)
                }),
                new Professor("Perea", 100, 7, 2, "docs/refs/personagens/perea/perea sprites.png", new Habilidade[] {
                        new Habilidade("Golpe de karate", 18, false),
                        new Habilidade("Esqueceu nome no Trabalho", 26, false),
                        new Habilidade("Xingar a unesp", 20, true)
                })
        };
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
                escolhido.getVidaMaxima(),
                escolhido.getAtaque(),
                escolhido.getDefesa(),
                escolhido.getCaminhoImagem(),
                escolhido.getHabilidades()
        );
    }
}