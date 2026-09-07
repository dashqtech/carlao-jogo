package nucleo;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import batalha.ResultadoBatalha;
import batalha.TelaBatalha;
import mapa.TelaMapa;
import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;

// Janela principal do jogo.
public class JanelaDoJogo extends JFrame {

    private static final String TELA_MENU = "menu";
    private static final String TELA_MAPA = "mapa";
    private static final String TELA_BATALHA = "batalha";
    private static final String TELA_FINAL = "fim";

    private CardLayout layout;
    private JPanel painelPrincipal;
    private Jogador jogador;

    private Professor professorAtual;

    private TelaBatalha telaBatalha;
    private TelaFinal telaFinal;

    public JanelaDoJogo() {
        super("Carlão");
        layout = new CardLayout();
        painelPrincipal = new JPanel(layout);

        professorAtual = BancoDeProfessores.todos()[0];

        configurarJanela();
        registrarTelas();
        mostrarTela(TELA_MENU);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1000, 650));
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);
        setContentPane(painelPrincipal);
    }

    private void registrarTelas() {
        TelaInicial telaInicial = new TelaInicial(this);
        TelaMapa telaMapa = new TelaMapa(this);
        telaBatalha = new TelaBatalha(this);
        telaFinal = new TelaFinal(this);

        painelPrincipal.add(telaInicial, TELA_MENU);
        painelPrincipal.add(telaMapa, TELA_MAPA);
        painelPrincipal.add(telaBatalha, TELA_BATALHA);
        painelPrincipal.add(telaFinal, TELA_FINAL);
    }

    private void mostrarTela(String nome) {
        layout.show(painelPrincipal, nome);
    }

    public void iniciarJogo(String nomeDigitado) {
        String nome = nomeDigitado == null ? "" : nomeDigitado.trim();
        if (nome.isEmpty()) {
            nome = "Aluno";
        }

        jogador = new Jogador(nome, 100, 12, 5);
        professorAtual.restaurarVida();
        mostrarTela(TELA_MAPA);
    }

    public void mostrarMapa() {
        mostrarTela(TELA_MAPA);
    }

    public void iniciarBatalha(String nomeInimigo) {
        if (jogador == null) {
            mostrarTela(TELA_MENU);
            return;
        }

        Professor professorEncontrado = BancoDeProfessores.buscarPorNome(nomeInimigo);
        if (professorEncontrado == null) {
            JOptionPane.showMessageDialog(this,
                    "Professor não encontrado: " + nomeInimigo);
            mostrarTela(TELA_MAPA);
            return;
        }
        professorAtual = professorEncontrado;

        telaBatalha.preparar(jogador, professorAtual);
        mostrarTela(TELA_BATALHA);
    }

    public void finalizarBatalha(ResultadoBatalha resultado) {
        if (resultado == ResultadoBatalha.FUGA) {
            jogador.restaurarVida();
            professorAtual.restaurarVida();
            mostrarTela(TELA_MAPA);
            return;
        }

        boolean venceu = resultado == ResultadoBatalha.VITORIA;
        telaFinal.mostrarResultado(venceu, jogador.getNome());
        mostrarTela(TELA_FINAL);
    }

    public void continuarDepoisDoResultado(boolean venceu) {
        jogador.restaurarVida();
        professorAtual.restaurarVida();

        if (venceu) {
            mostrarTela(TELA_MAPA);
        } else {
            // Se ele for derrotado e for tentar de novo, repassa o nome
            iniciarBatalha(professorAtual.getNome());
        }
    }

    public void voltarAoMenu() {
        if (jogador != null) {
            jogador.reiniciarProgresso();
        }
        jogador = null;
        professorAtual.restaurarVida();
        mostrarTela(TELA_MENU);
    }
}
