package mapa;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import personagens.BancoDeProfessores;
import personagens.Jogador;
import personagens.Professor;

public class MapaTiled {
    private static final int ALTURA_PROFESSOR_MAPA = 118;

    private final List<TilesetInfo> tilesets =new ArrayList<>();
    private final List<Shape> colisoes =new ArrayList<>();
    private final List<TriggerProfessor> professores =new ArrayList<>();
    private final List<ProfessorVisual> professoresVisuais = new ArrayList<>();
    private BufferedImage imagemMapa;
    private int colunas;
    private int linhas;
    private int tileWidth;
    private int tileHeight;
    private int larguraPixels;
    private int alturaPixels;
    private int spawnX = 500;
    private int spawnY = 500;
    private boolean temSpawn = false;
    private Path caminhoTmx;
    public MapaTiled(String arquivo) {
        carregar(arquivo);
    }
    private void carregar(String arquivo) {
        try {
            caminhoTmx =Paths.get(arquivo).toAbsolutePath().normalize();
            DocumentBuilderFactory factory =DocumentBuilderFactory.newInstance();
            DocumentBuilder builder =factory.newDocumentBuilder();
            Document doc =builder.parse(caminhoTmx.toFile());
            doc.getDocumentElement().normalize();
            Element mapa =doc.getDocumentElement()
            ;
            colunas =inteiro(mapa,"width",0);
            linhas =inteiro(mapa,"height",0);
            tileWidth =inteiro(mapa,"tilewidth",32);
            tileHeight =inteiro(mapa,"tileheight",32);
            larguraPixels = colunas * tileWidth;
            alturaPixels =linhas * tileHeight;

            carregarTilesets(mapa);

            imagemMapa =new BufferedImage(larguraPixels, alturaPixels,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 =imagemMapa.createGraphics();
            NodeList filhos =mapa.getChildNodes();
            for (int i = 0;i < filhos.getLength(); i++) {
                Node no = filhos.item(i);

                if (!(no instanceof Element)) {
                    continue;
                }
                Element elemento =
                        (Element) no;
                if (elemento.getTagName().equals("layer")) {
                    desenharCamada(elemento,g2);
                }
                if (elemento.getTagName().equals("objectgroup")) {
                    carregarCamadaObjetos(elemento);
                }
            }

            g2.dispose();
            System.out.println("Mapa carregado: "+ larguraPixels+ " x "+ alturaPixels);
            System.out.println("Colisoes: "+ colisoes.size());
            System.out.println("Professores: "+ professores.size());

        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar mapa Tiled: "+ arquivo,e);
        }

    }

    //tilesets

    private void carregarTilesets(Element mapa)
        throws Exception {
        NodeList lista =mapa.getElementsByTagName("tileset");

        for (int i = 0;i < lista.getLength(); i++) {
            Element ts =(Element) lista.item(i);
            TilesetInfo info = new TilesetInfo();

            info.firstGid=inteiro(ts,"firstgid",0);
            info.tileWidth=inteiro(ts,"tilewidth",tileWidth);
            info.tileHeight=inteiro(ts,"tileheight",tileHeight);
            info.tileCount =inteiro(ts,"tilecount",0);
            info.columns=inteiro(ts,"columns",1);
            info.spacing =inteiro(ts,"spacing",0);
            info.margin=inteiro(ts,"margin",0);

            Element imagem=filhoDireto(ts,"image");
            if (imagem == null) {
                throw new IllegalStateException("Tileset sem imagem: "+ ts.getAttribute("name"));
            }
            String source=imagem.getAttribute("source");
            info.nomeProfessor = nomeProfessorPorSource(source);
            Path caminhoImagem =caminhoTmx.getParent().resolve(source).normalize();

            if (!caminhoImagem.toFile().exists()) {
                throw new IllegalStateException("Imagem nao encontrada: "+ caminhoImagem+ "\nsource no TMX: "+ source);
            }
            Path caminhoFolha = caminhoFolhaProfessor(source);
            if (caminhoFolha != null && caminhoFolha.toFile().exists()) {
                BufferedImage folha = ImageIO.read(caminhoFolha.toFile());
                info.image = recortarSpriteFrontal(folha);
            } else {
                info.image =ImageIO.read(caminhoImagem.toFile());
            }
            tilesets.add(info);
        }
        tilesets.sort(
                Comparator.comparingInt(t -> t.firstGid)
        );
    }

    private Path caminhoFolhaProfessor(String source) {
        String caminho;

        switch (source) {
            case "Adobe Express - file (1).png":
                caminho = "docs/refs/personagens/clayton/clayton1sprites.png";
                break;
            case "Adobe Express - file (2).png":
                caminho = "docs/refs/personagens/herculão/hercules sprites.png";
                break;
            case "Adobe Express - file (3).png":
                caminho = "docs/refs/personagens/papa/papa sprites.png";
                break;
            case "Adobe Express - file (4).png":
                caminho = "docs/refs/personagens/perea/perea sprites.png";
                break;
            case "Adobe Express - file (5).png":
                caminho = "docs/refs/personagens/paiola/paiola sprites.png";
                break;
            case "Adobe Express - file (6).png":
                caminho = "docs/refs/personagens/andrea/andrea sprites.png";
                break;
            default:
                return null;
        }

        return Paths.get(caminho).toAbsolutePath().normalize();
    }

    private String nomeProfessorPorSource(String source) {
        switch (source) {
            case "Adobe Express - file (1).png":
                return "Clayton";
            case "Adobe Express - file (2).png":
                return "Herculão";
            case "Adobe Express - file (3).png":
                return "Papa";
            case "Adobe Express - file (4).png":
                return "Perea";
            case "Adobe Express - file (5).png":
                return "Paiola";
            case "Adobe Express - file (6).png":
                return "Andrea";
            default:
                return null;
        }
    }

    private BufferedImage recortarSpriteFrontal(BufferedImage folha) {
        int larguraAnimacao = folha.getWidth() > folha.getHeight()
                ? folha.getWidth() / 2
                : folha.getWidth();
        int larguraCelula = larguraAnimacao / 4;
        int alturaCelula = folha.getHeight() / 4;
        int inicioY = alturaCelula;

        int menorX = larguraCelula;
        int menorY = inicioY + alturaCelula;
        int maiorX = -1;
        int maiorY = -1;

        for (int y = inicioY; y < inicioY + alturaCelula; y++) {
            for (int x = 0; x < larguraCelula; x++) {
                int alpha = folha.getRGB(x, y) >>> 24;
                if (alpha > 10) {
                    menorX = Math.min(menorX, x);
                    menorY = Math.min(menorY, y);
                    maiorX = Math.max(maiorX, x);
                    maiorY = Math.max(maiorY, y);
                }
            }
        }

        if (maiorX < menorX || maiorY < menorY) {
            throw new IllegalStateException("Quadro frontal não encontrado na folha");
        }

        int margem = 2;
        menorX = Math.max(0, menorX - margem);
        menorY = Math.max(inicioY, menorY - margem);
        maiorX = Math.min(larguraCelula - 1, maiorX + margem);
        maiorY = Math.min(inicioY + alturaCelula - 1, maiorY + margem);

        int largura = maiorX - menorX + 1;
        int altura = maiorY - menorY + 1;
        BufferedImage sprite = new BufferedImage(
                largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D grafico = sprite.createGraphics();
        grafico.drawImage(
                folha,
                0,
                0,
                largura,
                altura,
                menorX,
                menorY,
                maiorX + 1,
                maiorY + 1,
                null);
        grafico.dispose();
        return sprite;
    }

//camadas malucas demonio n acaba
    private void desenharCamada(Element layer,Graphics2D g2) {
        if (layer.hasAttribute("visible")&& layer.getAttribute("visible").equals("0")) {
            return;
        }
        Element data=filhoDireto( layer,"data");
        if (data == null) {
            return;
        }
        String encoding=data.getAttribute( "encoding");
        if (!encoding.equals("csv")) {
            throw new IllegalStateException("Camada "+ layer.getAttribute("name")+ " nao esta em CSV.");
        }
        int larguraLayer=inteiro(layer,"width",colunas);
        double offsetX=decimal(layer,"offsetx",0);
        double offsetY=decimal(layer,"offsety",0);
        float opacity =(float) decimal(layer,"opacity",1);
        Composite compositeAnterior =g2.getComposite();

        if (opacity < 1.0f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,opacity));
        }
        String[] valores=data.getTextContent().trim().split(",");
        int indice = 0;

        for (String valor : valores) {
            String limpo=valor.trim();
            if (limpo.isEmpty()) {
                continue;
            }
            long gidBruto = Long.parseLong(limpo);
            int gid =(int) (gidBruto & 0x1FFFFFFFL);
            int linha =indice/ larguraLayer;
            int coluna =indice % larguraLayer; indice++;
            if (gid == 0) {
                continue;
            }
            TilesetInfo ts =encontrarTileset(gid);
            if (ts == null) {
                continue;
            }


            int x=(int) Math.round(coluna * tileWidth + offsetX);
            int y=(int) Math.round(linha * tileHeight+ offsetY);
            desenharTile(g2,ts,gid,x, y);
        }
        g2.setComposite(compositeAnterior);
    }

