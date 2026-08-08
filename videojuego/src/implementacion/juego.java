package implementacion;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.application.Platform;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.List;

import implementacion.clases.Fondo;
import implementacion.clases.Item;
import implementacion.clases.JugadorAnimado;
import implementacion.clases.Tile;
import implementacion.clases.Enemigo;
import implementacion.clases.Obstaculo;
import implementacion.clases.Proyectil;
import implementacion.clases.GestorPuntuaciones;
import implementacion.clases.GestorTop10;


public class juego extends Application{
    private GraphicsContext graficos;
    private Group root;
    private Scene escena;
    private Canvas lienzo;
    private JugadorAnimado jugadorAnimado;
    private Fondo fondo;
    public static boolean arriba;
    public static boolean abajo;
    public static boolean izquierda;
    public static boolean derecha;
    public static HashMap<String, Image> imagenes;
    private ArrayList<Tile> tiles;
    private ArrayList<Enemigo> enemigos;
    private ArrayList<Obstaculo> obstaculos;
    private ArrayList<Item> items;  // Items dinámicos
    private ArrayList<Proyectil> proyectiles;
    private GestorPuntuaciones gestor;
    private GestorTop10 gestorTop10;
    private long tiempoDesdeUltimoEnemigo = 0;
    private long tiempoDesdeUltimoDisparo = 0;
    private long intervaloDisparo = 300; // ms entre disparos
    private long tiempoGeneracionEnemigos = 2000; // ms entre generaciones
    private long tiempoDesdeUltimoObstaculo = 0;
    private long tiempoGeneracionObstaculos = 3000; // ms entre generaciones de obstáculos
    private long tiempoDesdeUltimoItem = 0;
    private long tiempoGeneracionItems = 5000; // ms entre generaciones de items
    private long tiempoColisionTileMensaje = 0;
    private int contadorNumEnemigosGenerados = 0;
    private int contadorNumObstaculosGenerados = 0;
    private boolean juegoTerminado = false;
    private String nombreJugador = null;  // Nombre del jugador actual
    private boolean escudoActivo = false;
    private int escudoTiempoRestante = 0;
    private final int duracionEscudo = 180; // frames de escudo activo (~3s a 60fps)
    private int turboTiempoRestante = 0;
    private boolean turboDisponible = true;
    private int escudosDisponibles = 1;
    private int reparacionesDisponibles = 1;
    private final int maxVidas = 5;
    private boolean menuDialogoMostrado = false;
    private int posicionYMasArriba = 0;                  // Altura más alta alcanzada por el jugador
    private int limiteRetroceso = 120;                    // No permitir retroceso mayor a este valor
    // Estados del juego
    private enum EstadoJuego { MENU, JUGANDO, PAUSA, GAME_OVER }
    private EstadoJuego estadoActual = EstadoJuego.MENU;
    // private int posicionYMasArriba = 0; // Controlar retroceso - comentado con scroll
    // private int posicionYMasArriba = 0; // Controlar retroceso - comentado con scroll
 private int tilemap[][] = {
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0},
    {0, 0, 0, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 7, 0}
};


    public static void main(String[] args) throws Exception {
        launch(args);
    }

    @Override
    public void start(Stage ventana) throws Exception {
        inicializarComponentes();
        gestionEventos();
        
        ventana.setScene(escena);
        ventana.setResizable(true);
        ventana.setMinWidth(350);
        ventana.setMinHeight(250);
        
        ventana.show();
        lienzo.requestFocus();  // Pedir foco al canvas para recibir eventos de teclado
        if (nombreJugador == null) {
            mostrarDialogoNombreJugador();
            lienzo.requestFocus();
        }
        cicloJuego();
    }

    public void cicloJuego(){
        long tiempoInicial = System.nanoTime();
        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long tiempoActual) {
                if (estadoActual == EstadoJuego.JUGANDO && !juegoTerminado) {
                    double t = (tiempoActual - tiempoInicial) / 1000000000.0;
                    actualizarEstado(t);
                }
                pintar();  
            }
        };
        animationTimer.start();
    }

    public void actualizarEstado(double t){
        if (juegoTerminado) return;

        // Verificar colisiones con items
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            jugadorAnimado.verificarColisionesItem(item);
            if (item.isCapturado()) {
                if ("itemEscudo".equals(item.getNombreImagen())) {
                    escudoActivo = true;
                    escudoTiempoRestante = duracionEscudo;
                    gestor.agregarPuntos(300); // Puntos por recoger power-up
                } else {
                    gestor.agregarPuntos(500); // Items dan 500 puntos
                }
                items.remove(i);
            }
        }
        
        if (escudoTiempoRestante > 0) {
            escudoTiempoRestante--;
            if (escudoTiempoRestante == 0) {
                escudoActivo = false;
            }
        }
        
        tiempoDesdeUltimoDisparo += 16;
        
        for (int i = proyectiles.size() - 1; i >= 0; i--) {
            Proyectil proyectil = proyectiles.get(i);
            proyectil.mover();

            if (proyectil.getY() + proyectil.getAlto() < 0) {
                proyectiles.remove(i);
                continue;
            }

            boolean disparoEliminado = false;

            for (int j = enemigos.size() - 1; j >= 0; j--) {
                Enemigo enemigo = enemigos.get(j);
                if (enemigo.getVidas() > 0 && proyectil.obtenerRectangulo().getBoundsInLocal()
                        .intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
                    if (enemigo.getTipo() == 1) {
                        enemigo.recibirDanio(proyectil.getDanio());
                        if (enemigo.getVidas() <= 0) {
                            enemigos.remove(j);
                            gestor.agregarPuntos(200);
                        }
                        proyectiles.remove(i);
                        disparoEliminado = true;
                        break;
                    }
                }
            }

            if (disparoEliminado) {
                continue;
            }

            for (int j = obstaculos.size() - 1; j >= 0; j--) {
                Obstaculo obstaculo = obstaculos.get(j);
                if (proyectil.obtenerRectangulo().getBoundsInLocal()
                        .intersects(obstaculo.obtenerRectangulo().getBoundsInLocal())) {
                    if (obstaculo.getTipo() == 1 && obstaculo.isDestructible()) {
                        obstaculo.recibirDanio(proyectil.getDanio());
                        if (obstaculo.estaDestruido()) {
                            obstaculos.remove(j);
                            gestor.agregarPuntos(100);
                        }
                        proyectiles.remove(i);
                        disparoEliminado = true;
                    }
                    break;
                }
            }
        }

        jugadorAnimado.calcularFrame(t);
        int xAnterior = jugadorAnimado.getX();
        int yAnterior = jugadorAnimado.getY();
        jugadorAnimado.mover();

        // Scroll automático del escenario para que el fondo avance solo.
        int velocidadScroll = 4;
        if (turboTiempoRestante > 0) {
            velocidadScroll = 8;
            turboTiempoRestante--;
            if (turboTiempoRestante == 0) {
                turboDisponible = false;
            }
        }
        desplazarEscenario(velocidadScroll);
        regenerarTilemap();

        verificarColisionConTiles(xAnterior, yAnterior);

        // Generar enemigos planificados (no aleatorios)
        tiempoDesdeUltimoEnemigo += 16; // Aproximadamente 16ms entre frames @ 60FPS
        if (tiempoDesdeUltimoEnemigo >= tiempoGeneracionEnemigos) {
            generarEnemigo();
            tiempoDesdeUltimoEnemigo = 0;
        }

        // Generar obstáculos planificados
        tiempoDesdeUltimoObstaculo += 16; // Aproximadamente 16ms entre frames @ 60FPS
        if (tiempoDesdeUltimoObstaculo >= tiempoGeneracionObstaculos) {
            generarObstaculo();
            tiempoDesdeUltimoObstaculo = 0;
        }

        // Generar items planificados
        tiempoDesdeUltimoItem += 16; // Aproximadamente 16ms entre frames @ 60FPS
        if (tiempoDesdeUltimoItem >= tiempoGeneracionItems) {
            generarItem();
            tiempoDesdeUltimoItem = 0;
        }

        // Actualizar items y eliminar los capturados
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            item.mover();  // Mover items hacia abajo
            if (item.isCapturado() || item.getY() > 500) {
                items.remove(i);
            }
        }

        // Actualizar enemigos y verificar colisiones
        for (int i = enemigos.size() - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            e.moveTowardPlayer(jugadorAnimado);
            e.mover();

// Verificar colisión con jugador - Restar vida o usar escudo
            if (e.getVidas() > 0 && e.obtenerRectangulo().getBoundsInLocal()
                    .intersects(jugadorAnimado.obtenerRectangulo().getBoundsInLocal())) {
                if (escudoActivo) {
                    escudoActivo = false;
                    escudosDisponibles = Math.max(0, escudosDisponibles - 1);
                } else {
                    jugadorAnimado.setVidas(jugadorAnimado.getVidas() - 1);
                }
                e.recibirDanio(e.getVidas());  // Destruir enemigo tras colisión
                
                if (jugadorAnimado.getVidas() <= 0) {
                    juegoTerminado = true;
                    mostrarGameOver();
                }
                continue;  // Evitar procesamiento adicional de este enemigo
            }

            // Eliminar enemigos fuera de pantalla
            if (e.getY() > 500) {
                enemigos.remove(i);
            }
        }

        // Actualizar obstáculos y verificar colisiones
