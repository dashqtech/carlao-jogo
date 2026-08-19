package personagens;

/**
 * Essa classe é tipo uma "lista fixa" com todos os professores do jogo
 * já prontos, pra não precisar ficar criando cada Professor toda vez
 * que for testar uma batalha.
 *
 * Os números de vida/ataque/defesa são só um chute inicial — depois
 * que o jogo estiver rodando, ajustem esses valores pra ficar
 * divertido (nem fácil demais, nem impossível).
 *
 * Ainda falta decidir qual desses professores vai ser o Boss final
 * (a classe Boss já existe em personagens/Boss.java, só falta escolher
 * o nome e criar essa instância separada).
 */
public class BancoDeProfessores {

    // "static" quer dizer que não precisa criar um BancoDeProfessores
    // pra usar esse método. É só chamar direto: BancoDeProfessores.todos()

    // Esse método devolve um array (uma lista de tamanho fixo) com os
    // 4 professores do jogo, cada um já com nome, vida, ataque e defesa.
    public static Professor[] todos() {

        // Aqui a gente está criando um array de Professor e já
        // preenchendo ele com 4 professores de uma vez.
        // A ordem dos parâmetros no construtor de Professor é:
        // nome, vida máxima, ataque, defesa.
        return new Professor[] {
            new Professor("Clayton", 40, 8, 3),
            new Professor("Herculão", 60, 10, 5),
            new Professor("Papa", 45, 9, 4),
            new Professor("Perea", 35, 7, 2)
        };
    }
}
