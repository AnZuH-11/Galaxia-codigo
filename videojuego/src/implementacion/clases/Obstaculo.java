package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Obstaculo extends ObjetoJuego {
    private int tipo; // 1, 2, 3 para diferentes tipos de obstáculos
    private int vidas;
    private boolean destructible; // Si se puede destruir con proyectiles

    public Obstaculo(int x, int y, String nombreImagen, int velocidad, int tipo, int vidas, boolean destructible) {
        super(x, y, nombreImagen, velocidad);
        this.tipo = tipo;
        this.vidas = vidas;
        this.destructible = destructible;
        
        // Establecer dimensiones según el tipo
        Image img = juego.imagenes.get(nombreImagen);
        if (img != null && !img.isError()) {
            this.ancho = (int) img.getWidth();
            this.alto = (int) img.getHeight();
        } else {
            this.ancho = 50;
            this.alto = 50;
        }
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (vidas > 0 && juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null && !juego.imagenes.get(nombreImagen).isError()) {
            graficos.drawImage(juego.imagenes.get(nombreImagen), x, y, 80, 80);
        } else if (vidas > 0) {
            graficos.setFill(Color.GRAY);
            graficos.fillRect(x, y, 80, 80);
            graficos.setStroke(Color.BLACK);
            graficos.strokeRect(x, y, 80, 80);
        }
    }

    @Override
    public void mover() {
        // Los obstáculos se mueven hacia abajo (scroll vertical)
        y += velocidad;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 8, y + 8, 64, 64);  // Rectángulo proporcional al tamaño 80x80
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
