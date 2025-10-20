package com.pr3;

import javafx.application.Platform;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
/**
 * Clase que simula toda la logica de las filasen costco. Esta clase implementa
 * la clase Runnable para utilizar hilos que se usa para ejecutar las cajas 
 * al mismo tiempo y sus acciones(Cliente llega, paga, se va, llega otro, conteo de tiempos,etc.).
 * Implementa la logica apra manejar los dos tipos de fila y procesar los datos
 * recopilados para las estadisticas.
 */
public class Simulador implements Runnable {

    /*
     * Interfaz
     */
    public interface SimulacionListener {
        void onSimulacionTerminada(String reporteFinal);
    }

    //ENUM que identifica los tipos de filas que hay
    public enum Modo { UNICA, MULTIPLE }

    //Constantes 
    public static final int NUM_CAJAS = 12;
    private static final int HORAS_OPERACION = 2;
    
    public static final int TIEMPO_TOTAL_SIMULACION = HORAS_OPERACION * 60;
    
    private static final double MIN_LLEGADA = 0.5;
    private static final double MAX_LLEGADA = 1.0;

    private final Modo modo;
    private int tiempoActual = 0;
    private int proximoClienteLlegaEn = 0;
    
    private final Caja[] cajas = new Caja[NUM_CAJAS];
    private final ColaCircular<Cliente> filaUnica = new ColaCircular<>(1000); //Cola que se usa para la fila unica
    private final List<Cliente> clientesTerminados = new ArrayList<>();//Lista que guarda todos los clientes terminados
    private volatile boolean simulacionActiva = true;
    private final SimulacionListener listener;

    /**
     * Contructor del simulador , el cual recibe un listener que se
     * para identificar cuando la simulacion se reinicia, ademas
     * recibe el modo que se va utilizar.
     * @param modo
     * @param listener
     */
    public Simulador(Modo modo, SimulacionListener listener) {
        this.modo = modo;
        this.listener = listener;
        Cliente.resetearContadorID();//Se resetea el contador de clientes
        for (int i = 0; i < NUM_CAJAS; i++) {
            cajas[i] = new Caja(i + 1);
        }
    }

    /**
     * Metodo que ejecuta el hilo de la simulacion en el cual 
     * se encuentra el ciclo que se va llamar al metodo de espera.
     */
    @Override
    public void run() {
        cajas[0].estaAbierta = true; //La primera caja siempre esya abierta al correr el hilo
        generarProximaLlegada();

        //El ciclo va seguir hasta que no se supere el tiempo de simulacion y mientras el hilo no se interrumpe 
        while (tiempoActual < TIEMPO_TOTAL_SIMULACION && simulacionActiva && !Thread.currentThread().isInterrupted()) {
            
            //Llegan nuevos clientes
            if (tiempoActual >= proximoClienteLlegaEn) {
                Cliente nuevoCliente = new Cliente(tiempoActual);
                if (modo == Modo.UNICA) {//En modo fila unica va a la fila
                    filaUnica.insertar(nuevoCliente);
                } else {//En modo fila multiple el cliente va buscar la fila mas corta al llegar a las cajas
                    Arrays.stream(cajas)
                          .filter(c -> c.estaAbierta)
                          .min(Comparator.comparingInt(c -> c.filaEnCaja.size()))
                          .ifPresent(cajaMasCorta -> cajaMasCorta.filaEnCaja.insertar(nuevoCliente));
                }
                generarProximaLlegada();//Por ultimo se calcula cuando va llegar el siguiente cleinte
            }

            //Calcular el tiempo de cada caja   
            for (Caja caja : cajas) {
                //Cada caja actualiza su estado en base al cliente
                if (caja.estaAbierta) {
                    Cliente clienteTerminado = caja.simularMinuto(tiempoActual);
                    if (clienteTerminado != null) {
                        clientesTerminados.add(clienteTerminado);
                    }
                }
            }
            
            //En modo dila unica asignar clientes
            if (modo == Modo.UNICA && !filaUnica.isEmpty()) {
                // se busca una caja que este abierta y que tenga meos de 4 cleintes
                for (Caja caja : cajas) {
                    if (caja.estaAbierta && caja.getCargaActual() < 4) {
                        Cliente clienteAsignado = filaUnica.eliminar();
                        if (clienteAsignado != null) {
                            caja.filaEnCaja.insertar(clienteAsignado);
                            break; //Solo se asigna un cliente por cada simulacion de minuto
                        }
                    }
                }
            }
            
            gestionarCajas(); //Se geestionan las cajas

            //Se suma tiempo, es decir, la simualcon sigue
            tiempoActual++;
            try {
                Thread.sleep(25);//Pausa que se hace en el hilo para ver como se comporta fila con control mediante hilo
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); //Se usa este metodo para detener el hilo si se interrumpe
                break;
            }
        }
        
        simulacionActiva = false;
        //Se genera el reporte 
        final String reporte = generarReporteFinal();
        //Aqui se llama al metodo que revisa si la simulacion ya se acabp y 
        //envia el rpeorte para ostrarlo en el text area
        listener.onSimulacionTerminada(reporte);
    }
    
    /**
     * Se genera el tiempo de espera de manera random entre 3 a 5 minutos
     */
    private void generarProximaLlegada() {
        double espera = ThreadLocalRandom.current().nextDouble(MIN_LLEGADA, MAX_LLEGADA);
        proximoClienteLlegaEn = tiempoActual + (int)Math.max(1, espera);
    }
    
