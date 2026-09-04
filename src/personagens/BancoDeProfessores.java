package personagens;

import java.util.Random;

// Lista dos professores. Os valores podem mudar depois.
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    public static Professor[] todos() {
        return new Professor[] {
                new Professor("Andrea", 45, 8, 4, "docs/refs/personagens/andrea/andrea sprites.png"),
                new Professor("Clayton", 40, 8, 3, "docs/refs/personagens/clayton/clayton redimensionado.png"),
                new Professor("Herculão", 60, 10, 5, "docs/refs/personagens/herculao/hercules sprites.png"),
                new Professor("Paiola", 50, 9, 4, "docs/refs/personagens/paiola/paiola sprites.png"),
                new Professor("Papa", 45, 9, 4, "docs/refs/personagens/papa/papa sprites.png"),
                new Professor("Perea", 35, 7, 2, "docs/refs/personagens/perea/perea sprites.png")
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

        // ATENÇÃO AQUI: Se a sua classe Boss também precisar da imagem,
        // você vai precisar atualizar o construtor do Boss igual fez no do Professor.
        return new Boss(
                escolhido.getNome(),
                escolhido.getVidaMaxima(),
                escolhido.getAtaque(),
                escolhido.getDefesa(),
                escolhido.getCaminhoImagem()
        );
    }
}