package personagens;

// Professor usado como inimigo.
public class Professor extends Personagem {

    private String caminhoImagem; // NOVO ATRIBUTO

    public Professor(String nome, int vidaMaxima, int ataque, int defesa, String caminhoImagem) {
        super(nome, vidaMaxima, ataque, defesa);
        this.caminhoImagem = caminhoImagem;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    @Override
    public boolean fugir() {
        // O professor não foge da batalha.
        return false;
    }
}