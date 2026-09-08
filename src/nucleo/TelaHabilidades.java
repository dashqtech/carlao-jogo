package nucleo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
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
import personagens.Ataque;
import personagens.Jogador;

// Tela Swing para consultar, evoluir e equipar os golpes aprendidos.
public class TelaHabilidades extends JPanel {

    private static final String CAMINHO_FUNDO =
            "assets/images/tela_inicial_portaria.png";
    private static final Color FUNDO_PAINEL = new Color(24, 14, 22);
    private static final Color BORDA = new Color(247, 185, 65);
    private static final Color TEXTO = new Color(255, 238, 190);
    private static final Color BOTAO = new Color(143, 48, 42);

    private final JanelaDoJogo janela;
    private final BufferedImage imagemFundo;
    private final JLabel labelPontos;
    private final JLabel labelDetalhes;
    private final DefaultListModel<String> modeloEquipados;
    private final DefaultListModel<String> modeloAprendidos;
    private final JList<String> listaEquipados;
    private final JList<String> listaAprendidos;
    private Jogador jogador;

    public TelaHabilidades(JanelaDoJogo janela) {
        this.janela = janela;
        imagemFundo = carregarImagemFundo();
        setLayout(new BorderLayout(18, 18));
        setBorder(BorderFactory.createEmptyBorder(28, 42, 32, 42));
        setOpaque(true);

        JPanel cabecalho = criarPainel();
        cabecalho.setLayout(new GridLayout(3, 1, 0, 4));
        JLabel titulo = criarLabel(
                "HABILIDADES DO CARLÃO", 30, Font.BOLD, TEXTO);
        labelPontos = criarLabel(
                "PONTOS DE MELHORIA: 0", 16, Font.BOLD, BORDA);
        JLabel instrucao = criarLabel(
                "ESCOLHA O GOLPE À ESQUERDA; O SLOT À DIREITA É PARA EQUIPAR",
                13, Font.BOLD, new Color(230, 205, 164));
        cabecalho.add(titulo);
        cabecalho.add(labelPontos);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);

        modeloEquipados = new DefaultListModel<>();
        modeloAprendidos = new DefaultListModel<>();
        listaEquipados = criarLista(modeloEquipados);
        listaAprendidos = criarLista(modeloAprendidos);

        JPanel listas = new JPanel(new GridLayout(1, 2, 18, 0));
        listas.setBackground(FUNDO_PAINEL);
        listas.setBorder(BorderFactory.createLineBorder(BORDA, 3));
        listas.add(criarPainelLista(
                "1. GOLPES APRENDIDOS - SELECIONE AQUI",
                listaAprendidos));
        listas.add(criarPainelLista(
                "2. SLOTS EQUIPADOS - ESCOLHA O DESTINO",
                listaEquipados));
        add(listas, BorderLayout.CENTER);

        JPanel rodape = criarPainel();
        rodape.setLayout(new BorderLayout(12, 12));
        labelDetalhes = criarLabel(
                "SELECIONE UM GOLPE PARA VER OS DETALHES",
                14, Font.BOLD, TEXTO);
        labelDetalhes.setPreferredSize(new Dimension(900, 58));
        rodape.add(labelDetalhes, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(1, 4, 12, 0));
        botoes.setOpaque(false);
        JButton equipar = criarBotao("EQUIPAR / TROCAR");
        equipar.addActionListener(evento -> equiparSelecionado());
        JButton melhorar = criarBotao("MELHORAR");
        melhorar.addActionListener(evento -> melhorarSelecionado());
        JButton removerNivel = criarBotao("REMOVER NÍVEL");
        removerNivel.addActionListener(evento -> removerNivelSelecionado());
        JButton voltar = criarBotao("VOLTAR AO MAPA");
        voltar.addActionListener(evento -> janela.fecharHabilidades());
        botoes.add(equipar);
        botoes.add(melhorar);
        botoes.add(removerNivel);
        botoes.add(voltar);
        rodape.add(botoes, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);