for (int i = obstaculos.size() - 1; i >= 0; i--) {
    Obstaculo obs = obstaculos.get(i);
    obs.mover();

            // Verificar colisión con jugador - Restar vida
            if (obs.obtenerRectangulo().getBoundsInLocal()
                    .intersects(jugadorAnimado.obtenerRectangulo().getBoundsInLocal())) {
                if (escudoActivo) {
                    escudoActivo = false;
                    escudosDisponibles = Math.max(0, escudosDisponibles - 1);
                } else {
                    jugadorAnimado.setVidas(jugadorAnimado.getVidas() - 1);
                }
                obstaculos.remove(i);  // Eliminar obstáculo después de colisión
                
                if (jugadorAnimado.getVidas() <= 0) {
                    juegoTerminado = true;
                    mostrarGameOver();
                }
                continue;  
            }

            // Eliminar obstáculos fuera de pantalla y dar puntos por evadir
            if (obs.getY() > 500) {
                obstaculos.remove(i);
                gestor.agregarPuntos(20); // 20 puntos por evadir obstáculo
            }
        }
    }

private void generarEnemigo() {
    // Alterna de forma planificada entre Carro Azul (1) y Camión (2)[cite: 1, 2]
    int tipo = (contadorNumEnemigosGenerados % 2 == 0) ? 1 : 2;
    
    // Posiciones X centradas en los 3 carriles de la pista
    int[] carrilesX = {220, 330, 440};
    int x = carrilesX[contadorNumEnemigosGenerados % carrilesX.length];
    
    // Si el carril está muy cerca del jugador, moverlo al siguiente
    if (Math.abs(x - jugadorAnimado.getX()) < 60) {
        x = carrilesX[(contadorNumEnemigosGenerados + 1) % carrilesX.length];   
    }
    
    int y = -130; // Nace arriba fuera de la vista
    int vidas = (tipo == 1) ? 1 : 2; // El camión tiene más vida
    int velocidad = (tipo == 1) ? 3 : 2; // El carro azul es más rápido
        
    Enemigo enemigo = new Enemigo(x, y, "enemigo" + tipo, velocidad, tipo, vidas);
    enemigos.add(enemigo);
    contadorNumEnemigosGenerados++;
}
    private void generarObstaculo() {
        int[] posicionesX = {120, 300, 500};
        int x = posicionesX[contadorNumObstaculosGenerados % posicionesX.length];
        int y = -120; // Nace por encima de la pantalla y baja hacia el jugador
        int tipo = 1;
        int vidas = 2; // Los obstáculos tienen vida fija
        boolean destructible = true;
        int velocidad = 2;
        
        Obstaculo obstaculo = new Obstaculo(x, y, "obstaculo1", velocidad, tipo, vidas, destructible);
        obstaculos.add(obstaculo);
        contadorNumObstaculosGenerados++;

    }

    private void generarItem() {
        int[] posicionesX = {120, 300, 500};
        int x = posicionesX[contadorNumObstaculosGenerados % posicionesX.length];
        int y = -100;
        int velocidad = 1;  // Items caen lentamente
        
        String tipoItem = Math.random() < 0.5 ? "itemVida" : "itemEscudo";
        int cantidadVidas = "itemVida".equals(tipoItem) ? 1 : 0;
        Item item = new Item(x, y, tipoItem, velocidad, cantidadVidas);
        items.add(item);
    }

    private void reiniciarJuego() {
        // Resetear variables
        enemigos.clear();
        obstaculos.clear();
        items.clear();
        proyectiles.clear();
        tiles.clear();
        gestor = new GestorPuntuaciones();
        jugadorAnimado = new JugadorAnimado(325, 350, "Carro", 6, 3, "descanso");
        posicionYMasArriba = jugadorAnimado.getY();
        juegoTerminado = false;
        escudoActivo = false;
        tiempoDesdeUltimoDisparo = 0;
        turboTiempoRestante = 0;
        turboDisponible = true;
        escudosDisponibles = 1;
        reparacionesDisponibles = 1;
        
        // Reinicializar tiles
        inicializarTiles();
        // posicionYMasArriba = jugadorAnimado.getY();
    }

    private void mostrarGameOver() {
        estadoActual = EstadoJuego.GAME_OVER;
        int puntuacionFinal = gestor.getPuntuacionActual();
        System.out.println("\n========================================");
        System.out.println("¡JUEGO TERMINADO!");
        System.out.println("Jugador: " + nombreJugador);
        System.out.println("Puntuación Final: " + puntuacionFinal);
        System.out.println("========================================\n");

        // Guardar la puntuación del jugador
        if (puntuacionFinal > 0) {
            gestorTop10.agregarPuntuacion(nombreJugador, puntuacionFinal);
            System.out.println("Puntuación guardada: " + nombreJugador + " - " + puntuacionFinal + " pts");
            
            if (gestorTop10.entraAlTop10(puntuacionFinal)) {
                System.out.println("¡Felicidades! ¡ENTRASTE EN EL TOP 10!");
            }
        }

        // Mostrar top 10 actual
        System.out.println(gestorTop10.obtenerTop10Formateado());
    }

    private void mostrarDialogoNombreJugador() {
        if (menuDialogoMostrado) {
            return;
        }
        menuDialogoMostrado = true;

        while (true) {
            TextInputDialog dialog = new TextInputDialog("Jugador");
            dialog.setTitle("RETRO ROAD RUSH");
            dialog.setHeaderText("Bienvenido a RETRO ROAD RUSH");
            dialog.setContentText("¿Cuál es tu nombre?");

            Optional<String> resultado = dialog.showAndWait();

            if (resultado.isPresent()) {
                nombreJugador = resultado.get().trim();
                if (nombreJugador.isEmpty()) {
                    Alert aviso = new Alert(Alert.AlertType.INFORMATION, "Debes ingresar tu nombre", ButtonType.OK);
                    aviso.setHeaderText(null);
                    aviso.setTitle("Nombre requerido");
                    aviso.showAndWait();
                    // loop to re-prompt
                    continue;
                }
                // Nombre válido
                break;
            } else {
                // Usuario pulsó Cancelar o cerró el diálogo: preguntar si desea salir
                Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION, "¿Deseas salir del juego?", ButtonType.YES, ButtonType.NO);
                confirmar.setHeaderText(null);
                confirmar.setTitle("Salir");
                Optional<ButtonType> resp = confirmar.showAndWait();
                if (resp.isPresent() && resp.get() == ButtonType.YES) {
                    Platform.exit();
                    System.exit(0);
                    return;
                } else {
                    Alert aviso = new Alert(Alert.AlertType.INFORMATION, "Debes ingresar tu nombre", ButtonType.OK);
                    aviso.setHeaderText(null);
                    aviso.setTitle("Nombre requerido");
                    aviso.showAndWait();
                    // loop to re-prompt
                    continue;
                }
            }
        }
    }

    public void inicializarComponentes(){
        imagenes = new HashMap<String, Image>();
        cargarImagenes();
        
        gestor = new GestorPuntuaciones();
        gestorTop10 = new GestorTop10();
        jugadorAnimado = new JugadorAnimado(325, 350, "Carro", 6, 3, "descanso");
        posicionYMasArriba = jugadorAnimado.getY();
        fondo = new Fondo(0, 0, "Background", "Background2", 4);
        inicializarTiles();
        
        enemigos = new ArrayList<>();
        obstaculos = new ArrayList<>();
        items = new ArrayList<>();  // ArrayList de items dinámicos
        proyectiles = new ArrayList<>();
        
        root = new Group();
        escena = new Scene(root, 700, 500);
        lienzo = new Canvas();
        lienzo.widthProperty().bind(escena.widthProperty());
        lienzo.heightProperty().bind(escena.heightProperty());
        lienzo.setFocusTraversable(true);  // Permitir que el canvas reciba foco
        root.getChildren().add(lienzo);
        graficos = lienzo.getGraphicsContext2D();
    }

    public void inicializarTiles(){
        tiles = new ArrayList<Tile>();
        // Crear tilemap con scroll (velocidad 2, como el fondo anterior)
        for (int i = 0; i < tilemap.length; i++) {
            for (int j = 0; j < tilemap[i].length; j++) {
                if (tilemap[i][j] != 0) {
                   this.tiles.add(new Tile(tilemap[i][j], j * 38, i * 38, "tilemapG", 2, 38, 38));
                }     
            }
        }
    }

    // Código de regeneración del tilemap para mantener el scroll vertical activo.
    private void regenerarTilemap(){
        // Eliminar tiles que han salido de pantalla
        for (int i = tiles.size() - 1; i >= 0; i--) {
            Tile t = tiles.get(i);
            if (t.getY() >= 500) {
                tiles.remove(i);
            }
        }
        
        // Crear nuevos tiles en la parte superior si es necesario
        int minY = Integer.MAX_VALUE;
        for (Tile t : tiles) {
            if (t.getY() < minY) {
                minY = t.getY();
            }
        }
        
        // Si no hay tiles o el más arriba está muy bajo, regenerar completamente
        if (tiles.isEmpty() || minY > 0) {
            // Recrear todos los tiles del mapa
            for (int i = 0; i < tilemap.length; i++) {
                for (int j = 0; j < tilemap[i].length; j++) {
                    if (tilemap[i][j] != 0) {
                        this.tiles.add(new Tile(tilemap[i][j], j * 38, i * 38 - 500, "tilemapG", 2, 38, 38));
                    }
                }
            }
        }
    }

    private void actualizarScrollPorJugador() {
        int posicionActualJugador = jugadorAnimado.getY();

        if (posicionActualJugador < posicionYMasArriba) {
            int desplazamiento = posicionYMasArriba - posicionActualJugador;
            posicionYMasArriba = posicionActualJugador;
            desplazarEscenario(desplazamiento);
        } else if (arriba && posicionActualJugador <= 0) {
            // El jugador está en el borde superior y sigue avanzando: empujar el escenario.
            desplazarEscenario(jugadorAnimado.getVelocidad());
        }
    }

    private void desplazarEscenario(int desplazamiento) {
        fondo.desplazar(desplazamiento);

        for (Tile tile : tiles) {
            tile.setY(tile.getY() + desplazamiento);
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.setY(enemigo.getY() + desplazamiento);
        }

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.setY(obstaculo.getY() + desplazamiento);
        }

        for (Item item : items) {
            item.setY(item.getY() + desplazamiento);
        }
    }

    private Image cargarImagen(String clave, String rutaRelativa) {
        Path path = Paths.get(rutaRelativa);
        if (!Files.exists(path)) {
            path = Paths.get(System.getProperty("user.dir")).resolve(rutaRelativa);
        }
        if (!Files.exists(path)) {
            path = Paths.get(System.getProperty("user.dir")).resolve("videojuego").resolve(rutaRelativa);
        }

        if (!Files.exists(path)) {
            System.err.println("No se encontró imagen: " + clave + " (" + rutaRelativa + ") desde: " + System.getProperty("user.dir"));
            return null;
        }

        String uri = path.toAbsolutePath().toUri().toString();
        Image imagen = new Image(uri, false);
        if (imagen.isError()) {
            System.err.println("Error cargando imagen: " + clave + " -> " + uri + " : " + imagen.getException());
            return null;
        }
        System.out.println("Imagen cargada: " + clave + " -> " + uri + " (" + imagen.getWidth() + "x" + imagen.getHeight() + ")");
        return imagen;
    }

    public void cargarImagenes(){
        // Cargar fondo de la pista
        imagenes.put("Background", cargarImagen("Background", "imagenes/Pista.png"));
        imagenes.put("Background2", cargarImagen("Background2", "imagenes/Pista.png"));
        
        // Cargar carro del jugador
        imagenes.put("Carro", cargarImagen("Carro", "imagenes/Carro.png"));
      
        // Cargar tilemap de la pista
        imagenes.put("tilemapG", cargarImagen("tilemapG", "imagenes/tilemapG.png"));
        
        // Cargar items de vida / escudo
        imagenes.put("itemVida", cargarImagen("itemVida", "imagenes/Vida.png"));
        imagenes.put("itemEscudo", cargarImagen("itemEscudo", "imagenes/Reparacion.png"));
        
        // Cargar enemigos
        imagenes.put("enemigo1", cargarImagen("enemigo1", "imagenes/enemigo 1.png"));
        imagenes.put("enemigo2", cargarImagen("enemigo2", "imagenes/EnemigoC2.png"));
         
        // Cargar proyectil
        imagenes.put("proyectil", cargarImagen("proyectil", "imagenes/proyectil.png"));
    
        // Cargar obstáculos
        imagenes.put("obstaculo1", cargarImagen("obstaculo1", "imagenes/Obsta1.png"));
    }
    private static final double ANCHO_ORIGINAL = 700.0;
    private static final double ALTO_ORIGINAL = 500.0;

    private void verificarColisionConTiles(int xAnterior, int yAnterior) {
        Rectangle jugadorRect = jugadorAnimado.obtenerRectangulo();
        boolean chocando = false;

        for (Tile tile : tiles) {
            Rectangle tileRect = new Rectangle(tile.getX(), tile.getY(), tile.getAncho(), tile.getAlto());
            if (jugadorRect.getBoundsInLocal().intersects(tileRect.getBoundsInLocal())) {
                chocando = true;
                break;
            }
        }

        if (chocando) {
            if (!buscarRutaAlternativa()) {
                jugadorAnimado.setX(xAnterior);
                jugadorAnimado.setY(yAnterior);
            }
            tiempoColisionTileMensaje = System.currentTimeMillis();
        }
    }

    private boolean buscarRutaAlternativa() {
        int baseX = jugadorAnimado.getX();
        int baseY = jugadorAnimado.getY();

        // Buscar primer hueco libre a los lados.
        for (int offset = 10; offset <= 120; offset += 10) {
            for (int direction : new int[] { -1, 1 }) {
                int candidatoX = baseX + direction * offset;
                if (candidatoX < 0 || candidatoX > 660) {
                    continue;
                }

                Rectangle prueba = new Rectangle(candidatoX + 10, baseY + 10, 40, 40);
                if (!colisionConTiles(prueba)) {
                    jugadorAnimado.setX(candidatoX);
                    return true;
                }
            }
        }

        // Si no hay ruta horizontal, intentar un ajuste vertical pequeño.
        for (int offset = 10; offset <= 80; offset += 10) {
            for (int direction : new int[] { -1, 1 }) {
                int candidatoY = baseY + direction * offset;
                if (candidatoY < 0 || candidatoY > 460) {
                    continue;
                }

                Rectangle prueba = new Rectangle(baseX + 10, candidatoY + 10, 40, 40);
                if (!colisionConTiles(prueba)) {
                    jugadorAnimado.setY(candidatoY);
                    return true;
                }
            }
        }

        return false;
    }

    private boolean colisionConTiles(Rectangle rect) {
        for (Tile tile : tiles) {
            Rectangle tileRect = new Rectangle(tile.getX(), tile.getY(), tile.getAncho(), tile.getAlto());
            if (rect.getBoundsInLocal().intersects(tileRect.getBoundsInLocal())) {
                return true;
            }
        }
        return false;
    }

    public void pintar() {
        graficos.clearRect(0, 0, lienzo.getWidth(), lienzo.getHeight());

        double anchoVentana = lienzo.getWidth();
        double altoVentana = lienzo.getHeight();
        
        double escalaX = anchoVentana / ANCHO_ORIGINAL;
        double escalaY = altoVentana / ALTO_ORIGINAL;
        double escalaUniforme = Math.min(escalaX, escalaY);
        
        double nuevoAncho = ANCHO_ORIGINAL * escalaUniforme;
        double nuevoAlto = ALTO_ORIGINAL * escalaUniforme;
        
        double xOffset = (anchoVentana - nuevoAncho) / 2.0;
        double yOffset = (altoVentana - nuevoAlto) / 2.0;

        graficos.save();
        graficos.translate(xOffset, yOffset); 
        graficos.scale(escalaUniforme, escalaUniforme);
        
        // Dibujar según el estado
        if (estadoActual == EstadoJuego.MENU) {
            mostrarMenu();
        } else {
            // Dibujar fondo carretera
            fondo.pintar(graficos);
            
            // Dibujar tilemap dinámico
            for (int i = 0; i < tiles.size(); i++) {
                tiles.get(i).pintar(graficos);
            }
            
            // Dibujar enemigos
            for (Enemigo e : enemigos) {
                e.pintar(graficos);
            }

            // Dibujar obstáculos
            for (Obstaculo obs : obstaculos) {
                obs.pintar(graficos);
            }
            
            // Dibujar items dinámicos
            for (Item item : items) {
                item.pintar(graficos);
            }

            // Dibujar proyectiles activos
            for (Proyectil proyectil : proyectiles) {
                proyectil.pintar(graficos);
            }
             
            jugadorAnimado.pintar(graficos);
            
            // Panel de estado (vida + puntuación)
            double panelX = 450;
            double panelY = 10;
            double panelWidth = 240;
            double panelHeight = 90;
            graficos.setFill(new Color(0, 0, 0, 0.75));
            graficos.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
            graficos.setStroke(Color.WHITE);
            graficos.setLineWidth(2);
            graficos.strokeRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
            
            graficos.setFill(Color.WHITE);
            graficos.setFont(new Font("Arial", 18));
            graficos.fillText("Vidas: " + jugadorAnimado.getVidas(), panelX + 15, panelY + 28);
            graficos.fillText("Puntos: " + gestor.getPuntuacionActual(), panelX + 15, panelY + 55);

            if (escudoActivo) {
                graficos.setFill(Color.LIGHTBLUE);
                graficos.setFont(new Font("Arial", 16));
                graficos.fillText("Escudo activo (" + escudoTiempoRestante + ")", panelX + 15, panelY + 80);
            }


            if (System.currentTimeMillis() - tiempoColisionTileMensaje <= 1500) {
                graficos.setFill(Color.YELLOW);
                graficos.setFont(new Font("Arial", 18));
                graficos.fillText("¡Bloqueado! Busca otra alternativa para salir", 160, 470);
            }
            
            // Mostrar PAUSA si está pausado
            if (estadoActual == EstadoJuego.PAUSA) {
                graficos.setFill(new Color(0, 0, 0, 0.7));
                graficos.fillRect(0, 0, 700, 500);
                graficos.setFill(Color.WHITE);
                graficos.setFont(new Font("Arial", 36));
                graficos.fillText("PAUSA", 290, 200);
                graficos.setFont(new Font("Arial", 16));
                graficos.fillText("Presiona P para continuar", 250, 250);
            } else if (estadoActual == EstadoJuego.GAME_OVER) {
                // Fondo oscuro
                graficos.setFill(new Color(0, 0, 0, 0.7));
                graficos.fillRect(0, 0, 700, 500);
                
                // Texto Game Over
                graficos.setFill(Color.RED);
                graficos.setFont(new Font("Arial", 48));
                graficos.fillText("GAME OVER", 180, 150);
                
                // Puntuación final
                graficos.setFill(Color.WHITE);
                graficos.setFont(new Font("Arial", 24));
                graficos.fillText("Puntuación: " + gestor.getPuntuacionActual(), 220, 220);
                
                // Instrucciones
                graficos.setFont(new Font("Arial", 16));
                graficos.fillText("Presiona R para volver al menú", 200, 300);
            }
        }

        graficos.restore();
    }
    
    private void mostrarMenu() {
        // Recargar top 10 cada vez que se muestra el menú
        gestorTop10 = new GestorTop10();
        
        // Fondo
        graficos.setFill(Color.web("#0a0e27"));
        graficos.fillRect(0, 0, 700, 500);
        
        // Título
        graficos.setFill(Color.CYAN);
        graficos.setFont(new Font("Arial", 48));
        graficos.fillText("RETRO ROAD RUSH", 140, 100);
        
        // Mostrar nombre del jugador
        graficos.setFill(Color.LIME);
        graficos.setFont(new Font("Arial", 14));
        graficos.fillText("Jugador: " + nombreJugador, 50, 140);
        
        // TOP 10
        graficos.setFill(Color.YELLOW);
        graficos.setFont(new Font("Arial", 16));
        graficos.fillText("TOP 10 MEJORES PUNTUACIONES:", 150, 175);
        
        // Mostrar top 10
        graficos.setFill(Color.WHITE);
        graficos.setFont(new Font("Arial", 12));
        List<implementacion.clases.GestorTop10.PuntuacionJugador> top10 = gestorTop10.obtenerTop10();
        int y = 200;
        for (int i = 0; i < top10.size() && i < 8; i++) {
            implementacion.clases.GestorTop10.PuntuacionJugador p = top10.get(i);
            graficos.fillText((i + 1) + ". " + p.nombre + " - " + p.puntos + " pts", 200, y);
            y += 20;
        }
        
        // Instrucción para comenzar
        graficos.setFill(Color.LIME);
        graficos.setFont(new Font("Arial", 18));
        graficos.fillText("Presiona ENTER para comenzar", 150, 450);
        graficos.setFont(new Font("Arial", 14));
        graficos.fillText("Presiona C para limpiar el TOP 10", 180, 475);
    }

    public void gestionEventos(){
        escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                
                switch (code) {
                    case RIGHT:
                        derecha = true;
                        jugadorAnimado.setDireccion(1);
                        break;
                    case LEFT:
                        izquierda = true;
                        jugadorAnimado.setDireccion(-1);
                        break;
                    case UP:
                        arriba = true;
                        break;          
                    case DOWN:
                        abajo = true;
                        break;
                            case P:
                        if (estadoActual == EstadoJuego.JUGANDO) {
                            estadoActual = EstadoJuego.PAUSA;
                        } else if (estadoActual == EstadoJuego.PAUSA) {
                            estadoActual = EstadoJuego.JUGANDO;
                        }
                        break;
                            case SPACE:
                                if (estadoActual == EstadoJuego.JUGANDO && tiempoDesdeUltimoDisparo >= intervaloDisparo) {
                                    int proyectilX = jugadorAnimado.getX() + 20;
                                    int proyectilY = jugadorAnimado.getY() - 10;
                                    proyectiles.add(new Proyectil(proyectilX, proyectilY, "proyectil", 12, 1));
                                    tiempoDesdeUltimoDisparo = 0;
                                }
                                break;
                            case DIGIT1:
                                if (estadoActual == EstadoJuego.JUGANDO && turboDisponible) {
                                    turboTiempoRestante = 120; // turbo por 120 frames
                                    turboDisponible = false;
                                }
                                break;
                            case DIGIT2:
                                if (estadoActual == EstadoJuego.JUGANDO && escudosDisponibles > 0 && !escudoActivo) {
                                    escudoActivo = true;
                                }
                                break;
                            case DIGIT3:
                                if (estadoActual == EstadoJuego.JUGANDO && reparacionesDisponibles > 0 && jugadorAnimado.getVidas() < maxVidas) {
                                    jugadorAnimado.setVidas(jugadorAnimado.getVidas() + 1);
                                    reparacionesDisponibles--;
                        }
                        break;
                    case C:
                        if (estadoActual == EstadoJuego.MENU) {
                            gestorTop10.limpiarPuntuaciones();
                        }
                        break;
                    case ENTER:
                        if (estadoActual == EstadoJuego.MENU) {
                            if (nombreJugador == null) {
                                mostrarDialogoNombreJugador();
                            }
                            estadoActual = EstadoJuego.JUGANDO;
                            reiniciarJuego();
                        }
                        break;
                    case R:
                        if (estadoActual == EstadoJuego.GAME_OVER) {
                            estadoActual = EstadoJuego.MENU;
                            juegoTerminado = false;
                            nombreJugador = null;  // Limpiar nombre para que se pida nuevamente
                            menuDialogoMostrado = false;
                        }
                        break;
                    default:
                        break;
                }
            }
        });
    
        escena.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                
                switch (code) {
                    case RIGHT:
                        derecha = false;
                        break;
                    case LEFT:
                        izquierda = false;
                        break;
                    case UP:
                        arriba = false;
                        break;          
                    case DOWN:
                        abajo = false;
                        break;
                    default:
                        break;
                }
            }
        });
    }
}

