package personagens;

// Lista dos professores. Os valores podem mudar depois.
public class BancoDeProfessores {

    // nome, vida, ataque e defesa
    public static Professor[] todos() {
        return new Professor[] {
            new Professor("Clayton", 40, 8, 3),
            new Professor("Herculão", 60, 10, 5),
            new Professor("Papa", 45, 9, 4),
            new Professor("Perea", 35, 7, 2)
        };
    }
}
