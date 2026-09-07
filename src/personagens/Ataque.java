package personagens;

// Ataque usado pelo jogador e pelos professores
public class Ataque {

    private String nome;
    private int dano;
    private int nivel;
    private String caminhoImagem;
    private boolean cura;

    public Ataque(String nome, int dano, String caminhoImagem) {
        this(nome, dano, caminhoImagem, false);
    }

    public Ataque(String nome, int dano, String caminhoImagem, boolean cura) {
        this.nome = nome;
        this.dano = dano;
        this.nivel = 1;
        this.caminhoImagem = caminhoImagem;
        this.cura = cura;
    }

    public String getNome() {
        return nome;
    }

    public int getDano() {
        return dano;
    }

    public int getNivel() {
        return nivel;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    public boolean isCura() {
        return cura;
    }

    public Ataque copiarNoNivelInicial() {
        int danoInicial = dano - (nivel - 1) * 2;
        return new Ataque(nome, danoInicial, caminhoImagem, cura);
    }

    public boolean melhorar() {
        if (nivel >= 4) {
            return false;
        }

        nivel++;
        dano += 2;
        return true;
    }

    public void reiniciar() {
        dano -= (nivel - 1) * 2;
        nivel = 1;
    }
}
