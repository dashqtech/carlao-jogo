package nucleo;

import personagens.Ataque;
import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

//Tela para escolher um golpe depois da primeira vitória
public class TelaRecompensa extends JPanel {

    private static final String CAMINHO_FUNDO = "assets/images/tela_inicial_portaria.png";
    private static final Color FUNDO_PAINEL = new Color(24, 14, 22);
    private static final Color BORDA = new Color(247, 185, 65);
    private static final Color TEXTO = new Color(255, 238, 190);

    private final JanelaDoJogo janela;
    private final BufferedImage imagemFundo;
    private final JLabel titulo;
    private final JLabel instrucao;
    private final JPanel painelAtaques;
    private Jogador jogador;
    private Professor professor;
    private int ataqueSelecionado;

    public TelaRecompensa(JanelaDoJogo janela) {
        this.janela = janela;
        imagemFundo = carregarImagemFundo();
        ataqueSelecionado = -1;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 52, 36, 52));
        setOpaque(true);

        JPanel cabecalho = criarPainel();
        cabecalho.setLayout(new GridLayout(2, 1, 0, 5));
        titulo = criarLabel("NOVO GOLPE", 30, Font.BOLD, TEXTO);
        instrucao = criarLabel("ESCOLHA UM ATAQUE", 15, Font.BOLD, BORDA);
        cabecalho.add(titulo);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);

        JPanel centro = criarPainel();
        centro.setLayout(new BorderLayout(14, 14));
        painelAtaques = new JPanel(new GridLayout(2, 2, 12, 12));
        painelAtaques.setBackground(FUNDO_PAINEL);
        centro.add(painelAtaques, BorderLayout.CENTER);

        JButton confirmar = criarBotao("APRENDER GOLPE");
        confirmar.setPreferredSize(new Dimension(260, 54));
        confirmar.addActionListener(evento -> confirmarEscolha());
        centro.add(confirmar, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }

    public void preparar(Jogador jogador, Professor professor) {
        //Atualiza a tela com os golpes do professor que foi derrotado
        this.jogador = jogador;
        this.professor = professor;
        ataqueSelecionado = -1;
        titulo.setText("VITÓRIA CONTRA " + professor.getNome().toUpperCase());
        int pontosGanhos = professor.getPontosRecompensa();
        String textoPontos = pontosGanhos == 1 ? "1 PONTO" : pontosGanhos + " PONTOS";
        instrucao.setText(
                "PROFESSOR NÍVEL "
                        + professor.getNivel()
                        + " | +"
                        + textoPontos
                        + " | VERDE = CURA (SOMENTE SLOT 4)");
        montarAtaques();
    }

    private void montarAtaques() {
        //Cria um botão para cada golpe que pode ser aprendido
        painelAtaques.removeAll();
        ButtonGroup grupo = new ButtonGroup();
        Ataque[] ataques = professor.getAtaques();

        for (int indice = 0; indice < ataques.length; indice++) {
            Ataque ataque = ataques[indice];
            Ataque recompensa = ataque.copiarNoNivelInicial();
            String tipo =
                    recompensa.isCura()
                            ? "<font color='#8ee6a5'><b>HABILIDADE DE CURA</b></font>"
                            : "<b>GOLPE DE ATAQUE</b>";
            String efeito = recompensa.isCura() ? "RECUPERA" : "DANO EM BATALHA";
            String valor = recompensa.isCura()
                    ? String.valueOf(recompensa.getDano())
                    : calcularFaixaDano(recompensa);
            String avisoCura = recompensa.isCura() ? "<br>SÓ PODE SER EQUIPADA NO SLOT 4" : "";
            JRadioButton opcao =
                    new JRadioButton(
                            "<html><div style='padding:8px'><b>"
                                    + ataque.getNome().toUpperCase()
                                    + "</b><br><br>"
                                    + tipo
                                    + "<br>CARLÃO RECEBE NO NÍVEL 1<br>"
                                    + efeito
                                    + ": "
                                    + valor
                                    + avisoCura
                                    + "</div></html>");
            opcao.setFont(new Font("Monospaced", Font.BOLD, 15));
            opcao.setForeground(TEXTO);
            opcao.setBackground(
                    recompensa.isCura() ? new Color(25, 62, 45) : new Color(47, 24, 30));
            opcao.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDA, 2),
                            BorderFactory.createEmptyBorder(18, 20, 18, 20)));
            opcao.setFocusPainted(false);
            opcao.setOpaque(true);
            opcao.setHorizontalAlignment(SwingConstants.LEFT);
            opcao.setVerticalAlignment(SwingConstants.CENTER);

            final int selecionado = indice;
            opcao.addActionListener(
                    evento -> {
                        ataqueSelecionado = selecionado;
                        atualizarCoresAtaques();
                    });
            if (jogador.possuiAtaque(ataque.getNome())) {
                opcao.setEnabled(false);
                opcao.setText(opcao.getText().replace("</html>", "<br>JÁ APRENDIDO</html>"));
            }
            grupo.add(opcao);
            painelAtaques.add(opcao);
        }

        painelAtaques.revalidate();
        painelAtaques.repaint();
    }

    private String calcularFaixaDano(Ataque ataque) {
        int menorDano = Integer.MAX_VALUE;
        int maiorDano = 0;

        for (Professor alvo : BancoDeProfessores.todos()) {
            int dano = jogador.calcularDano(ataque, alvo);
            menorDano = Math.min(menorDano, dano);
            maiorDano = Math.max(maiorDano, dano);
        }

        if (menorDano == maiorDano) {
            return String.valueOf(menorDano);
        }
        return menorDano + " A " + maiorDano;
    }

    private void atualizarCoresAtaques() {
        for (int indice = 0; indice < painelAtaques.getComponentCount(); indice++) {
            JRadioButton opcao = (JRadioButton) painelAtaques.getComponent(indice);
            if (opcao.isSelected()) {
                opcao.setBackground(
                        professor.getAtaque(indice).isCura()
                                ? new Color(31, 112, 73)
                                : new Color(111, 45, 36));
                opcao.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(255, 205, 92), 4),
                                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
            } else {
                opcao.setBackground(
                        professor.getAtaque(indice).isCura()
                                ? new Color(25, 62, 45)
                                : new Color(47, 24, 30));
                opcao.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDA, 2),
                                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
            }
        }
    }

    private void confirmarEscolha() {
        //Só continua depois que o jogador selecionar um golpe
        if (ataqueSelecionado < 0) {
            JOptionPane.showMessageDialog(
                    this, "Escolha um dos golpes do professor para continuar.");
            return;
        }

        Ataque aprendido = jogador.aprenderAtaque(professor.getAtaque(ataqueSelecionado));
        if (aprendido == null) {
            JOptionPane.showMessageDialog(this, "Esse golpe já pertence ao Carlão. Escolha outro.");
            return;
        }

        oferecerEquipar(aprendido);
        janela.concluirEscolhaRecompensa(aprendido.getNome());
    }

    private void oferecerEquipar(Ataque aprendido) {
        //Pergunta em qual espaço o novo golpe deve entrar
        Ataque[] equipados = jogador.getAtaques();
        int quantidadeSlots = aprendido.isCura() ? 1 : 3;
        String[] opcoes = new String[quantidadeSlots + 1];
        if (aprendido.isCura()) {
            opcoes[0] = "Trocar a cura do slot 4: " + equipados[3].getNome();
        } else {
            for (int indice = 0; indice < quantidadeSlots; indice++) {
                opcoes[indice] =
                        "Trocar ataque do slot "
                                + (indice + 1)
                                + ": "
                                + equipados[indice].getNome();
            }
        }
        opcoes[quantidadeSlots] = "Guardar para depois";

        int escolha =
                JOptionPane.showOptionDialog(
                        this,
                        "Deseja equipar " + aprendido.getNome() + " agora?",
                        "Golpe aprendido",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        opcoes,
                        opcoes[quantidadeSlots]);

        if (escolha >= 0 && escolha < quantidadeSlots) {
            int slot = aprendido.isCura() ? 3 : escolha;
            jogador.equiparAtaque(aprendido, slot);
        }
    }

    private JPanel criarPainel() {
        JPanel painel = new JPanel();
        painel.setBackground(FUNDO_PAINEL);
        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDA, 3),
                        BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        return painel;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Monospaced", Font.BOLD, 16));
        botao.setForeground(TEXTO);
        botao.setBackground(new Color(143, 48, 42));
        botao.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDA, 3),
                        BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        return botao;
    }

    private JLabel criarLabel(String texto, int tamanho, int estilo, Color cor) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(new Font("Monospaced", estilo, tamanho));
        label.setForeground(cor);
        return label;
    }

    private BufferedImage carregarImagemFundo() {
        try {
            return ImageIO.read(new File(CAMINHO_FUNDO));
        } catch (IOException excecao) {
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        super.paintComponent(grafico);
        Graphics2D g2 = (Graphics2D) grafico.create();
        if (imagemFundo != null) {
            double escala =
                    Math.max(
                            getWidth() / (double) imagemFundo.getWidth(),
                            getHeight() / (double) imagemFundo.getHeight());
            int largura = (int) Math.ceil(imagemFundo.getWidth() * escala);
            int altura = (int) Math.ceil(imagemFundo.getHeight() * escala);
            int x = (getWidth() - largura) / 2;
            int y = (getHeight() - altura) / 2;
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(imagemFundo, x, y, largura, altura, null);
        } else {
            g2.setColor(new Color(18, 25, 38));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.setColor(new Color(5, 8, 16, 145));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