    private void desenharTile(Graphics2D g2,TilesetInfo ts,int gid,int x,int y) {
        int localId =gid - ts.firstGid;
        // sprites individuais --professores

        if (ts.tileCount == 1&& ts.columns == 1) {
            int larguraOriginal = ts.image.getWidth();
            int alturaOriginal = ts.image.getHeight();
            double escala = (double) ALTURA_PROFESSOR_MAPA / alturaOriginal;
            int largura = (int) Math.round(larguraOriginal * escala);
            int xDesenho = x + (tileWidth - largura) / 2;
            int yDesenho = y + tileHeight - ALTURA_PROFESSOR_MAPA;
            if (ts.nomeProfessor != null) {
                Professor professor = BancoDeProfessores.buscarPorNome(
                        ts.nomeProfessor);
                int nivel = professor == null ? 1 : professor.getNivel();
                professoresVisuais.add(new ProfessorVisual(
                        ts.nomeProfessor,
                        xDesenho,
                        yDesenho,
                        largura,
                        nivel));
            }
            g2.drawImage(
                    ts.image,
                    xDesenho,
                    yDesenho,
                    largura,
                    ALTURA_PROFESSOR_MAPA,
                    null);
            return;
        }
        // tileset normal 32x32
        int colunaTile =localId% ts.columns;
        int linhaTile =localId/ ts.columns;
        int sx1 =ts.margin + colunaTile* (ts.tileWidth + ts.spacing);
        int sy1=ts.margin + linhaTile* (ts.tileHeight+ ts.spacing);
        int sx2 =sx1+ ts.tileWidth;
        int sy2= sy1+ ts.tileHeight;

        g2.drawImage( ts.image, x, y, x + ts.tileWidth,y + ts.tileHeight, sx1,sy1, sx2,sy2,null);
    }

