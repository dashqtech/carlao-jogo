package personagens;

import java.util.Random;

//Representa um professor que enfrenta o jogador
public class Professor extends Personagem {

    private static final Random SORTEIO = new Random();

    private final int nivel;
    private final String caminhoImagem;
    private final Ataque[] ataques;

    public Professor(String nome, int vidaMaxima, int ataque, int defesa) {
        this(
                nome,
                vidaMaxima,
                ataque,
                defesa,
                "",
                new Ataque[] {
                    new Ataque("Ataque comum", 3),
                    new Ataque("Ataque forte", 6),
                    new Ataque("Ataque rápido", 4),
                    new Ataque("Ataque especial", 7)
                });
    }

    public Professor(
            String nome, int vidaMaxima, int ataque, int defesa, Ataque ataque1, Ataque ataque2) {
        this(
                nome,
                vidaMaxima,
                ataque,
                defesa,
                "",
                new Ataque[] {
                    ataque1,
                    ataque2,
                    new Ataque("Ataque rápido", 4),
                    new Ataque("Ataque especial", 7)
                });
    }

    public Professor(
            String nome,
            int vidaMaxima,
            int ataque,
            int defesa,
            Ataque ataque1,
            Ataque ataque2,
            Ataque ataque3,
            Ataque ataque4) {
        this(
                nome,
                vidaMaxima,
                ataque,
                defesa,
                "",
                new Ataque[] {ataque1, ataque2, ataque3, ataque4});
    }

    public Professor(
            String nome,
            int vidaMaxima,
            int ataque,
            int defesa,
            String caminhoImagem,
            Ataque[] ataques) {
        this(nome, 1, vidaMaxima, ataque, defesa, caminhoImagem, ataques);
    }

    public Professor(
            String nome,
            int nivel,
            int vidaMaxima,
            int ataque,
            int defesa,
            String caminhoImagem,
            Ataque[] ataques) {
        super(nome, vidaMaxima, ataque, defesa);
        this.nivel = Math.max(1, Math.min(nivel, 4));
        this.caminhoImagem = caminhoImagem;
        this.ataques = ataques.clone();
        ajustarNivelAtaques();
    }

    public int getNivel() {
        return nivel;
    }

    public int getPontosRecompensa() {
        //Professores dos níveis 3 e 4 dão uma recompensa maior
        return nivel >= 3 ? 2 : 1;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    public Ataque[] getAtaques() {
        return ataques.clone();
    }

    public Ataque getAtaque(int indice) {
        return ataques[indice];
    }

    private void ajustarNivelAtaques() {
        //O nível do professor também aumenta o nível dos golpes dele
        for (Ataque ataque : ataques) {
            ataque.ajustarNivel(nivel);
        }
    }

    public Ataque sortearAtaque() {
        return ataques[SORTEIO.nextInt(ataques.length)];
    }

    public Ataque sortearAtaque(boolean permitirCura) {
        if (permitirCura) {
            return sortearAtaque();
        }

        int quantidadeSemCura = 0;
        //Conta só os golpes que causam dano quando a cura não pode ser usada
        for (Ataque ataque : ataques) {
            if (!ataque.isCura()) {
                quantidadeSemCura++;
            }
        }

        if (quantidadeSemCura == 0) {
            return sortearAtaque();
        }

        int escolhido = SORTEIO.nextInt(quantidadeSemCura);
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

    public boolean deveDefender() {
        if (estaDefendendo()) {
            return false;
        }

        int chance = 20;
        if (getVida() * 2 <= getVidaMaxima()) {
            //Com metade da vida a chance de defender fica maior
            chance = 35;
        }
        return SORTEIO.nextInt(100) < chance;
    }

    @Override
    public boolean fugir() {
        return false;
    }
}
