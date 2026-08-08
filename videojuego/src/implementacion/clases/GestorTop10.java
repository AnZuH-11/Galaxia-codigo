package implementacion.clases;

import java.io.*;
import java.util.*;

public class GestorTop10 {
    private static final String ARCHIVO_PUNTUACIONES = "c:\\Users\\carol\\Desktop\\Videojuego-Galaxia\\videojuego\\puntuaciones.txt";
    private static final int MAX_PUNTUACIONES = 10;
    private List<PuntuacionJugador> puntuaciones;

    public GestorTop10() {
        this.puntuaciones = new ArrayList<>();
        cargarPuntuaciones();
    }

    // Clase interna para almacenar puntuación y nombre
    public static class PuntuacionJugador implements Comparable<PuntuacionJugador> {
        public String nombre;
        public int puntos;

        public PuntuacionJugador(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }

        @Override
        public int compareTo(PuntuacionJugador otra) {
            return Integer.compare(otra.puntos, this.puntos); // Descendente
        }

        @Override
        public String toString() {
            return nombre + " - " + puntos + " pts";
        }
    }

    // Cargar puntuaciones desde archivo
    private void cargarPuntuaciones() {
        puntuaciones.clear();
        File archivo = new File(ARCHIVO_PUNTUACIONES);

        if (!archivo.exists()) {
            // Crear archivo con puntuaciones por defecto si no existe
            inicializarArchivo();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null && puntuaciones.size() < MAX_PUNTUACIONES) {
                String[] partes = linea.split(" - ");
                if (partes.length == 2) {
                    try {
                        String nombre = partes[0];
                        int puntos = Integer.parseInt(partes[1].replace(" pts", ""));
                        puntuaciones.add(new PuntuacionJugador(nombre, puntos));
                    } catch (NumberFormatException e) {
                        // Ignorar líneas malformadas
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar puntuaciones: " + e.getMessage());
        }
    }

    // Inicializar archivo con puntuaciones por defecto
    private void inicializarArchivo() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ARCHIVO_PUNTUACIONES))) {
            writer.println("Jugador1 - 1000 pts");
            writer.println("Jugador2 - 900 pts");
            writer.println("Jugador3 - 800 pts");
            writer.println("Jugador4 - 700 pts");
            writer.println("Jugador5 - 600 pts");
            writer.println("Jugador6 - 500 pts");
            writer.println("Jugador7 - 400 pts");
            writer.println("Jugador8 - 300 pts");
            writer.println("Jugador9 - 200 pts");
            writer.println("Jugador10 - 100 pts");
            cargarPuntuaciones(); // Recargar
        } catch (IOException e) {
            System.err.println("Error al crear archivo: " + e.getMessage());
        }
    }

    // Verificar si una puntuación entra al top 10
    public boolean entraAlTop10(int puntos) {
        if (puntuaciones.size() < MAX_PUNTUACIONES) {
            return true; // Siempre entra si hay menos de 10
        }
        return puntos > puntuaciones.get(MAX_PUNTUACIONES - 1).puntos;
    }

    // Agregar nueva puntuación
    public void agregarPuntuacion(String nombre, int puntos) {
        if (entraAlTop10(puntos)) {
            puntuaciones.add(new PuntuacionJugador(nombre, puntos));
            Collections.sort(puntuaciones);

            // Mantener solo las 10 mejores
            while (puntuaciones.size() > MAX_PUNTUACIONES) {
                puntuaciones.remove(puntuaciones.size() - 1);
            }

            guardarPuntuaciones();
        }
    }

    // Guardar puntuaciones en archivo
    private void guardarPuntuaciones() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ARCHIVO_PUNTUACIONES))) {
            for (PuntuacionJugador p : puntuaciones) {
                writer.println(p);
            }
        } catch (IOException e) {
            System.err.println("Error al guardar puntuaciones: " + e.getMessage());
        }
    }
 
    public void limpiarPuntuaciones() {
        puntuaciones.clear();
        guardarPuntuaciones();
    }
 
    // Obtener top 10
    public List<PuntuacionJugador> obtenerTop10() {
        return new ArrayList<>(puntuaciones);
    }

    // Obtener top 10 formateado para mostrar
    public String obtenerTop10Formateado() {
        StringBuilder sb = new StringBuilder("=== TOP 10 PUNTUACIONES ===\n");
        int pos = 1;
        for (PuntuacionJugador p : puntuaciones) {
            sb.append(pos).append(". ").append(p).append("\n");
            pos++;
        }
        return sb.toString();
    }
}
