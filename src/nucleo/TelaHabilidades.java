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
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

//Tela para ver, melhorar e equipar os golpes aprendidos
public class TelaHabilidades extends JPanel {

    private static final String CAMINHO_FUNDO = "assets/images/tela_inicial_portaria.png";
    private static final Color FUNDO_PAINEL = new Color(24, 14, 22);
    private static final Color BORDA = new Color(247, 185, 65);
    private static final Color TEXTO = new Color(255, 238, 190);
    private static final Color BOTAO = new Color(143, 48, 42);
    private static final Color BOTAO_CURA = new Color(42, 112, 72);

    private final JanelaDoJogo janela;
    private final BufferedImage imagemFundo;
    private final JLabel labelPontos;
    private final JLabel labelDetalhes;
    private final DefaultListModel<String> modeloAprendidos;
    private final JList<String> listaAprendidos;
    private final JButton[] botoesSlots;
    private final KeyEventDispatcher atalhoTab;
    private boolean atalhoTabRegistrado;
    private Jogador jogador;

    public TelaHabilidades(JanelaDoJogo janela) {
        this.janela = janela;
        imagemFundo = carregarImagemFundo();
        setLayout(new BorderLayout(18, 18));
        setBorder(BorderFactory.createEmptyBorder(28, 42, 32, 42));
        setOpaque(true);

        JPanel cabecalho = criarPainel();
        cabecalho.setLayout(new GridLayout(3, 1, 0, 4));
        JLabel titulo = criarLabel("HABILIDADES DO CARLÃO", 30, Font.BOLD, TEXTO);
        labelPontos = criarLabel("PONTOS DE MELHORIA: 0", 16, Font.BOLD, BORDA);
        JLabel instrucao =
                criarLabel(
                        "1. SELECIONE UM GOLPE   2. MELHORE OU CLIQUE EM UM SLOT   TAB: VOLTAR",
                        13,
                        Font.BOLD,
                        new Color(230, 205, 164));
        cabecalho.add(titulo);
        cabecalho.add(labelPontos);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);

        modeloAprendidos = new DefaultListModel<>();
        listaAprendidos = criarLista(modeloAprendidos);
        botoesSlots = new JButton[4];

        JPanel centro = new JPanel(new GridLayout(1, 2, 18, 0));
        centro.setOpaque(false);
        centro.add(criarPainelLista("GOLPES APRENDIDOS", listaAprendidos));

