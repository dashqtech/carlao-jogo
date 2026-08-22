package personagens;

// Professor usado como inimigo.
public class Professor extends Personagem {

    public Professor(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public boolean fugir() {
        // O professor não foge da batalha.
        return false;
    }
}
