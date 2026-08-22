package nucleo;

import batalha.ResultadoBatalha;
import batalha.TelaBatalha;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import mapa.TelaMapa;
import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;
import telas.TelaFinal;
import telas.TelaInicial;

/** Janela principal e ponto de integração entre os quatro módulos. */
public class JanelaDoJogo extends JFrame {

    private CardLayout layout;
    private JPanel painelPrincipal;
    private Jogador jogador;
    private Professor professorDeTeste;
    private TelaBatalha telaBatalha;
    private TelaFinal telaFinal;

    public JanelaDoJogo() {
        super("Carlão");
        layout = new CardLayout();
        painelPrincipal = new JPanel(layout);
        jogador = new Jogador("Carlão", 100, 12, 5);
        professorDeTeste = BancoDeProfessores.todos()[0];

        configurarJanela();
        registrarTelas();
        mostrarTela("menu");
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(800, 600));
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
        setContentPane(painelPrincipal);
    }

    private void registrarTelas() {
        TelaInicial telaInicial = new TelaInicial(this);
        TelaMapa telaMapa = new TelaMapa(this);
        telaBatalha = new TelaBatalha(this);
        telaFinal = new TelaFinal(this);

        painelPrincipal.add(telaInicial, "menu");
        painelPrincipal.add(telaMapa, "mapa");
        painelPrincipal.add(telaBatalha, "batalha");
        painelPrincipal.add(telaFinal, "fim");
    }

    private void mostrarTela(String nome) {
        layout.show(painelPrincipal, nome);
    }

    public void mostrarMapa() {
        mostrarTela("mapa");
    }

    public void iniciarBatalha() {
        telaBatalha.preparar(jogador, professorDeTeste);
        mostrarTela("batalha");
    }

    public void finalizarBatalha(ResultadoBatalha resultado) {
        if (resultado == ResultadoBatalha.FUGA) {
            mostrarTela("mapa");
            return;
        }

        telaFinal.mostrarResultado(resultado == ResultadoBatalha.VITORIA);
        mostrarTela("fim");
    }

    public void reiniciar() {
        jogador.restaurarVida();
        professorDeTeste.restaurarVida();
        mostrarTela("menu");
    }
}
