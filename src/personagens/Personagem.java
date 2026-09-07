package personagens;

// Classe base dos personagens usados nas batalhas
public abstract class Personagem {

    private String nome;
    private int vida;
    private int vidaMaxima;
    private int ataque;
    private int defesa;
    private boolean defendendo;

    public Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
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
        // A defesa dobra quando o personagem escolhe se defender
        if (defendendo) {
            return defesa * 2;
        }
        return defesa;
    }

    public int getDefesaBase() {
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

    // Calcula o dano e ataca outro personagem
    public void atacar(Personagem alvo) {
        int dano = ataque - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }

    // Usa um dos ataques escolhidos na batalha
    public void atacar(Ataque ataqueEscolhido, Personagem alvo) {
        int dano = ataque + ataqueEscolhido.getDano() - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }

    // Ativa a defesa até receber o próximo ataque
    public void defender() {
        defendendo = true;
    }

    // Cada tipo de personagem decide se pode fugir
    public abstract boolean fugir();

    public void receberDano(int dano) {
        vida = vida - dano;
        if (vida < 0) {
            vida = 0;
        }
        // A defesa volta ao normal depois do ataque
        defendendo = false;
    }

    public void recuperarVida(int quantidade) {
        vida = vida + quantidade;
        if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    // Recupera toda a vida
    public void restaurarVida() {
        vida = vidaMaxima;
        defendendo = false;
    }
}
