package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Proyectil extends ObjetoJuego {
    private int danio;

    public Proyectil(int x, int y, String nombreImagen, int velocidad, int danio) {
        super(x, y, nombreImagen, velocidad);
        this.danio = danio;
        this.ancho = 40;
        this.alto = 70;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null
                && !juego.imagenes.get(nombreImagen).isError()) {
            Image img = juego.imagenes.get(nombreImagen);
            graficos.drawImage(img, x, y, ancho, alto);
        } else {
            graficos.setFill(Color.web("#FFEA00"));
            graficos.fillOval(x, y, ancho, alto);
            graficos.setStroke(Color.web("#FF6B00"));
            graficos.setLineWidth(3);
            graficos.strokeOval(x, y, ancho, alto);
        }
    }

    @Override
    public void mover() {
        y -= velocidad;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }

    public int getDanio() {
        return danio;
    }
}
