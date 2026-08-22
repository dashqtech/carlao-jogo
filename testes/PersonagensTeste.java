package testes;

import personagens.Boss;
import personagens.Jogador;
import personagens.Professor;

/** Testes da parte de POO sem depender de biblioteca externa. */
public final class PersonagensTeste {

    private PersonagensTeste() {
    }

    public static void main(String[] args) {
        Jogador jogador = new Jogador("Carlão", 100, 10, 2);
        Professor professor = new Professor("Professor de teste", 30, 8, 3);

        jogador.atacar(professor);
        verificar(professor.getVida() == 23, "ataque comum");

        professor.defender();
        verificar(professor.estaDefendendo(), "estado de defesa");
        jogador.atacar(professor);
        verificar(professor.getVida() == 19, "defesa dobrada");
        verificar(!professor.estaDefendendo(), "fim da defesa depois do golpe");

        Boss boss = new Boss("Boss", 100, 20, 5);
        boss.atacar(jogador);
        verificar(jogador.getVida() == 72, "ataque polimórfico do boss");
        verificar(jogador.fugir(), "fuga do jogador");
        verificar(!professor.fugir(), "professor não foge");

        jogador.restaurarVida();
        verificar(jogador.getVida() == jogador.getVidaMaxima(), "restauração de vida");

        System.out.println("Testes de personagens: OK");
    }

    private static void verificar(boolean condicao, String cenario) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + cenario);
        }
    }
}