    private TilesetInfo encontrarTileset(int gid) {
        TilesetInfo resposta = null;
        for (TilesetInfo ts :tilesets) {
            if (gid >= ts.firstGid) {
                resposta = ts;
            } else {

                break;
            }
        }

        return resposta;
    }


    private void carregarCamadaObjetos(Element grupo) {
        String nomeGrupo =normalizar(grupo.getAttribute("name"));
        NodeList objetos= grupo.getElementsByTagName( "object");

        for (int i = 0;i < objetos.getLength();i++) {
            Element objeto=(Element) objetos.item(i);
            // telhados e arvores
            if (nomeGrupo.equals("telhados e arvores")||nomeGrupo.equals("limite")||nomeGrupo.equals("colisoes")) {
                Shape forma=criarForma(objeto);
                if (forma != null) {
                    colisoes.add(forma );
                }
            }

            // Camada de Objetos 1
            //
            // Andrea
            // Paiola
            // Papa
            // Clayton
            // Perea
            // Hercules

            if (nomeGrupo.equals("camada de objetos 1")||nomeGrupo.equals("professores")) {
                Shape forma =criarForma(objeto);
                if (forma != null) {
                    String nome =objeto.getAttribute( "name").trim();
                    professores.add(new TriggerProfessor(nome,forma));
                }
            }
            if (nomeGrupo.equals("spawn")) {
                spawnX=(int) Math.round(decimal(objeto,"x",500));
            spawnY=(int) Math.round(decimal(objeto,"y",500));

                    temSpawn = true;
            }
        }
    }


