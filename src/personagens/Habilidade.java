package personagens;

public class Habilidade {
    private String nome;
    private int valor;
    private boolean ehCura;

    public Habilidade(String nome, int valor, boolean ehCura) {
        this.nome = nome;
        this.valor = valor;
        this.ehCura = ehCura;
    }

    public String getNome() { return nome; }
    public int getValor() { return valor; }
    public boolean isEhCura() { return ehCura; }
}