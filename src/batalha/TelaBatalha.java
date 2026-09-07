package batalha;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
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
import nucleo.JanelaDoJogo;
import personagens.Ataque;
import personagens.Jogador;
import personagens.Personagem;
import personagens.Professor;

public class TelaBatalha extends JPanel {

    private JLabel labelNomeJogador;
    private JLabel labelNomeProfessor;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraVidaProfessor;
    private JLabel spriteJogador;
    private JLabel spriteProfessor;
    private Image imagemFundo;
    private JButton[] botoesAtaque;

    private Jogador jogadorAtual;
    private Professor professorAtual;

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        carregarImagemFundo();
        montarPersonagens();
        montarAcoes(janela);
    }

    private void carregarImagemFundo() {
        try {
            imagemFundo = ImageIO.read(new File("assets/images/imagemBatalha.png"));
        } catch (Exception excecao) {
            System.out.println("Não foi possível carregar o fundo da batalha");
        }
    }

    private void montarPersonagens() {
        JPanel painelPersonagens = new JPanel(new GridLayout(1, 2, 40, 0));
        painelPersonagens.setOpaque(false);

        JPanel painelJogador = new JPanel(new BorderLayout(0, 8));
        painelJogador.setOpaque(false);
        labelNomeJogador = new JLabel("Carlão", SwingConstants.CENTER);
        barraVidaJogador = criarBarraVida(Color.GREEN);
        spriteJogador = new JLabel(
                new ImageIcon("assets/images/carlao sprites.png"),
                SwingConstants.CENTER);
        painelJogador.add(labelNomeJogador, BorderLayout.NORTH);
        painelJogador.add(spriteJogador, BorderLayout.CENTER);
        painelJogador.add(barraVidaJogador, BorderLayout.SOUTH);

        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        painelProfessor.setOpaque(false);
        labelNomeProfessor = new JLabel("Professor", SwingConstants.CENTER);
        barraVidaProfessor = criarBarraVida(Color.RED);
        spriteProfessor = new JLabel(
                new ImageIcon("assets/images/paiola sprites.png"),
                SwingConstants.CENTER);
        painelProfessor.add(labelNomeProfessor, BorderLayout.NORTH);
        painelProfessor.add(spriteProfessor, BorderLayout.CENTER);
        painelProfessor.add(barraVidaProfessor, BorderLayout.SOUTH);

        painelPersonagens.add(painelJogador);
        painelPersonagens.add(painelProfessor);
        add(painelPersonagens, BorderLayout.CENTER);
    }

    private JProgressBar criarBarraVida(Color cor) {
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setStringPainted(true);
        barra.setForeground(cor);
        return barra;
    }

    private void montarAcoes(JanelaDoJogo janela) {
        JPanel painelAcoes = new JPanel(new GridLayout(2, 3, 8, 8));
        painelAcoes.setBorder(BorderFactory.createTitledBorder("Ações"));

        botoesAtaque = new JButton[4];
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            final int ataqueEscolhido = indice;
            botoesAtaque[indice] = new JButton("Ataque " + (indice + 1));
            botoesAtaque[indice].addActionListener(
                    evento -> realizarTurno(ataqueEscolhido, janela));
            painelAcoes.add(botoesAtaque[indice]);
        }

        JButton defender = new JButton("Defender");
        defender.addActionListener(evento -> defender(janela));
        painelAcoes.add(defender);

        JButton fugir = new JButton("Fugir");
        fugir.addActionListener(evento -> fugir(janela));
        painelAcoes.add(fugir);

        add(painelAcoes, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        jogadorAtual = jogador;
        professorAtual = professor;

        labelNomeJogador.setText(jogador.getNome());
        labelNomeProfessor.setText(professor.getNome());
        spriteProfessor.setIcon(recortarRetrato(professor.getCaminhoImagem()));

        barraVidaJogador.setMaximum(jogador.getVidaMaxima());
        barraVidaProfessor.setMaximum(professor.getVidaMaxima());
        atualizarBotoes();
        atualizarBarras();
    }

    private void atualizarBotoes() {
        Ataque[] ataques = jogadorAtual.getAtaques();
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            if (indice < ataques.length) {
                Ataque ataque = ataques[indice];
                String texto = ataque.getNome() + " (Nv. " + ataque.getNivel() + ")";
                if (ataque.isCura()) {
                    texto += " - Cura";
                }
                botoesAtaque[indice].setText(texto);
                botoesAtaque[indice].setEnabled(true);
            } else {
                botoesAtaque[indice].setText("Indisponível");
                botoesAtaque[indice].setEnabled(false);
            }
        }
    }

    private ImageIcon recortarRetrato(String caminhoImagem) {
        try {
            BufferedImage folhaCompleta = ImageIO.read(new File(caminhoImagem));
            int larguraRecorte = folhaCompleta.getWidth() / 4;
            int alturaRecorte = folhaCompleta.getHeight();
            int posicaoX = folhaCompleta.getWidth() - larguraRecorte;
            BufferedImage retrato = folhaCompleta.getSubimage(
                    posicaoX, 0, larguraRecorte, alturaRecorte);

            int novaAltura = 320;
            int novaLargura = retrato.getWidth() * novaAltura / retrato.getHeight();
            Image imagemEscalada = retrato.getScaledInstance(
                    novaLargura, novaAltura, Image.SCALE_SMOOTH);
            return new ImageIcon(imagemEscalada);
        } catch (Exception excecao) {
            System.out.println("Erro ao carregar o retrato: " + caminhoImagem);
            return new ImageIcon(caminhoImagem);
        }
    }

    private void realizarTurno(int indiceAtaque, JanelaDoJogo janela) {
        if (jogadorAtual == null || professorAtual == null) {
            return;
        }

        Ataque ataque = jogadorAtual.getAtaque(indiceAtaque);
        mostrarResultadoAtaque(jogadorAtual, professorAtual, ataque);

        if (!professorAtual.estaVivo()) {
            jogadorAtual.ganharPontos(1);
            atualizarBarras();
            JOptionPane.showMessageDialog(this,
                    "Você derrotou " + professorAtual.getNome()
                    + " e ganhou 1 ponto de melhoria!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return;
        }

        realizarTurnoProfessor(janela);
    }

    private void defender(JanelaDoJogo janela) {
        if (jogadorAtual == null || professorAtual == null) {
            return;
        }
        jogadorAtual.defender();
        JOptionPane.showMessageDialog(this,
                "Você se defendeu. Sua defesa vale o dobro até o próximo ataque!");
        realizarTurnoProfessor(janela);
    }

    private void fugir(JanelaDoJogo janela) {
        if (jogadorAtual != null && jogadorAtual.fugir()) {
            janela.finalizarBatalha(ResultadoBatalha.FUGA);
            return;
        }
        JOptionPane.showMessageDialog(this, "Não foi possível fugir!");
        realizarTurnoProfessor(janela);
    }

    private void realizarTurnoProfessor(JanelaDoJogo janela) {
        Ataque ataque = professorAtual.sortearAtaque();
        mostrarResultadoAtaque(professorAtual, jogadorAtual, ataque);
        atualizarBarras();

        if (!jogadorAtual.estaVivo()) {
            JOptionPane.showMessageDialog(this, "Você foi reprovado (derrotado)!");
            janela.finalizarBatalha(ResultadoBatalha.DERROTA);
        }
    }

    private void mostrarResultadoAtaque(
            Personagem atacante, Personagem alvo, Ataque ataque) {
        if (ataque.isCura()) {
            int vidaAnterior = atacante.getVida();
            atacante.recuperarVida(ataque.getDano());
            int recuperado = atacante.getVida() - vidaAnterior;
            JOptionPane.showMessageDialog(this,
                    atacante.getNome() + " usou " + ataque.getNome()
                    + " e recuperou " + recuperado + " de vida!");
        } else {
            int vidaAnterior = alvo.getVida();
            atacante.atacar(ataque, alvo);
            int danoCausado = vidaAnterior - alvo.getVida();
            JOptionPane.showMessageDialog(this,
                    atacante.getNome() + " usou " + ataque.getNome()
                    + " e causou " + danoCausado + " de dano!");
        }
        atualizarBarras();
    }

    private void atualizarBarras() {
        if (jogadorAtual == null || professorAtual == null) {
            return;
        }
        barraVidaJogador.setValue(jogadorAtual.getVida());
        barraVidaJogador.setString(
                jogadorAtual.getVida() + " / " + jogadorAtual.getVidaMaxima());
        barraVidaProfessor.setValue(professorAtual.getVida());
        barraVidaProfessor.setString(
                professorAtual.getVida() + " / " + professorAtual.getVidaMaxima());
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        super.paintComponent(grafico);
        if (imagemFundo != null) {
            grafico.drawImage(imagemFundo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
