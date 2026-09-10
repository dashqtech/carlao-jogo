package nucleo;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

//Cores e painéis que se repetem nas telas do jogo
final class Tema {

    static final Color TEXTO = new Color(245, 247, 255);
    static final Color TEXTO_SECUNDARIO = new Color(180, 188, 211);

    private Tema() {}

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
            //Desenha o fundo em degradê antes dos outros componentes
            Graphics2D g2 = (Graphics2D) grafico.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            java.awt.GradientPaint gradiente =
                    new java.awt.GradientPaint(
                            0, 0, corSuperior, getWidth(), getHeight(), corInferior);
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
}
