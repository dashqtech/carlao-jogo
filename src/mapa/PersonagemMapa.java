package mapa;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

public class PersonagemMapa {
    private int x;
    private int y;
    private BufferedImage spriteSheet;
    private int frame=0;
    private int direcao=0;
    private long ultAnimacao;
    private final int[][][] recortes = {

        // CIMA
        {
            {64, 71, 118, 201},
            {221, 71, 118, 201},
            {387, 71, 117, 201},
            {552, 71, 117, 201}
        },

        // BAIXO
        {
            {71, 283, 114, 205},
            {227, 283, 116, 205},
            {390, 283, 114, 205},
            {552, 283, 115, 205}
        },

        // ESQUERDA
        {
            {67, 501, 109, 195},
            {227, 501, 110, 193},
            {387, 501, 109, 193},
            {553, 503, 108, 193}
        },

        // DIREITA
        {
            {67, 717, 109, 195},
            {229, 717, 107, 193},
            {400, 717, 104, 195},
            {558, 721, 107, 190}
        }
    };

    public PersonagemMapa(String arquivo, int x, int y){
        this.x=x;
        this.y=y;
        try{
            spriteSheet = ImageIO.read(new File(arquivo));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public void atualizarAnimacao(boolean andando){
        if(!andando){
            frame=0;
            return;
        }
        if(System.currentTimeMillis()- ultAnimacao>150){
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
        if (spriteSheet == null) {
            return;
        }
        int[] r =recortes[direcao][frame];
        BufferedImage imagem =
                spriteSheet.getSubimage(
                        r[0],
                        r[1],
                        r[2],
                        r[3]
                );


        int xTela =
                x - cameraX;

        int yTela =
                y - cameraY;


        g2.drawImage(
                imagem,
                xTela,
                yTela,
                58,
                92,
                null
        );
    }
}
