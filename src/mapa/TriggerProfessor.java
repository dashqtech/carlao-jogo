package mapa;

import java.awt.Shape;
import java.awt.geom.Rectangle2D;

//Liga o nome do professor com a área de interação dele no mapa
public final class TriggerProfessor {
    private final String nome;
    private final Shape area;

    public TriggerProfessor(String nome, Shape area) {
        this.nome = nome;
        this.area = area;
    }

    public String getNome() {
        return nome;
    }

    public Shape getArea() {
        return area;
    }

    public boolean intersecta(Rectangle2D areaJogador) {
        return area.intersects(areaJogador);
    }
}
