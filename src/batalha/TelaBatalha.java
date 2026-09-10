package batalha;

import nucleo.JanelaDoJogo;

import personagens.Ataque;
import personagens.Jogador;
import personagens.Personagem;
import personagens.Professor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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

//Monta a tela e controla a ordem das ações de cada batalha
public class TelaBatalha extends JPanel {
    private static final int ALTURA_RETRATO_JOGADOR = 480;
    private static final int ALTURA_RETRATO_PROFESSOR = 420;
    private static final int RECUO_PROFESSOR = 160;
    private static final int ESPACO_NOME_E_VIDA = 75;
    private static final int LIMITE_CURA_POR_BATALHA = 3;

    private JLabel labelNomeJogador;
    private JLabel labelNomeProfessor;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraVidaProfessor;
    private JLabel labelRodada;
    private JLabel labelTurno;
    private JLabel spriteJogador;
    private JLabel spriteProfessor;
    private JPanel painelPersonagens;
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
    private String caminhoRetratoProfessor = "assets/images/paiola sprites.png";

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
        painelPersonagens = new JPanel(new GridLayout(1, 2, 40, 0));
        painelPersonagens.setOpaque(false);

        JPanel painelJogador = new JPanel(new BorderLayout(0, 8));
        painelJogador.setOpaque(false);
        labelNomeJogador = criarNomePersonagem("Carlão");
        barraVidaJogador = criarBarraVida(Color.GREEN);
        spriteJogador =
                new JLabel(
                        recortarRetrato("assets/images/carlao sprites.png", ALTURA_RETRATO_JOGADOR),
                        SwingConstants.CENTER);
        //O Carlão fica na parte da frente da sala
        spriteJogador.setVerticalAlignment(SwingConstants.BOTTOM);
        painelJogador.add(labelNomeJogador, BorderLayout.NORTH);
        painelJogador.add(spriteJogador, BorderLayout.CENTER);
        painelJogador.add(barraVidaJogador, BorderLayout.SOUTH);

        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        painelProfessor.setOpaque(false);
        labelNomeProfessor = criarNomePersonagem("Professor");
        barraVidaProfessor = criarBarraVida(Color.RED);
        spriteProfessor =
                new JLabel(
                        recortarRetrato(
                                caminhoRetratoProfessor, ALTURA_RETRATO_PROFESSOR),
                        SwingConstants.CENTER);
        spriteProfessor.setVerticalAlignment(SwingConstants.BOTTOM);
        //A margem deixa o professor mais alto para manter a profundidade
        spriteProfessor.setBorder(
                BorderFactory.createEmptyBorder(0, 0, RECUO_PROFESSOR, 70));
        painelProfessor.add(labelNomeProfessor, BorderLayout.NORTH);
        painelProfessor.add(spriteProfessor, BorderLayout.CENTER);
        painelProfessor.add(barraVidaProfessor, BorderLayout.SOUTH);

        painelPersonagens.add(painelJogador);
        painelPersonagens.add(painelProfessor);
        add(painelPersonagens, BorderLayout.CENTER);

