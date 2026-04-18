package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Enemigo extends ObjetoJuego {
    private int tipo; // 1, 2, 3 para diferentes tipos de enemigos
    private int vidas;
    private double velocidadX;
    private double velocidadY;

    public Enemigo(int x, int y, String nombreImagen, int velocidad, int tipo, int vidas) {
        super(x, y, nombreImagen, velocidad);
        this.tipo = tipo;
        this.vidas = vidas;
        this.velocidadX = 0;
        this.velocidadY = velocidad;
        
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
            graficos.drawImage(juego.imagenes.get(nombreImagen), x, y, 50, 50);
        } else if (vidas > 0) {
            graficos.setFill(Color.RED);
            graficos.fillOval(x, y, 50, 50);
            graficos.setStroke(Color.BLACK);
            graficos.strokeOval(x, y, 50, 50);
        }
    }

    @Override
    public void mover() {
        // Los enemigos se mueven hacia abajo (scroll vertical)
        y += velocidadY;
        x += velocidadX;
    }

    public void moveTowardPlayer(JugadorAnimado jugador) {
        // Movimiento inteligente hacia el jugador
        int distanciaX = jugador.getX() - (int)this.x;
        int distanciaY = jugador.getY() - (int)this.y;
        
        // Normalizar velocidad diagonal
        double distancia = Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY);
        if (distancia > 0) {
            velocidadX = (velocidad * distanciaX) / distancia;
            velocidadY = (velocidad * distanciaY) / distancia;
        }
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 7, y + 7, 36, 36);  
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

    public void recibirDanio(int danio) {
        this.vidas -= danio;
    }
}
