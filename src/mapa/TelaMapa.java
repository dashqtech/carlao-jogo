package mapa;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import nucleo.JanelaDoJogo;

// Tela temporária do mapa.
public class TelaMapa extends JPanel implements ActionListener{

    private JanelaDoJogo janela;
    private Timer timer;
    private int jogadorX=160;
    private int jogadorY=160;
    private int cameraX=0;
    private int cameraY=0;
    private int vel=4;
    private boolean cima;
    private boolean baixo;
    private boolean direita;
    private boolean esquerda;
    private PersonagemMapa carlao;
    private ProfessorMapa[] prof;
    private final int CIMA =0;
    private final int BAIXO =1;
    private final int ESQUERDA=2;
    private final int DIREITA=3;
    private int mapaAtual=0;
    private final int MAPA_PADRAO=0;
    private final int GINASIO_ANDREA=1;
    private final int GINASIO_CLAYTON=2;
    private final int GINASIO_PEREA=3;
    private final int GINASIO_PAIOLA=4;
    private final int GINASIO_HERCULES=5;
    private final int GINASIO_PAPA=6;

    private final int TILE = 32;

    private int[][] mapa = {
        {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,2,2,2,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,2,2,2,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,2,2,2,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2},
        {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2}
    };

    public TelaMapa(JanelaDoJogo janela){
        this.janela=janela;
        setFocusable(true);
        configurarTeclas();
        carlao =new PersonagemMapa("assets/images/carlao_mov.png", jogadorX, jogadorY);
        criarProfessor();
        timer= new Timer(16, this);
        timer.start();
    }
    private void criarProfessor(){
        prof= new ProfessorMapa[6];
        prof[0]=new ProfessorMapa("Andrea", 350, 150, new ImageIcon("assets/images/professores/andrea.png").getImage());
        prof[1]=new ProfessorMapa("Clayton", 350, 150, new ImageIcon("assets/images/professores/clayon.png").getImage());
        prof[2]=new ProfessorMapa("Perea", 350, 150, new ImageIcon("assets/images/professores/perea.png").getImage());
        prof[3]=new ProfessorMapa("Paiola", 350, 150, new ImageIcon("assets/images/professores/paiola.png").getImage());
        prof[4]=new ProfessorMapa("Herculao", 350, 150, new ImageIcon("assets/images/professores/herculao.png").getImage());
        prof[5]=new ProfessorMapa("Papa", 350, 150, new ImageIcon("assets/images/professores/papa.png").getImage());
    }
    private boolean podeAndar(int x, int y){
        if(!podeAndarMapa(x, y)){
            return false;
        }
        if(colideProfessor(x, y)){
            return false;
        }

        return true;
        
    }
    private void configurarTeclas(){
        InputMap input= getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap action = getActionMap();

        input.put(KeyStroke.getKeyStroke("pressed W"), "cimaPressionado");
        input.put(KeyStroke.getKeyStroke("released W"), "cimaSolto");
        input.put(KeyStroke.getKeyStroke("pressed S"), "baixoPressionado");
        input.put(KeyStroke.getKeyStroke("released S"), "baixoSolto");
        input.put(KeyStroke.getKeyStroke("pressed D"), "direitaPressionado");
        input.put(KeyStroke.getKeyStroke("released D"), "direitaSolto");
        input.put(KeyStroke.getKeyStroke("pressed A"), "esquerdaPressionado");
        input.put(KeyStroke.getKeyStroke("released A"), "esquerdaSolto");
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_E,0, false),"interagir");

        // fazendo as teclas de movi funcionarem

        action.put("cimaPressionado", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                cima = true;;
            }
        });

        action.put("cimaSolto", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                cima = false;
            }
        });

        action.put("baixoPressionado", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                baixo = true;
            }
        });

        action.put("baixoSolto", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                baixo = false;
            }
        });

        action.put("direitaPressionado", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                direita = true;
            }
        });

        action.put("direitaSolto", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                direita = false;
            }
        });

        action.put("esquerdaPressionado", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                esquerda = true;
            }
        });

        action.put("esquerdaSolto", new AbstractAction() {
            public void actionPerformed ( ActionEvent e){
                esquerda = false;
            }
        });
        action.put("interagir", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                System.out.println("E FOI PRESSIONADO");
                interagir();
            }
        }
        );


    }
    private boolean podeAndarMapa(int x, int y){
        int centroX=x+16;
        int centroY=y+24;
        int col = centroX/TILE;
        int lin =centroY/TILE;
        if(lin<0 || lin>=mapa.length || col<0 || col>+mapa[0].length){
            return false;
        }
        int tipo = mapa[lin][col];
        if(tipo==2){
            return false;
        }
        if(tipo==3){
            return false;
        }
        if(tipo==4){
            return false;
        }
        return true;

    }
    private boolean colideProfessor(int x, int y){
        Rectangle jogador =
                new Rectangle(
                        x + 8,
                        y + 20,
                        16,
                        12
                );
        for (ProfessorMapa professor : prof) {
            Rectangle areaProfessor =
                    new Rectangle(
                            professor.getX(),
                            professor.getY(),
                            32,
                            32
                    );
            if (jogador.intersects(areaProfessor)) {
                return true;
            }
        }
        return false;
    }

    private void atualizarJogador(){
        if(cima){
            int novoY = jogadorY - vel;
            if (podeAndar(jogadorX, novoY)) {
                jogadorY = novoY;
            }
            carlao.setDirecao(CIMA);
        }
        if(baixo){
            int novoY = jogadorY + vel;
            if (podeAndar(jogadorX, novoY)) {
                jogadorY = novoY;
            }
            carlao.setDirecao(BAIXO);
        }
        if(direita){
            int novoX = jogadorX + vel;
            if (podeAndar(novoX, jogadorY)) {
                jogadorX = novoX;
            }
            carlao.setDirecao(DIREITA);
        }
        if(esquerda){
            int novoX = jogadorX - vel;
            if (podeAndar(novoX, jogadorY)) {
                jogadorX = novoX;
            }
            carlao.setDirecao(ESQUERDA);
        }
        carlao.setPosicao(jogadorX, jogadorY);
        boolean andando=cima||baixo|| direita|| esquerda;
        carlao.atualizarAnimacao(andando);
    }

    private void interagir(){
        ProfessorMapa professor = professorProximo();
        if(professor==null){
            return;
        }
        JOptionPane.showMessageDialog(this, "Você encontrou o professor"+ professor.getNome()+"!");
        janela.iniciarBatalha();
    }

    private ProfessorMapa professorProximo(){
        Rectangle areaInteracao=new Rectangle(jogadorX-32, jogadorY-32, 96, 96);
        for(ProfessorMapa professor : prof){
            Rectangle areaProfessor=new Rectangle(professor.getX(), professor.getY(), 32, 32);
            if(areaInteracao.intersects(areaProfessor)){
               return professor; 
            }
        }
        return null;
        
    }

    private void atualizarCamera(){
        int largMapa=mapa[0].length*TILE;
        int altMapa=mapa.length*TILE;
        cameraX=jogadorX-getWidth()/2;
        cameraY=jogadorY-getHeight()/2;
        if(cameraX<0){
            cameraX=0;
        }
        if(cameraY<0){
            cameraY=0;
        }
        int cameraMaxX =largMapa-getWidth();
        int cameraMaxY = altMapa-getHeight();
        if (cameraMaxX< 0) {
            cameraMaxX = 0;
        }
        if (cameraMaxY< 0) {
            cameraMaxY = 0;
        }

        if (cameraX >cameraMaxX) {
            cameraX = cameraMaxX;
        }
        if (cameraY>cameraMaxY) {
            cameraY = cameraMaxY;
        }
    }
    
    private void desenharMapa(Graphics2D g2) {
        for (int linha = 0; linha < mapa.length; linha++) {
            for (int coluna = 0; coluna < mapa[linha].length; coluna++) {
                int tipo = mapa[linha][coluna];
                int x = coluna * TILE - cameraX;
                int y = linha * TILE - cameraY;
                if(mapaAtual==MAPA_PADRAO){
                    if (tipo == 0) {
                    g2.setColor(new Color(90, 190, 80));
                }
                if (tipo == 1) {
                    g2.setColor(new Color(210, 190, 130));
                }

                if (tipo == 2) {
                    g2.setColor(new Color(30, 110, 45));
                }

                if (tipo == 5) {
                    g2.setColor(Color.RED);
                }
                g2.fillRect(x, y, TILE, TILE);
                }
                
            }
        }
    }
    private void desenharProfessores(Graphics2D g2){
        for(ProfessorMapa professor: prof){
            professor.desenhar(g2, cameraX, cameraY);
        }
    }
    private void desenharJogador(Graphics2D g2){
        carlao.desenhar(g2,cameraX,cameraY);
    }
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );
        desenharMapa(g2);
        desenharProfessores(g2);
        desenharJogador(g2);
    }
    @Override
    public void actionPerformed(ActionEvent e){
        atualizarJogador();
        atualizarCamera();
        repaint();
    }

    
}
