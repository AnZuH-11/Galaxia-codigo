package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Obstaculo extends ObjetoJuego {
    private int tipo; // 1, 2, 3 para diferentes tipos de obstáculos
    private int vidas;
    private boolean destructible; // Si se puede destruir con daño del jugador

    public Obstaculo(int x, int y, String nombreImagen, int velocidad, int tipo, int vidas, boolean destructible) {
        super(x, y, nombreImagen, velocidad);
        this.tipo = tipo;
        this.vidas = vidas;
        this.destructible = destructible;
        
        // Establecer dimensiones según el tipo
        Image img = juego.imagenes.get(nombreImagen);
        if (img != null && !img.isError()) {
            this.ancho = 120;
            this.alto = 120;
        } else {
            this.ancho = 120;
            this.alto = 120;
        }
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (vidas > 0 && juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null && !juego.imagenes.get(nombreImagen).isError()) {
            graficos.drawImage(juego.imagenes.get(nombreImagen), x, y, 120, 120);
        } else if (vidas > 0) {
            graficos.setFill(Color.GRAY);
            graficos.fillRect(x, y, 120, 120);
            graficos.setStroke(Color.BLACK);
            graficos.strokeRect(x, y, 120, 120);
        }
    }

    @Override
    public void mover() {
        // Los obstáculos se mueven hacia abajo (scroll vertical)
        y += velocidad;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 10, y + 10, 80, 80);  // Rectángulo proporcional al tamaño 100x100
    }

    public int getTipo() {
        return tipo;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public boolean isDestructible() {
        return destructible;
    }

    public void setDestructible(boolean destructible) {
        this.destructible = destructible;
    }

    public void recibirDanio(int danio) {
        if (destructible) {
            this.vidas -= danio;
        }
    }

    public boolean estaDestruido() {
        return vidas <= 0;
    }
}
