package mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import util.ImagemUtil;

public class PersonagemMapa {
    private int x;
    private int y;
    private final BufferedImage[][] quadros = new BufferedImage[4][4];
    private int frame=0;
    private int direcao=0;
    private long ultAnimacao;
    private final int[][][] recortes = {
        {
            {64, 71, 118, 201},
            {221, 71, 118, 201},
            {387, 71, 117, 201},
            {552, 71, 117, 201}
        },
        {
            {71, 283, 114, 205},
            {227, 283, 116, 205},
            {390, 283, 114, 205},
            {552, 283, 115, 205}
        },
        {
            {67, 501, 109, 195},
            {227, 501, 110, 193},
            {387, 501, 109, 193},
            {553, 503, 108, 193}
        },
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
            BufferedImage folhaSprites = ImageIO.read(new File(arquivo));
            prepararQuadros(folhaSprites);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void prepararQuadros(BufferedImage folhaSprites) {
        for (int linha = 0; linha < recortes.length; linha++) {
            for (int coluna = 0; coluna < recortes[linha].length; coluna++) {
                int[] recorte = recortes[linha][coluna];
                BufferedImage imagem = folhaSprites.getSubimage(
                        recorte[0], recorte[1], recorte[2], recorte[3]);
                quadros[linha][coluna] =
                        ImagemUtil.recortarMaiorComponente(imagem);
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
        BufferedImage imagem = quadros[direcao][frame];
        if (imagem == null) {
            return;
        }
        int xTela = x - cameraX;
        int yTela = y - cameraY;
        g2.drawImage(
                imagem,
                xTela,
                yTela,
                52,
                92,
                null
        );
    }
}
