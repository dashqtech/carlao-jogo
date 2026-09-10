package personagens;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

//Guarda o progresso e os golpes do personagem controlado
public class Jogador extends Personagem {

    private static final int QUANTIDADE_ATAQUES_EQUIPADOS = 4;

    private final Ataque[] ataquesEquipados;
    private final List<Ataque> ataquesAprendidos;
    private final Set<String> professoresVencidos;
    private int pontos;

    public Jogador(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
        ataquesEquipados = new Ataque[QUANTIDADE_ATAQUES_EQUIPADOS];
        ataquesAprendidos = new ArrayList<>();
        professoresVencidos = new LinkedHashSet<>();
        configurarAtaquesIniciais();
        this.pontos = 0;
    }

    public Ataque[] getAtaques() {
        return ataquesEquipados.clone();
    }

    public Ataque getAtaque(int indice) {
        return ataquesEquipados[indice];
    }

    public List<Ataque> getAtaquesAprendidos() {
        return Collections.unmodifiableList(ataquesAprendidos);
    }

    public int getPontos() {
        return pontos;
    }

    public void ganharPontos(int quantidade) {
        pontos += quantidade;
    }

    public boolean melhorarAtaque(int indice) {
        if (indice < 0 || indice >= ataquesEquipados.length) {
            return false;
        }

        return melhorar(ataquesEquipados[indice]);
    }

    public boolean melhorarAtaqueAprendido(int indice) {
        if (indice < 0 || indice >= ataquesAprendidos.size()) {
            return false;
        }

        return melhorar(ataquesAprendidos.get(indice));
    }

    private boolean melhorar(Ataque ataque) {
        if (ataque == null) {
            return false;
        }

        int custo = ataque.getCustoProximaMelhoria();
        //Só melhora quando ainda existe nível e o jogador tem pontos
        if (custo <= 0 || pontos < custo) {
            return false;
        }

        if (ataque.melhorar()) {
            pontos -= custo;
            return true;
        }

        return false;
    }

    public boolean removerMelhoriaAtaqueAprendido(int indice) {
        if (indice < 0 || indice >= ataquesAprendidos.size()) {
            return false;
        }

        Ataque ataque = ataquesAprendidos.get(indice);
        int reembolso = ataque.getReembolsoUltimaMelhoria();
        if (ataque.reduzirNivel()) {
            pontos += reembolso;
            return true;
        }
        return false;
    }

    public Ataque aprenderAtaque(Ataque ataqueProfessor) {
        if (ataqueProfessor == null || possuiAtaque(ataqueProfessor.getNome())) {
            return null;
        }

        Ataque aprendido = ataqueProfessor.copiarNoNivelInicial();
        ataquesAprendidos.add(aprendido);
        return aprendido;
    }

    public boolean possuiAtaque(String nomeAtaque) {
        if (nomeAtaque == null) {
            return false;
        }

        for (Ataque ataque : ataquesAprendidos) {
            if (ataque.getNome().equalsIgnoreCase(nomeAtaque.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean equiparAtaque(int indiceAprendido, int espaco) {
        if (indiceAprendido < 0
                || indiceAprendido >= ataquesAprendidos.size()
                || espaco < 0
                || espaco >= ataquesEquipados.length) {
            return false;
        }

        Ataque escolhido = ataquesAprendidos.get(indiceAprendido);
        boolean slotDeCura = espaco == ataquesEquipados.length - 1;
        //O último espaço foi separado apenas para golpes de cura
        if (escolhido.isCura() != slotDeCura) {
            return false;
        }

        int espacoAtual = -1;
        for (int indice = 0; indice < ataquesEquipados.length; indice++) {
            if (ataquesEquipados[indice] == escolhido) {
                espacoAtual = indice;
                break;
            }
        }

        if (espacoAtual == espaco) {
            return true;
        }

        Ataque substituido = ataquesEquipados[espaco];
        ataquesEquipados[espaco] = escolhido;
        if (espacoAtual >= 0) {
            //Se o golpe já estava equipado, troca os dois de lugar
            ataquesEquipados[espacoAtual] = substituido;
        }
        return true;
    }

    public boolean equiparAtaque(Ataque ataque, int espaco) {
        int indice = ataquesAprendidos.indexOf(ataque);
        return equiparAtaque(indice, espaco);
    }

    public boolean registrarVitoria(String nomeProfessor) {
        if (nomeProfessor == null || nomeProfessor.trim().isEmpty()) {
            return false;
        }
        return professoresVencidos.add(normalizar(nomeProfessor));
    }

    public boolean venceuProfessor(String nomeProfessor) {
        return nomeProfessor != null && professoresVencidos.contains(normalizar(nomeProfessor));
    }

    public int getQuantidadeProfessoresVencidos() {
        return professoresVencidos.size();
    }

    public void reiniciarProgresso() {
        pontos = 0;
        restaurarVida();
        professoresVencidos.clear();
        configurarAtaquesIniciais();
    }

    private void configurarAtaquesIniciais() {
        //Os golpes iniciais ficam próximos da força dos professores de nível 1
        ataquesAprendidos.clear();
        adicionarAtaqueInicial(new Ataque("Caju sem Kopo", 5));
        adicionarAtaqueInicial(new Ataque("Costas Curvas", 7));
        adicionarAtaqueInicial(new Ataque("Foguinho", 6));
        adicionarAtaqueInicial(new Ataque("Sucão", 13, true));
    }

    private void adicionarAtaqueInicial(Ataque ataque) {
        ataquesAprendidos.add(ataque);
        ataquesEquipados[ataquesAprendidos.size() - 1] = ataque;
    }

    private String normalizar(String texto) {
        return texto.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean fugir() {
        //Por enquanto a fuga sempre dá certo
        return true;
    }
}
