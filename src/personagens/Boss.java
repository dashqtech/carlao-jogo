package personagens;

public class Boss extends Professor {

    // Adicionado o parâmetro String caminhoImagem
    public Boss(String nome, int vidaMaxima, int ataque, int defesa, String caminhoImagem) {
        // Agora o super() recebe a imagem também
        super(nome, vidaMaxima, ataque, defesa, caminhoImagem);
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