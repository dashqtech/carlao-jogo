package personagens;

/**
 * Personagem controlado pelo jogador.
 */
public class Jogador extends Personagem {

    public Jogador(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public boolean fugir() {
        // Por enquanto o jogador sempre consegue fugir da batalha.
        // Dá pra trocar por uma condição melhor depois, se quiserem.
        return true;
    }
}