        //Em telas menores os retratos precisam caber entre o nome e a barra de vida
        painelPersonagens.addComponentListener(
                new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent evento) {
                        atualizarTamanhoRetratos();
                    }
                });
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

        botaoDefender =
                new JButton(
                        "<html><center>Defender<br>Dobra a defesa | 25% de bloquear"
                            + " tudo</center></html>");
        botaoDefender.addActionListener(evento -> defender(janela));
        painelAcoes.add(botaoDefender);

        botaoFugir = new JButton("Fugir");
        botaoFugir.addActionListener(evento -> fugir(janela));
        painelAcoes.add(botaoFugir);

        add(painelAcoes, BorderLayout.SOUTH);
    }

    public void preparar(Jogador jogador, Professor professor) {
        //Reinicia os dados que mudam de uma batalha para outra
        jogadorAtual = jogador;
        professorAtual = professor;

        labelNomeJogador.setText(jogador.getNome());
        labelNomeProfessor.setText(professor.getNome() + "  |  Nível " + professor.getNivel());
        caminhoRetratoProfessor = professor.getCaminhoImagem();
        atualizarTamanhoRetratos();

        barraVidaJogador.setMaximum(jogador.getVidaMaxima());
        barraVidaProfessor.setMaximum(professor.getVidaMaxima());
        rodada = 1;
        usosCuraJogador = 0;
        usosCuraProfessor = 0;
        aguardandoJogador = true;
        atualizarBotoes();
        atualizarBarras();
        atualizarIndicadorTurno(textoEscolhaAcao());
        habilitarControles(true);
    }

    private void atualizarTamanhoRetratos() {
        int alturaDisponivel = painelPersonagens.getHeight() - ESPACO_NOME_E_VIDA;
        if (alturaDisponivel <= 0) {
            return;
        }

        //Mantém o tamanho original no monitor e reduz apenas quando não cabe
        int alturaJogador = Math.min(ALTURA_RETRATO_JOGADOR, alturaDisponivel);
        double escala = alturaJogador / (double) ALTURA_RETRATO_JOGADOR;
        int alturaProfessor = (int) Math.round(ALTURA_RETRATO_PROFESSOR * escala);
        int recuoProfessor =
                Math.min(RECUO_PROFESSOR, Math.max(0, alturaDisponivel - alturaProfessor));

        spriteJogador.setIcon(
                recortarRetrato("assets/images/carlao sprites.png", alturaJogador));
        spriteProfessor.setIcon(
                recortarRetrato(caminhoRetratoProfessor, alturaProfessor));
        spriteProfessor.setBorder(
                BorderFactory.createEmptyBorder(0, 0, recuoProfessor, 70));
    }

    private void atualizarBotoes() {
        //Mostra o dano normal contra o professor desta batalha
        Ataque[] ataques = jogadorAtual.getAtaques();
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            if (indice < ataques.length) {
                Ataque ataque = ataques[indice];
                String informacao;
                int danoPrevisto = 0;
                if (ataque.isCura()) {
                    int restantes = LIMITE_CURA_POR_BATALHA - usosCuraJogador;
                    if (jogadorAtual.getVida() >= jogadorAtual.getVidaMaxima()) {
                        informacao = "CURA | Recupera " + ataque.getDano() + " | VIDA CHEIA";
                    } else {
                        informacao =
                                "CURA | Recupera "
                                        + ataque.getDano()
                                        + " | Usos restantes: "
                                        + restantes;
                    }
                } else {
                    danoPrevisto = jogadorAtual.calcularDano(ataque, professorAtual);
                    informacao =
                            "Dano: "
                                    + danoPrevisto
                                    + "<br>Crítico: "
                                    + Personagem.getChanceBonusAtaque()
                                    + "%";
                }
                botoesAtaque[indice].setText(
                        "<html><center>"
                                + ataque.getNome()
                                + " - Nv. "
                                + ataque.getNivel()
                                + "<br>"
                                + informacao
                                + "</center></html>");
                botoesAtaque[indice].setToolTipText(
                        ataque.isCura()
                                ? "Habilidade de cura: recupera " + ataque.getDano() + " de vida"
                                : "Dano normal contra "
                                        + professorAtual.getNome()
                                        + ": "
                                        + danoPrevisto
                                        + ". Crítico e defesa ativa podem mudar o total.");
                botoesAtaque[indice].setEnabled(
                        aguardandoJogador
                                && (!ataque.isCura()
                                        || usosCuraJogador < LIMITE_CURA_POR_BATALHA
                                                && jogadorAtual.getVida()
                                                        < jogadorAtual.getVidaMaxima()));
            } else {
                botoesAtaque[indice].setText("Indisponível");
                botoesAtaque[indice].setToolTipText(null);
                botoesAtaque[indice].setEnabled(false);
            }
        }
    }

    private ImageIcon recortarRetrato(String caminhoImagem, int novaAltura) {
        try {
            BufferedImage folhaCompleta = ImageIO.read(new File(caminhoImagem));
            BufferedImage retrato;
            //Algumas imagens têm vários desenhos lado a lado
            if (folhaCompleta.getWidth() > folhaCompleta.getHeight()) {
                int posicaoX = encontrarInicioRetratoFrontal(folhaCompleta);
                int larguraRecorte = folhaCompleta.getWidth() - posicaoX;
                retrato =
                        folhaCompleta.getSubimage(
                                posicaoX, 0, larguraRecorte, folhaCompleta.getHeight());
            } else {
                retrato = folhaCompleta;
            }
            retrato = removerEspacoTransparente(retrato);

            int novaLargura = retrato.getWidth() * novaAltura / retrato.getHeight();
            Image imagemEscalada =
                    retrato.getScaledInstance(novaLargura, novaAltura, Image.SCALE_SMOOTH);
            return new ImageIcon(imagemEscalada);
        } catch (Exception excecao) {
            System.out.println("Erro ao carregar o retrato: " + caminhoImagem);
            return new ImageIcon(caminhoImagem);
        }
    }

    private int encontrarInicioRetratoFrontal(BufferedImage folha) {
        //Procura uma faixa transparente que separa os desenhos da imagem
        int inicioBusca = folha.getWidth() * 55 / 100;
        int fimBusca = folha.getWidth() * 80 / 100;
        int inicioFaixa = -1;
        int melhorFim = -1;
        int maiorFaixa = 0;

        for (int x = inicioBusca; x <= fimBusca; x++) {
            if (colunaTransparente(folha, x)) {
                if (inicioFaixa < 0) {
                    inicioFaixa = x;
                }
            } else if (inicioFaixa >= 0) {
                int tamanho = x - inicioFaixa;
                if (tamanho > maiorFaixa) {
                    maiorFaixa = tamanho;
                    melhorFim = x;
                }
                inicioFaixa = -1;
            }
        }

        if (inicioFaixa >= 0 && fimBusca - inicioFaixa + 1 > maiorFaixa) {
            melhorFim = fimBusca + 1;
            maiorFaixa = fimBusca - inicioFaixa + 1;
        }

        if (maiorFaixa >= 3 && melhorFim < folha.getWidth()) {
            return melhorFim;
        }
        return folha.getWidth() * 3 / 4;
    }

    private boolean colunaTransparente(BufferedImage imagem, int x) {
        for (int y = 0; y < imagem.getHeight(); y++) {
            if ((imagem.getRGB(x, y) >>> 24) > 10) {
                return false;
            }
        }
        return true;
    }

    private BufferedImage removerEspacoTransparente(BufferedImage imagem) {
        //Encontra as bordas visíveis para o retrato não ficar pequeno
        int menorX = imagem.getWidth();
        int menorY = imagem.getHeight();
        int maiorX = -1;
        int maiorY = -1;

        for (int y = 0; y < imagem.getHeight(); y++) {
            for (int x = 0; x < imagem.getWidth(); x++) {
                int alpha = imagem.getRGB(x, y) >>> 24;
                if (alpha > 10) {
                    menorX = Math.min(menorX, x);
                    menorY = Math.min(menorY, y);
                    maiorX = Math.max(maiorX, x);
                    maiorY = Math.max(maiorY, y);
                }
            }
        }

        if (maiorX < menorX || maiorY < menorY) {
            return imagem;
        }

        int margem = 4;
        menorX = Math.max(0, menorX - margem);
        menorY = Math.max(0, menorY - margem);
        maiorX = Math.min(imagem.getWidth() - 1, maiorX + margem);
        maiorY = Math.min(imagem.getHeight() - 1, maiorY + margem);
        return imagem.getSubimage(menorX, menorY, maiorX - menorX + 1, maiorY - menorY + 1);
    }

    private void realizarTurno(int indiceAtaque, JanelaDoJogo janela) {
        if (!podeJogadorAgir()) {
            return;
        }

        Ataque ataque = jogadorAtual.getAtaque(indiceAtaque);
        if (ataque.isCura() && usosCuraJogador >= LIMITE_CURA_POR_BATALHA) {
            JOptionPane.showMessageDialog(this, "O limite de 3 curas desta batalha já foi usado.");
            return;
        }
        if (ataque.isCura() && jogadorAtual.getVida() >= jogadorAtual.getVidaMaxima()) {
            JOptionPane.showMessageDialog(this, "A vida do Carlão já está cheia.");
            return;
        }
        resolverRodada(ataque, false, janela);
    }

    private void defender(JanelaDoJogo janela) {
        if (!podeJogadorAgir()) {
            return;
        }
        resolverRodada(null, true, janela);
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
        resolverRodada(null, false, janela);
    }

    private void resolverRodada(
            Ataque ataqueJogador, boolean jogadorVaiDefender, JanelaDoJogo janela) {
        //Bloqueia os botões para nenhuma ação acontecer duas vezes
        aguardandoJogador = false;
        habilitarControles(false);

        boolean ataqueOfensivo =
                ataqueJogador != null && !ataqueJogador.isCura() && !jogadorVaiDefender;
        boolean professorVaiDefender = ataqueOfensivo && professorAtual.deveDefender();
        if (professorVaiDefender) {
            professorAtual.defender();
            atualizarIndicadorTurno(professorAtual.getNome() + " escolheu se defender");
            JOptionPane.showMessageDialog(
                    this,
                    professorAtual.getNome()
                            + " se defendeu. A defesa foi dobrada e há "
                            + Personagem.getChanceBloqueioTotal()
                            + "% de chance de bloquear todo o dano.");
        }

        executarAcaoJogador(ataqueJogador, jogadorVaiDefender);
        //A rodada termina na hora se alguém ficar sem vida
        if (finalizarSeNecessario(janela)) {
            return;
        }

        if (!professorVaiDefender) {
            executarAcaoProfessor();
            if (finalizarSeNecessario(janela)) {
                return;
            }
        }

        rodada++;
        aguardandoJogador = true;
        atualizarBotoes();
        atualizarIndicadorTurno(textoEscolhaAcao());
        habilitarControles(true);
    }

    private void executarAcaoJogador(Ataque ataque, boolean defender) {
        if (!jogadorAtual.estaVivo()) {
            return;
        }
        atualizarIndicadorTurno("Vez de " + jogadorAtual.getNome());
        if (defender) {
            jogadorAtual.defender();
            JOptionPane.showMessageDialog(
                    this,
                    "Você se defendeu. Sua defesa vale o dobro até o próximo ataque"
                            + " e pode bloquear todo o dano em "
                            + Personagem.getChanceBloqueioTotal()
                            + "% das vezes!");
        } else if (ataque != null) {
            if (ataque.isCura()) {
                usosCuraJogador++;
            }
            mostrarResultadoAtaque(jogadorAtual, professorAtual, ataque);
        }
    }

    private void executarAcaoProfessor() {
        if (!professorAtual.estaVivo()) {
            return;
        }
        atualizarIndicadorTurno("Vez de " + professorAtual.getNome());
        boolean podeCurar =
                usosCuraProfessor < LIMITE_CURA_POR_BATALHA
                        && professorAtual.getVida() < professorAtual.getVidaMaxima()
                        && professorAtual.getVida() <= professorAtual.getVidaMaxima() * 70 / 100;
        //O professor só pode sortear cura quando está com pouca vida
        Ataque ataque = professorAtual.sortearAtaque(podeCurar);
        if (ataque.isCura()) {
            usosCuraProfessor++;
        }
        mostrarResultadoAtaque(professorAtual, jogadorAtual, ataque);
    }

    private boolean finalizarSeNecessario(JanelaDoJogo janela) {
        atualizarBarras();
        if (!professorAtual.estaVivo()) {
            atualizarIndicadorTurno("Vitória de " + jogadorAtual.getNome());
            JOptionPane.showMessageDialog(this, "Você derrotou " + professorAtual.getNome() + "!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return true;
        }
        if (!jogadorAtual.estaVivo()) {
            atualizarIndicadorTurno("Derrota de " + jogadorAtual.getNome());
            JOptionPane.showMessageDialog(this, "Você foi reprovado (derrotado)!");
            janela.finalizarBatalha(ResultadoBatalha.DERROTA);
            return true;
        }
        return false;
    }

    private String textoEscolhaAcao() {
        return "Vez do Carlão: escolha uma ação";
    }

    private void mostrarResultadoAtaque(Personagem atacante, Personagem alvo, Ataque ataque) {
        String nomeDoAtaque = ataque.getNome() + " (Nv. " + ataque.getNivel() + ")";
        if (ataque.isCura()) {
            int vidaAnterior = atacante.getVida();
            atacante.recuperarVida(ataque.getDano());
            int recuperado = atacante.getVida() - vidaAnterior;
            JOptionPane.showMessageDialog(
                    this,
                    atacante.getNome()
                            + " usou "
                            + nomeDoAtaque
                            + " e recuperou "
                            + recuperado
                            + " de vida!");
        } else {
            //Guarda os valores separados para explicar o dano na mensagem
            boolean defesaAtiva = alvo.estaDefendendo();
            int danoCausado = atacante.atacar(ataque, alvo);
            int bonusAtaque = atacante.getUltimoBonusAtaque();
            if (alvo.bloqueouUltimoAtaque()) {
                JOptionPane.showMessageDialog(
                        this,
                        alvo.getNome()
                                + " bloqueou completamente o golpe "
                                + nomeDoAtaque
                                + " de "
                                + atacante.getNome()
                                + " e não sofreu dano!");
                atualizarBarras();
                return;
            }
            int reducaoDefesa = alvo.getUltimaReducaoDefesa();
            String defesa =
                    defesaAtiva ? " A defesa reduziu " + reducaoDefesa + " ponto(s) do dano." : "";
            String bonus =
                    bonusAtaque > 0
                            ? " ATAQUE CRÍTICO! Dano calculado "
                                    + atacante.getUltimoDanoBase()
                                    + " + bônus aleatório "
                                    + bonusAtaque
                                    + "."
                            : " Dano calculado: " + atacante.getUltimoDanoBase() + ".";
            int danoCalculado = atacante.getUltimoDanoBase() + bonusAtaque;
            int danoDepoisDefesa = danoCalculado - reducaoDefesa;
            String limiteVida =
                    danoCausado < danoDepoisDefesa ? " O restante excedeu a vida do alvo." : "";
            JOptionPane.showMessageDialog(
                    this,
                    atacante.getNome()
                            + " usou "
                            + nomeDoAtaque
                            + " e causou "
                            + danoCausado
                            + " de dano!"
                            + bonus
                            + defesa
                            + limiteVida);
        }
        atualizarBarras();
    }

    private boolean podeJogadorAgir() {
        return aguardandoJogador && jogadorAtual != null && professorAtual != null;
    }

    private void atualizarIndicadorTurno(String texto) {
        labelRodada.setText("RODADA " + rodada);
        labelTurno.setText(texto);
        repaint();
    }

    private void habilitarControles(boolean habilitado) {
        Ataque[] ataques = jogadorAtual == null ? new Ataque[0] : jogadorAtual.getAtaques();
        for (int indice = 0; indice < botoesAtaque.length; indice++) {
            boolean disponivel = indice < ataques.length;
            if (disponivel && ataques[indice].isCura()) {
                disponivel =
                        usosCuraJogador < LIMITE_CURA_POR_BATALHA
                                && jogadorAtual.getVida() < jogadorAtual.getVidaMaxima();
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
        barraVidaJogador.setString(jogadorAtual.getVida() + " / " + jogadorAtual.getVidaMaxima());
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
