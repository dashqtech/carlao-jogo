package nucleo;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

//Mostra derrota, vitória ou a conclusão do jogo
public class TelaFinal extends Tema.PainelGradiente {

    private static final String CAMINHO_FUNDO_DERROTA = "assets/images/tela_derrota_sala.png";
    private static final String CAMINHO_FUNDO_VITORIA = "assets/images/tela_vitoria_campus.png";
    private static final String CAMINHO_FUNDO_CONCLUSAO =
            "assets/images/tela_conclusao_graduacao.png";
    private static final Color VERMELHO_DERROTA = new Color(224, 54, 62);
    private static final Color VERDE_VITORIA = new Color(76, 218, 123);
    private static final Color DOURADO_PIXEL = new Color(245, 179, 69);

    private final BufferedImage fundoDerrota;
    private final BufferedImage fundoVitoria;
    private final BufferedImage fundoConclusao;
    private final JLabel mensagem;
    private final JLabel detalhe;
    private final JLabel categoria;
    private final BotaoResultado continuar;
    private final BotaoResultado voltarAoMenu;
    private final SimboloResultado simbolo;
    private final CartaoResultado cartao;
    private final Timer animacaoConclusao;
    private boolean venceu;
    private boolean fundoDerrotaAtivo;
    private boolean fundoVitoriaAtivo;
    private boolean fundoConclusaoAtivo;
    private double faseConclusao;

    public TelaFinal(JanelaDoJogo janela) {
        super(new Color(12, 46, 35), new Color(13, 24, 35));
        fundoDerrota = carregarFundoDerrota();
        fundoVitoria = carregarFundoVitoria();
        fundoConclusao = carregarFundoConclusao();
        setLayout(new GridBagLayout());
        animacaoConclusao =
                new Timer(
                        40,
                        evento -> {
                            if (fundoConclusaoAtivo) {
                                faseConclusao += 0.04;
                                repaint();
                            }
                        });
        animacaoConclusao.setCoalesce(true);

        cartao = new CartaoResultado();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBorder(BorderFactory.createEmptyBorder(30, 52, 38, 52));
        cartao.setPreferredSize(new Dimension(760, 470));

        categoria = criarEtiqueta("RESULTADO DA BATALHA", 13, Tema.TEXTO_SECUNDARIO);
        categoria.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(categoria);
        cartao.add(Box.createVerticalStrut(15));

        simbolo = new SimboloResultado();
        simbolo.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(simbolo);
        cartao.add(Box.createVerticalStrut(12));

        mensagem = criarEtiqueta("FIM DE JOGO", 52, Tema.TEXTO);
        mensagem.setPreferredSize(new Dimension(650, 72));
        mensagem.setMaximumSize(new Dimension(650, 72));
        mensagem.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(mensagem);
        cartao.add(Box.createVerticalStrut(14));

        detalhe = criarEtiqueta("", 16, Tema.TEXTO_SECUNDARIO);
        detalhe.setPreferredSize(new Dimension(650, 68));
        detalhe.setMaximumSize(new Dimension(650, 68));
        detalhe.setVerticalAlignment(SwingConstants.CENTER);
        detalhe.setAlignmentX(CENTER_ALIGNMENT);
        cartao.add(detalhe);
        cartao.add(Box.createVerticalStrut(22));

        continuar = new BotaoResultado("CONTINUAR", new Color(37, 174, 117));
        configurarTamanho(continuar, 380, 52);
        continuar.addActionListener(
                evento -> {
                    animacaoConclusao.stop();
                    janela.continuarDepoisDoResultado(venceu);
                });
        cartao.add(continuar);
        cartao.add(Box.createVerticalStrut(12));

        voltarAoMenu = new BotaoResultado("VOLTAR AO MENU", new Color(55, 61, 82));
        configurarTamanho(voltarAoMenu, 380, 48);
        voltarAoMenu.addActionListener(
                evento -> {
                    animacaoConclusao.stop();
                    janela.voltarAoMenu();
                });
        cartao.add(voltarAoMenu);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        add(cartao, gbc);
    }