/**
 * Contar cuantas cajas hay abiertas
 * @return regresa el numero de cajas abiertas
 */
    private int getCajasAbiertas() {
        return (int) Arrays.stream(cajas).filter(c -> c.estaAbierta).count();
    }
    
    /**
     * Cuenta el numero de clientes en la caja
     * @return Regresa la suma de clientes en la caja contando el arraylist
     */
    private int getClientesEnFilaTotal() {
        if (modo == Modo.UNICA) {
            return filaUnica.size();
        } else {
            return Arrays.stream(cajas).mapToInt(c -> c.filaEnCaja.size()).sum();
        }
    }
    
    /**
     * Logica para cerrar y abrir cajas segun cuantos clientes hay en la caja
     */
    private void gestionarCajas() {
        int cajasAbiertas = getCajasAbiertas();
        if (cajasAbiertas == 0 && getClientesEnFilaTotal() > 0) {
             cajas[0].estaAbierta = true;
             cajasAbiertas = 1;
        }
         
        int clientesEnFila = getClientesEnFilaTotal();
        
        //Se abre una nueva caja si hay 4 o mas cleintes en una caja
        if (cajasAbiertas > 0 && clientesEnFila / cajasAbiertas >= 4) {
            Arrays.stream(cajas)
                  .filter(c -> !c.estaAbierta)
                  .findFirst()
                  .ifPresent(caja -> caja.estaAbierta = true);
        }
        
        //La caja se cierra si el flujo de clientes es poco y hay cajas libres
        if (cajasAbiertas > 1 && clientesEnFila < (cajasAbiertas - 1) * 2) {
             Arrays.stream(cajas)
                   .filter(c -> c.estaAbierta && c.estaLibre() && c.filaEnCaja.isEmpty())
                   .reduce((first, second) -> second)
                   .ifPresent(caja -> {
                       if(caja.id != 1) {
                           caja.estaAbierta = false;
                       }
                   });
        }
    }

    /**
     * Se geenra el reporte final en caso de que se axabo una simulacion
     * @return regresa el string con todo el reporte
     */
    private String generarReporteFinal() {
        if (clientesTerminados.isEmpty()) {
            return "No se atendió a ningún cliente en la simulación.";
        }
        
        StringBuilder reporte = new StringBuilder();
        reporte.append("===>REPORTE<===\n");
        reporte.append("Modo: ").append(modo).append("\n");
        reporte.append("Tiempo Total: ").append(tiempoActual).append(" minutos\n");
        reporte.append("Total de Clientes Atendidos: ").append(clientesTerminados.size()).append("\n\n");
        
        double tiempoEsperaPromedio = clientesTerminados.stream().mapToInt(Cliente::getTiempoEspera).average().orElse(0);
        int tiempoEsperaMax = clientesTerminados.stream().mapToInt(Cliente::getTiempoEspera).max().orElse(0);
        
        reporte.append("===>Estadisticas de Clientes<===\n");
        reporte.append(String.format("Tiempo de Espera Promedio: %.2f minutos\n", tiempoEsperaPromedio));
        reporte.append(String.format("Tiempo de Espera Maximo: %d minutos\n\n", tiempoEsperaMax));
        
        reporte.append("===>Estadisticas por Caja<===\n");
        reporte.append(String.format("%-10s | %-20s | %-20s\n", "Caja N°", "Clientes Atendidos", "Tiempo Abierta (min)"));
        reporte.append("------------------------------------------------------\n");
        for(Caja caja : cajas) {
            if(caja.tiempoAbierta > 0) {
                 reporte.append(String.format("%-10d | %-20d | %-20d\n", caja.id, caja.clientesAtendidos, caja.tiempoAbierta));
            }
        }
        
        return reporte.toString();
    }
    
    /**
     * Crea un estado de tipo snapsht que guarda un esatdo actual y eso.
     * El metodo es sincronizado para caundo se llame el hilo del cual 
     * se obtuvo su estado se diferencie de los demas y se use solo ese
     * puede aceder a los datos.
     * se envia a la clase de GUI
     * @return
     */
    public synchronized Snapshot getSnapshot() {
        if (!simulacionActiva && tiempoActual >= TIEMPO_TOTAL_SIMULACION) {
            return null;
        }
        
        int clientesEnTienda = getClientesEnFilaTotal() + (int) Arrays.stream(cajas).mapToInt(Caja::getCargaActual).sum();
        int clientesPagando = (int) Arrays.stream(cajas).filter(c->!c.estaLibre()).count();

        Caja.Snapshot[] cajasSnaps = new Caja.Snapshot[NUM_CAJAS];
        for(int i=0; i<NUM_CAJAS; i++){
            cajasSnaps[i] = cajas[i].obtenerEstado();
        }

        List<Integer> filaUnicaSnap = filaUnica.getContenido().stream().map(c -> c.id).collect(Collectors.toList());

        return new Snapshot(tiempoActual, modo, clientesEnTienda, getClientesEnFilaTotal(), clientesPagando, cajasSnaps, filaUnicaSnap);
    }
    
    /**
     * Clase estaatica de Snapsjot que guarda los daatos de un estado de la simulacion 
     * para poder usarse en la GUI
     */
    public static class Snapshot {
        public final int tiempoActual;
        public final Modo modo;
        public final int clientesEnTienda;
        public final int clientesEnFila;
        public final int clientesPagando;
        public final Caja.Snapshot[] cajas;
        public final List<Integer> filaUnica;

        Snapshot(int tiempo, Modo modo, int enTienda, int enFila, int pagando, Caja.Snapshot[] cajas, List<Integer> filaUnica) {
            this.tiempoActual = tiempo;
            this.modo = modo;
            this.clientesEnTienda = enTienda;
            this.clientesEnFila = enFila;
            this.clientesPagando = pagando;
            this.cajas = cajas;
            this.filaUnica = filaUnica;
        }
    }
}

