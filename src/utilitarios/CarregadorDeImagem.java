package utilitarios;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Carrega imagens por um caminho relativo à raiz do projeto. */
public class CarregadorDeImagem {

    public static BufferedImage carregar(String caminho) {
        try {
            return ImageIO.read(new File(caminho));
        } catch (IOException erro) {
            System.out.println("Não foi possível carregar a imagem: " + caminho);
            return null;
        }
    }
}
