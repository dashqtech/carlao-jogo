package personagens;

/**
 * "Banco de dados" simples com os professores do jogo, prontos pra usar
 * nas batalhas. Os valores de vida/ataque/defesa são só exemplo —
 * ajustem o balanceamento conforme forem testando o jogo.
 *
 * Ainda falta decidir qual desses professores vai ser o Boss final
 * (a classe Boss já existe em characters/Boss.java, só falta escolher
 * o nome e criar a instância).
 */
public class BancoDeProfessores {

    public static Professor[] todos() {
        return new Professor[] {
            new Professor("Clayton", 40, 8, 3),
            new Professor("Herculão", 60, 10, 5),
            new Professor("Papa", 45, 9, 4),
            new Professor("Perea", 35, 7, 2)
        };
    }
}
