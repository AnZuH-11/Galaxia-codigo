
package implementacion.clases;

import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;

public class Animacion {
    private double duracion;
    private Image imagen;
    private Rectangle coordenadas [];


    public Animacion(double duracion, Image imagen, Rectangle coordenadas []) {
        this.duracion = duracion;
        this.imagen = imagen;
        this.coordenadas = coordenadas;
    }
    public double getDuracion() {
        return duracion;
    }
    public void setDuracion(double duracion) {
        this.duracion = duracion;
    }
    public Image getImagen() {
        return imagen;
    }
    public void setImagen(Image imagen) {
        this.imagen = imagen;
    }
    public Rectangle[] getCoordenadas() {
        return coordenadas;
    }
    public void setCoordenadas(Rectangle[] coordenadas) {
        this.coordenadas = coordenadas;
    }
    
    public Rectangle calcularFrameActual(double t){
        int cantidadFrames = this.coordenadas.length;
        int indiceFrameActual = (int) (t%(cantidadFrames*duracion)/duracion);
        return coordenadas[indiceFrameActual];

       
    }




}
