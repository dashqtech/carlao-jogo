package batalha;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import nucleo.JanelaDoJogo;
import personagens.Jogador;
import personagens.Professor;
import javax.swing.ImageIcon;

// Tela temporária usada para testar a batalha.
public class TelaBatalha extends JPanel {


    private JLabel labelNomeJogador;
    private JLabel labelNomeProfessor;
    private JProgressBar barraVidaJogador;
    private JProgressBar barraVidaProfessor;

    // isso aqui vai mudar ainda
    private int vidaJogadorAtual = 100;
    private int vidaProfessorAtual = 100;

    public TelaBatalha(JanelaDoJogo janela) {
        setLayout(new BorderLayout(16,16));
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel painelPersonagens = new JPanel(new GridLayout(1, 2, 40, 0));

        // parte do carlao
        JPanel painelJogador = new JPanel(new BorderLayout(0, 8));
        labelNomeJogador = new JLabel("Carlao", SwingConstants.CENTER);
        barraVidaJogador = new JProgressBar(0, 100);
        barraVidaJogador.setStringPainted(true);
        barraVidaJogador.setForeground(Color.GREEN);

        ImageIcon imagemCarlao = new ImageIcon("assets/images/carlao sprites.png");
        JLabel spriteCarlao = new JLabel(imagemCarlao, SwingConstants.CENTER);

        painelJogador.add(labelNomeJogador, BorderLayout.NORTH);
        painelJogador.add(spriteCarlao, BorderLayout.CENTER);
        painelJogador.add(barraVidaJogador, BorderLayout.SOUTH);

        // parte do professor
        JPanel painelProfessor = new JPanel(new BorderLayout(0, 8));
        labelNomeProfessor = new JLabel("Professor", SwingConstants.CENTER);
        barraVidaProfessor = new JProgressBar(0, 100);
        barraVidaProfessor.setStringPainted(true);
        barraVidaProfessor.setForeground(Color.RED);

        // isso aqui preciso pensar em algo pra mudar dependendo do professor mas por enquanto vo deixar qlqr um pra testar
        ImageIcon imagemProfessor = new ImageIcon("assets/images/paiola sprites.png");
        JLabel spriteProfessor = new JLabel(imagemProfessor, SwingConstants.CENTER);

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

        // Exemplo: Substitua 100 por jogador.getVidaMaxima() se existir
        barraVidaJogador.setMaximum(100);
        barraVidaProfessor.setMaximum(100);

        // Resetando a vida para o teste
        vidaJogadorAtual = 100;
        vidaProfessorAtual = 100;
        atualizarBarras();
    }

    private void atualizarBarras() {
        barraVidaJogador.setValue(vidaJogadorAtual);
        barraVidaJogador.setString(vidaJogadorAtual + " / " + barraVidaJogador.getMaximum());

        barraVidaProfessor.setValue(vidaProfessorAtual);
        barraVidaProfessor.setString(vidaProfessorAtual + " / " + barraVidaProfessor.getMaximum());
    }

    // Lógica básica para simular o vai-e-vem da batalha
    private void realizarTurno(JanelaDoJogo janela) {
        // 1. Jogador ataca
        int danoNoProfessor = 25; // Substituir pela fórmula de ataque real
        vidaProfessorAtual -= danoNoProfessor;

        if (vidaProfessorAtual <= 0) {
            vidaProfessorAtual = 0;
            atualizarBarras();
            JOptionPane.showMessageDialog(this, "Você derrotou o professor!");
            janela.finalizarBatalha(ResultadoBatalha.VITORIA);
            return;
        }

        // 2. Professor contra-ataca (se ainda estiver vivo)
        int danoNoJogador = 15; // Substituir pela inteligência do inimigo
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
}
