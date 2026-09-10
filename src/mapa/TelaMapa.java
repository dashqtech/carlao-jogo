package mapa;

import nucleo.JanelaDoJogo;

import personagens.BancoDeProfessores;
import personagens.Jogador;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;

import javax.swing.*;

//Controla o mapa, o movimento do jogador e a câmera
public class TelaMapa extends JPanel implements ActionListener {

    private final JanelaDoJogo janela;
    private final Timer timer;
    private final MapaTiled mapaTiled;
    private double jogadorX;
    private double jogadorY;
    private int cameraX = 0;
    private int cameraY = 0;
    private static final double VELOCIDADE = 4.0 * Math.sqrt(2.0);
    private boolean cima;
    private boolean baixo;
    private boolean direita;
    private boolean esquerda;
    private final PersonagemMapa carlao;
    private static final int CIMA = 0;
    private static final int BAIXO = 1;
    private static final int ESQUERDA = 2;
    private static final int DIREITA = 3;
    private int direcaoAtual = BAIXO;
    private static final int LARGURA_SPRITE = 52;
    private static final int ALTURA_SPRITE = 92;
    private static final int HITBOX_X = 12;
    private static final int HITBOX_Y = 72;
    private static final int HITBOX_LARGURA = 28;
    private static final int HITBOX_ALTURA = 18;
    private boolean mostrarHitboxes = false;
    private Jogador jogadorAtual;
    private JLabel labelProgresso;

    public TelaMapa(JanelaDoJogo janela) {
        this.janela = janela;
        setLayout(new BorderLayout());
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        mapaTiled = new MapaTiled("assets/images/mapa/mapa.tmx");
        if (mapaTiled.temSpawn()) {
            jogadorX = mapaTiled.getSpawnX() - LARGURA_SPRITE / 2;
            jogadorY = mapaTiled.getSpawnY() - 84;
        } else {
            jogadorX = 1700;
            jogadorY = 1500;
        }
        carlao =
                new PersonagemMapa(
                        "assets/images/carlao1sprites.png",
                        (int) Math.round(jogadorX),
                        (int) Math.round(jogadorY));
        carlao.setDirecao(BAIXO);
        montarHud();
        configurarTeclas();
        timer = new Timer(16, this);
    }

