package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Proyectil extends ObjetoJuego {
    private int danio;
    private boolean activo; // true si está en pantalla
    private double velocidadX;
    private double velocidadY;

    public Proyectil(int x, int y, String nombreImagen, int velocidad, int danio) {
        super(x, y, nombreImagen, velocidad);
        this.danio = danio;
        this.activo = true;
        this.velocidadX = 0;
        this.velocidadY = velocidad; // Dispara hacia arriba
        
        // Tamaño fijo del proyectil (debe coincidir con lo que dibujamos)
        this.ancho = 15;
        this.alto = 25;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (activo) {
            if (juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null && !juego.imagenes.get(nombreImagen).isError()) {
                graficos.drawImage(juego.imagenes.get(nombreImagen), x, y, 15, 25);
            } else {
                graficos.setFill(Color.YELLOW);
                graficos.fillRect(x, y, 15, 25);
                graficos.setStroke(Color.BLACK);
                graficos.strokeRect(x, y, 15, 25);
            }
        }
    }

    @Override
    public void mover() {
        // Se mueve hacia arriba
        x += velocidadX;
        y -= velocidadY;

        // Desactivar si sale de pantalla
        if (y < 0 || y > 500) {
            activo = false;
        }
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int getDanio() {
        return danio;
    }

    public void setDanio(int danio) {
        this.danio = danio;
    }
}
