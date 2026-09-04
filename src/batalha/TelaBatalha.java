package batalha;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.Graphics;
import java.awt.Image;

import nucleo.JanelaDoJogo;
import personagens.Jogador;
import personagens.Professor;

// Tela usada para a batalha.
public class TelaBatalha extends JPanel {

    private JLabel labelNomeJogador;
    private JLabel labelNomeProfessor;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraVidaProfessor;

    private JLabel spriteJogador;
    private JLabel spriteProfessor;
    private Image imagemFundo;

    private int vidaJogadorAtual = 100;
    private int vidaProfessorAtual = 100;

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16,16));
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel painelPersonagens = new JPanel(new GridLayout(1, 2, 40, 0));
        painelPersonagens.setOpaque(false);
        try {
            // Tentei ajustar o caminho baseado na sua primeira print.
            // Se ainda der erro, o Java vai escrever no console do seu editor!
            imagemFundo = ImageIO.read(new File("assets/images/imagemBatalha.png"));
        } catch (Exception e) {
            System.out.println("ERRO: Não foi possível carregar o fundo. Verifique o caminho!");
            e.printStackTrace();
        }

        // parte do carlao (Jogador)
        JPanel painelJogador = new JPanel(new BorderLayout(0, 8));
        painelJogador.setOpaque(false);
        labelNomeJogador = new JLabel("Carlao", SwingConstants.CENTER);
        barraVidaJogador = new JProgressBar(0, 100);
        barraVidaJogador.setStringPainted(true);
        barraVidaJogador.setForeground(Color.GREEN);

        ImageIcon imagemCarlao = new ImageIcon("assets/images/carlao sprites.png");
        spriteJogador = new JLabel(imagemCarlao, SwingConstants.CENTER);

        painelJogador.add(labelNomeJogador, BorderLayout.NORTH);
        painelJogador.add(spriteJogador, BorderLayout.CENTER);
        painelJogador.add(barraVidaJogador, BorderLayout.SOUTH);

        // parte do professor
        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        painelProfessor.setOpaque(false);
        labelNomeProfessor = new JLabel("Professor", SwingConstants.CENTER);
        barraVidaProfessor = new JProgressBar(0, 100);
        barraVidaProfessor.setStringPainted(true);
        barraVidaProfessor.setForeground(Color.RED);

        // Imagem provisória
        ImageIcon imagemProfessor = new ImageIcon("assets/images/paiola sprites.png");
        spriteProfessor = new JLabel(imagemProfessor, SwingConstants.CENTER);

        painelProfessor.add(labelNomeProfessor, BorderLayout.NORTH);
        painelProfessor.add(spriteProfessor, BorderLayout.CENTER);
        painelProfessor.add(barraVidaProfessor, BorderLayout.SOUTH);

        // Adicionando ao painel central
        painelPersonagens.add(painelJogador);
        painelPersonagens.add(painelProfessor);
        add(painelPersonagens, BorderLayout.CENTER);

        // --- PAINEL DE AÇÕES (Sul) ---
        JPanel painelAcoes = new JPanel(new GridLayout(2, 2, 8, 8));
        painelAcoes.setBorder(BorderFactory.createTitledBorder("Ações"));

        JButton btnAtacar = new JButton("Atacar");
        btnAtacar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                realizarTurno(janela);
            }
        });

        JButton btnDefender = new JButton("Defender");
        btnDefender.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                // Lógica de defesa
                JOptionPane.showMessageDialog(null, "Você se defendeu!");
            }
        });

        JButton btnItem = new JButton("Usar Item");
        btnItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                // Lógica de cura
                vidaJogadorAtual = Math.min(100, vidaJogadorAtual + 20);
                atualizarBarras();
            }
        });

        JButton btnFugir = new JButton("Fugir");
        btnFugir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                janela.finalizarBatalha(ResultadoBatalha.FUGA);
            }
        });

        painelAcoes.add(btnAtacar);
        painelAcoes.add(btnDefender);
        painelAcoes.add(btnItem);
        painelAcoes.add(btnFugir);

        add(painelAcoes, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        labelNomeJogador.setText(jogador.getNome());
        labelNomeProfessor.setText(professor.getNome());

        // Atualiza a imagem recortando apenas a parte direita da sprite sheet
        spriteProfessor.setIcon(recortarRetrato(professor.getCaminhoImagem()));

        barraVidaJogador.setMaximum(100);
        barraVidaProfessor.setMaximum(100);

        vidaJogadorAtual = 100;
        vidaProfessorAtual = 100;
        atualizarBarras();
    }

    private ImageIcon recortarRetrato(String caminhoImagem) {
        try {
            BufferedImage folhaCompleta = ImageIO.read(new File(caminhoImagem));

            int larguraRecorte = folhaCompleta.getWidth() / 4;
            int alturaRecorte = folhaCompleta.getHeight();
            int posicaoX = folhaCompleta.getWidth() - larguraRecorte;
            int posicaoY = 0;

            // Faz o recorte
            BufferedImage retrato = folhaCompleta.getSubimage(posicaoX, posicaoY, larguraRecorte, alturaRecorte);

            // REDIMENSIONAMENTO PARA CABER NA TELA
            int novaAltura = 320; // Altura em pixels
            int novaLargura = (retrato.getWidth() * novaAltura) / retrato.getHeight(); // Mantém a proporção do corpo

            java.awt.Image imagemEscalada = retrato.getScaledInstance(novaLargura, novaAltura, java.awt.Image.SCALE_SMOOTH);

            return new ImageIcon(imagemEscalada);

        } catch (Exception e) {
            System.out.println("Erro ao recortar imagem (carregando original): " + caminhoImagem);
            return new ImageIcon(caminhoImagem);
        }
    }

    private void atualizarBarras() {
        barraVidaJogador.setValue(vidaJogadorAtual);
        barraVidaJogador.setString(vidaJogadorAtual + " / " + barraVidaJogador.getMaximum());

        barraVidaProfessor.setValue(vidaProfessorAtual);
        barraVidaProfessor.setString(vidaProfessorAtual + " / " + barraVidaProfessor.getMaximum());
    }

    private void realizarTurno(JanelaDoJogo janela) {
        // 1. Jogador ataca
        int danoNoProfessor = 25;
        vidaProfessorAtual -= danoNoProfessor;

        if (vidaProfessorAtual <= 0) {
            vidaProfessorAtual = 0;
            atualizarBarras();
            JOptionPane.showMessageDialog(this, "Você derrotou o professor!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return;
        }

        // 2. Professor contra-ataca
        int danoNoJogador = 15;
        vidaJogadorAtual -= danoNoJogador;

        if (vidaJogadorAtual <= 0) {
            vidaJogadorAtual = 0;
            atualizarBarras();
            JOptionPane.showMessageDialog(this, "Você foi reprovado (derrotado)!");
            janela.finalizarBatalha(ResultadoBatalha.DERROTA);
            return;
        }

        // 3. Atualiza interface
        atualizarBarras();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Desenha a imagem cobrindo a tela toda
        if (imagemFundo != null) {
            g.drawImage(imagemFundo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}