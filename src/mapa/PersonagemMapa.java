package mapa;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import util.ImagemUtil;

public class PersonagemMapa {
    private int x;
    private int y;
    private BufferedImage[][] quadros;
    private int frame=0;
    private int direcao=0;
    private long ultAnimacao;

    public PersonagemMapa(String arquivo, int x, int y){
        this.x=x;
        this.y=y;
        try{
            BufferedImage spriteSheet = ImageIO.read(new File(arquivo));
            carregarQuadros(spriteSheet);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void carregarQuadros(BufferedImage spriteSheet) {
        quadros = new BufferedImage[4][4];
        int larguraCelula = spriteSheet.getWidth() / 4;
        int alturaCelula = spriteSheet.getHeight() / 4;
        for (int linha = 0; linha < 4; linha++) {
            for (int coluna = 0; coluna < 4; coluna++) {
                int xCelula = coluna * larguraCelula;
                int yCelula = linha * alturaCelula;
                int largura = coluna == 3
                        ? spriteSheet.getWidth() - xCelula
                        : larguraCelula;
                int altura = linha == 3
                        ? spriteSheet.getHeight() - yCelula
                        : alturaCelula;
                BufferedImage celula = spriteSheet.getSubimage(
                        xCelula, yCelula, largura, altura);
                quadros[linha][coluna] =
                        ImagemUtil.recortarMaiorComponente(celula);
            }
        }
    }

    public void atualizarAnimacao(boolean andando){
        if(!andando){
            frame=0;
            return;
        }
        if(System.currentTimeMillis()- ultAnimacao>120){
            frame++;
            if(frame>=4){
                frame=0;
            }
            ultAnimacao=System.currentTimeMillis();
        }
    }
    public void setDirecao(int direcao){
        this.direcao=direcao;

    }
    public void setPosicao(int x, int y){
        this.x=x;
        this.y=y;
    }

    public void desenhar(Graphics2D g2, int cameraX, int cameraY){
        if (quadros == null) {
            return;
        }
        BufferedImage imagem = quadros[direcao][frame];
        double escala = Math.min(
                52.0 / imagem.getWidth(),
                92.0 / imagem.getHeight());
        int largura = (int) Math.round(imagem.getWidth() * escala);
        int altura = (int) Math.round(imagem.getHeight() * escala);
        int xTela = x - cameraX + (52 - largura) / 2;
        int yTela = y - cameraY + 92 - altura;
        g2.drawImage(
                imagem,
                xTela,
                yTela,
                largura,
                altura,
                null
        );
    }
}