    public void mostrarResultado(boolean venceu, String nomeJogador) {
        mostrarResultado(venceu, nomeJogador, null);
    }

    public void mostrarResultado(boolean venceu, String nomeJogador, String detalhePersonalizado) {
        //Escolhe os textos e as cores de acordo com o resultado
        if (!venceu) {
            mostrarDerrota(null);
            return;
        }

        prepararTela(false);
        this.venceu = true;
        categoria.setText("RESULTADO DA BATALHA");
        setCores(new Color(10, 73, 54), new Color(12, 25, 38));
        mensagem.setText("APROVADO!");
        mensagem.setForeground(new Color(94, 224, 157));
        detalhe.setText(
                detalhePersonalizado == null
                        ? "Parabéns, " + nomeJogador + ". O professor foi derrotado!"
                        : detalhePersonalizado);
        continuar.setText("CONTINUAR EXPLORANDO");
        continuar.setCorBase(new Color(37, 174, 117));
    }

    public void mostrarDerrota(String nomeProfessor) {
        prepararTela(true);
        venceu = false;
        categoria.setText(
                nomeProfessor == null
                        ? "FIM DA BATALHA"
                        : "DERROTADO POR " + nomeProfessor.toUpperCase());
        mensagem.setText("DERROTA");
        mensagem.setForeground(VERMELHO_DERROTA);
        detalhe.setForeground(new Color(255, 219, 220));
        detalhe.setText(fraseDoProfessor(nomeProfessor));
        continuar.setText("TENTAR NOVAMENTE");
        continuar.setCorBase(new Color(164, 42, 49));
    }

    public void mostrarVitoria(String nomeProfessor, String nomeAtaque, int pontosGanhos) {
        prepararTela(false);
        venceu = true;
        categoria.setText(
                nomeAtaque == null
                        ? "BATALHA CONCLUÍDA"
                        : "NOVO GOLPE: " + nomeAtaque.toUpperCase());
        mensagem.setText("VITÓRIA");
        mensagem.setForeground(VERDE_VITORIA);
        detalhe.setForeground(new Color(220, 255, 226));
        String textoPontos = pontosGanhos == 1 ? "1 ponto" : pontosGanhos + " pontos";
        detalhe.setText(
                "<html><div style='text-align:center'>Carlão venceu "
                        + nomeProfessor
                        + " e continua seu caminho até a graduação.<br>Recompensa: +"
                        + textoPontos
                        + " de melhoria.</div></html>");
        continuar.setText("CONTINUAR CAMINHO");
        continuar.setCorBase(new Color(31, 139, 77));
    }

    public void mostrarVitoriaFinal(String nomeJogador, int totalProfessores) {
        //Usa uma tela diferente quando todos os professores foram vencidos
        prepararTela(false);
        fundoVitoriaAtivo = false;
        fundoConclusaoAtivo = true;
        cartao.setConclusao(true);
        venceu = true;
        categoria.setText("JORNADA CONCLUÍDA");
        mensagem.setFont(new Font("Monospaced", Font.BOLD, 44));
        mensagem.setText(nomeJogador + " está graduado!");
        mensagem.setForeground(new Color(255, 215, 77));
        detalhe.setFont(new Font("Monospaced", Font.BOLD, 22));
        detalhe.setForeground(new Color(241, 255, 224));
        detalhe.setText("Seu sonho foi realizado, menino!");
        continuar.setText("VOLTAR AO MAPA");
        continuar.setCorBase(new Color(185, 125, 27));
        voltarAoMenu.setCorBase(new Color(30, 91, 76));
        faseConclusao = 0;
        animacaoConclusao.start();
        repaint();
    }

    private void prepararTela(boolean derrota) {
        animacaoConclusao.stop();
        fundoDerrotaAtivo = derrota;
        fundoVitoriaAtivo = !derrota;
        fundoConclusaoAtivo = false;
        simbolo.setVitoria(!derrota);
        cartao.setDerrota(derrota);
        cartao.setConclusao(false);
        mensagem.setFont(new Font("Monospaced", Font.BOLD, 52));
        detalhe.setFont(new Font("Monospaced", Font.BOLD, 16));
        categoria.setForeground(derrota ? new Color(224, 174, 178) : Tema.TEXTO_SECUNDARIO);
        detalhe.setForeground(derrota ? new Color(255, 219, 220) : Tema.TEXTO_SECUNDARIO);
        voltarAoMenu.setCorBase(derrota ? new Color(73, 37, 47) : new Color(55, 61, 82));
        repaint();
    }

