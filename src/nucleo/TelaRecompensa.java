package nucleo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import personagens.Ataque;
import personagens.Jogador;
import personagens.Professor;

// Escolha obrigatória de um golpe após a primeira vitória contra um professor.
public class TelaRecompensa extends Tema.PainelGradiente {

    private final JanelaDoJogo janela;
    private final JLabel titulo;
    private final JLabel instrucao;
    private final JPanel painelAtaques;
    private final Tema.Botao confirmar;

    private Jogador jogador;
    private Professor professor;
    private int ataqueSelecionado;

    public TelaRecompensa(JanelaDoJogo janela) {
        super(new Color(48, 35, 90), new Color(12, 25, 38));
        this.janela = janela;
        ataqueSelecionado = -1;
        setLayout(new BorderLayout(24, 24));
        setBorder(BorderFactory.createEmptyBorder(34, 54, 38, 54));

        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 6));
        cabecalho.setOpaque(false);
        titulo = criarLabel("NOVO GOLPE", 34, Font.BOLD, Tema.TEXTO);
        instrucao = criarLabel("Escolha um ataque", 16, Font.PLAIN,
                Tema.TEXTO_SECUNDARIO);
        cabecalho.add(titulo);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);

        Tema.Cartao cartao = new Tema.Cartao();
        cartao.setLayout(new BorderLayout(16, 16));
        cartao.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        painelAtaques = new JPanel(new GridLayout(2, 2, 14, 14));
        painelAtaques.setOpaque(false);
        cartao.add(painelAtaques, BorderLayout.CENTER);

        confirmar = new Tema.Botao("APRENDER GOLPE", new Color(37, 174, 117));
        confirmar.setPreferredSize(new Dimension(260, 54));
        confirmar.addActionListener(evento -> confirmarEscolha());
        cartao.add(confirmar, BorderLayout.SOUTH);
        add(cartao, BorderLayout.CENTER);
    }

    public void preparar(Jogador jogador, Professor professor) {
        this.jogador = jogador;
        this.professor = professor;
        ataqueSelecionado = -1;
        titulo.setText("VITÓRIA CONTRA " + professor.getNome().toUpperCase());
        instrucao.setText(
                "Escolha exatamente um golpe. Ele será aprendido no nível 1.");
        montarAtaques();
    }

    private void montarAtaques() {
        painelAtaques.removeAll();
        ButtonGroup grupo = new ButtonGroup();
        Ataque[] ataques = professor.getAtaques();

        for (int indice = 0; indice < ataques.length; indice++) {
            Ataque ataque = ataques[indice];
            String tipo = ataque.isCura() ? "Cura" : "Dano";
            JRadioButton opcao = new JRadioButton(
                    "<html><b>" + ataque.getNome() + "</b><br>"
                    + tipo + ": " + ataque.getDano() + "</html>");
            opcao.setFont(Tema.fonte(Font.PLAIN, 16));
            opcao.setForeground(Tema.TEXTO);
            opcao.setBackground(new Color(30, 35, 58));
            opcao.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 255, 255, 35)),
                    BorderFactory.createEmptyBorder(18, 20, 18, 20)));
            opcao.setFocusPainted(false);

            final int selecionado = indice;
            opcao.addActionListener(evento -> ataqueSelecionado = selecionado);
            if (jogador.possuiAtaque(ataque.getNome())) {
                opcao.setEnabled(false);
                opcao.setText(opcao.getText().replace(
                        "</html>", "<br><i>Já aprendido</i></html>"));
            }
            grupo.add(opcao);
            painelAtaques.add(opcao);
        }

        painelAtaques.revalidate();
        painelAtaques.repaint();
    }

    private void confirmarEscolha() {
        if (ataqueSelecionado < 0) {
            JOptionPane.showMessageDialog(this,
                    "Escolha um dos golpes do professor para continuar.");
            return;
        }

        Ataque aprendido = jogador.aprenderAtaque(
                professor.getAtaque(ataqueSelecionado));
        if (aprendido == null) {
            JOptionPane.showMessageDialog(this,
                    "Esse golpe já pertence ao Carlão. Escolha outro.");
            return;
        }

        oferecerEquipar(aprendido);
        janela.concluirEscolhaRecompensa(aprendido.getNome());
    }

    private void oferecerEquipar(Ataque aprendido) {
        Ataque[] equipados = jogador.getAtaques();
        String[] opcoes = new String[equipados.length + 1];
        for (int indice = 0; indice < equipados.length; indice++) {
            opcoes[indice] = "Trocar " + equipados[indice].getNome();
        }
        opcoes[equipados.length] = "Guardar para depois";

        int escolha = JOptionPane.showOptionDialog(
                this,
                "Deseja equipar " + aprendido.getNome() + " agora?",
                "Golpe aprendido",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[equipados.length]);

        if (escolha >= 0 && escolha < equipados.length) {
            jogador.equiparAtaque(aprendido, escolha);
        }
    }

    private JLabel criarLabel(String texto, int tamanho, int estilo, Color cor) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(Tema.fonte(estilo, tamanho));
        label.setForeground(cor);
        return label;
    }
}
