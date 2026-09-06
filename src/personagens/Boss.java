package personagens;

public class Boss extends Professor {

    public Boss(String nome, int vidaMaxima, int ataque, int defesa, String caminhoImagem, Habilidade[] habilidades) {
        super(nome, vidaMaxima, ataque, defesa, caminhoImagem, habilidades);
    }

    @Override
    public void atacar(Personagem alvo) {
        int dano = getAtaque() + 10 - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }
}