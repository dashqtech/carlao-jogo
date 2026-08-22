package utilitarios;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Carrega imagens por um caminho relativo à raiz do projeto. */
public final class CarregadorDeImagem {

    private CarregadorDeImagem() {
    }

    public static BufferedImage carregar(String caminho) {
        File arquivo = new File(caminho);
        if (!arquivo.isFile()) {
            throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
        }

        try {
            BufferedImage imagem = ImageIO.read(arquivo);
            if (imagem == null) {
                throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
            }
            return imagem;
        } catch (IOException erro) {
            throw new IllegalStateException("Não foi possível carregar: " + caminho, erro);
        }
    }
}