        listaAprendidos.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarDetalhesAprendido();
            }
        });
        listaAprendidos.setToolTipText(
                "Golpe selecionado para melhorar, remover nível ou equipar");
        listaEquipados.setToolTipText(
                "Slot que receberá o golpe escolhido à esquerda");
    }

    public void preparar(Jogador jogador) {
        this.jogador = jogador;
        atualizarListas();
        if (!modeloAprendidos.isEmpty()) {
            listaAprendidos.setSelectedIndex(0);
        }
        listaEquipados.setSelectedIndex(0);
    }

    private void atualizarListas() {
        modeloEquipados.clear();
        Ataque[] equipados = jogador.getAtaques();
        for (int indice = 0; indice < equipados.length; indice++) {
            modeloEquipados.addElement(
                    (indice + 1) + ". " + resumo(equipados[indice]));
        }

        modeloAprendidos.clear();
        for (Ataque ataque : jogador.getAtaquesAprendidos()) {
            modeloAprendidos.addElement(resumo(ataque));
        }
        labelPontos.setText("PONTOS DE MELHORIA: " + jogador.getPontos());
    }

    private void equiparSelecionado() {
        int ataque = listaAprendidos.getSelectedIndex();
        int espaco = listaEquipados.getSelectedIndex();
        if (ataque < 0 || espaco < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um golpe aprendido e um espaço equipado.");
            return;
        }

        jogador.equiparAtaque(ataque, espaco);
        atualizarListas();
        listaAprendidos.setSelectedIndex(ataque);
        listaEquipados.setSelectedIndex(espaco);
    }

    private void melhorarSelecionado() {
        int indice = listaAprendidos.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um golpe.");
            return;
        }

        Ataque ataque = jogador.getAtaquesAprendidos().get(indice);
        if (ataque.getNivel() >= 4) {
            JOptionPane.showMessageDialog(this,
                    ataque.getNome() + " já está no nível máximo.");
            return;
        }
        int custo = ataque.getCustoProximaMelhoria();
        if (jogador.getPontos() < custo) {
            JOptionPane.showMessageDialog(this,
                    "São necessários " + custo + " pontos para melhorar "
                    + ataque.getNome() + ".");
            return;
        }

        jogador.melhorarAtaqueAprendido(indice);
        atualizarListas();
        listaAprendidos.setSelectedIndex(indice);
    }

    private void removerNivelSelecionado() {
        int indice = listaAprendidos.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um golpe.");
            return;
        }

        Ataque ataque = jogador.getAtaquesAprendidos().get(indice);
        if (ataque.getNivel() <= 1) {
            JOptionPane.showMessageDialog(this,
                    ataque.getNome() + " já está no nível inicial.");
            return;
        }

        int reembolso = ataque.getReembolsoUltimaMelhoria();
        jogador.removerMelhoriaAtaqueAprendido(indice);
        JOptionPane.showMessageDialog(this,
                "Nível removido. " + reembolso
                + (reembolso == 1 ? " ponto devolvido." : " pontos devolvidos."));
        atualizarListas();
        listaAprendidos.setSelectedIndex(indice);
    }

    private void atualizarDetalhesAprendido() {
        if (jogador == null || listaAprendidos.getSelectedIndex() < 0) {
            return;
        }
        mostrarDetalhes(jogador.getAtaquesAprendidos().get(
                listaAprendidos.getSelectedIndex()));
    }

    private void mostrarDetalhes(Ataque ataque) {
        String tipo = ataque.isCura() ? "CURA" : "PODER";
        String custo = ataque.getNivel() >= 4
                ? "NÍVEL MÁXIMO"
                : "PRÓXIMO CUSTO: " + ataque.getCustoProximaMelhoria();
        labelDetalhes.setText("<html><div style='text-align:center'>"
                + ataque.getNome().toUpperCase()
                + " &nbsp; | &nbsp; " + tipo + ": " + ataque.getDano()
                + " &nbsp; | &nbsp; NÍVEL " + ataque.getNivel() + "/4<br>"
                + ataque.getCategoriaForca().toUpperCase()
                + " &nbsp; | &nbsp; GANHO POR NÍVEL: +"
                + ataque.getAumentoPorNivel()
                + " &nbsp; | &nbsp; " + custo + "</div></html>");
    }

    private String resumo(Ataque ataque) {
        String tipo = ataque.isCura() ? "CURA" : "PODER";
        return ataque.getNome() + " | " + tipo + " " + ataque.getDano()
                + " | NV. " + ataque.getNivel();
    }

    private JPanel criarPainel() {
        JPanel painel = new JPanel();
        painel.setBackground(FUNDO_PAINEL);
        painel.setBorder(BorderFactory.createCompoundBorder(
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
        botao.setBorder(BorderFactory.createCompoundBorder(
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
            double escala = Math.max(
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
