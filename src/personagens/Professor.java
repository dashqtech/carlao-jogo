package personagens;

// Professor usado como inimigo com lista de habilidades
public class Professor extends Personagem {

    private String caminhoImagem;
    private Habilidade[] habilidades;

    public Professor(String nome, int vidaMaxima, int ataque, int defesa, String caminhoImagem, Habilidade[] habilidades) {
        super(nome, vidaMaxima, ataque, defesa);
        this.caminhoImagem = caminhoImagem;
        this.habilidades = habilidades;
    }

    public String getCaminhoImagem() { return caminhoImagem; }
    public Habilidade[] getHabilidades() { return habilidades; }

    @Override
    public boolean fugir() {
        return false;
    }
}