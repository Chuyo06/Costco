package com.pr3;

import java.util.ArrayList;
import java.util.List;

/**
 * Tu implementación de una Cola Circular, adaptada para el simulador.
 * Usa la lógica de inicio/fin en -1.
 */
public class ColaCircular<T> {
    private T[] colaCircular;
    private int inicio;
    private int fin;
    private int tamanioMax;

    public ColaCircular(int size) {
        this.tamanioMax = size; // Usamos el tamaño exacto que pides
        colaCircular = (T[]) new Object[this.tamanioMax];
        this.inicio = -1;
        this.fin = -1;
    }

    /**
     * Comprueba si la cola está vacía.
     */
    public boolean isEmpty() {
        return inicio == -1;
    }

    /**
     * Comprueba si la cola está llena.
     */
    public boolean estaLlena() {
        return (fin == tamanioMax - 1 && inicio == 0) || (fin + 1) == inicio;
    }

    /**
     * Devuelve el número de elementos en la cola.
     */
    public int size() {
        if (isEmpty()) {
            return 0;
        }
        if (fin >= inicio) {
            return fin - inicio + 1;
        }
        return tamanioMax - (inicio - fin) + 1;
    }

    /**
     * Inserta un elemento al final de la cola (basado en tu lógica).
     */
    public void insertar(T dato) {
        if (estaLlena()) {
            System.out.println("Desbordamiento");
            return;
        }
        
        if (fin == tamanioMax - 1) {
            fin = 0;
        } else {
            fin++;
        }
        
        colaCircular[fin] = dato;
        
        if (inicio == -1) {
            inicio = 0;
        }
    }

    /**
     * Elimina un elemento del inicio de la cola (basado en tu lógica).
     */
    public T eliminar() {
        T dato = null;
        if (isEmpty()) {
            System.out.println("Subdesbordamiento");
            return null;
        }

        dato = colaCircular[inicio];

        if (inicio == fin) { // Si solo quedaba un elemento
            inicio = -1;
            fin = -1;
        } else if (inicio == tamanioMax - 1) { // Si estamos en el último índice
            inicio = 0;
        } else {
            inicio++;
        }
        return dato;
    }
    
    /**
     * Obtiene una lista con los elementos actuales de la cola para visualización.
     */
    public List<T> getContenido() {
        List<T> listaContenido = new ArrayList<>();
        if (!isEmpty()) {
            if (fin >= inicio) {
                for (int i = inicio; i <= fin; i++) {
                    listaContenido.add(colaCircular[i]);
                }
            } else {
                for (int i = inicio; i < tamanioMax; i++) {
                    listaContenido.add(colaCircular[i]);
                }
                for (int i = 0; i <= fin; i++) {
                    listaContenido.add(colaCircular[i]);
                }
            }
        }
        return listaContenido;
    }
}

