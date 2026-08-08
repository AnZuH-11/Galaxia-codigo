package implementacion.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import implementacion.juego;

public class Enemigo extends ObjetoJuego {
    private int tipo; // 1: Carro Azul, 2: Camión Pesado
    private int vidas;
    private double velocidadX;
    private double velocidadY;

    public Enemigo(int x, int y, String nombreImagen, int velocidad, int tipo, int vidas) {
        super(x, y, nombreImagen, velocidad);
        this.tipo = tipo;
        this.vidas = vidas;
        this.velocidadX = 0;
        this.velocidadY = velocidad;
        
        configurarDimensiones();
    }

    private void configurarDimensiones() {
        if (tipo == 2) {
            // Camión Pesado
            this.ancho = 70;
            this.alto = 155;
        } else {
            // Carro naranja / carro azul un poco más pequeño
            this.ancho = 68;
            this.alto = 105;
        }
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (vidas > 0 && juego.imagenes.containsKey(nombreImagen) 
                && juego.imagenes.get(nombreImagen) != null 
                && !juego.imagenes.get(nombreImagen).isError()) {
            
            Image img = juego.imagenes.get(nombreImagen);

            if (tipo == 1) { 
                // CARRO AZUL: Rotación 90° con dimensiones mayores
                graficos.save();
                
                double centroX = this.x + (this.ancho / 2.0);
                double centroY = this.y + (this.alto / 2.0);
                graficos.translate(centroX, centroY);
                
                graficos.rotate(90); 
                
                // Mantiene la relación de aspecto corregida con la nueva escala
                graficos.drawImage(
                    img, 
                    -(this.alto / 2.0), 
                    -(this.ancho / 2.0), 
                    this.alto, 
                    this.ancho
                );
                
                graficos.restore();
            } else {
                // CAMIÓN PESADO
                graficos.drawImage(img, this.x, this.y, this.ancho, this.alto);
            }

        } else if (vidas > 0) {
            graficos.setFill(Color.BLUE);
            graficos.fillRect(x, y, this.ancho, this.alto);
        }
    }

    @Override
    public void mover() {
        this.y += velocidadY;
        this.x += velocidadX;
    }

    public void moveTowardPlayer(JugadorAnimado jugador) {
        if (this.tipo == 1) { 
            // El carro azul busca la columna del jugador suavemente
            double centroEnemigoX = this.x + (this.ancho / 2.0);
            double centroJugadorX = jugador.getX() + (jugador.getAncho() / 2.0);
            
            double diferenciaX = centroJugadorX - centroEnemigoX;

            if (Math.abs(diferenciaX) > 15) {
                if (diferenciaX > 0) {
                    this.velocidadX = 1.0; 
                } else {
                    this.velocidadX = -1.0;
                }
            } else {
                this.velocidadX = 0;
            }
        } else {
            this.velocidadX = 0;
        }
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle((int)x, (int)y, this.ancho, this.alto);  
    }

    public int getTipo() {
        return tipo;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
        configurarDimensiones();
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