package personagens;

// Lista pronta com os professores do jogo (valores só de exemplo,
// dá pra ajustar depois). Ainda falta escolher quem vai ser o Boss.
public class BancoDeProfessores {

    // nome, vida, ataque, defesa
    public static Professor[] todos() {
        return new Professor[] {
            new Professor("Clayton", 40, 8, 3),
            new Professor("Herculão", 60, 10, 5),
            new Professor("Papa", 45, 9, 4),
            new Professor("Perea", 35, 7, 2)
        };
    }
}
