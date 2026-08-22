package personagens;

import java.util.Random;

// Lista dos professores com valores que podem mudar depois
public class BancoDeProfessores {

    private static int ultimoBoss = -1;

    // nome, vida, ataque e defesa
    public static Professor[] todos() {
        return new Professor[] {
            new Professor(
                    "Andrea", 45, 8, 4,
                    new Ataque("Questão Bônus", 3,
                            "assets/images/ataques/andrea_questao_bonus.png"),
                    new Ataque("Revisão Surpresa", 6,
                            "assets/images/ataques/andrea_revisao.png")
            ),
            new Professor(
                    "Clayton", 40, 8, 3,
                    new Ataque("Prova Relâmpago", 4,
                            "assets/images/ataques/clayton_prova.png"),
                    new Ataque("Lista Infinita", 7,
                            "assets/images/ataques/clayton_lista.png")
            ),
            new Professor(
                    "Herculão", 60, 10, 5,
                    new Ataque("Cálculo Pesado", 4,
                            "assets/images/ataques/herculao_calculo.png"),
                    new Ataque("Teorema Final", 8,
                            "assets/images/ataques/herculao_teorema.png")
            ),
            new Professor(
                    "Paiola", 50, 9, 4,
                    new Ataque("Chamada Oral", 3,
                            "assets/images/ataques/paiola_chamada.png"),
                    new Ataque("Trabalho Acumulado", 7,
                            "assets/images/ataques/paiola_trabalho.png")
            ),
            new Professor(
                    "Papa", 45, 9, 4,
                    new Ataque("Prazo Encerrado", 4,
                            "assets/images/ataques/papa_prazo.png"),
                    new Ataque("Nota Baixa", 6,
                            "assets/images/ataques/papa_nota.png")
            ),
            new Professor(
                    "Perea", 35, 7, 2,
                    new Ataque("Pegadinha", 3,
                            "assets/images/ataques/perea_pegadinha.png"),
                    new Ataque("Recuperação", 5,
                            "assets/images/ataques/perea_recuperacao.png")
            )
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
        Ataque[] ataques = escolhido.getAtaques();

        return new Boss(
                escolhido.getNome(),
                escolhido.getVidaMaxima() + 30,
                escolhido.getAtaque() + 5,
                escolhido.getDefesa(),
                ataques[0],
                ataques[1]
        );
    }
}
