package batalha;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nucleo.JanelaDoJogo;
import personagens.Jogador;
import personagens.Professor;

/** Tela provisória que será substituída pela batalha completa. */
public class TelaBatalha extends JPanel {

    private JLabel confronto;

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        confronto = new JLabel("Batalha", SwingConstants.CENTER);
        add(confronto, BorderLayout.CENTER);

        JPanel acoesTemporarias = new JPanel(new GridLayout(1, 3, 8, 8));

        JButton vitoria = new JButton("Simular vitória");
        vitoria.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            }
        });

        JButton derrota = new JButton("Simular derrota");
        derrota.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.finalizarBatalha(ResultadoBatalha.DERROTA);
            }
        });

        JButton fugir = new JButton("Fugir");
        fugir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.finalizarBatalha(ResultadoBatalha.FUGA);
            }
        });

        acoesTemporarias.add(vitoria);
        acoesTemporarias.add(derrota);
        acoesTemporarias.add(fugir);
        add(acoesTemporarias, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        confronto.setText(jogador.getNome() + " vs. " + professor.getNome());
    }
}
