package personagens;

import java.util.Random;

// Lista dos professores com valores que podem mudar depois
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    // nome, vida, ataque e defesa
    public static Professor[] todos() {
        return new Professor[] {
            new Professor("Andrea", 45, 8, 4),
            new Professor("Clayton", 40, 8, 3),
            new Professor("Herculão", 60, 10, 5),
            new Professor("Paiola", 50, 9, 4),
            new Professor("Papa", 45, 9, 4),
            new Professor("Perea", 35, 7, 2)
        };
    }

    // Escolhe um professor diferente do último para ser o boss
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
                escolhido.getDefesa()
        );
    }
}
