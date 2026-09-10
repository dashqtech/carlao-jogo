package nucleo;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

//Monta o menu que aparece quando o jogo abre
public class TelaInicial extends JPanel {

    private static final String CAMINHO_FUNDO = "assets/images/tela_inicial_portaria.png";

    private final BufferedImage imagemFundo;
    private final Timer animacao;
    private final TituloAnimado titulo;
    private double faseAnimacao;

    public TelaInicial(JanelaDoJogo janela) {
        imagemFundo = carregarImagemFundo();
        titulo = new TituloAnimado();

        setLayout(new GridBagLayout());
        setOpaque(true);
        setDoubleBuffered(true);

        montarInterface(janela);

        animacao =
                new Timer(
                        40,
                        evento -> {
                            faseAnimacao += 0.045;
                            titulo.setFase(faseAnimacao);
                            repaint();
                        });
        animacao.setCoalesce(true);
    }

    private void montarInterface(JanelaDoJogo janela) {
        //Organiza o título e os botões por cima da imagem de fundo
        titulo.setPreferredSize(new Dimension(760, 155));

        GridBagConstraints gbcTitulo = new GridBagConstraints();
        gbcTitulo.gridx = 0;
        gbcTitulo.gridy = 0;
        gbcTitulo.weightx = 1;
        gbcTitulo.weighty = 0.38;
        gbcTitulo.fill = GridBagConstraints.HORIZONTAL;
        gbcTitulo.anchor = GridBagConstraints.SOUTH;
        gbcTitulo.insets = new Insets(20, 28, 0, 28);
        add(titulo, gbcTitulo);

        JPanel painelBotoes = criarPainelBotoes(janela);
        GridBagConstraints gbcBotoes = new GridBagConstraints();
        gbcBotoes.gridx = 0;
        gbcBotoes.gridy = 1;
        gbcBotoes.weightx = 1;
        gbcBotoes.weighty = 0.62;
        gbcBotoes.anchor = GridBagConstraints.NORTH;
        gbcBotoes.insets = new Insets(12, 20, 28, 20);
        add(painelBotoes, gbcBotoes);
    }

    private JPanel criarPainelBotoes(JanelaDoJogo janela) {
        JPanel painel = new JPanel();
        painel.setOpaque(false);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        BotaoPixel iniciar = new BotaoPixel("JOGAR");
        configurarTamanho(iniciar, 300, 58);
        iniciar.addActionListener(evento -> janela.iniciarJogo());
        painel.add(iniciar);
        painel.add(Box.createVerticalStrut(14));

        BotaoPixel sair = new BotaoPixel("SAIR");
        configurarTamanho(sair, 300, 58);
        sair.addActionListener(evento -> System.exit(0));
        painel.add(sair);

        return painel;
    }

