package batalha;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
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
import util.ImagemUtil;

public class TelaBatalha extends JPanel {
    private static final int ALTURA_RETRATO_BATALHA = 450;
    private static final int LARGURA_MAXIMA_RETRATO = 360;
    private static final int LIMITE_CURA_POR_BATALHA = 3;

    private JLabel labelNomeJogador;
    private JLabel labelNomeProfessor;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraVidaProfessor;
    private JLabel labelRodada;
    private JLabel labelTurno;
    private JLabel spriteJogador;
    private JLabel spriteProfessor;
    private Image imagemFundo;
    private JButton[] botoesAtaque;
    private JButton botaoDefender;
    private JButton botaoFugir;

    private Jogador jogadorAtual;
    private Professor professorAtual;
    private int rodada;
    private boolean aguardandoJogador;
    private int usosCuraJogador;
    private int usosCuraProfessor;

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        carregarImagemFundo();
        montarIndicadorTurno();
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
        labelNomeJogador = criarNomePersonagem("Carlão");
        barraVidaJogador = criarBarraVida(Color.GREEN);
        spriteJogador = new JLabel(
                recortarRetrato("assets/images/carlao sprites.png"),
                SwingConstants.CENTER);
        spriteJogador.setVerticalAlignment(SwingConstants.BOTTOM);
        painelJogador.add(labelNomeJogador, BorderLayout.NORTH);
        painelJogador.add(spriteJogador, BorderLayout.CENTER);
        painelJogador.add(barraVidaJogador, BorderLayout.SOUTH);

        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        painelProfessor.setOpaque(false);
        labelNomeProfessor = criarNomePersonagem("Professor");
        barraVidaProfessor = criarBarraVida(Color.RED);
        spriteProfessor = new JLabel(
                new ImageIcon("assets/images/paiola sprites.png"),
                SwingConstants.CENTER);
        spriteProfessor.setVerticalAlignment(SwingConstants.BOTTOM);
        painelProfessor.add(labelNomeProfessor, BorderLayout.NORTH);
        painelProfessor.add(spriteProfessor, BorderLayout.CENTER);
        painelProfessor.add(barraVidaProfessor, BorderLayout.SOUTH);

