package personagens;

import java.util.Random;

//Tem os dados e as ações que jogador e professores usam na batalha
public abstract class Personagem {

    private static final int CHANCE_BONUS_ATAQUE = 20;
    private static final int PORCENTAGEM_BONUS_ATAQUE = 25;
    private static final int CHANCE_BLOQUEIO_TOTAL = 25;
    private static final Random SORTEIO = new Random();

    private final String nome;
    private int vida;
    private final int vidaMaxima;
    private final int ataque;
    private final int defesa;
    private boolean defendendo;
    private boolean ultimoBloqueioTotal;
    private int ultimaReducaoDefesa;
    private int ultimoDanoBase;
    private int ultimoBonusAtaque;

    public Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
        this.nome = nome;
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
        this.ataque = ataque;
        this.defesa = defesa;
        this.defendendo = false;
        this.ultimoBloqueioTotal = false;
        this.ultimaReducaoDefesa = 0;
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
        //A defesa dobra quando o personagem escolhe se defender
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

    public boolean bloqueouUltimoAtaque() {
        return ultimoBloqueioTotal;
    }

    public int getUltimaReducaoDefesa() {
        return ultimaReducaoDefesa;
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    //Calcula o dano comum e aplica no outro personagem
    public int atacar(Personagem alvo) {
        return aplicarAtaque(calcularDano(alvo), alvo);
    }

    //Usa um dos golpes escolhidos na batalha
    public int atacar(Ataque ataqueEscolhido, Personagem alvo) {
        return aplicarAtaque(calcularDano(ataqueEscolhido, alvo), alvo);
    }

    public int calcularDano(Personagem alvo) {
        int dano = ataque - alvo.getDefesaBase();
        return Math.max(1, dano);
    }

    public int calcularDano(Ataque ataqueEscolhido, Personagem alvo) {
        int dano = ataque + ataqueEscolhido.getDano() - alvo.getDefesaBase();
        return Math.max(1, dano);
    }

    public int getUltimoDanoBase() {
        return ultimoDanoBase;
    }

    public int getUltimoBonusAtaque() {
        return ultimoBonusAtaque;
    }

    public static int getChanceBonusAtaque() {
        return CHANCE_BONUS_ATAQUE;
    }

    public static int getChanceBloqueioTotal() {
        return CHANCE_BLOQUEIO_TOTAL;
    }

    private int aplicarAtaque(int danoBase, Personagem alvo) {
        //O bônus aparece de forma aleatória em alguns ataques
        ultimoDanoBase = danoBase;
        ultimoBonusAtaque = 0;
        if (SORTEIO.nextInt(100) < CHANCE_BONUS_ATAQUE) {
            ultimoBonusAtaque =
                    Math.max(1, (int) Math.ceil(danoBase * PORCENTAGEM_BONUS_ATAQUE / 100.0));
        }
        int danoTotal = ultimoDanoBase + ultimoBonusAtaque;
        return alvo.receberDano(danoTotal);
    }

    //Ativa a defesa até receber o próximo ataque
    public void defender() {
        defendendo = true;
    }

    //Cada tipo de personagem decide se pode fugir
    public abstract boolean fugir();

    public int receberDano(int dano) {
        ultimoBloqueioTotal = false;
        ultimaReducaoDefesa = 0;
        int danoRecebido = Math.max(0, dano);
        if (defendendo && danoRecebido > 0 && SORTEIO.nextInt(100) < CHANCE_BLOQUEIO_TOTAL) {
            //Nesse caso a defesa bloqueia todo o golpe
            defendendo = false;
            ultimoBloqueioTotal = true;
            ultimaReducaoDefesa = danoRecebido;
            return 0;
        }

        if (defendendo && danoRecebido > 0) {
            //Tira a defesa extra do dano antes de mexer na vida
            ultimaReducaoDefesa = Math.min(defesa, danoRecebido - 1);
            danoRecebido -= ultimaReducaoDefesa;
        }

        int vidaAnterior = vida;
        vida = vida - danoRecebido;
        if (vida < 0) {
            vida = 0;
        }
        //A defesa volta ao normal depois do ataque
        defendendo = false;
        return vidaAnterior - vida;
    }

    public void recuperarVida(int quantidade) {
        vida = vida + quantidade;
        if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    //Recupera toda a vida e limpa o estado da defesa
    public void restaurarVida() {
        vida = vidaMaxima;
        defendendo = false;
        ultimoBloqueioTotal = false;
        ultimaReducaoDefesa = 0;
    }
}
