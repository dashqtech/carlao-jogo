package personagens;

import java.util.Random;

// Professor usado como inimigo
public class Professor extends Personagem {

    private String caminhoImagem;
    private Ataque[] ataques;

    public Professor(String nome, int vidaMaxima, int ataque, int defesa) {
        this(nome, vidaMaxima, ataque, defesa, "", new Ataque[] {
            new Ataque("Ataque comum", 3, ""),
            new Ataque("Ataque forte", 6, ""),
            new Ataque("Ataque rápido", 4, ""),
            new Ataque("Ataque especial", 7, "")
        });
    }

    public Professor(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2) {
        this(nome, vidaMaxima, ataque, defesa, "", new Ataque[] {
            ataque1,
            ataque2,
            new Ataque("Ataque rápido", 4, ""),
            new Ataque("Ataque especial", 7, "")
        });
    }

    public Professor(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2, Ataque ataque3, Ataque ataque4) {
        this(nome, vidaMaxima, ataque, defesa, "",
                new Ataque[] { ataque1, ataque2, ataque3, ataque4 });
    }

    public Professor(String nome, int vidaMaxima, int ataque, int defesa,
            String caminhoImagem, Ataque[] ataques) {
        super(nome, vidaMaxima, ataque, defesa);
        this.caminhoImagem = caminhoImagem;
        this.ataques = ataques;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    public Ataque[] getAtaques() {
        return ataques;
    }

    public Ataque getAtaque(int indice) {
        return ataques[indice];
    }

    public Ataque sortearAtaque() {
        Random sorteio = new Random();
        return ataques[sorteio.nextInt(ataques.length)];
    }

    public Ataque sortearAtaque(boolean permitirCura) {
        if (permitirCura) {
            return sortearAtaque();
        }

        int quantidadeSemCura = 0;
        for (Ataque ataque : ataques) {
            if (!ataque.isCura()) {
                quantidadeSemCura++;
            }
        }

        if (quantidadeSemCura == 0) {
            return sortearAtaque();
        }

        int escolhido = new Random().nextInt(quantidadeSemCura);
        for (Ataque ataque : ataques) {
            if (!ataque.isCura()) {
                if (escolhido == 0) {
                    return ataque;
                }
                escolhido--;
            }
        }
        return ataques[0];
    }

    @Override
    public boolean fugir() {
        return false;
    }
}
