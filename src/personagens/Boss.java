package personagens;

// Professor mais forte que aparece no final
public class Boss extends Professor {

    public Boss(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    public Boss(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2) {
        super(nome, vidaMaxima, ataque, defesa, ataque1, ataque2);
    }

    public Boss(String nome, int vidaMaxima, int ataque, int defesa,
            Ataque ataque1, Ataque ataque2, Ataque ataque3, Ataque ataque4) {
        super(nome, vidaMaxima, ataque, defesa,
                ataque1, ataque2, ataque3, ataque4);
    }

    public Boss(String nome, int vidaMaxima, int ataque, int defesa,
            String caminhoImagem, Ataque[] ataques) {
        super(nome, vidaMaxima, ataque, defesa, caminhoImagem, ataques);
    }

    public Boss(String nome, int nivel, int vidaMaxima, int ataque, int defesa,
            String caminhoImagem, Ataque[] ataques) {
        super(nome, nivel, vidaMaxima, ataque, defesa, caminhoImagem, ataques);
    }

    @Override
    public void atacar(Personagem alvo) {
        int dano = getAtaque() + 10 - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }

    @Override
    public void atacar(Ataque ataqueEscolhido, Personagem alvo) {
        int dano = getAtaque() + ataqueEscolhido.getDano() + 10 - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }
}