    // forma dos hitbox

    private Shape criarForma(Element objeto) {
        double x =decimal(objeto, "x",0);
        double y =decimal(objeto,"y",0);
        double width =decimal(objeto,"width",0);
        double height =decimal(objeto,"height",0);
        double rotation=decimal(objeto,"rotation",0);

        Shape forma;
        Element polygon =filhoDireto(objeto, "polygon");
        if (polygon != null) {
            String pontosTexto =polygon.getAttribute( "points").trim();
            if (pontosTexto.isEmpty()) {
                return null;
            }
            String[] pontos=pontosTexto.split("\\s+");
            Path2D.Double caminho=new Path2D.Double(Path2D.WIND_EVEN_ODD);
            for (int i = 0;i < pontos.length;i++) {
                String[] partes =pontos[i].split(",");
                double px=x+ Double.parseDouble(partes[0]);
                double py =y+ Double.parseDouble(partes[1]);
                if (i == 0) {
                    caminho.moveTo(px,py);
                } else {
                    caminho.lineTo(px, py);
                }
            }
            caminho.closePath();
            forma = caminho;
        } else if (width > 0&& height > 0) {
            forma =new Rectangle2D.Double(x,y,width,height);
        } else {
            return null;
        }
        if (rotation != 0) {
            AffineTransform rotacao=AffineTransform.getRotateInstance(Math.toRadians(rotation),x,y);
            forma=rotacao.createTransformedShape(forma);
        }
        return forma;
    }

//hitboxes de colisao

    public boolean colide(Rectangle2D hitbox) {
        for (Shape colisao :colisoes) {
            if (colisao.intersects(hitbox)) {
                return true;
            }
        }
        return false;
    }

    // professor tb vai ter hitbox pq quero e boa

    public boolean colideProfessor(Rectangle2D hitbox) {
        for (TriggerProfessor professor :
                professores) {
            if (professor.intersecta(hitbox)) {

                return true;
            }
        }
        return false;
    }


    // interação teste

    public TriggerProfessor procurarProfessor(
            Rectangle2D areaInteracao) {
        for (TriggerProfessor professor :professores) {
            if (professor.intersecta(areaInteracao)) {
                return professor;
            }
        }

        return null;
    }

    public void desenhar(Graphics2D g2,int cameraX,int cameraY) {
        g2.drawImage(imagemMapa,-cameraX,-cameraY,null);
    }

