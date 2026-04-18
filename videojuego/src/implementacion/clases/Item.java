package implementacion.clases;

import implementacion.juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Item extends ObjetoJuego {
    private int cantidadVidas;
    private boolean capturado=false;

   


    public Item(int x, int y, String nombreImagen, int velocidad, int cantidadVidas) {
        super(x, y, nombreImagen, velocidad);
        this.cantidadVidas = cantidadVidas;
        Image img = juego.imagenes.get(nombreImagen);
        if (img != null && !img.isError()) {
            this.ancho = (int) img.getWidth();
            this.alto = (int) img.getHeight();
        } else {
            this.ancho = 30;
            this.alto = 30;
        }
    }

 

   @Override
   public void pintar(GraphicsContext graficos) {
        if (this.capturado) {
            return; //no pintar el item si ya fue capturado
        } else {
            if (juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null && !juego.imagenes.get(nombreImagen).isError()) {
                graficos.drawImage(juego.imagenes.get(nombreImagen), this.x, this.y, 30, 30);
            } else {
                double size = 30;
                double leftX = this.x + 2;
                double topY = this.y + 2;
                graficos.setFill(Color.RED);
                graficos.fillOval(leftX, topY, size * 0.45, size * 0.45);
                graficos.fillOval(leftX + size * 0.45, topY, size * 0.45, size * 0.45);
                graficos.fillPolygon(
                    new double[]{leftX, leftX + size * 0.9, leftX + size * 0.45},
                    new double[]{topY + size * 0.35, topY + size * 0.35, topY + size * 0.95},
                    3
                );
                graficos.setStroke(Color.DARKRED);
                graficos.setLineWidth(2);
                graficos.strokeOval(leftX, topY, size * 0.45, size * 0.45);
                graficos.strokeOval(leftX + size * 0.45, topY, size * 0.45, size * 0.45);
                graficos.strokePolygon(
                    new double[]{leftX, leftX + size * 0.9, leftX + size * 0.45},
                    new double[]{topY + size * 0.35, topY + size * 0.35, topY + size * 0.95},
                    3
                );
            }
        }
    }
    
   
    

   @Override
   public void mover() {
       y += velocidad;  // Los items caen hacia abajo
   }
   public Rectangle obtenerRectangulo (){
        return new Rectangle(x, y, ancho, alto);
}
  public int getCantidadVidas() {
        return cantidadVidas;
    }

    public void setCantidadVidas(int cantidadVidas) {
        this.cantidadVidas = cantidadVidas;
    }

     public boolean isCapturado() {
        return capturado;
    }

    public void setCapturado(boolean capturado) {
        this.capturado = capturado;
    }


}
