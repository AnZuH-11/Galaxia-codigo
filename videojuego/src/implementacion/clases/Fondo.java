package implementacion.clases;

import implementacion.juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Fondo extends ObjetoJuego {
    private String nombreImagen2;
    private int y2;

    public Fondo(int x, int y, String nombreImagen, String nombreimagen2, int velocidad) {
        super(x, y, nombreImagen, velocidad);
        this.nombreImagen2 = nombreimagen2;
        
        Image bgImage = juego.imagenes.get(this.nombreImagen);
        if (bgImage != null && !bgImage.isError()) {
            this.ancho = 700; // Ancho ajustado a la ventana del Canvas
            this.alto = 500;  // Alto ajustado a la ventana del Canvas
        } else {
            this.ancho = 700;
            this.alto = 500;
        }
        this.y2 = this.y - this.alto; // Posiciona la segunda imagen justo arriba de la primera
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        // 1. Dibujar la primera imagen normal
        if (juego.imagenes.containsKey(this.nombreImagen) && juego.imagenes.get(this.nombreImagen) != null && !juego.imagenes.get(this.nombreImagen).isError()) {
            graficos.drawImage(juego.imagenes.get(this.nombreImagen), this.x, this.y, this.ancho, this.alto);
        } else {
            graficos.setFill(Color.BLACK);
            graficos.fillRect(this.x, this.y, this.ancho, this.alto);
        }

        // 2. Dibujar la segunda imagen INVERTIDA VERTICALMENTE (espejo) usando scale(1, -1)
        if (juego.imagenes.containsKey(this.nombreImagen2) && juego.imagenes.get(this.nombreImagen2) != null && !juego.imagenes.get(this.nombreImagen2).isError()) {
            graficos.save(); // Guardar estado del lienzo
            
            // Trasladar el origen al punto inferior de la segunda imagen y aplicar escala negativa en Y
            graficos.translate(this.x, this.y2 + this.alto);
            graficos.scale(1, -1);
            
            // Dibujar la imagen reflejada desde el origen transformado
            graficos.drawImage(juego.imagenes.get(this.nombreImagen2), 0, 0, this.ancho, this.alto);
            
            graficos.restore(); // Restaurar el estado original del lienzo
        } else {
            graficos.setFill(Color.DARKBLUE);
            graficos.fillRect(this.x, this.y2, this.ancho, this.alto);
        }
    }

    @Override
    public void mover() {
        // Scroll vertical: el fondo se desplaza hacia abajo constantemente
        this.y += velocidad;
        this.y2 += velocidad;

        // Cuando una imagen sale completamente por abajo, se recicla exactamente arriba de la otra
        if (this.y >= esteAlto()) {
            this.y = this.y2 - esteAlto();
        }

        if (this.y2 >= esteAlto()) {
            this.y2 = this.y - esteAlto();
        }
    }

    private int esteAlto() {
        return this.alto;
    }

    public void desplazar(int desplazamiento) {
        this.y += desplazamiento;
        this.y2 += desplazamiento;

        if (this.y >= this.alto) {
            this.y = this.y2 - this.alto;
        }
        if (this.y2 >= this.alto) {
            this.y2 = this.y - this.alto;
        }
        if (this.y <= -this.alto) {
            this.y = this.y2 + this.alto;
        }
        if (this.y2 <= -this.alto) {
            this.y2 = this.y + this.alto;
        }
    }
}