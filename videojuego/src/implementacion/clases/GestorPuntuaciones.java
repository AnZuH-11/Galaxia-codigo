package implementacion.clases;

import java.io.*;
import java.util.*;

public class GestorPuntuaciones {
    private int puntuacionActual;
    private ArrayList<String> top10;
    private String archivoTop10 = "top10_puntuaciones.txt";

    public GestorPuntuaciones() {
        this.puntuacionActual = 0;
        this.top10 = new ArrayList<>();
        cargarTop10();
    }

    public void agregarPuntos(int puntos) {
        this.puntuacionActual += puntos;
    }

    public void establecerPuntos(int puntos) {
        this.puntuacionActual = puntos;
    }

    public int getPuntuacionActual() {
        return puntuacionActual;
    }

    public void resetearPuntuacion() {
        this.puntuacionActual = 0;
    }

    private void cargarTop10() {
        try (BufferedReader reader = new BufferedReader(new FileReader(archivoTop10))) {
            String linea;
            while ((linea = reader.readLine()) != null && top10.size() < 10) {
                top10.add(linea);
            }
        } catch (IOException e) {
            // Archivo no existe, se creará nuevo
            top10 = new ArrayList<>();
        }
    }

    public boolean esTopScores(int puntuacion) {
        // Verifica si la puntuación entra en top 10
        if (top10.size() < 10) {
            return true;
        }
        
        try {
            String ultimaLinea = top10.get(top10.size() - 1);
            int ultimaPuntuacion = Integer.parseInt(ultimaLinea.split(" - ")[1]);
            return puntuacion > ultimaPuntuacion;
        } catch (Exception e) {
            return false;
        }
    }

    public void guardarPuntuacion(String nombre, int puntuacion) {
        String entrada = nombre + " - " + puntuacion;
        top10.add(entrada);
        
        // Ordenar en orden descendente
        top10.sort((a, b) -> {
            try {
                int puntosA = Integer.parseInt(a.split(" - ")[1]);
                int puntosB = Integer.parseInt(b.split(" - ")[1]);
                return Integer.compare(puntosB, puntosA);
            } catch (Exception e) {
                return 0;
            }
        });
        
        // Mantener solo los 10 mejores
        if (top10.size() > 10) {
            top10.subList(10, top10.size()).clear();
        }
        
        guardarTop10EnArchivo();
    }

    private void guardarTop10EnArchivo() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(archivoTop10))) {
            for (String puntuacion : top10) {
                writer.println(puntuacion);
            }
        } catch (IOException e) {
            System.err.println("Error al guardar top 10: " + e.getMessage());
        }
    }

    public ArrayList<String> obtenerTop10() {
        return new ArrayList<>(top10);
    }

    public String mostrarTop10() {
        StringBuilder sb = new StringBuilder("=== TOP 10 PUNTUACIONES ===\n");
        int posicion = 1;
        for (String puntuacion : top10) {
            sb.append(posicion).append(". ").append(puntuacion).append("\n");
            posicion++;
        }
        return sb.toString();
    }
}