    private String fraseDoProfessor(String nomeProfessor) {
        if (nomeProfessor == null) {
            return "\"Carlão foi reprovado e terá que tentar novamente.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Perea")) {
            return "\"Carlão não projetou o computador corretamente.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Andrea")) {
            return "\"Carlão não conseguiu passar do FOR da Andrea.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Paiola")) {
            return "\"Carlão não entregou o jogo do Paiola a tempo.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Papa")) {
            return "\"Carlão faltou mais que o Papa e foi reprovado.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Clayton")) {
            return "\"Carlão perdeu para Thevenin e Norton.\"";
        }
        if (nomeProfessor.equalsIgnoreCase("Herculão")) {
            return "\"Se Carlão não for, então Carlão reprova!\"";
        }
        return "\"Carlão foi reprovado por " + nomeProfessor + ".\"";
    }

    private BufferedImage carregarFundoDerrota() {
        try {
            return ImageIO.read(new File(CAMINHO_FUNDO_DERROTA));
        } catch (IOException excecao) {
            System.err.println(
                    "Não foi possível carregar o fundo de derrota: " + CAMINHO_FUNDO_DERROTA);
            return null;
        }
    }

    private BufferedImage carregarFundoVitoria() {
        try {
            return ImageIO.read(new File(CAMINHO_FUNDO_VITORIA));
        } catch (IOException excecao) {
            System.err.println(
                    "Não foi possível carregar o fundo de vitória: " + CAMINHO_FUNDO_VITORIA);
            return null;
        }
    }

    private BufferedImage carregarFundoConclusao() {
        try {
            return ImageIO.read(new File(CAMINHO_FUNDO_CONCLUSAO));
        } catch (IOException excecao) {
            System.err.println(
                    "Não foi possível carregar o fundo de conclusão: " + CAMINHO_FUNDO_CONCLUSAO);
            return null;
        }
    }

    @Override
    public void removeNotify() {
        if (animacaoConclusao != null) {
            animacaoConclusao.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        BufferedImage fundoAtivo;
        if (fundoConclusaoAtivo) {
            fundoAtivo = fundoConclusao;
        } else if (fundoDerrotaAtivo) {
            fundoAtivo = fundoDerrota;
        } else {
            fundoAtivo = fundoVitoria;
        }
        if ((!fundoDerrotaAtivo && !fundoVitoriaAtivo && !fundoConclusaoAtivo)
                || fundoAtivo == null) {
            super.paintComponent(grafico);
            return;
        }

        Graphics2D g2 = (Graphics2D) grafico.create();
        int margemAnimacao = fundoConclusaoAtivo ? 16 : 0;
        double escala =
                Math.max(
                        (getWidth() + margemAnimacao) / (double) fundoAtivo.getWidth(),
                        (getHeight() + margemAnimacao) / (double) fundoAtivo.getHeight());
        int largura = (int) Math.ceil(fundoAtivo.getWidth() * escala);
        int altura = (int) Math.ceil(fundoAtivo.getHeight() * escala);
        int x = (getWidth() - largura) / 2;
        int y = (getHeight() - altura) / 2;
        if (fundoConclusaoAtivo) {
            x += (int) Math.round(Math.sin(faseConclusao * 0.35) * 4);
            y += (int) Math.round(Math.cos(faseConclusao * 0.28) * 3);
        }
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(fundoAtivo, x, y, largura, altura, null);
        Color corSuperior;
        Color corInferior;
        if (fundoConclusaoAtivo) {
            corSuperior = new Color(16, 47, 70, 18);
            corInferior = new Color(14, 45, 35, 85);
        } else if (fundoDerrotaAtivo) {
            corSuperior = new Color(12, 3, 12, 45);
            corInferior = new Color(8, 2, 8, 155);
        } else {
            corSuperior = new Color(3, 18, 13, 35);
            corInferior = new Color(3, 18, 12, 130);
        }
        g2.setPaint(new GradientPaint(0, 0, corSuperior, 0, getHeight(), corInferior));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (fundoConclusaoAtivo) {
            desenharCelebracao(g2);
        }
        g2.dispose();
    }

    private void desenharCelebracao(Graphics2D g2) {
        float pulso = (float) (0.035 + (Math.sin(faseConclusao) + 1) * 0.018);
        g2.setColor(new Color(255, 244, 166, Math.min(255, Math.round(pulso * 255))));
        int tamanhoLuz = Math.max(getWidth(), getHeight());
        g2.fillOval(-tamanhoLuz / 3, -tamanhoLuz / 2, tamanhoLuz, tamanhoLuz);

        Color[] cores = {
            new Color(255, 205, 55, 210),
            new Color(71, 218, 135, 210),
            new Color(57, 177, 235, 210),
            new Color(244, 103, 91, 210),
            new Color(245, 245, 183, 210)
        };
        int largura = Math.max(1, getWidth());
        int altura = Math.max(1, getHeight());
        for (int i = 0; i < 34; i++) {
            int x = (int) ((i * 137 + faseConclusao * (12 + i % 5)) % largura);
            int y = (int) ((i * 83 + faseConclusao * (24 + i % 4)) % altura);
            int tamanho = 4 + (i % 3) * 2;
            g2.setColor(cores[i % cores.length]);
            if (i % 2 == 0) {
                g2.fillRect(x, y, tamanho, tamanho / 2 + 2);
            } else {
                g2.fillRect(x, y, tamanho / 2 + 2, tamanho);
            }
        }
    }

    private JLabel criarEtiqueta(String texto, int tamanho, Color cor) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("Monospaced", Font.BOLD, tamanho));
        etiqueta.setForeground(cor);
        return etiqueta;
    }

    private void configurarTamanho(BotaoResultado botao, int largura, int altura) {
        Dimension tamanho = new Dimension(largura, altura);
        botao.setMinimumSize(tamanho);
        botao.setPreferredSize(tamanho);
        botao.setMaximumSize(tamanho);
        botao.setAlignmentX(CENTER_ALIGNMENT);
    }

    private static Polygon criarFormaPixel(int x, int y, int largura, int altura, int corte) {
        return new Polygon(
                new int[] {
                    x + corte,
                    x + largura - corte,
                    x + largura,
                    x + largura,
                    x + largura - corte,
                    x + corte,
                    x,
                    x
                },
                new int[] {
                    y,
                    y,
                    y + corte,
                    y + altura - corte,
                    y + altura,
                    y + altura,
                    y + altura - corte,
                    y + corte
                },
                8);
    }

    private static class CartaoResultado extends JPanel {

        private boolean derrota;
        private boolean conclusao;

        CartaoResultado() {
            setOpaque(false);
        }

        void setDerrota(boolean derrota) {
            this.derrota = derrota;
            repaint();
        }

        void setConclusao(boolean conclusao) {
            this.conclusao = conclusao;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            if (derrota) {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setColor(new Color(0, 0, 0, 145));
                g2.fill(criarFormaPixel(8, 10, getWidth() - 16, getHeight() - 16, 14));
                g2.setColor(new Color(92, 24, 34, 230));
                g2.fill(criarFormaPixel(3, 3, getWidth() - 12, getHeight() - 14, 14));
                g2.setColor(new Color(12, 10, 18, 225));
                g2.fill(criarFormaPixel(7, 7, getWidth() - 20, getHeight() - 22, 10));
                g2.setColor(new Color(224, 54, 62, 100));
                g2.fillRect(22, 11, getWidth() - 52, 2);
            } else if (conclusao) {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setColor(new Color(0, 0, 0, 115));
                g2.fill(criarFormaPixel(8, 10, getWidth() - 16, getHeight() - 16, 14));
                g2.setColor(new Color(221, 164, 39, 235));
                g2.fill(criarFormaPixel(3, 3, getWidth() - 12, getHeight() - 14, 14));
                g2.setColor(new Color(11, 55, 48, 205));
                g2.fill(criarFormaPixel(7, 7, getWidth() - 20, getHeight() - 22, 10));
                g2.setColor(new Color(255, 237, 143, 150));
                g2.fillRect(22, 11, getWidth() - 52, 2);
            } else {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setColor(new Color(0, 0, 0, 135));
                g2.fill(criarFormaPixel(8, 10, getWidth() - 16, getHeight() - 16, 14));
                g2.setColor(new Color(42, 128, 76, 230));
                g2.fill(criarFormaPixel(3, 3, getWidth() - 12, getHeight() - 14, 14));
                g2.setColor(new Color(7, 29, 23, 220));
                g2.fill(criarFormaPixel(7, 7, getWidth() - 20, getHeight() - 22, 10));
                g2.setColor(new Color(119, 238, 151, 120));
                g2.fillRect(22, 11, getWidth() - 52, 2);
            }
            g2.dispose();
            super.paintComponent(grafico);
        }
    }

    private static class BotaoResultado extends JButton {

        private Color corBase;
        private boolean mouseSobre;

        BotaoResultado(String texto, Color corBase) {
            super(texto);
            this.corBase = corBase;
            setFont(new Font("Monospaced", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(
                    new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent evento) {
                            mouseSobre = true;
                            repaint();
                        }

                        @Override
                        public void mouseExited(MouseEvent evento) {
                            mouseSobre = false;
                            repaint();
                        }
                    });
        }

        void setCorBase(Color corBase) {
            this.corBase = corBase;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int deslocamento = getModel().isPressed() ? 3 : 0;
            int altura = getHeight() - 6;
            Color cor = mouseSobre ? clarear(corBase, 20) : corBase;

            g2.setColor(new Color(10, 7, 12, 200));
            g2.fill(criarFormaPixel(0, 5, getWidth(), altura, 7));
            g2.translate(0, deslocamento);
            g2.setColor(new Color(42, 20, 27));
            g2.fill(criarFormaPixel(0, 0, getWidth(), altura, 7));
            g2.setColor(DOURADO_PIXEL);
            g2.fill(criarFormaPixel(3, 3, getWidth() - 6, altura - 6, 5));
            g2.setColor(cor);
            g2.fill(criarFormaPixel(6, 6, getWidth() - 12, altura - 12, 3));

            g2.setFont(getFont());
            int x = (getWidth() - g2.getFontMetrics().stringWidth(getText())) / 2;
            int y =
                    (altura - g2.getFontMetrics().getHeight()) / 2
                            + g2.getFontMetrics().getAscent();
            g2.setColor(new Color(20, 10, 14, 210));
            g2.drawString(getText(), x + 2, y + 2);
            g2.setColor(getForeground());
            g2.drawString(getText(), x, y);
            g2.dispose();
        }

        private Color clarear(Color cor, int valor) {
            return new Color(
                    Math.min(255, cor.getRed() + valor),
                    Math.min(255, cor.getGreen() + valor),
                    Math.min(255, cor.getBlue() + valor));
        }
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
            if (vitoria) {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setColor(new Color(20, 91, 55, 225));
                g2.fill(criarFormaPixel(3, 3, 66, 66, 10));
                g2.setColor(VERDE_VITORIA);
                for (int i = 0; i < 4; i++) {
                    g2.fillRect(16 + i * 5, 35 + i * 4, 7, 7);
                }
                for (int i = 0; i < 6; i++) {
                    g2.fillRect(32 + i * 4, 47 - i * 5, 7, 7);
                }
            } else {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setColor(new Color(75, 19, 29, 220));
                g2.fill(criarFormaPixel(3, 3, 66, 66, 10));
                g2.setColor(VERMELHO_DERROTA);
                for (int i = 0; i < 8; i++) {
                    g2.fillRect(16 + i * 5, 16 + i * 5, 7, 7);
                    g2.fillRect(51 - i * 5, 16 + i * 5, 7, 7);
                }
            }
            g2.dispose();
        }
    }
}
