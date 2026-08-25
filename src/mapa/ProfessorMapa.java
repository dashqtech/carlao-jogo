package mapa;

import java.awt.*;

public class ProfessorMapa {
    private String nome;
    private int x;
    private int y;
    private Image sprite;

    public ProfessorMapa(String nome, int x, int y, Image sprite){
        this.nome=nome;
        this.x=x;
        this.y=y;
        this.sprite=sprite;
    }
    public void desenhar(Graphics2D g2,int cameraX,int cameraY) {
    int xTela = x - cameraX;
    int yTela =y - cameraY;
    if (sprite != null &&
        sprite.getWidth(null) > 0) {
        g2.drawImage(sprite,xTela, yTela,32, 32,null);
    } else {
        g2.setColor(Color.BLUE);
        g2.fillRect(xTela, yTela, 32,32);
    }
}

    public String getNome(){
        return nome;
    }
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }

}
