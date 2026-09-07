package personagens;

// Personagem controlado pelo jogador
public class Jogador extends Personagem {

    private Ataque[] ataques;
    private int pontos;

    public Jogador(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
        this.ataques = new Ataque[] {
            new Ataque("Canetada", 4, "assets/images/ataques/canetada.png"),
            new Ataque("Mochilada", 7, "assets/images/ataques/mochilada.png"),
            new Ataque("Caderno Voador", 5,
                    "assets/images/ataques/caderno_voador.png"),
            new Ataque("Café Turbinado", 25,
                    "assets/images/ataques/cafe_turbinado.png", true)
        };
        this.pontos = 0;
    }

    public Ataque[] getAtaques() {
        return ataques;
    }

    public Ataque getAtaque(int indice) {
        return ataques[indice];
    }

    public int getPontos() {
        return pontos;
    }

    public void ganharPontos(int quantidade) {
        pontos += quantidade;
    }

    public boolean melhorarAtaque(int indice) {
        if (pontos <= 0 || indice < 0 || indice >= ataques.length) {
            return false;
        }

        if (ataques[indice].melhorar()) {
            pontos--;
            return true;
        }

        return false;
    }

    public void reiniciarProgresso() {
        pontos = 0;
        restaurarVida();

        for (int i = 0; i < ataques.length; i++) {
            ataques[i].reiniciar();
        }
    }

    @Override
    public boolean fugir() {
        // Por enquanto a fuga sempre dá certo
        return true;
    }
}
