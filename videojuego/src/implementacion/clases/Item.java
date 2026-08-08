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
        int targetSize = "itemEscudo".equals(nombreImagen) ? 110 : 80;
        this.ancho = targetSize;
        this.alto = targetSize;
    }

 

   @Override
   public void pintar(GraphicsContext graficos) {
        if (this.capturado) {
            return; //no pintar el item si ya fue capturado
        } else {
            if (juego.imagenes.containsKey(nombreImagen) && juego.imagenes.get(nombreImagen) != null && !juego.imagenes.get(nombreImagen).isError()) {
                graficos.drawImage(juego.imagenes.get(nombreImagen), this.x, this.y, this.ancho, this.alto);
            } else {
                double size = this.ancho;
                double leftX = this.x + 2;
                double topY = this.y + 2;
                if ("itemEscudo".equals(nombreImagen)) {
                    graficos.setFill(Color.CADETBLUE);
                    graficos.fillPolygon(
                        new double[]{leftX + size * 0.5, leftX + size * 0.1, leftX + size * 0.9},
                        new double[]{topY, topY + size * 0.35, topY + size * 0.35},
                        3
                    );
                    graficos.fillRoundRect(leftX + size * 0.2, topY + size * 0.25, size * 0.6, size * 0.45, 10, 10);
                    graficos.setStroke(Color.DARKBLUE);
                    graficos.setLineWidth(2);
                    graficos.strokePolygon(
                        new double[]{leftX + size * 0.5, leftX + size * 0.1, leftX + size * 0.9},
                        new double[]{topY, topY + size * 0.35, topY + size * 0.35},
                        3
                    );
                    graficos.strokeRoundRect(leftX + size * 0.2, topY + size * 0.25, size * 0.6, size * 0.45, 10, 10);
                } else {
                    double leftX2 = this.x + 2;
                    double topY2 = this.y + 2;
                    graficos.setFill(Color.RED);
                    graficos.fillOval(leftX2, topY2, size * 0.45, size * 0.45);
                    graficos.fillOval(leftX2 + size * 0.45, topY2, size * 0.45, size * 0.45);
                    graficos.fillPolygon(
                        new double[]{leftX2, leftX2 + size * 0.9, leftX2 + size * 0.45},
                        new double[]{topY2 + size * 0.35, topY2 + size * 0.35, topY2 + size * 0.95},
                        3
                    );
                    graficos.setStroke(Color.DARKRED);
                    graficos.setLineWidth(2);
                    graficos.strokeOval(leftX2, topY2, size * 0.45, size * 0.45);
                    graficos.strokeOval(leftX2 + size * 0.45, topY2, size * 0.45, size * 0.45);
                    graficos.strokePolygon(
                        new double[]{leftX2, leftX2 + size * 0.9, leftX2 + size * 0.45},
                        new double[]{topY2 + size * 0.35, topY2 + size * 0.35, topY2 + size * 0.95},
                        3
                    );
                }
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
