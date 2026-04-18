package implementacion.clases;

import java.util.HashMap;
import java.util.ArrayList;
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
    private ArrayList<Proyectil> proyectiles;
    private long ultimoDisparo = 0;
    private long tiempoEntreDisparos = 100; // ms entre disparos (disparos dobles)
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
        this.animacionActual = animacionActual;
        this.animaciones = new HashMap<String, Animacion>();
        this.proyectiles = new ArrayList<>();
        inicializarAnimaciones();
    }

    public int getVidas() {
        return vidas;
    }
    public void setVidas(int vidas) {
        this.vidas = vidas;
    }


    public void inicializarAnimaciones() {
        // Para la nave simple de galaxia, solo necesitamos una imagen
        Rectangle coordenadas[] = {
            new Rectangle(0, 0, 64, 64) // Tamaño de la nave
        };
        Animacion animacion = new Animacion(0.1, juego.imagenes.get("Nave"), coordenadas);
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

    public void disparar() {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoDisparo > tiempoEntreDisparos) {
            Proyectil proyectil = new Proyectil(x + 20, y - 10, "proyectil", 7, 10);
            proyectiles.add(proyectil);
            ultimoDisparo = ahora;
        }
    }

    public ArrayList<Proyectil> getProyectiles() {
        return proyectiles;
    }

    public void eliminarProyectil(int indice) {
        if (indice >= 0 && indice < proyectiles.size()) {
            proyectiles.remove(indice);
        }
    }

   public void limpiarProyectiles() {
    for (int i = proyectiles.size() - 1; i >= 0; i--) {
        Proyectil p = proyectiles.get(i);

        if (!p.isActivo() || p.getY() < 0) {
            proyectiles.remove(i);
        }
    }
}
    public void calcularFrame(double t){
        // Las animaciones no se usan actualmente - la nave se dibuja directamente
    }

    public Rectangle obtenerRectangulo (){
        return new Rectangle(x + 10, y + 10, 40, 40);  // Rectángulo más pequeño para colisiones precisas
    }


    //se ejecuta por cada iteracion del ciclo de juego 
    @Override
    public void pintar(GraphicsContext graficos){
        // Dibujar nave simple (sin animaciones complejas)
        if (juego.imagenes.containsKey("Nave") && juego.imagenes.get("Nave") != null && !juego.imagenes.get("Nave").isError()) {
            graficos.drawImage(juego.imagenes.get("Nave"), x, y, 60, 60);
        } else {
            graficos.setFill(Color.CYAN);
            graficos.fillOval(x, y, 60, 60);
            graficos.setStroke(Color.BLACK);
            graficos.strokeOval(x, y, 60, 60);
        }

        // Pintar proyectiles
        for (Proyectil proyectil : proyectiles) {
            proyectil.pintar(graficos);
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

        // Mover proyectiles
        for (Proyectil proyectil : proyectiles) {
            proyectil.mover();
        }

        // Limpiar proyectiles inactivos
        limpiarProyectiles();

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