    private void montarHud() {
        JPanel painelHud = new JPanel(new BorderLayout(12, 0));
        painelHud.setOpaque(false);
        painelHud.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));

        labelProgresso = new JLabel("Professores vencidos: 0/" + BancoDeProfessores.quantidade());
        labelProgresso.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        labelProgresso.setForeground(Color.WHITE);
        labelProgresso.setBackground(new Color(18, 22, 32, 220));
        labelProgresso.setOpaque(true);
        labelProgresso.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

        JButton habilidades = new JButton("HABILIDADES [TAB]");
        habilidades.setFont(new Font("Monospaced", Font.BOLD, 14));
        habilidades.setForeground(new Color(255, 238, 190));
        habilidades.setBackground(new Color(143, 48, 42));
        habilidades.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(247, 185, 65), 2),
                        BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        habilidades.setFocusPainted(false);
        habilidades.setFocusable(false);
        habilidades.addActionListener(evento -> abrirHabilidades());

        painelHud.add(labelProgresso, BorderLayout.WEST);
        painelHud.add(habilidades, BorderLayout.EAST);
        add(painelHud, BorderLayout.NORTH);
    }

    public void preparar(Jogador jogador) {
        jogadorAtual = jogador;
        labelProgresso.setText(
                "Professores vencidos: "
                        + jogador.getQuantidadeProfessoresVencidos()
                        + "/"
                        + BancoDeProfessores.quantidade());
        limparTeclas();
        if (!timer.isRunning()) {
            timer.start();
        }
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
        repaint();
    }

    public void pausar() {
        limparTeclas();
        timer.stop();
    }

    public void reiniciarPosicao() {
        if (mapaTiled.temSpawn()) {
            jogadorX = mapaTiled.getSpawnX() - LARGURA_SPRITE / 2;
            jogadorY = mapaTiled.getSpawnY() - 84;
        } else {
            jogadorX = 1700;
            jogadorY = 1500;
        }

        direcaoAtual = BAIXO;
        carlao.setDirecao(BAIXO);
        carlao.setPosicao((int) Math.round(jogadorX), (int) Math.round(jogadorY));
        limparTeclas();
        atualizarCamera();
    }

    private void limparTeclas() {
        cima = false;
        baixo = false;
        direita = false;
        esquerda = false;
    }

    private void configurarTeclas() {
        //Separa o momento de apertar e soltar para permitir movimento contínuo
        InputMap input = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap action = getActionMap();

        input.put(KeyStroke.getKeyStroke("pressed W"), "cimaPressionado");
        input.put(KeyStroke.getKeyStroke("released W"), "cimaSolto");
        input.put(KeyStroke.getKeyStroke("pressed S"), "baixoPressionado");
        input.put(KeyStroke.getKeyStroke("released S"), "baixoSolto");
        input.put(KeyStroke.getKeyStroke("pressed D"), "direitaPressionado");
        input.put(KeyStroke.getKeyStroke("released D"), "direitaSolto");
        input.put(KeyStroke.getKeyStroke("pressed A"), "esquerdaPressionado");
        input.put(KeyStroke.getKeyStroke("released A"), "esquerdaSolto");
        input.put(KeyStroke.getKeyStroke("shift pressed W"), "cimaPressionado");
        input.put(KeyStroke.getKeyStroke("shift released W"), "cimaSolto");
        input.put(KeyStroke.getKeyStroke("shift pressed S"), "baixoPressionado");
        input.put(KeyStroke.getKeyStroke("shift released S"), "baixoSolto");
        input.put(KeyStroke.getKeyStroke("shift pressed D"), "direitaPressionado");
        input.put(KeyStroke.getKeyStroke("shift released D"), "direitaSolto");
        input.put(KeyStroke.getKeyStroke("shift pressed A"), "esquerdaPressionado");
        input.put(KeyStroke.getKeyStroke("shift released A"), "esquerdaSolto");
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, 0, false), "interagir");
        input.put(KeyStroke.getKeyStroke("pressed H"), "hitboxes");
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0, false), "habilidades");
        action.put(
                "cimaPressionado",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        cima = true;
                        ;
                    }
                });

        action.put(
                "cimaSolto",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        cima = false;
                    }
                });

        action.put(
                "baixoPressionado",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        baixo = true;
                    }
                });

        action.put(
                "baixoSolto",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        baixo = false;
                    }
                });

        action.put(
                "direitaPressionado",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        direita = true;
                    }
                });

        action.put(
                "direitaSolto",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        direita = false;
                    }
                });

        action.put(
                "esquerdaPressionado",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        esquerda = true;
                    }
                });

        action.put(
                "esquerdaSolto",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) {
                        esquerda = false;
                    }
                });
        action.put(
                "interagir",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        System.out.println("E FOI PRESSIONADO");
                        interagir();
                    }
                });
        action.put(
                "hitboxes",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        mostrarHitboxes = !mostrarHitboxes;
                        repaint();
                    }
                });
        action.put(
                "habilidades",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent evento) {
                        abrirHabilidades();
                    }
                });
    }

    private boolean podeAndar(double x, double y) {
        //Testa a nova posição antes de mover o personagem
        Rectangle2D hitbox = criarHitbox(x, y);

        if (hitbox.getMinX() < 0
                || hitbox.getMinY() < 0
                || hitbox.getMaxX() > mapaTiled.getLarguraPixels()
                || hitbox.getMaxY() > mapaTiled.getAlturaPixels()) {
            return false;
        }

        if (mapaTiled.colide(hitbox)) {
            return false;
        }

        if (mapaTiled.colideProfessor(hitbox)) {
            return false;
        }

        return true;
    }

    private Rectangle2D criarAreaInteracao() {
        //A área fica na frente do jogador conforme a direção atual
        Rectangle2D hitbox = criarHitbox(jogadorX, jogadorY);
        double x = hitbox.getX();
        double y = hitbox.getY();
        double w = hitbox.getWidth();
        double h = hitbox.getHeight();

        if (direcaoAtual == CIMA) {
            return new Rectangle2D.Double(x - 8, y - 42, w + 16, 42);
        }

        if (direcaoAtual == BAIXO) {
            return new Rectangle2D.Double(x - 8, y + h, w + 16, 42);
        }
        if (direcaoAtual == ESQUERDA) {
            return new Rectangle2D.Double(x - 42, y - 8, 42, h + 16);
        }

        return new Rectangle2D.Double(x + w, y - 8, 42, h + 16);
    }

    private void atualizarJogador() {
        int eixoX = (direita ? 1 : 0) - (esquerda ? 1 : 0);
        int eixoY = (baixo ? 1 : 0) - (cima ? 1 : 0);
        boolean andando = eixoX != 0 || eixoY != 0;

        if (andando) {
            //Normaliza o vetor para a diagonal não ficar mais rápida
            double comprimento = Math.sqrt(eixoX * eixoX + eixoY * eixoY);
            double movimentoX = eixoX / comprimento * VELOCIDADE;
            double movimentoY = eixoY / comprimento * VELOCIDADE;
            tentarMover(movimentoX, movimentoY);

            if (eixoY < 0) {
                direcaoAtual = CIMA;
            } else if (eixoY > 0) {
                direcaoAtual = BAIXO;
            }
            if (eixoX < 0) {
                direcaoAtual = ESQUERDA;
            } else if (eixoX > 0) {
                direcaoAtual = DIREITA;
            }
        }
        carlao.setDirecao(direcaoAtual);

        carlao.setPosicao((int) Math.round(jogadorX), (int) Math.round(jogadorY));
        carlao.atualizarAnimacao(andando);
    }

    private void abrirHabilidades() {
        limparTeclas();
        janela.mostrarHabilidades();
    }

    private Rectangle2D criarHitbox(double x, double y) {
        //A colisão usa somente a parte dos pés do personagem
        return new Rectangle2D.Double(x + HITBOX_X, y + HITBOX_Y, HITBOX_LARGURA, HITBOX_ALTURA);
    }

    private void tentarMover(double dx, double dy) {
        double novoX = jogadorX + dx;
        double novoY = jogadorY + dy;
        if (podeAndar(novoX, novoY)) {
            jogadorX = novoX;
            jogadorY = novoY;
            return;
        }

        //Testa cada eixo separado para o jogador deslizar pelas paredes
        if (dx != 0 && podeAndar(jogadorX + dx, jogadorY)) {
            jogadorX += dx;
        }
        if (dy != 0 && podeAndar(jogadorX, jogadorY + dy)) {
            jogadorY += dy;
        }
    }

    private void interagir() {
        Rectangle2D areaInteracao = criarAreaInteracao();
        TriggerProfessor professor = mapaTiled.procurarProfessor(areaInteracao);
        if (professor == null) {
            System.out.println("Nenhum professor na frente do Carlão.");
            return;
        }
        System.out.println("Professor encontrado: " + professor.getNome());
        pausar();
        janela.iniciarBatalha(professor.getNome());
    }

    private void atualizarCamera() {
        //Tenta manter o jogador no centro sem mostrar fora do mapa
        cameraX = (int) Math.round(jogadorX + LARGURA_SPRITE / 2.0 - getWidth() / 2.0);
        cameraY = (int) Math.round(jogadorY + ALTURA_SPRITE / 2.0 - getHeight() / 2.0);
        int maxX = mapaTiled.getLarguraPixels() - getWidth();
        int maxY = mapaTiled.getAlturaPixels() - getHeight();
        if (maxX < 0) {
            maxX = 0;
        }
        if (maxY < 0) {
            maxY = 0;
        }
        if (cameraX < 0) {
            cameraX = 0;
        }
        if (cameraY < 0) {
            cameraY = 0;
        }
        if (cameraX > maxX) {
            cameraX = maxX;
        }
        if (cameraY > maxY) {
            cameraY = maxY;
        }
    }

    private void desenharJogador(Graphics2D g2) {
        carlao.desenhar(g2, cameraX, cameraY);
    }

    private void desenharDebugJogador(Graphics2D g2) {
        Rectangle2D hitbox = criarHitbox(jogadorX, jogadorY);
        Rectangle2D interacao = criarAreaInteracao();
        //Amarelo mostra a área dos pés do Carlão
        g2.setColor(new Color(255, 255, 0, 180));
        g2.draw(
                new Rectangle2D.Double(
                        hitbox.getX() - cameraX,
                        hitbox.getY() - cameraY,
                        hitbox.getWidth(),
                        hitbox.getHeight()));
        //Rosa mostra o alcance da interação
        g2.setColor(new Color(255, 0, 255, 180));
        g2.draw(
                new Rectangle2D.Double(
                        interacao.getX() - cameraX,
                        interacao.getY() - cameraY,
                        interacao.getWidth(),
                        interacao.getHeight()));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        mapaTiled.desenhar(g2, cameraX, cameraY);
        if (jogadorAtual != null) {
            mapaTiled.desenharIndicadoresProgresso(g2, cameraX, cameraY, jogadorAtual);
        }
        desenharJogador(g2);
        if (mostrarHitboxes) {
            mapaTiled.desenharDebug(g2, cameraX, cameraY);
            desenharDebugJogador(g2);
        }
        desenharAvisoInteracao(g2);
    }

    private void desenharAvisoInteracao(Graphics2D g2) {
        if (jogadorAtual == null) {
            return;
        }

        TriggerProfessor professor = mapaTiled.procurarProfessor(criarAreaInteracao());
        if (professor == null) {
            return;
        }

        String texto = "[ E ]  DESAFIAR " + professor.getNome().toUpperCase();
        String ajuda =
                jogadorAtual.venceuProfessor(professor.getNome())
                        ? "BATALHA JÁ CONCLUÍDA - É POSSÍVEL JOGAR NOVAMENTE"
                        : "PRESSIONE E PARA INICIAR A BATALHA";

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        FontMetrics metricasTexto = g2.getFontMetrics();
        int larguraTexto = metricasTexto.stringWidth(texto);
        g2.setFont(new Font("Monospaced", Font.BOLD, 11));
        FontMetrics metricasAjuda = g2.getFontMetrics();
        int larguraAjuda = metricasAjuda.stringWidth(ajuda);

        int largura = Math.max(larguraTexto, larguraAjuda) + 44;
        int altura = 62;
        int x = (getWidth() - largura) / 2;
        int y = getHeight() - altura - 28;

        g2.setColor(new Color(24, 14, 22, 205));
        g2.fillRect(x + 5, y + 6, largura, altura);
        g2.setColor(new Color(47, 24, 30, 245));
        g2.fillRect(x, y, largura, altura);
        g2.setColor(new Color(247, 185, 65));
        g2.fillRect(x, y, largura, 4);
        g2.drawRect(x, y, largura - 1, altura - 1);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.setColor(new Color(255, 238, 190));
        g2.drawString(texto, x + (largura - larguraTexto) / 2, y + 27);
        g2.setFont(new Font("Monospaced", Font.BOLD, 11));
        g2.setColor(new Color(230, 205, 164));
        g2.drawString(ajuda, x + (largura - larguraAjuda) / 2, y + 47);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        atualizarJogador();
        atualizarCamera();
        repaint();
    }
}
