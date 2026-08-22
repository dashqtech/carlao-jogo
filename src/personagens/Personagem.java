package personagens;

/**
 * Classe base para qualquer personagem que participa de uma batalha
 * (Jogador, Professor, Boss). Guarda os atributos em comum (vida,
 * ataque, defesa) e os métodos que todo personagem tem: atacar,
 * defender e receber dano.
 *
 * O método fugir() é abstrato porque cada tipo de personagem decide
 * de um jeito diferente se consegue fugir ou não (isso é polimorfismo).
 */
public abstract class Personagem {

    private final String nome;
    private int vida;
    private final int vidaMaxima;
    private final int ataque;
    private final int defesa;
    private boolean defendendo;

    public Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O personagem precisa ter um nome.");
        }
        if (vidaMaxima <= 0) {
            throw new IllegalArgumentException("A vida máxima precisa ser positiva.");
        }
        if (ataque < 0 || defesa < 0) {
            throw new IllegalArgumentException("Ataque e defesa não podem ser negativos.");
        }

        this.nome = nome;
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
        this.ataque = ataque;
        this.defesa = defesa;
        this.defendendo = false;
    }

    public String getNome() {
        return nome;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefesa() {
        // Enquanto está defendendo, a defesa vale o dobro.
        if (defendendo) {
            return defesa * 2;
        }
        return defesa;
    }

    public boolean estaDefendendo() {
        return defendendo;
    }

    public boolean estaVivo() {
        if (vida > 0) {
            return true;
        }
        return false;
    }

    /**
     * Ataca outro personagem. O dano é o próprio ataque menos a defesa
     * de quem está apanhando (nunca menos que 1).
     */
    public void atacar(Personagem alvo) {
        int dano = ataque - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }

    /**
     * Ação "Defender": até o próximo golpe recebido, a defesa fica
     * dobrada (ver getDefesa()).
     */
    public void defender() {
        defendendo = true;
    }

    /**
     * Cada personagem decide como tenta fugir da batalha.
     * Jogador e Professor implementam isso de um jeito diferente.
     */
    public abstract boolean fugir();

    public void receberDano(int dano) {
        if (dano < 0) {
            throw new IllegalArgumentException("O dano não pode ser negativo.");
        }
        vida = vida - dano;
        if (vida < 0) {
            vida = 0;
        }
        // depois de apanhar, o bônus de defender() acaba
        defendendo = false;
    }

    /** Restaura o personagem para uma nova partida. */
    public void restaurarVida() {
        vida = vidaMaxima;
        defendendo = false;
    }
}