        JPanel painelDetalhes = criarPainel();
        painelDetalhes.setLayout(new BorderLayout(12, 12));
        painelDetalhes.add(
                criarLabel("GOLPE SELECIONADO", 17, Font.BOLD, BORDA), BorderLayout.NORTH);
        labelDetalhes = criarLabel("SELECIONE UM GOLPE PARA VER OS DETALHES", 16, Font.BOLD, TEXTO);
        labelDetalhes.setOpaque(true);
        labelDetalhes.setBackground(new Color(35, 22, 28));
        labelDetalhes.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(62, 38, 43), 2),
                        BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        painelDetalhes.add(labelDetalhes, BorderLayout.CENTER);

        JPanel botoesEvolucao = new JPanel(new GridLayout(1, 2, 12, 0));
        botoesEvolucao.setOpaque(false);
        JButton melhorar = criarBotao("MELHORAR");
        melhorar.addActionListener(evento -> melhorarSelecionado());
        JButton removerNivel = criarBotao("REMOVER NÍVEL");
        removerNivel.addActionListener(evento -> removerNivelSelecionado());
        botoesEvolucao.add(melhorar);
        botoesEvolucao.add(removerNivel);
        painelDetalhes.add(botoesEvolucao, BorderLayout.SOUTH);
        centro.add(painelDetalhes);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = criarPainel();
        rodape.setLayout(new BorderLayout(12, 10));
        rodape.add(
                criarLabel("SLOTS 1 A 3: ATAQUES  |  SLOT 4: SOMENTE CURA", 15, Font.BOLD, BORDA),
                BorderLayout.NORTH);

        JPanel linhaSlots = new JPanel(new BorderLayout(12, 0));
        linhaSlots.setOpaque(false);
        JPanel slots = new JPanel(new GridLayout(1, 4, 10, 0));
        slots.setOpaque(false);
        for (int indice = 0; indice < botoesSlots.length; indice++) {
            final int espaco = indice;
            botoesSlots[indice] = criarBotao("SLOT " + (indice + 1));
            if (indice == botoesSlots.length - 1) {
                botoesSlots[indice].setBackground(BOTAO_CURA);
            }
            botoesSlots[indice].addActionListener(evento -> equiparNoSlot(espaco));
            slots.add(botoesSlots[indice]);
        }
        linhaSlots.add(slots, BorderLayout.CENTER);

        JButton voltar = criarBotao("VOLTAR [TAB]");
        voltar.setPreferredSize(new Dimension(180, 56));
        voltar.addActionListener(evento -> janela.fecharHabilidades());
        linhaSlots.add(voltar, BorderLayout.EAST);
        rodape.add(linhaSlots, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        listaAprendidos.addListSelectionListener(
                evento -> {
                    if (!evento.getValueIsAdjusting()) {
                        atualizarDetalhesAprendido();
                    }
                });
        listaAprendidos.setToolTipText("Golpe selecionado para melhorar, remover nível ou equipar");

        atalhoTab =
                evento -> {
                    if (isShowing()
                            && evento.getID() == KeyEvent.KEY_PRESSED
                            && evento.getKeyCode() == KeyEvent.VK_TAB) {
                        janela.fecharHabilidades();
                        return true;
                    }
                    return false;
                };
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!atalhoTabRegistrado) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(atalhoTab);
            atalhoTabRegistrado = true;
        }
    }

    @Override
    public void removeNotify() {
        if (atalhoTabRegistrado) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager()
                    .removeKeyEventDispatcher(atalhoTab);
            atalhoTabRegistrado = false;
        }
        super.removeNotify();
    }

    public void preparar(Jogador jogador) {
        this.jogador = jogador;
        atualizarListas();
        if (!modeloAprendidos.isEmpty()) {
            listaAprendidos.setSelectedIndex(0);
        }
    }

    private void atualizarListas() {
        //Recarrega as duas listas depois de qualquer mudança nos golpes
        modeloAprendidos.clear();
        for (Ataque ataque : jogador.getAtaquesAprendidos()) {
            int espaco = buscarSlot(ataque);
            String equipado = espaco >= 0 ? "  [SLOT " + (espaco + 1) + "]" : "";
            modeloAprendidos.addElement(resumo(ataque) + equipado);
        }
        atualizarBotoesSlots();
        labelPontos.setText("PONTOS DE MELHORIA: " + jogador.getPontos());
    }

    private void atualizarBotoesSlots() {
        Ataque[] equipados = jogador.getAtaques();
        for (int indice = 0; indice < botoesSlots.length; indice++) {
            Ataque ataque = equipados[indice];
            String nome = ataque.getNome();
            if (nome.length() > 18) {
                nome = nome.substring(0, 15) + "...";
            }
            String tituloSlot =
                    indice == botoesSlots.length - 1
                            ? "SLOT 4 - CURA"
                            : "SLOT " + (indice + 1) + " - ATAQUE";
            botoesSlots[indice].setText(
                    "<html><center>" + tituloSlot + "<br>" + nome + "</center></html>");
            botoesSlots[indice].setBackground(
                    indice == botoesSlots.length - 1 ? BOTAO_CURA : BOTAO);
        }
    }

    private int buscarSlot(Ataque ataque) {
        Ataque[] equipados = jogador.getAtaques();
        for (int indice = 0; indice < equipados.length; indice++) {
            if (equipados[indice] == ataque) {
                return indice;
            }
        }
        return -1;
    }

    private void equiparNoSlot(int espaco) {
        //O índice selecionado aponta para o golpe na lista do jogador
        int ataque = listaAprendidos.getSelectedIndex();
        if (ataque < 0) {
            JOptionPane.showMessageDialog(this, "Selecione primeiro um golpe na lista.");
            return;
        }

        Ataque escolhido = jogador.getAtaquesAprendidos().get(ataque);
        if (!jogador.equiparAtaque(ataque, espaco)) {
            if (escolhido.isCura()) {
                JOptionPane.showMessageDialog(
                        this, "Habilidades de cura só podem ser equipadas no slot 4.");
            } else {
                JOptionPane.showMessageDialog(
                        this, "O slot 4 é reservado para cura. Use os slots 1, 2 ou 3.");
            }
            return;
        }
        atualizarListas();
        listaAprendidos.setSelectedIndex(ataque);
    }

    private void melhorarSelecionado() {
        //A classe Jogador confere o nível e desconta os pontos
        int indice = listaAprendidos.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um golpe.");
            return;
        }

        Ataque ataque = jogador.getAtaquesAprendidos().get(indice);
        if (ataque.getNivel() >= 4) {
            JOptionPane.showMessageDialog(this, ataque.getNome() + " já está no nível máximo.");
            return;
        }
        int custo = ataque.getCustoProximaMelhoria();
        if (jogador.getPontos() < custo) {
            JOptionPane.showMessageDialog(
                    this,
                    "São necessários " + custo + " pontos para melhorar " + ataque.getNome() + ".");
            return;
        }

        jogador.melhorarAtaqueAprendido(indice);
        atualizarListas();
        listaAprendidos.setSelectedIndex(indice);
    }

    private void removerNivelSelecionado() {
        //Devolve os pontos usados na última melhoria
        int indice = listaAprendidos.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um golpe.");
            return;
        }

        Ataque ataque = jogador.getAtaquesAprendidos().get(indice);
        if (ataque.getNivel() <= 1) {
            JOptionPane.showMessageDialog(this, ataque.getNome() + " já está no nível inicial.");
            return;
        }

        int reembolso = ataque.getReembolsoUltimaMelhoria();
        jogador.removerMelhoriaAtaqueAprendido(indice);
        JOptionPane.showMessageDialog(
                this,
                "Nível removido. "
                        + reembolso
                        + (reembolso == 1 ? " ponto devolvido." : " pontos devolvidos."));
        atualizarListas();
        listaAprendidos.setSelectedIndex(indice);
    }

    private void atualizarDetalhesAprendido() {
        if (jogador == null || listaAprendidos.getSelectedIndex() < 0) {
            return;
        }
        mostrarDetalhes(jogador.getAtaquesAprendidos().get(listaAprendidos.getSelectedIndex()));
    }

    private void mostrarDetalhes(Ataque ataque) {
        String tipo =
                ataque.isCura()
                        ? "<font color='#79d89b'>HABILIDADE DE CURA</font>"
                        : "GOLPE DE ATAQUE";
        String custo =
                ataque.getNivel() >= 4
                        ? "NÍVEL MÁXIMO"
                        : "CUSTO PARA MELHORAR: " + ataque.getCustoProximaMelhoria() + " PONTO(S)";
        int espaco = buscarSlot(ataque);
        String equipado = espaco >= 0 ? "EQUIPADO NO SLOT " + (espaco + 1) : "NÃO EQUIPADO";
        String valor = ataque.isCura()
                ? String.valueOf(ataque.getDano())
                : calcularFaixaDano(ataque);
        labelDetalhes.setText(
                "<html><div style='text-align:center'>"
                        + "<b>"
                        + ataque.getNome().toUpperCase()
                        + "</b><br><br>"
                        + tipo
                        + "<br>"
                        + (ataque.isCura() ? "RECUPERA" : "DANO EM BATALHA")
                        + ": "
                        + valor
                        + (ataque.isCura()
                                ? ""
                                : "<br>VARIA COM A DEFESA DO PROFESSOR")
                        + "<br>"
                        + "NÍVEL: "
                        + ataque.getNivel()
                        + " DE 4<br>"
                        + "CATEGORIA: "
                        + ataque.getCategoriaForca().toUpperCase()
                        + "<br>"
                        + "CADA NÍVEL RECEBE: +"
                        + ataque.getAumentoPorNivel()
                        + "<br><br>"
                        + custo
                        + "<br>"
                        + equipado
                        + "</div></html>");
    }

    private String resumo(Ataque ataque) {
        if (ataque.isCura()) {
            return "[CURA - SLOT 4] "
                    + ataque.getNome()
                    + " | RECUPERA "
                    + ataque.getDano()
                    + " | NV. "
                    + ataque.getNivel();
        }
        return "[ATAQUE] "
                + ataque.getNome()
                + " | DANO "
                + calcularFaixaDano(ataque)
                + " | NV. "
                + ataque.getNivel();
    }

    private String calcularFaixaDano(Ataque ataque) {
        int menorDano = Integer.MAX_VALUE;
        int maiorDano = 0;

        for (Professor professor : BancoDeProfessores.todos()) {
            int dano = jogador.calcularDano(ataque, professor);
            menorDano = Math.min(menorDano, dano);
            maiorDano = Math.max(maiorDano, dano);
        }

        if (menorDano == maiorDano) {
            return String.valueOf(menorDano);
        }
        return menorDano + " A " + maiorDano;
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

    private JPanel criarPainelLista(String titulo, JList<String> lista) {
        JPanel painel = criarPainel();
        painel.setLayout(new BorderLayout(8, 8));
        painel.add(criarLabel(titulo, 16, Font.BOLD, BORDA), BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(62, 38, 43), 2));
        rolagem.getViewport().setBackground(new Color(35, 22, 28));
        rolagem.setPreferredSize(new Dimension(410, 330));
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JList<String> criarLista(DefaultListModel<String> modelo) {
        JList<String> lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(new Font("Monospaced", Font.BOLD, 15));
        lista.setForeground(TEXTO);
        lista.setBackground(new Color(35, 22, 28));
        lista.setSelectionBackground(new Color(233, 118, 55));
        lista.setSelectionForeground(Color.WHITE);
        lista.setFixedCellHeight(42);
        return lista;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Monospaced", Font.BOLD, 15));
        botao.setForeground(TEXTO);
        botao.setBackground(BOTAO);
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
