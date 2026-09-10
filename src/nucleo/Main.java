package nucleo;

import javax.swing.SwingUtilities;

//Ponto inicial do programa
public class Main {

    public static void main(String[] args) {
        //O Swing monta a janela na propria fila de eventos
        SwingUtilities.invokeLater(
                () -> {
                    JanelaDoJogo janela = new JanelaDoJogo();
                    janela.setVisible(true);
                });
    }
}
