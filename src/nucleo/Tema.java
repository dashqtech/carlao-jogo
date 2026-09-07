package nucleo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Componentes visuais compartilhados pelos menus do jogo.
final class Tema {

    static final Color TEXTO = new Color(245, 247, 255);
    static final Color TEXTO_SECUNDARIO = new Color(180, 188, 211);
    static final Color DESTAQUE = new Color(110, 92, 255);
    static final Color DESTAQUE_CLARO = new Color(64, 190, 255);

    private Tema() {
    }

    static Font fonte(int estilo, int tamanho) {
        return new Font("SansSerif", estilo, tamanho);
    }

    static class PainelGradiente extends JPanel {

        private Color corSuperior;
        private Color corInferior;

        PainelGradiente(Color corSuperior, Color corInferior) {
            this.corSuperior = corSuperior;
            this.corInferior = corInferior;
            setOpaque(true);
        }

        void setCores(Color corSuperior, Color corInferior) {
            this.corSuperior = corSuperior;
            this.corInferior = corInferior;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            java.awt.GradientPaint gradiente = new java.awt.GradientPaint(
                    0, 0, corSuperior,
                    getWidth(), getHeight(), corInferior
            );
            g2.setPaint(gradiente);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(255, 255, 255, 10));
            g2.fillOval(-100, -130, 390, 390);
            g2.fillOval(getWidth() - 230, getHeight() - 250, 360, 360);
            g2.setColor(new Color(110, 92, 255, 18));
            g2.fillOval(getWidth() - 180, -110, 300, 300);
            g2.dispose();
        }
    }

    static class Cartao extends JPanel {

        Cartao() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fillRoundRect(7, 9, getWidth() - 14, getHeight() - 14, 34, 34);
            g2.setColor(new Color(22, 26, 45, 232));
            g2.fillRoundRect(3, 3, getWidth() - 14, getHeight() - 14, 34, 34);
            g2.setColor(new Color(255, 255, 255, 24));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(3, 3, getWidth() - 15, getHeight() - 15, 34, 34);
            g2.dispose();
            super.paintComponent(grafico);
        }
    }

    static class CampoTexto extends JTextField {

        CampoTexto(String texto, int colunas) {
            super(texto, colunas);
            setOpaque(false);
            setForeground(TEXTO);
            setCaretColor(TEXTO);
            setSelectionColor(DESTAQUE);
            setFont(fonte(Font.PLAIN, 15));
            setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 12));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(new Color(255, 255, 255, 38));
            g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 16, 16);
            g2.dispose();
            super.paintComponent(grafico);
        }
    }

    static class Botao extends JButton {

        private Color corBase;
        private boolean mouseSobre;
        private boolean pressionado;

        Botao(String texto, Color corBase) {
            super(texto);
            this.corBase = corBase;
            setFont(fonte(Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    mouseSobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    mouseSobre = false;
                    pressionado = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent evento) {
                    pressionado = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent evento) {
                    pressionado = false;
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color corAtual = corBase;
            if (mouseSobre) {
                corAtual = clarear(corBase, 18);
            }
            if (pressionado) {
                corAtual = escurecer(corBase, 18);
            }

            g2.setColor(new Color(0, 0, 0, 35));
            g2.fillRoundRect(0, 4, getWidth(), getHeight() - 4, 16, 16);
            g2.setColor(corAtual);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() - 4, 16, 16));
            g2.dispose();
            super.paintComponent(grafico);
        }

        private Color clarear(Color cor, int valor) {
            return new Color(
                    Math.min(255, cor.getRed() + valor),
                    Math.min(255, cor.getGreen() + valor),
                    Math.min(255, cor.getBlue() + valor)
            );
        }

        private Color escurecer(Color cor, int valor) {
            return new Color(
                    Math.max(0, cor.getRed() - valor),
                    Math.max(0, cor.getGreen() - valor),
                    Math.max(0, cor.getBlue() - valor)
            );
        }
    }
}
