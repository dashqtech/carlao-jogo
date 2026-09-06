package batalha;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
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
import personagens.Habilidade;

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

    private Professor professorAtual;

    // Habilidades fixas do Carlão
    private Habilidade hab1 = new Habilidade("Ataque corcunda", 20, false);
    private Habilidade hab2 = new Habilidade("cajusemkopo", 25, true);
    private Habilidade hab3 = new Habilidade("porrada com a shoulder", 30, false);

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16,16));
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel painelPersonagens = new JPanel(new GridLayout(1, 2, 40, 0));
        painelPersonagens.setOpaque(false);

        try {
            imagemFundo = ImageIO.read(new File("assets/images/imagemBatalha.png"));
        } catch (Exception e) {
            System.out.println("ERRO: Não foi possível carregar o fundo.");
            e.printStackTrace();
        }

        // Painel Jogador (Carlão)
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

        // Painel Professor
        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        painelProfessor.setOpaque(false);
        labelNomeProfessor = new JLabel("Professor", SwingConstants.CENTER);
        barraVidaProfessor = new JProgressBar(0, 100);
        barraVidaProfessor.setStringPainted(true);
        barraVidaProfessor.setForeground(Color.RED);

        ImageIcon imagemProfessor = new ImageIcon("assets/images/paiola sprites.png");
        spriteProfessor = new JLabel(imagemProfessor, SwingConstants.CENTER);

        painelProfessor.add(labelNomeProfessor, BorderLayout.NORTH);
        painelProfessor.add(spriteProfessor, BorderLayout.CENTER);
        painelProfessor.add(barraVidaProfessor, BorderLayout.SOUTH);

        painelPersonagens.add(painelJogador);
        painelPersonagens.add(painelProfessor);
        add(painelPersonagens, BorderLayout.CENTER);

        // Painel de Ações com os botões das habilidades do Carlão
        JPanel painelAcoes = new JPanel(new GridLayout(2, 2, 8, 8));
        painelAcoes.setBorder(BorderFactory.createTitledBorder("Habilidades"));

        JButton btnHab1 = new JButton(hab1.getNome());
        btnHab1.addActionListener(e -> realizarTurno(hab1, janela));

        JButton btnHab2 = new JButton(hab2.getNome() + " (Cura)");
        btnHab2.addActionListener(e -> realizarTurno(hab2, janela));

        JButton btnHab3 = new JButton(hab3.getNome());
        btnHab3.addActionListener(e -> realizarTurno(hab3, janela));

        JButton btnFugir = new JButton("Fugir");
        btnFugir.addActionListener(e -> janela.finalizarBatalha(ResultadoBatalha.FUGA));

        painelAcoes.add(btnHab1);
        painelAcoes.add(btnHab2);
        painelAcoes.add(btnHab3);
        painelAcoes.add(btnFugir);

        add(painelAcoes, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        this.professorAtual = professor;

        labelNomeJogador.setText(jogador.getNome());
        labelNomeProfessor.setText(professor.getNome());

        spriteProfessor.setIcon(recortarRetrato(professor.getCaminhoImagem()));

        barraVidaJogador.setMaximum(100);
        barraVidaProfessor.setMaximum(professor.getVidaMaxima());

        vidaJogadorAtual = 100;
        vidaProfessorAtual = professor.getVidaMaxima();
        atualizarBarras();
    }

    private ImageIcon recortarRetrato(String caminhoImagem) {
        try {
            BufferedImage folhaCompleta = ImageIO.read(new File(caminhoImagem));

            int larguraRecorte = folhaCompleta.getWidth() / 4;
            int alturaRecorte = folhaCompleta.getHeight();
            int posicaoX = folhaCompleta.getWidth() - larguraRecorte;

            BufferedImage retrato = folhaCompleta.getSubimage(posicaoX, 0, larguraRecorte, alturaRecorte);

            int novaAltura = 320;
            int novaLargura = (retrato.getWidth() * novaAltura) / retrato.getHeight();

            java.awt.Image imagemEscalada = retrato.getScaledInstance(novaLargura, novaAltura, java.awt.Image.SCALE_SMOOTH);

            return new ImageIcon(imagemEscalada);

        } catch (Exception e) {
            System.out.println("Erro ao recortar imagem: " + caminhoImagem);
            return new ImageIcon(caminhoImagem);
        }
    }

    private void atualizarBarras() {
        barraVidaJogador.setValue(vidaJogadorAtual);
        barraVidaJogador.setString(vidaJogadorAtual + " / " + barraVidaJogador.getMaximum());

        barraVidaProfessor.setValue(vidaProfessorAtual);
        barraVidaProfessor.setString(vidaProfessorAtual + " / " + barraVidaProfessor.getMaximum());
    }

    private void realizarTurno(Habilidade habJogador, JanelaDoJogo janela) {
        // 1. Turno do Jogador
        if (habJogador.isEhCura()) {
            vidaJogadorAtual = Math.min(100, vidaJogadorAtual + habJogador.getValor());
            JOptionPane.showMessageDialog(this, "Você usou " + habJogador.getNome() + " e recuperou " + habJogador.getValor() + " de vida!");
        } else {
            vidaProfessorAtual -= habJogador.getValor();
            JOptionPane.showMessageDialog(this, "Você usou " + habJogador.getNome() + " causou " + habJogador.getValor() + " de dano!");
        }

        if (vidaProfessorAtual <= 0) {
            vidaProfessorAtual = 0;
            atualizarBarras();
            JOptionPane.showMessageDialog(this, "Você derrotou " + professorAtual.getNome() + "!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return;
        }

        // 2. Turno do Professor (escolhe 1 das 3 habilidades aleatoriamente)
        Random random = new Random();
        Habilidade habProf = professorAtual.getHabilidades()[random.nextInt(3)];

        if (habProf.isEhCura()) {
            vidaProfessorAtual = Math.min(professorAtual.getVidaMaxima(), vidaProfessorAtual + habProf.getValor());
            JOptionPane.showMessageDialog(this, professorAtual.getNome() + " usou " + habProf.getNome() + " e se curou!");
        } else {
            vidaJogadorAtual -= habProf.getValor();
            JOptionPane.showMessageDialog(this, professorAtual.getNome() + " usou " + habProf.getNome() + " e causou " + habProf.getValor() + " de dano!");
        }

        if (vidaJogadorAtual <= 0) {
            vidaJogadorAtual = 0;
            atualizarBarras();
            JOptionPane.showMessageDialog(this, "Você foi reprovado (derrotado)!");
            janela.finalizarBatalha(ResultadoBatalha.DERROTA);
            return;
        }

        atualizarBarras();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagemFundo != null) {
            g.drawImage(imagemFundo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}