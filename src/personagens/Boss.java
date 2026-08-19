package personagens;

/**
 * Professor final do jogo (o boss). Herda tudo do Professor, mas
 * sobrescreve o atacar() pra bater mais forte — este é o exemplo de
 * polimorfismo: Jogador e Professor usam o atacar() de Personagem,
 * o Boss usa a sua própria versão.
 */
public class Boss extends Professor {

    public Boss(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    @Override
    public void atacar(Personagem alvo) {
        // O ataque do boss soma um bônus fixo de dano.
        int dano = getAtaque() + 10 - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        alvo.receberDano(dano);
    }
}