    public void desenharIndicadoresProgresso(
            Graphics2D grafico, int cameraX, int cameraY, Jogador jogador) {
        Graphics2D g2 = (Graphics2D) grafico.create();
        g2.translate(-cameraX, -cameraY);
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));

        for (ProfessorVisual professor : professoresVisuais) {
            boolean vencido = jogador.venceuProfessor(professor.nome);
            String texto = vencido ? "VENCIDO" : "NV. " + professor.nivel;
            FontMetrics metricas = g2.getFontMetrics();
            int espacoIcone = vencido ? 30 : 20;
            int largura = metricas.stringWidth(texto) + espacoIcone;
            int altura = 24;
            int x = professor.x + (professor.largura - largura) / 2;
            int y = professor.y - altura - 8;

            Color cor = vencido
                    ? new Color(27, 155, 91)
                    : corDoNivel(professor.nivel);
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillRoundRect(x + 2, y + 3, largura, altura, 12, 12);
            g2.setColor(new Color(
                    cor.getRed(), cor.getGreen(), cor.getBlue(), 235));
            g2.fillRoundRect(x, y, largura, altura, 12, 12);
            g2.setColor(Color.WHITE);
            if (vencido) {
                g2.setStroke(new BasicStroke(
                        2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 8, y + 12, x + 12, y + 16);
                g2.drawLine(x + 12, y + 16, x + 19, y + 8);
            }
            g2.drawString(
                    texto,
                    x + (vencido ? 23 : 10),
                    y + (altura - metricas.getHeight()) / 2
                            + metricas.getAscent());
        }
        g2.dispose();
    }

    private Color corDoNivel(int nivel) {
        if (nivel <= 1) {
            return new Color(42, 151, 90);
        }
        if (nivel == 2) {
            return new Color(191, 139, 32);
        }
        if (nivel == 3) {
            return new Color(194, 82, 35);
        }
        return new Color(155, 40, 49);
    }

    // aperta h pra testar o hitbox
    public void desenharDebug(Graphics2D g2,int cameraX,int cameraY) {
        AffineTransform transformAnterior=g2.getTransform();
        Stroke strokeAnterior=g2.getStroke();
        g2.translate(-cameraX,-cameraY);
        g2.setStroke(new BasicStroke(2f));


        // vermelho = colisões
        g2.setColor(new Color( 255, 0,0,90));
        for (Shape colisao :colisoes) {g2.fill(colisao);g2.draw(colisao);
        }
        // azul = professores
        g2.setColor(new Color(0,100,255,90)
        );
        for (TriggerProfessor professor :professores) {
            g2.fill(professor.getArea());
            g2.draw(professor.getArea());
        }
        g2.setStroke(strokeAnterior);
        g2.setTransform(transformAnterior);
    }

    public int getLarguraPixels() {
        return larguraPixels;
    }
    public int getAlturaPixels() {
        return alturaPixels;
    }
    public int getSpawnX() {
        return spawnX;
    }

    public int getSpawnY() {
        return spawnY;
    }

    public boolean temSpawn() {
        return temSpawn;
    }

    private static Element filhoDireto(
            Element pai,
            String tag) {
        NodeList filhos =
                pai.getChildNodes();
        for (int i = 0;
             i < filhos.getLength();
             i++) {

            Node no =
                    filhos.item(i);
            if (no instanceof Element
                    &&
                ((Element) no)
                    .getTagName()
                    .equals(tag)) {

                return (Element) no;
            }
        }
        return null;
    }
    private static int inteiro(
            Element e,
            String atributo,
            int padrao) {
        if (!e.hasAttribute(atributo)
                ||
            e.getAttribute(atributo).trim()
                    .isEmpty()) {

            return padrao;
        }
        return Integer.parseInt(
                e.getAttribute(
                        atributo
                )
        );
    }
    private static double decimal(
            Element e,
            String atributo,
            double padrao) {
        if (!e.hasAttribute(atributo)
                ||
            e.getAttribute(atributo).trim()
                    .isEmpty()) {
            return padrao;
        }
        return Double.parseDouble(
                e.getAttribute(
                        atributo
                )
        );
    }
    private static String normalizar(
            String texto) {
        return texto
                .trim()
                .toLowerCase(
                        Locale.ROOT
                );
    }
    private static class TilesetInfo {
        int firstGid;
        int tileWidth;
        int tileHeight;
        int tileCount;
        int columns;
        int spacing;
        int margin;
        String nomeProfessor;
        BufferedImage image;
    }

    private static class ProfessorVisual {
        String nome;
        int x;
        int y;
        int largura;
        int nivel;

        ProfessorVisual(String nome, int x, int y, int largura, int nivel) {
            this.nome = nome;
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.nivel = nivel;
        }
    }
}
