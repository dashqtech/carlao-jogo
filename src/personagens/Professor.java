package personagens;

import java.util.Random;

// Professor usado como inimigo
public class Professor extends Personagem {

    private Ataque[] ataques;

    public Professor(String nome, int vidaMaxima, int ataque, int defesa) {
        this(
                nome,
                vidaMaxima,
                ataque,
                defesa,
                new Ataque("Ataque comum", 3, ""),
                new Ataque("Ataque forte", 6, ""),
                new Ataque("Ataque rápido", 4, ""),
                new Ataque("Ataque especial", 7, "")
        );
    }

    public Professor(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2) {
        this(
                nome,
                vidaMaxima,
                ataque,
                defesa,
                ataque1,
                ataque2,
                new Ataque("Ataque rápido", 4, ""),
                new Ataque("Ataque especial", 7, "")
        );
    }

    public Professor(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2, Ataque ataque3, Ataque ataque4) {
        super(nome, vidaMaxima, ataque, defesa);
        this.ataques = new Ataque[] { ataque1, ataque2, ataque3, ataque4 };
    }

    public Ataque[] getAtaques() {
        return ataques;
    }

    public Ataque getAtaque(int indice) {
        return ataques[indice];
    }

    public Ataque sortearAtaque() {
        Random sorteio = new Random();
        int indice = sorteio.nextInt(ataques.length);
        return ataques[indice];
    }

    @Override
    public boolean fugir() {
        // O professor não foge da batalha
        return false;
    }
}
