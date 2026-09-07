package nucleo;

import javax.swing.SwingUtilities;

// Inicia o jogo.
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JanelaDoJogo janela = new JanelaDoJogo();
            janela.setVisible(true);
        });
    }
}
