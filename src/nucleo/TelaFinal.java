package nucleo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Tela mostrada no fim da partida.
public class TelaFinal extends Tema.PainelGradiente {

    private final JLabel mensagem;
    private final JLabel detalhe;
    private final JLabel categoria;
    private final Tema.Botao continuar;
    private final SimboloResultado simbolo;
    private boolean venceu;

    public TelaFinal(JanelaDoJogo janela) {
        super(new Color(12, 46, 35), new Color(13, 24, 35));
        setLayout(new GridBagLayout());

        Tema.Cartao cartao = new Tema.Cartao();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBorder(BorderFactory.createEmptyBorder(35, 48, 40, 48));
        cartao.setPreferredSize(new Dimension(500, 440));

        categoria = criarEtiqueta("RESULTADO DA BATALHA", 11, Font.BOLD, Tema.TEXTO_SECUNDARIO);
        categoria.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(categoria);
        cartao.add(Box.createVerticalStrut(18));

        simbolo = new SimboloResultado();
        simbolo.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(simbolo);
        cartao.add(Box.createVerticalStrut(14));

        mensagem = criarEtiqueta("FIM DE JOGO", 36, Font.BOLD, Tema.TEXTO);
        mensagem.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(mensagem);
        cartao.add(Box.createVerticalStrut(8));

        detalhe = criarEtiqueta("", 15, Font.PLAIN, Tema.TEXTO_SECUNDARIO);
        detalhe.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(detalhe);
        cartao.add(Box.createVerticalStrut(28));

        continuar = new Tema.Botao("CONTINUAR", new Color(37, 174, 117));
        configurarTamanho(continuar, 350, 50);
        continuar.addActionListener(evento -> janela.continuarDepoisDoResultado(venceu));
        cartao.add(continuar);
        cartao.add(Box.createVerticalStrut(10));

        Tema.Botao voltarAoMenu = new Tema.Botao("VOLTAR AO MENU", new Color(55, 61, 82));
        configurarTamanho(voltarAoMenu, 350, 46);
        voltarAoMenu.addActionListener(evento -> janela.voltarAoMenu());
        cartao.add(voltarAoMenu);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        add(cartao, gbc);
    }

    public void mostrarResultado(boolean venceu, String nomeJogador) {
        mostrarResultado(venceu, nomeJogador, null);
    }

    public void mostrarResultado(
            boolean venceu, String nomeJogador, String detalhePersonalizado) {
        this.venceu = venceu;
        simbolo.setVitoria(venceu);
        categoria.setText("RESULTADO DA BATALHA");

        if (venceu) {
            setCores(new Color(10, 73, 54), new Color(12, 25, 38));
            mensagem.setText("APROVADO!");
            detalhe.setText(detalhePersonalizado == null
                    ? "Parabéns, " + nomeJogador + ". O professor foi derrotado!"
                    : detalhePersonalizado);
            continuar.setText("CONTINUAR EXPLORANDO");
            continuar.setCorBase(new Color(37, 174, 117));
        } else {
            setCores(new Color(91, 29, 48), new Color(29, 18, 37));
            mensagem.setText("REPROVADO...");
            detalhe.setText(detalhePersonalizado == null
                    ? "Calma, " + nomeJogador
                            + ". Toda recuperação merece uma tentativa."
                    : detalhePersonalizado);
            continuar.setText("TENTAR NOVAMENTE");
            continuar.setCorBase(new Color(221, 72, 101));
        }
    }

    public void mostrarVitoriaFinal(String nomeJogador, int totalProfessores) {
        venceu = true;
        simbolo.setVitoria(true);
        categoria.setText("JORNADA CONCLUÍDA");
        setCores(new Color(75, 54, 12), new Color(12, 38, 32));
        mensagem.setText("FORMADO!");
        detalhe.setText(nomeJogador + " derrotou todos os "
                + totalProfessores + " professores e venceu o jogo!");
        continuar.setText("CONTINUAR EXPLORANDO");
        continuar.setCorBase(new Color(218, 153, 37));
    }

    private JLabel criarEtiqueta(String texto, int tamanho, int estilo, Color cor) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(Tema.fonte(estilo, tamanho));
        etiqueta.setForeground(cor);
        return etiqueta;
    }

    private void configurarTamanho(Tema.Botao botao, int largura, int altura) {
        Dimension tamanho = new Dimension(largura, altura);
        botao.setMinimumSize(tamanho);
        botao.setPreferredSize(tamanho);
        botao.setMaximumSize(tamanho);
        botao.setAlignmentX(CENTER_ALIGNMENT);
    }

    private static class SimboloResultado extends JPanel {

        private boolean vitoria = true;

        SimboloResultado() {
            setOpaque(false);
            setPreferredSize(new Dimension(72, 72));
            setMaximumSize(new Dimension(72, 72));
        }

        void setVitoria(boolean vitoria) {
            this.vitoria = vitoria;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cor = vitoria ? new Color(37, 174, 117) : new Color(221, 72, 101);
            g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 45));
            g2.fillOval(0, 0, 72, 72);
            g2.setColor(cor);
            g2.setStroke(new java.awt.BasicStroke(
                    5f,
                    java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND
            ));

            if (vitoria) {
                g2.drawLine(20, 37, 31, 48);
                g2.drawLine(31, 48, 53, 24);
            } else {
                g2.drawLine(24, 24, 48, 48);
                g2.drawLine(48, 24, 24, 48);
            }
            g2.dispose();
        }
    }
}