    private BufferedImage carregarImagemFundo() {
        try {
            return ImageIO.read(new File(CAMINHO_FUNDO));
        } catch (IOException excecao) {
            System.err.println(
                    "Não foi possível carregar o fundo da tela inicial: " + CAMINHO_FUNDO);
            return null;
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (animacao != null) {
            animacao.start();
        }
    }

    @Override
    public void removeNotify() {
        if (animacao != null) {
            animacao.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        super.paintComponent(grafico);
        Graphics2D g2 = (Graphics2D) grafico.create();

        if (imagemFundo == null) {
            g2.setPaint(
                    new GradientPaint(
                            0, 0, new Color(28, 55, 91), 0, getHeight(), new Color(18, 25, 38)));
            g2.fillRect(0, 0, getWidth(), getHeight());
        } else {
            desenharFundo(g2, imagemFundo);
        }

        desenharAtmosfera(g2);
        g2.dispose();
    }

    private void desenharFundo(Graphics2D g2, Image imagem) {
        int margemAnimacao = 14;
        double escala =
                Math.max(
                        (getWidth() + margemAnimacao) / (double) imagem.getWidth(null),
                        (getHeight() + margemAnimacao) / (double) imagem.getHeight(null));
        int largura = (int) Math.ceil(imagem.getWidth(null) * escala);
        int altura = (int) Math.ceil(imagem.getHeight(null) * escala);
        int x = (getWidth() - largura) / 2 + (int) Math.round(Math.sin(faseAnimacao * 0.28) * 4);
        int y = (getHeight() - altura) / 2;

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(imagem, x, y, largura, altura, null);
    }

    private void desenharAtmosfera(Graphics2D g2) {
        int largura = getWidth();
        int altura = getHeight();

        g2.setPaint(
                new GradientPaint(
                        0, 0, new Color(5, 10, 24, 65), 0, altura, new Color(3, 7, 15, 155)));
        g2.fillRect(0, 0, largura, altura);

        float pulso = (float) (0.05 + (Math.sin(faseAnimacao) + 1) * 0.018);
        g2.setComposite(AlphaComposite.SrcOver.derive(pulso));
        g2.setColor(new Color(255, 221, 151));
        int brilho = Math.max(largura, altura) / 2;
        g2.fillOval(largura / 2 - brilho / 2, -brilho / 3, brilho, brilho);

        g2.setComposite(AlphaComposite.SrcOver);
        for (int i = 0; i < 14; i++) {
            int x = (int) ((i * 173 + faseAnimacao * (8 + i % 3)) % Math.max(1, largura));
            int y = (int) (altura * 0.2 + (i * 79) % Math.max(1, (int) (altura * 0.7)));
            int tamanho = 2 + i % 4;
            g2.setColor(new Color(255, 225, 160, 35 + (i % 3) * 12));
            g2.fillRect(x, y, tamanho, tamanho);
        }
    }

    private void configurarTamanho(BotaoPixel botao, int largura, int altura) {
        Dimension tamanho = new Dimension(largura, altura);
        botao.setMinimumSize(tamanho);
        botao.setPreferredSize(tamanho);
        botao.setMaximumSize(tamanho);
        botao.setAlignmentX(CENTER_ALIGNMENT);
    }

    //Botão com cantos cortados para combinar com o estilo do jogo
    private static class BotaoPixel extends JButton {

        private boolean mouseSobre;

        BotaoPixel(String texto) {
            super(texto);
            setFont(new Font("Monospaced", Font.BOLD, 19));
            setForeground(new Color(255, 238, 190));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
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

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int deslocamento = getModel().isPressed() ? 4 : 0;
            int alturaCorpo = getHeight() - 7;

            g2.setColor(new Color(24, 14, 22, 190));
            g2.fill(criarFormaPixel(0, 6, getWidth(), alturaCorpo, 8));

            g2.translate(0, deslocamento);
            g2.setColor(new Color(47, 24, 30));
            g2.fill(criarFormaPixel(0, 0, getWidth(), alturaCorpo, 8));

            g2.setColor(new Color(247, 185, 65));
            g2.fill(criarFormaPixel(4, 4, getWidth() - 8, alturaCorpo - 8, 6));

            Color corSuperior = mouseSobre ? new Color(250, 139, 67) : new Color(233, 118, 55);
            Color corInferior = mouseSobre ? new Color(177, 66, 49) : new Color(143, 48, 42);
            g2.setPaint(new GradientPaint(0, 7, corSuperior, 0, alturaCorpo - 7, corInferior));
            g2.fill(criarFormaPixel(7, 7, getWidth() - 14, alturaCorpo - 14, 4));

            g2.setColor(new Color(255, 220, 126, 120));
            g2.fillRect(13, 9, getWidth() - 26, 2);

            String texto = getText();
            g2.setFont(getFont());
            int xTexto = (getWidth() - g2.getFontMetrics().stringWidth(texto)) / 2;
            int yTexto =
                    (alturaCorpo - g2.getFontMetrics().getHeight()) / 2
                            + g2.getFontMetrics().getAscent();
            g2.setColor(new Color(42, 21, 27, 210));
            g2.drawString(texto, xTexto + 2, yTexto + 2);
            g2.setColor(getForeground());
            g2.drawString(texto, xTexto, yTexto);
            g2.dispose();
        }

        private Polygon criarFormaPixel(int x, int y, int largura, int altura, int corte) {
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
    }

    //Desenha o título mais de uma vez para criar sombra e contorno
    private static class TituloAnimado extends JComponent {

        private static final String TEXTO_TITULO = "CARLÃO";
        private double fase;

        TituloAnimado() {
            setOpaque(false);
        }

        void setFase(double fase) {
            this.fase = fase;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int tamanhoFonte = Math.max(48, Math.min(80, getWidth() / 8));
            Font fonteTitulo = new Font("Georgia", Font.BOLD, tamanhoFonte);
            GlyphVector glifo =
                    fonteTitulo.createGlyphVector(g2.getFontRenderContext(), TEXTO_TITULO);
            Rectangle2D limites = glifo.getVisualBounds();
            float x = (float) ((getWidth() - limites.getWidth()) / 2 - limites.getX());
            float y = (float) (82 + Math.sin(fase) * 4);
            Shape formaTitulo = glifo.getOutline(x, y);
            Shape sombra =
                    AffineTransform.getTranslateInstance(5, 7).createTransformedShape(formaTitulo);

            g2.setColor(new Color(20, 12, 22, 205));
            g2.fill(sombra);
            g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(47, 24, 30));
            g2.draw(formaTitulo);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(247, 185, 65));
            g2.draw(formaTitulo);
            g2.setPaint(
                    new GradientPaint(
                            0,
                            y - tamanhoFonte,
                            new Color(233, 118, 55),
                            0,
                            y,
                            new Color(143, 48, 42)));
            g2.fill(formaTitulo);

            String subtitulo = "A LENDA DO CÂMPUS";
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, tamanhoFonte / 5)));
            int larguraSubtitulo = g2.getFontMetrics().stringWidth(subtitulo);
            int xSubtitulo = (getWidth() - larguraSubtitulo) / 2;
            int ySubtitulo = (int) y + 34;
            g2.setColor(new Color(10, 15, 25, 210));
            g2.drawString(subtitulo, xSubtitulo + 2, ySubtitulo + 2);
            g2.setColor(new Color(255, 226, 156));
            g2.drawString(subtitulo, xSubtitulo, ySubtitulo);
            g2.dispose();
        }
    }
}