        painelPersonagens.add(painelJogador);
        painelPersonagens.add(painelProfessor);
        add(painelPersonagens, BorderLayout.CENTER);
    }

    private void montarIndicadorTurno() {
        JPanel painelTurno = new JPanel(new GridLayout(2, 1, 0, 2));
        painelTurno.setBackground(new Color(18, 22, 32, 230));
        painelTurno.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        labelRodada = new JLabel("RODADA 1", SwingConstants.CENTER);
        labelRodada.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        labelRodada.setForeground(new Color(255, 213, 79));

        labelTurno = new JLabel("Prepare-se", SwingConstants.CENTER);
        labelTurno.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        labelTurno.setForeground(Color.WHITE);

        painelTurno.add(labelRodada);
        painelTurno.add(labelTurno);
        add(painelTurno, BorderLayout.NORTH);
    }

    private JLabel criarNomePersonagem(String nome) {
        JLabel label = new JLabel(nome, SwingConstants.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        label.setBackground(new Color(18, 22, 32, 220));
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return label;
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

        botaoDefender = new JButton("Defender");
        botaoDefender.addActionListener(evento -> defender(janela));
        painelAcoes.add(botaoDefender);

        botaoFugir = new JButton("Fugir");
        botaoFugir.addActionListener(evento -> fugir(janela));
        painelAcoes.add(botaoFugir);

        add(painelAcoes, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        jogadorAtual = jogador;
        professorAtual = professor;

        labelNomeJogador.setText(jogador.getNome());
        labelNomeProfessor.setText(professor.getNome()
                + "  |  NÍVEL " + professor.getNivel());
        spriteProfessor.setIcon(recortarRetrato(professor.getCaminhoImagem()));

        barraVidaJogador.setMaximum(jogador.getVidaMaxima());
        barraVidaProfessor.setMaximum(professor.getVidaMaxima());
        rodada = 1;
        usosCuraJogador = 0;
        usosCuraProfessor = 0;
        aguardandoJogador = true;
        atualizarBotoes();
        atualizarBarras();
        atualizarIndicadorTurno("Vez de " + jogador.getNome());
        habilitarControles(true);
    }

    private void atualizarBotoes() {
        Ataque[] ataques = jogadorAtual.getAtaques();
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            if (indice < ataques.length) {
                Ataque ataque = ataques[indice];
                String texto = ataque.getNome()
                        + " (Nv. " + ataque.getNivel() + ")";
                if (ataque.isCura()) {
                    int restantes = LIMITE_CURA_POR_BATALHA - usosCuraJogador;
                    texto += " - Cura " + ataque.getDano()
                            + " (" + restantes + " restantes)";
                } else {
                    texto += " - Dano "
                            + jogadorAtual.calcularDano(
                                    ataque, professorAtual);
                }
                botoesAtaque[indice].setText(texto);
                botoesAtaque[indice].setEnabled(
                        aguardandoJogador
                        && (!ataque.isCura()
                        || usosCuraJogador < LIMITE_CURA_POR_BATALHA));
            } else {
                botoesAtaque[indice].setText("Indisponível");
                botoesAtaque[indice].setEnabled(false);
            }
        }
    }

    private ImageIcon recortarRetrato(String caminhoImagem) {
        try {
            BufferedImage folhaCompleta = ImageIO.read(new File(caminhoImagem));
            BufferedImage retrato;
            if (folhaCompleta.getWidth() > folhaCompleta.getHeight()) {
                int larguraRecorte = folhaCompleta.getWidth() / 4;
                int posicaoX = folhaCompleta.getWidth() - larguraRecorte;
                retrato = folhaCompleta.getSubimage(
                        posicaoX, 0, larguraRecorte, folhaCompleta.getHeight());
            } else {
                retrato = folhaCompleta;
            }
            retrato = ImagemUtil.recortarMaiorComponente(retrato);

            double escala = Math.min(
                    ALTURA_RETRATO_BATALHA / (double) retrato.getHeight(),
                    LARGURA_MAXIMA_RETRATO / (double) retrato.getWidth());
            int novaAltura = (int) Math.round(retrato.getHeight() * escala);
            int novaLargura = (int) Math.round(retrato.getWidth() * escala);
            Image imagemEscalada = retrato.getScaledInstance(
                    novaLargura, novaAltura, Image.SCALE_SMOOTH);
            return new ImageIcon(imagemEscalada);
        } catch (Exception excecao) {
            System.out.println("Erro ao carregar o retrato: " + caminhoImagem);
            return new ImageIcon(caminhoImagem);
        }
    }

    private void realizarTurno(int indiceAtaque, JanelaDoJogo janela) {
        if (!podeJogadorAgir()) {
            return;
        }

        Ataque ataque = jogadorAtual.getAtaque(indiceAtaque);
        if (ataque.isCura()
                && usosCuraJogador >= LIMITE_CURA_POR_BATALHA) {
            JOptionPane.showMessageDialog(this,
                    "O limite de 3 curas desta batalha já foi usado.");
            return;
        }

        aguardandoJogador = false;
        habilitarControles(false);
        if (ataque.isCura()) {
            usosCuraJogador++;
            atualizarBotoes();
        }
        mostrarResultadoAtaque(jogadorAtual, professorAtual, ataque);

        if (!professorAtual.estaVivo()) {
            atualizarBarras();
            atualizarIndicadorTurno("Vitória de " + jogadorAtual.getNome());
            JOptionPane.showMessageDialog(this,
                    "Você derrotou " + professorAtual.getNome() + "!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return;
        }

        realizarTurnoProfessor(janela);
    }

    private void defender(JanelaDoJogo janela) {
        if (!podeJogadorAgir()) {
            return;
        }
        aguardandoJogador = false;
        habilitarControles(false);
        jogadorAtual.defender();
        atualizarIndicadorTurno("Defesa ativa: " + jogadorAtual.getNome());
        JOptionPane.showMessageDialog(this,
                "Você se defendeu. Sua defesa vale o dobro até o próximo ataque!");
        realizarTurnoProfessor(janela);
    }

    private void fugir(JanelaDoJogo janela) {
        if (!podeJogadorAgir()) {
            return;
        }
        aguardandoJogador = false;
        habilitarControles(false);

        if (jogadorAtual.fugir()) {
            atualizarIndicadorTurno("Batalha encerrada: fuga");
            janela.finalizarBatalha(ResultadoBatalha.FUGA);
            return;
        }
        JOptionPane.showMessageDialog(this, "Não foi possível fugir!");
        realizarTurnoProfessor(janela);
    }

    private void realizarTurnoProfessor(JanelaDoJogo janela) {
        atualizarIndicadorTurno("Vez de " + professorAtual.getNome());
        boolean podeCurar = usosCuraProfessor < LIMITE_CURA_POR_BATALHA
                && professorAtual.getVida()
                <= professorAtual.getVidaMaxima() * 70 / 100;
        Ataque ataque = professorAtual.sortearAtaque(podeCurar);
        if (ataque.isCura()) {
            usosCuraProfessor++;
        }
        mostrarResultadoAtaque(professorAtual, jogadorAtual, ataque);
        atualizarBarras();

        if (!jogadorAtual.estaVivo()) {
            atualizarIndicadorTurno("Derrota de " + jogadorAtual.getNome());
            JOptionPane.showMessageDialog(this, "Você foi reprovado (derrotado)!");
            janela.finalizarBatalha(ResultadoBatalha.DERROTA);
            return;
        }

        rodada++;
        aguardandoJogador = true;
        atualizarIndicadorTurno("Vez de " + jogadorAtual.getNome());
        habilitarControles(true);
    }

    private void mostrarResultadoAtaque(
            Personagem atacante, Personagem alvo, Ataque ataque) {
        String nomeDoAtaque = ataque.getNome()
                + " (Nv. " + ataque.getNivel() + ")";
        if (ataque.isCura()) {
            int vidaAnterior = atacante.getVida();
            atacante.recuperarVida(ataque.getDano());
            int recuperado = atacante.getVida() - vidaAnterior;
            JOptionPane.showMessageDialog(this,
                    atacante.getNome() + " usou " + nomeDoAtaque
                    + " e recuperou " + recuperado + " de vida!");
        } else {
            boolean defesaAtiva = alvo.estaDefendendo();
            int bonusDefesa = alvo.getDefesa() - alvo.getDefesaBase();
            int vidaAnterior = alvo.getVida();
            int danoCalculado = atacante.atacar(ataque, alvo);
            int danoCausado = vidaAnterior - alvo.getVida();
            int bonusAtaque = atacante.getUltimoBonusAtaque();
            String defesa = defesaAtiva
                    ? " A defesa adicionou " + bonusDefesa
                            + " pontos de proteção."
                    : "";
            String bonus = bonusAtaque > 0
                    ? " ATAQUE CRÍTICO! Dano-base "
                            + atacante.getUltimoDanoBase()
                            + " + bônus aleatório " + bonusAtaque + "."
                    : " Dano-base: " + atacante.getUltimoDanoBase() + ".";
            String limiteVida = danoCausado < danoCalculado
                    ? " O restante excedeu a vida do alvo."
                    : "";
            JOptionPane.showMessageDialog(this,
                    atacante.getNome() + " usou " + nomeDoAtaque
                    + " e causou " + danoCausado + " de dano!"
                    + bonus + defesa + limiteVida);
        }
        atualizarBarras();
    }

    private boolean podeJogadorAgir() {
        return aguardandoJogador
                && jogadorAtual != null
                && professorAtual != null;
    }

    private void atualizarIndicadorTurno(String texto) {
        labelRodada.setText("RODADA " + rodada);
        labelTurno.setText(texto);
        repaint();
    }

    private void habilitarControles(boolean habilitado) {
        Ataque[] ataques = jogadorAtual == null
                ? new Ataque[0]
                : jogadorAtual.getAtaques();
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            boolean disponivel = indice < ataques.length;
            if (disponivel && ataques[indice].isCura()) {
                disponivel = usosCuraJogador < LIMITE_CURA_POR_BATALHA;
            }
            botoesAtaque[indice].setEnabled(habilitado && disponivel);
        }
        botaoDefender.setEnabled(habilitado);
        botaoFugir.setEnabled(habilitado);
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
