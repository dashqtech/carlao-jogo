package nucleo;

import javax.swing.SwingUtilities;

/** Ponto de entrada do jogo. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JanelaDoJogo janela = new JanelaDoJogo();
            janela.setVisible(true);
        });
    }
}
