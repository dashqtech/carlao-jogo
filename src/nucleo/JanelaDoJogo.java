package nucleo;

import batalha.ResultadoBatalha;
import batalha.TelaBatalha;

import mapa.TelaMapa;

import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

//Controla a troca entre as telas e guarda a partida atual
public class JanelaDoJogo extends JFrame {

    private static final String TELA_MENU = "menu";
    private static final String TELA_MAPA = "mapa";
    private static final String TELA_BATALHA = "batalha";
    private static final String TELA_FINAL = "fim";
    private static final String TELA_RECOMPENSA = "recompensa";
    private static final String TELA_HABILIDADES = "habilidades";

    private final CardLayout layout;
    private final JPanel painelPrincipal;
    private Jogador jogador;

    private Professor professorAtual;

    private TelaBatalha telaBatalha;
    private TelaFinal telaFinal;
    private TelaMapa telaMapa;
    private TelaRecompensa telaRecompensa;
    private TelaHabilidades telaHabilidades;
    private boolean conclusaoPendente;

    public JanelaDoJogo() {
        super("Carlão");
        layout = new CardLayout();
        painelPrincipal = new JPanel(layout);

        professorAtual = BancoDeProfessores.todos()[0];

        configurarJanela();
        registrarTelas();
        mostrarTela(TELA_MENU);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1000, 650));
        setMinimumSize(new Dimension(800, 520));
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setContentPane(painelPrincipal);
    }

    private void registrarTelas() {
        //O CardLayout deixa todas as telas no mesmo painel
        TelaInicial telaInicial = new TelaInicial(this);
        telaMapa = new TelaMapa(this);
        telaBatalha = new TelaBatalha(this);
        telaFinal = new TelaFinal(this);
        telaRecompensa = new TelaRecompensa(this);
        telaHabilidades = new TelaHabilidades(this);

        painelPrincipal.add(telaInicial, TELA_MENU);
        painelPrincipal.add(telaMapa, TELA_MAPA);
        painelPrincipal.add(telaBatalha, TELA_BATALHA);
        painelPrincipal.add(telaFinal, TELA_FINAL);
        painelPrincipal.add(telaRecompensa, TELA_RECOMPENSA);
        painelPrincipal.add(telaHabilidades, TELA_HABILIDADES);
    }

    private void mostrarTela(String nome) {
        //O mapa precisa parar o timer quando outra tela aparece
        if (telaMapa != null && !TELA_MAPA.equals(nome)) {
            telaMapa.pausar();
        }
        layout.show(painelPrincipal, nome);
    }

    public void iniciarJogo() {
        jogador = new Jogador("Carlão", 100, 9, 5);
        professorAtual.restaurarVida();
        telaMapa.reiniciarPosicao();
        mostrarMapa();
    }

    public void mostrarMapa() {
        mostrarTela(TELA_MAPA);
        if (jogador != null) {
            telaMapa.preparar(jogador);
        }
    }

    public void iniciarBatalha(String nomeInimigo) {
        if (jogador == null) {
            mostrarTela(TELA_MENU);
            return;
        }

        Professor professorEncontrado = BancoDeProfessores.buscarPorNome(nomeInimigo);
        if (professorEncontrado == null) {
            JOptionPane.showMessageDialog(this, "Professor não encontrado: " + nomeInimigo);
            mostrarMapa();
            return;
        }
        professorAtual = professorEncontrado;

        telaBatalha.preparar(jogador, professorAtual);
        mostrarTela(TELA_BATALHA);
    }

    public void finalizarBatalha(ResultadoBatalha resultado) {
        if (resultado == ResultadoBatalha.FUGA) {
            jogador.restaurarVida();
            professorAtual.restaurarVida();
            mostrarMapa();
            return;
        }

        boolean venceu = resultado == ResultadoBatalha.VITORIA;
        if (venceu) {
            boolean primeiraVitoria = jogador.registrarVitoria(professorAtual.getNome());
            int pontosGanhos = professorAtual.getPontosRecompensa();
            //Toda vitória dá pontos, mas o golpe só é escolhido na primeira
            jogador.ganharPontos(pontosGanhos);
            if (primeiraVitoria) {
                conclusaoPendente =
                        jogador.getQuantidadeProfessoresVencidos()
                                >= BancoDeProfessores.quantidade();
                telaRecompensa.preparar(jogador, professorAtual);
                mostrarTela(TELA_RECOMPENSA);
                return;
            }

            telaFinal.mostrarVitoria(professorAtual.getNome(), null, pontosGanhos);
        } else {
            telaFinal.mostrarDerrota(professorAtual.getNome());
        }
        mostrarTela(TELA_FINAL);
    }

    public void concluirEscolhaRecompensa(String nomeAtaque) {
        if (conclusaoPendente) {
            telaFinal.mostrarVitoriaFinal(jogador.getNome(), BancoDeProfessores.quantidade());
            conclusaoPendente = false;
        } else {
            telaFinal.mostrarVitoria(
                    professorAtual.getNome(), nomeAtaque, professorAtual.getPontosRecompensa());
        }
        mostrarTela(TELA_FINAL);
    }

    public void mostrarHabilidades() {
        if (jogador == null) {
            mostrarTela(TELA_MENU);
            return;
        }
        telaHabilidades.preparar(jogador);
        mostrarTela(TELA_HABILIDADES);
    }

    public void fecharHabilidades() {
        mostrarMapa();
    }

    public void continuarDepoisDoResultado(boolean venceu) {
        jogador.restaurarVida();
        professorAtual.restaurarVida();

        if (venceu) {
            mostrarMapa();
        } else {
            //Mantém o mesmo professor quando o jogador tenta novamente
            iniciarBatalha(professorAtual.getNome());
        }
    }

    public void voltarAoMenu() {
        if (jogador != null) {
            jogador.reiniciarProgresso();
        }
        jogador = null;
        conclusaoPendente = false;
        professorAtual.restaurarVida();
        mostrarTela(TELA_MENU);
    }
}
