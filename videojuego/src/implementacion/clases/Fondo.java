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
        Image bgImage = juego.imagenes.get("Background");
        if (bgImage != null && !bgImage.isError()) {
            this.ancho = (int) bgImage.getWidth();
            this.alto = (int) bgImage.getHeight();
        } else {
            this.ancho = 700;
            this.alto = 500;
        }
        this.y2 = this.y - this.alto; // Posiciona la segunda imagen arriba de la primera
    }

@Override
public void pintar(GraphicsContext graficos) {
    if (juego.imagenes.containsKey(this.nombreImagen) && juego.imagenes.get(this.nombreImagen) != null && !juego.imagenes.get(this.nombreImagen).isError()) {
        graficos.drawImage(juego.imagenes.get(this.nombreImagen), this.x, this.y);
    } else {
        graficos.setFill(Color.BLACK);
        graficos.fillRect(this.x, this.y, this.ancho, this.alto);
    }
    if (juego.imagenes.containsKey(this.nombreImagen2) && juego.imagenes.get(this.nombreImagen2) != null && !juego.imagenes.get(this.nombreImagen2).isError()) {
        graficos.drawImage(juego.imagenes.get(this.nombreImagen2), this.x, this.y2);
    } else {
        graficos.setFill(Color.DARKBLUE);
        graficos.fillRect(this.x, this.y2, this.ancho, this.alto);
    }
}

@Override
public void mover() {
        // Scroll vertical: el fondo se mueve hacia abajo constantemente
        y += velocidad;
        y2 += velocidad;

        // Cuando la primera imagen se sale de la pantalla por abajo, se reposiciona arriba
        if (y >= 500) {
            y = y2 - alto;
        }

        // Cuando la segunda imagen se sale de la pantalla por abajo, se reposiciona arriba
        if (y2 >= 500) {
            y2 = y - alto;
        }
    }

    public void desplazar(int desplazamiento) {
        y += desplazamiento;
        y2 += desplazamiento;

        // Ajustar cuando el fondo se desplaza fuera de la vista
        if (y >= 500) {
            y = y2 - alto;
        }
        if (y2 >= 500) {
            y2 = y - alto;
        }
        if (y <= -alto) {
            y = y2 + alto;
        }
        if (y2 <= -alto) {
            y2 = y + alto;
        }
    }
    
}