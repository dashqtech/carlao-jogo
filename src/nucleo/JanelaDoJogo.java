package nucleo;

import batalha.ResultadoBatalha;
import batalha.TelaBatalha;
import java.awt.Dimension;
import javax.swing.JFrame;
import mapa.TelaMapa;
import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;
import telas.TelaFinal;
import telas.TelaInicial;

/** Janela principal e ponto de integração entre os quatro módulos. */
public final class JanelaDoJogo extends JFrame {

    private final GerenciadorDeTelas telas = new GerenciadorDeTelas();
    private final Jogador jogador = new Jogador("Carlão", 100, 12, 5);
    private final Professor professorDeTeste = BancoDeProfessores.todos()[0];
    private final TelaBatalha telaBatalha = new TelaBatalha(this::finalizarBatalha);
    private final TelaFinal telaFinal = new TelaFinal(this::reiniciar);

    public JanelaDoJogo() {
        super("Carlão");
        configurarJanela();
        registrarTelas();
        telas.mostrar(GerenciadorDeTelas.Tela.MENU);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(800, 600));
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
        setContentPane(telas.getContainer());
    }

    private void registrarTelas() {
        telas.registrar(GerenciadorDeTelas.Tela.MENU,
                new TelaInicial(() -> telas.mostrar(GerenciadorDeTelas.Tela.MAPA)));
        telas.registrar(GerenciadorDeTelas.Tela.MAPA,
                new TelaMapa(this::iniciarBatalha));
        telas.registrar(GerenciadorDeTelas.Tela.BATALHA, telaBatalha);
        telas.registrar(GerenciadorDeTelas.Tela.FIM, telaFinal);
    }

    private void iniciarBatalha() {
        telaBatalha.preparar(jogador, professorDeTeste);
        telas.mostrar(GerenciadorDeTelas.Tela.BATALHA);
    }

    private void finalizarBatalha(ResultadoBatalha resultado) {
        if (resultado == ResultadoBatalha.FUGA) {
            telas.mostrar(GerenciadorDeTelas.Tela.MAPA);
            return;
        }

        telaFinal.mostrarResultado(resultado == ResultadoBatalha.VITORIA);
        telas.mostrar(GerenciadorDeTelas.Tela.FIM);
    }

    private void reiniciar() {
        jogador.restaurarVida();
        professorDeTeste.restaurarVida();
        telas.mostrar(GerenciadorDeTelas.Tela.MENU);
    }
}
