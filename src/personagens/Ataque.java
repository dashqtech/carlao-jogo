package personagens;

// Ataque usado pelo jogador e pelos professores
public class Ataque {

    private String nome;
    private int dano;
    private int nivel;
    private String caminhoImagem;

    public Ataque(String nome, int dano, String caminhoImagem) {
        this.nome = nome;
        this.dano = dano;
        this.nivel = 1;
        this.caminhoImagem = caminhoImagem;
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
