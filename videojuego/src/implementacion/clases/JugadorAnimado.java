package implementacion.clases;

import java.util.HashMap;
import implementacion.juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;


public class JugadorAnimado extends ObjetoJuego {
   
    private int vidas;
    private HashMap<String, Animacion> animaciones; 
    private String animacionActual;
    private int direccion = 1; //1 para derecha, -1 para izquierda
    private boolean agachado = false;
    private int posicionYMinima = 0; // El jugador ahora puede llegar hasta arriba de la pantalla
    private int posicionYMaxima = 400; // El jugador no puede bajar más de esto
 
  
   

    public int getDireccion() {
        return direccion;
    }

    public void setDireccion(int direccion) {
        this.direccion = direccion;
    }

 

    public JugadorAnimado(int x, int y, String nombreImagen, int velocidad, int vidas, String animacionActual) {
        super(x, y, nombreImagen, velocidad);
        this.vidas = vidas;
        this.ancho = 80;
        this.alto = 80;
        this.animacionActual = animacionActual;
        this.animaciones = new HashMap<String, Animacion>();
        inicializarAnimaciones();
    }

    public int getVidas() {
        return vidas;
    }
    public void setVidas(int vidas) {
        this.vidas = vidas;
    }


    public void inicializarAnimaciones() {
        // Para el vehículo simple, solo necesitamos una imagen
        Rectangle coordenadas[] = {
            new Rectangle(0, 0, 64, 64) // Tamaño del vehículo
        };
        Animacion animacion = new Animacion(0.1, juego.imagenes.get("Carro"), coordenadas);
        animaciones.put("correr", animacion);
        animaciones.put("descanso", animacion);
       // animaciones.put("salto", animacion);
        //animaciones.put("agachar", animacion);
    }

    // Método no utilizado actualmente - el movimiento vertical es directo en mover()
    /*
    public void saltar() {
        if (enSuelo) {
            velocidadY = impulsoSalto;
            enSuelo = false;
        } 
    }
    */

    public void calcularFrame(double t){
        // Las animaciones no se usan actualmente - el vehículo se dibuja directamente
    }

    public Rectangle obtenerRectangulo (){
        return new Rectangle(x + 10, y + 10, 55, 55);  // Rectángulo más amplio para el carro más grande
    }


    //se ejecuta por cada iteracion del ciclo de juego 
    @Override
    public void pintar(GraphicsContext graficos){
        // Dibujar vehículo simple (sin animaciones complejas)
        if (juego.imagenes.containsKey("Carro") && juego.imagenes.get("Carro") != null && !juego.imagenes.get("Carro").isError()) {
            graficos.drawImage(juego.imagenes.get("Carro"), x, y, 80, 80);
        } else {
            graficos.setFill(Color.CYAN);
            graficos.fillOval(x, y, 80, 80);
            graficos.setStroke(Color.BLACK);
            graficos.strokeOval(x, y, 80, 80);
        }

    }

    @Override
    public void mover() {
        // Movimiento horizontal (izquierda/derecha)
        if (juego.izquierda && x > 0) {
            x -= velocidad;
            direccion = -1;
        }
        if (juego.derecha && x <700-ancho) {
            x += velocidad;
            direccion = 1;
        }

        // Movimiento vertical (arriba/abajo)
        if (juego.arriba && y > posicionYMinima) {
            y -= velocidad;
        }
        if (juego.abajo && y < posicionYMaxima) {
            y += velocidad;
        }


        // Animaciones automáticas para scroll vertical
        if (juego.izquierda || juego.derecha) {
            animacionActual = "correr";
        } else {
            animacionActual = "descanso";
        }
    }

    public String getAnimacionActual() {
        return animacionActual;
    }

    public void setAnimacionActual(String animacionActual) {
        this.animacionActual = animacionActual;
    }
    
    public boolean isAgachado() {
        return agachado;
    }

    public void setAgachado(boolean agachado) {
        this.agachado = agachado;
    }

    public void verificarColisionesItem(Item item){
        if (!item.isCapturado() && this.obtenerRectangulo().getBoundsInLocal().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
           item.setCapturado(true); //marca el item como capturado
           if (item.getCantidadVidas() > 0) {
               this.vidas += item.getCantidadVidas();
           }
        }
    }
}


