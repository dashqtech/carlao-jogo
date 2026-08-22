package mapa;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Tela provisória que fixa o contrato do módulo de mapa: ao detectar uma
 * colisão com professor, deve executar o callback recebido no construtor.
 */
public final class TelaMapa extends JPanel {

    public TelaMapa(Runnable aoEncontrarProfessor) {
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
        encontro.addActionListener(evento -> aoEncontrarProfessor.run());
        add(encontro, BorderLayout.SOUTH);
    }
}
