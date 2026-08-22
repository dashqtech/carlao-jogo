package telas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Esqueleto da tela inicial, sob responsabilidade do módulo de menus. */
public final class TelaInicial extends JPanel {

    public TelaInicial(Runnable aoIniciar) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JLabel titulo = new JLabel("CARLÃO", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 48f));
        add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel();
        botoes.setLayout(new BoxLayout(botoes, BoxLayout.Y_AXIS));

        JButton iniciar = new JButton("Iniciar");
        iniciar.setAlignmentX(CENTER_ALIGNMENT);
        iniciar.addActionListener(evento -> aoIniciar.run());

        JButton sair = new JButton("Sair");
        sair.setAlignmentX(CENTER_ALIGNMENT);
        sair.addActionListener(evento -> System.exit(0));

        botoes.add(iniciar);
        botoes.add(Box.createVerticalStrut(12));
        botoes.add(sair);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.add(botoes);
        add(centro, BorderLayout.CENTER);
    }
}
