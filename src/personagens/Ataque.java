package personagens;

//Guarda os dados de um golpe usado nas batalhas
public final class Ataque {

    private static final int AUMENTO_POR_NIVEL = 2;

    private final String nome;
    private final int danoInicial;
    private int dano;
    private int nivel;
    private final boolean cura;

    public Ataque(String nome, int dano) {
        this(nome, dano, false);
    }

    public Ataque(String nome, int dano, boolean cura) {
        this.nome = nome;
        this.danoInicial = dano;
        this.dano = dano;
        this.nivel = 1;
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

    public int getAumentoPorNivel() {
        return AUMENTO_POR_NIVEL;
    }

    public boolean isCura() {
        return cura;
    }

    public Ataque copiarNoNivelInicial() {
        return new Ataque(nome, danoInicial, cura);
    }

    public String getCategoriaForca() {
        int categoria = calcularCategoriaForca();
        if (categoria == 1) {
            return "Fraco";
        }
        if (categoria == 2) {
            return "Médio";
        }
        return "Forte";
    }

    public int getCustoProximaMelhoria() {
        if (nivel >= 4) {
            return 0;
        }
        return calcularCustoMelhoria(nivel);
    }

    public int getReembolsoUltimaMelhoria() {
        if (nivel <= 1) {
            return 0;
        }
        return calcularCustoMelhoria(nivel - 1);
    }

    public boolean melhorar() {
        if (nivel >= 4) {
            return false;
        }

        nivel++;
        dano += AUMENTO_POR_NIVEL;
        return true;
    }

    public boolean reduzirNivel() {
        if (nivel <= 1) {
            return false;
        }

        nivel--;
        dano -= AUMENTO_POR_NIVEL;
        return true;
    }

    public void reiniciar() {
        dano = danoInicial;
        nivel = 1;
    }

    public void ajustarNivel(int novoNivel) {
        reiniciar();
        while (nivel < novoNivel && melhorar()) {
            //Repete a melhoria até chegar no nível informado
        }
    }

    //Separa os golpes em fraco, médio ou forte usando o dano inicial
    private int calcularCategoriaForca() {
        if (cura) {
            if (danoInicial <= 16) {
                return 1;
            }
            if (danoInicial <= 18) {
                return 2;
            }
            return 3;
        }

        if (danoInicial <= 8) {
            return 1;
        }
        if (danoInicial <= 11) {
            return 2;
        }
        return 3;
    }

    private int calcularCustoMelhoria(int nivelAntesDaMelhoria) {
        //Golpes mais fortes ficam mais caros nos últimos níveis
        int categoria = calcularCategoriaForca();
        if (categoria == 1) {
            return nivelAntesDaMelhoria < 3 ? 1 : 2;
        }
        if (categoria == 2) {
            return nivelAntesDaMelhoria == 1 ? 1 : 2;
        }
        if (nivelAntesDaMelhoria == 1) {
            return 1;
        }
        return nivelAntesDaMelhoria == 2 ? 2 : 3;
    }
}
