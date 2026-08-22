package telas;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Esqueleto compartilhado das telas de vitória e derrota. */
public final class TelaFinal extends JPanel {

    private final JLabel mensagem = new JLabel("Fim de jogo", SwingConstants.CENTER);

    public TelaFinal(Runnable aoReiniciar) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        mensagem.setFont(mensagem.getFont().deriveFont(Font.BOLD, 36f));
        add(mensagem, BorderLayout.CENTER);

        JButton reiniciar = new JButton("Voltar ao menu");
        reiniciar.addActionListener(evento -> aoReiniciar.run());
        add(reiniciar, BorderLayout.SOUTH);
    }

    public void mostrarResultado(boolean venceu) {
        mensagem.setText(venceu ? "Vitória!" : "Derrota!");
    }
}
