package batalha;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import personagens.Jogador;
import personagens.Professor;

/**
 * Tela provisória que fixa a entrada e a saída do módulo de batalha. A branch
 * do Silva pode trocar a simulação pela batalha real sem alterar o núcleo.
 */
public final class TelaBatalha extends JPanel {

    private final JLabel confronto = new JLabel("Batalha", SwingConstants.CENTER);
    private final Consumer<ResultadoBatalha> aoTerminar;

    public TelaBatalha(Consumer<ResultadoBatalha> aoTerminar) {
        this.aoTerminar = aoTerminar;

        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
        add(confronto, BorderLayout.CENTER);

        JPanel acoesTemporarias = new JPanel(new GridLayout(1, 3, 8, 8));
        acoesTemporarias.add(criarBotao("Simular vitória", ResultadoBatalha.VITORIA));
        acoesTemporarias.add(criarBotao("Simular derrota", ResultadoBatalha.DERROTA));
        acoesTemporarias.add(criarBotao("Fugir", ResultadoBatalha.FUGA));
        add(acoesTemporarias, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        confronto.setText(jogador.getNome() + " vs. " + professor.getNome());
    }

    private JButton criarBotao(String texto, ResultadoBatalha resultado) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> aoTerminar.accept(resultado));
        return botao;
    }
}
