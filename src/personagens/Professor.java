package personagens;

/**
 * Professor inimigo. Cada professor específico do jogo pode usar esta
 * classe direto (só mudando nome/vida/ataque/defesa no construtor) ou,
 * se algum dia precisar de um comportamento próprio, estender esta
 * classe e sobrescrever atacar() — igual o Boss faz.
 */
public class Professor extends Personagem {

    public Professor(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public boolean fugir() {
        // Professor nunca foge da batalha.
        return false;
    }
}
