package telas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nucleo.JanelaDoJogo;

/** Esqueleto da tela inicial, sob responsabilidade do módulo de menus. */
public class TelaInicial extends JPanel {

    public TelaInicial(JanelaDoJogo janela) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JLabel titulo = new JLabel("CARLÃO", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 48f));
        add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 12));

        JButton iniciar = new JButton("Iniciar");
        iniciar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.mostrarMapa();
            }
        });

        JButton sair = new JButton("Sair");
        sair.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                System.exit(0);
            }
        });

        botoes.add(iniciar);
        botoes.add(sair);
        add(botoes, BorderLayout.CENTER);
    }
}
