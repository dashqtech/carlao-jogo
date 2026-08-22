package telas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nucleo.JanelaDoJogo;

/** Esqueleto compartilhado das telas de vitória e derrota. */
public class TelaFinal extends JPanel {

    private JLabel mensagem;

    public TelaFinal(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        mensagem = new JLabel("Fim de jogo", SwingConstants.CENTER);
        mensagem.setFont(mensagem.getFont().deriveFont(Font.BOLD, 36f));
        add(mensagem, BorderLayout.CENTER);

        JButton reiniciar = new JButton("Voltar ao menu");
        reiniciar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.reiniciar();
            }
        });
        add(reiniciar, BorderLayout.SOUTH);
    }

    public void mostrarResultado(boolean venceu) {
        mensagem.setText(venceu ? "Vitória!" : "Derrota!");
    }
}
