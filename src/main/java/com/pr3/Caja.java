package com.pr3;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Representa una caja.
 * Se utiliza la clase ColaCircular.
 */
public class Caja {
    final int id;//ID unico de la caja
    boolean estaAbierta = false;
    Cliente clienteActual = null;
    int tiempoRestantePago = 0;

    //Cola circular para cada una de las cajas
    ColaCircular<Cliente> filaEnCaja = new ColaCircular<>(100);

    // Variables para las estadisticas
    int clientesAtendidos = 0;
    int tiempoAbierta = 0;

    /**
     * Constructor que recibe el id(numero de la caja)
     * @param id
     */
    public Caja(int id) {
        this.id = id;
    }

    /**
     * Simula 1 minuto en la caja
     * Atiende al cliente actual y al siguiente en la fila.
     */
    public Cliente simularMinuto(int tiempoActual) {
        if (!estaAbierta) return null; //Verificar si la caja esta abierta
        
        tiempoAbierta++;//acuula tiempo en minutos
        
        // Si no hay cleinte en la caja pagando, pasa al primer cliente
        if (clienteActual == null && !filaEnCaja.isEmpty()) {
            atenderSiguiente(filaEnCaja.eliminar(), tiempoActual);
        }
        
        // Si hay un cliente en la caja, se reduce su tiempo atendiendolo
        if (clienteActual != null) {
            tiempoRestantePago--;
            //Si el timepo restante es menor a 0 el cliente ha terminado de pagar
            if (tiempoRestantePago <= 0) {
                Cliente clienteTerminado = clienteActual;
                clienteTerminado.tiempoSalida = tiempoActual;
                clienteActual = null;
                clientesAtendidos++;
                
                // Ya que se atiende al cliente anterior, llama al siguiente
                if (!filaEnCaja.isEmpty()) {
                    atenderSiguiente(filaEnCaja.eliminar(), tiempoActual);
                }
                
                return clienteTerminado;
            }
        }
        return null;//Si nadie termina de pagar devuelve null
    }

    /**
     * Metodo que recibe el cliente y el tiempo en el cual va la simualcion
     * y hace las asignaciones del tiempo de ese cliente
     * @param cliente
     * @param tiempoActual
     */
    private void atenderSiguiente(Cliente cliente, int tiempoActual) {
        if (cliente != null) {
            this.clienteActual = cliente;
            this.tiempoRestantePago = cliente.tiempoPago;
            if (this.clienteActual.tiempoInicioServicio == 0) {
                this.clienteActual.tiempoInicioServicio = tiempoActual;
            }
        }
    }

    //Saber si una caja esta libre
    public boolean estaLibre() {
        return clienteActual == null;
    }

    /**
     * Devuelve el numero de clientes en la caja, incluyendo el que esta pagando 
     * @return numeroClientes
     */
    public int getCargaActual() {
        int numeroClientes = filaEnCaja.size();
        if (clienteActual != null) {
            numeroClientes++;
        }
        return numeroClientes;
    }
    
    /**
     * Obtiene la infromacion que hay dentro de la cola y regresa
     * un objeto del tipo snapshot para guardar los datos del mismo.
     */
    public Snapshot obtenerEstado() {
        List<Integer> idsEnFila = filaEnCaja.getContenido().stream()
                                             .map(c -> c.id)
                                             .collect(Collectors.toList());
        //Regresa los datos del estado de ese momento para usarlos en la calse de simulador
        return new Snapshot(
            estaAbierta,
            clienteActual != null ? clienteActual.id : -1,
            idsEnFila
        );
    }
    
    /**
     * Clase estatica que guarda todos los datos del estado de un
     * cliente 
     */
    public static class Snapshot {
        public final boolean estaAbierta;
        public final int clientePagandoId;
        public final List<Integer> filaEspera;
        
        Snapshot(boolean estaAbierta, int clientePagandoId, List<Integer> filaEspera) {
            this.estaAbierta = estaAbierta;
            this.clientePagandoId = clientePagandoId;
            this.filaEspera = filaEspera;
        }
    }
}

