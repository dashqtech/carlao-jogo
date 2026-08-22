package mapa;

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

/**
 * Tela provisória do mapa. O botão representa uma futura colisão com professor.
 */
public class TelaMapa extends JPanel {

    public TelaMapa(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        JLabel titulo = new JLabel("Mapa — esqueleto do módulo do Rossi",
                SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
        add(titulo, BorderLayout.NORTH);

        JLabel instrucao = new JLabel(
                "Substituir este painel pelo mapa, movimentação e colisões.",
                SwingConstants.CENTER);
        add(instrucao, BorderLayout.CENTER);

        JButton encontro = new JButton("Simular encontro com professor");
        encontro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.iniciarBatalha();
            }
        });
        add(encontro, BorderLayout.SOUTH);
    }
}
