package util;

import java.awt.image.BufferedImage;

//Limpa as sobras da imagem para o personagem não ficar desalinhado
public final class ImagemUtil {

    private static final int ALPHA_VISIVEL = 10;

    private ImagemUtil() {}

    public static BufferedImage recortarMaiorComponente(BufferedImage imagem) {
        int largura = imagem.getWidth();
        int altura = imagem.getHeight();
        int[] componentes = new int[largura * altura];
        int[] fila = new int[largura * altura];
        int componenteAtual = 0;
        int maiorComponente = 0;
        int maiorQuantidade = 0;

        //Procura todos os grupos de pixels visíveis da imagem
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                int indice = y * largura + x;
                if (componentes[indice] != 0 || !visivel(imagem, x, y)) {
                    continue;
                }

                componenteAtual++;
                int inicio = 0;
                int fim = 0;
                int quantidade = 0;
                fila[fim++] = indice;
                componentes[indice] = componenteAtual;

                //Passa pelos pixels vizinhos até terminar o grupo atual
                while (inicio < fim) {
                    int atual = fila[inicio++];
                    int atualX = atual % largura;
                    int atualY = atual / largura;
                    quantidade++;

                    for (int deslocamentoY = -1; deslocamentoY <= 1; deslocamentoY++) {
                        for (int deslocamentoX = -1; deslocamentoX <= 1; deslocamentoX++) {
                            int vizinhoX = atualX + deslocamentoX;
                            int vizinhoY = atualY + deslocamentoY;
                            if ((deslocamentoX == 0 && deslocamentoY == 0)
                                    || vizinhoX < 0
                                    || vizinhoY < 0
                                    || vizinhoX >= largura
                                    || vizinhoY >= altura) {
                                continue;
                            }
                            int vizinho = vizinhoY * largura + vizinhoX;
                            if (componentes[vizinho] == 0 && visivel(imagem, vizinhoX, vizinhoY)) {
                                componentes[vizinho] = componenteAtual;
                                fila[fim++] = vizinho;
                            }
                        }
                    }
                }

                //O maior grupo deve ser o desenho do personagem
                if (quantidade > maiorQuantidade) {
                    maiorQuantidade = quantidade;
                    maiorComponente = componenteAtual;
                }
            }
        }

        if (maiorComponente == 0) {
            return imagem;
        }

        int menorX = largura;
        int menorY = altura;
        int maiorX = 0;
        int maiorY = 0;
        //Descobre o espaço ocupado pelo grupo que foi escolhido
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (componentes[y * largura + x] == maiorComponente) {
                    menorX = Math.min(menorX, x);
                    menorY = Math.min(menorY, y);
                    maiorX = Math.max(maiorX, x);
                    maiorY = Math.max(maiorY, y);
                }
            }
        }

        int margem = 2;
        //Deixa uma pequena margem para não cortar a borda do sprite
        menorX = Math.max(0, menorX - margem);
        menorY = Math.max(0, menorY - margem);
        maiorX = Math.min(largura - 1, maiorX + margem);
        maiorY = Math.min(altura - 1, maiorY + margem);
        BufferedImage resultado =
                new BufferedImage(
                        maiorX - menorX + 1, maiorY - menorY + 1, BufferedImage.TYPE_INT_ARGB);

        //Copia apenas o personagem e deixa os outros pixels transparentes
        for (int y = menorY; y <= maiorY; y++) {
            for (int x = menorX; x <= maiorX; x++) {
                if (componentes[y * largura + x] == maiorComponente) {
                    resultado.setRGB(x - menorX, y - menorY, imagem.getRGB(x, y));
                }
            }
        }
        return resultado;
    }

    private static boolean visivel(BufferedImage imagem, int x, int y) {
        return (imagem.getRGB(x, y) >>> 24) > ALPHA_VISIVEL;
    }
}
