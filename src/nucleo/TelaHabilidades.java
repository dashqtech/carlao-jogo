package nucleo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import personagens.Ataque;
import personagens.Jogador;

// Tela para consultar, evoluir e equipar os golpes aprendidos.
public class TelaHabilidades extends Tema.PainelGradiente {

    private final JanelaDoJogo janela;
    private final JLabel labelPontos;
    private final JLabel labelDetalhes;
    private final DefaultListModel<String> modeloEquipados;
    private final DefaultListModel<String> modeloAprendidos;
    private final JList<String> listaEquipados;
    private final JList<String> listaAprendidos;
    private Jogador jogador;

    public TelaHabilidades(JanelaDoJogo janela) {
        super(new Color(24, 39, 78), new Color(12, 23, 38));
        this.janela = janela;
        setLayout(new BorderLayout(22, 22));
        setBorder(BorderFactory.createEmptyBorder(30, 44, 34, 44));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JLabel titulo = criarLabel("HABILIDADES DO CARLÃO", 32, Font.BOLD,
                Tema.TEXTO);
        labelPontos = criarLabel("Pontos de melhoria: 0", 17, Font.BOLD,
                new Color(255, 213, 79));
        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.add(labelPontos, BorderLayout.SOUTH);
        add(cabecalho, BorderLayout.NORTH);

        modeloEquipados = new DefaultListModel<>();
        modeloAprendidos = new DefaultListModel<>();
        listaEquipados = criarLista(modeloEquipados);
        listaAprendidos = criarLista(modeloAprendidos);

        JPanel listas = new JPanel(new GridLayout(1, 2, 18, 0));
        listas.setOpaque(false);
        listas.add(criarPainelLista("GOLPES EQUIPADOS", listaEquipados));
        listas.add(criarPainelLista("TODOS OS GOLPES", listaAprendidos));
        add(listas, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(14, 14));
        rodape.setOpaque(false);
        labelDetalhes = criarLabel("Selecione um golpe para ver os detalhes.",
                15, Font.PLAIN, Tema.TEXTO_SECUNDARIO);
        labelDetalhes.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        rodape.add(labelDetalhes, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(1, 3, 12, 0));
        botoes.setOpaque(false);
        Tema.Botao equipar = new Tema.Botao(
                "EQUIPAR / TROCAR", new Color(62, 126, 214));
        equipar.addActionListener(evento -> equiparSelecionado());
        Tema.Botao melhorar = new Tema.Botao(
                "MELHORAR", new Color(132, 91, 201));
        melhorar.addActionListener(evento -> melhorarSelecionado());
        Tema.Botao voltar = new Tema.Botao(
                "VOLTAR AO MAPA", new Color(55, 61, 82));
        voltar.addActionListener(evento -> janela.fecharHabilidades());
        botoes.add(equipar);
        botoes.add(melhorar);
        botoes.add(voltar);
        rodape.add(botoes, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);

        listaAprendidos.addListSelectionListener(evento -> atualizarDetalhes());
        listaEquipados.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarDetalhesEquipado();
            }
        });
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
        labelPontos.setText("Pontos de melhoria: " + jogador.getPontos());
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
        if (jogador.getPontos() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Carlão não possui pontos de melhoria.");
            return;
        }

        jogador.melhorarAtaqueAprendido(indice);
        atualizarListas();
        listaAprendidos.setSelectedIndex(indice);
    }

    private void atualizarDetalhes() {
        if (jogador == null || listaAprendidos.getSelectedIndex() < 0) {
            return;
        }
        Ataque ataque = jogador.getAtaquesAprendidos().get(
                listaAprendidos.getSelectedIndex());
        mostrarDetalhes(ataque);
    }

    private void atualizarDetalhesEquipado() {
        if (jogador == null || listaEquipados.getSelectedIndex() < 0) {
            return;
        }
        mostrarDetalhes(jogador.getAtaque(listaEquipados.getSelectedIndex()));
    }

    private void mostrarDetalhes(Ataque ataque) {
        String tipo = ataque.isCura() ? "cura" : "dano";
        labelDetalhes.setText(ataque.getNome() + " — " + ataque.getDano()
                + " de " + tipo + " — nível " + ataque.getNivel() + "/4");
    }

    private String resumo(Ataque ataque) {
        String tipo = ataque.isCura() ? "cura" : "dano";
        return ataque.getNome() + " | " + ataque.getDano() + " " + tipo
                + " | Nv. " + ataque.getNivel();
    }

    private JList<String> criarLista(DefaultListModel<String> modelo) {
        JList<String> lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(Tema.fonte(Font.PLAIN, 16));
        lista.setForeground(Tema.TEXTO);
        lista.setBackground(new Color(25, 30, 50));
        lista.setSelectionBackground(Tema.DESTAQUE);
        lista.setSelectionForeground(Color.WHITE);
        lista.setFixedCellHeight(42);
        return lista;
    }

    private JPanel criarPainelLista(String titulo, JList<String> lista) {
        Tema.Cartao painel = new Tema.Cartao();
        painel.setLayout(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        JLabel label = criarLabel(titulo, 16, Font.BOLD, Tema.TEXTO);
        painel.add(label, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setPreferredSize(new Dimension(410, 360));
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JLabel criarLabel(String texto, int tamanho, int estilo, Color cor) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(Tema.fonte(estilo, tamanho));
        label.setForeground(cor);
        return label;
    }
}
