package com.pr3;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Representa a un cliente individual.
 * Guarda sus caracteristicas como el pago, tiempo, salida, entrada.
 */
public class Cliente {
    private static int nextId = 1;
    //Constantes
    final int id;
    final int tiempoLlegada;
    final int tiempoPago;
    //Variables
    int tiempoInicioServicio;
    int tiempoSalida;

    /**
     * Constructor que recibe el tiempo de llegada y dependiendo del mismo
     * genera un tiempo de pago random(3 a 6) y el tiempo de inicio en 0.
     * @param tiempoLlegada
     */
    public Cliente(int tiempoLlegada) {
        this.id = nextId++;
        this.tiempoLlegada = tiempoLlegada;
        this.tiempoPago = ThreadLocalRandom.current().nextInt(3, 6);//Genera un numero random entre 3 y 5
        this.tiempoInicioServicio = 0; // Iniciar en 0
    }
    
    /**
     * Metodo que resetea el contador de nuemro de clientes
     */
    public static void resetearContadorID() {
        nextId = 1;
    }

    /**
     * Calcula el timepo que espero un cliente en la fila
     * @return El tiempo de espera en minutos.
     */
    public int getTiempoEspera() {
        if (tiempoInicioServicio == 0) {
            //Si el cliente no fue atendido, regresa el tiempo desde que llego hasta al final
            return Simulador.TIEMPO_TOTAL_SIMULACION - tiempoLlegada;
        }
        return tiempoInicioServicio - tiempoLlegada;
    }
}

