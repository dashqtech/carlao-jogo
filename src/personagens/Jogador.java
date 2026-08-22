package personagens;

// Personagem controlado pelo jogador.
public class Jogador extends Personagem {

    public Jogador(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public boolean fugir() {
        // Por enquanto a fuga sempre dá certo.
        return true;
    }
}
