package personagens;

// Professor mais forte que aparece no final.
public class Boss extends Professor {

    public Boss(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public void atacar(Personagem alvo) {
        // O boss tem 10 pontos a mais de ataque.
        int dano = getAtaque() + 10 - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }
}
