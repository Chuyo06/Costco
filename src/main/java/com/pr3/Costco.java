package com.pr3;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;


public class Costco extends Application implements Simulador.SimulacionListener {

    private Simulador simulador;
    private Pane canvas;
    private Text tiempoSimulacionText;
    private Text clientesEnTiendaText, clientesEnFilaText, clientesPagandoText;
    private Button btnFilaUnica, btnFilaMultiple, btnReiniciar;
    private TextArea resultadosTextArea;
    private AnimationTimer gameLoop;
    private Thread hiloSimulacion;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Costco");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #F0F0F0;");

        VBox leftPanel = new VBox(20);
        leftPanel.setPadding(new Insets(0, 15, 0, 0));
        leftPanel.setPrefWidth(300);

        VBox estadisticasEnVivo = new VBox(10);
        estadisticasEnVivo.setPadding(new Insets(10));
        estadisticasEnVivo.setStyle("-fx-border-color: #CCCCCC; -fx-background-color: #FAFAFA;");
        estadisticasEnVivo.setAlignment(Pos.CENTER_LEFT);
        
        Text statsTitulo = new Text("Estadisticas");
        statsTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        tiempoSimulacionText = new Text("Tiempo: 00:00");
        tiempoSimulacionText.setFont(Font.font("Arial", 14));
        
        clientesEnTiendaText = new Text("Clientes Totales en Tienda: 0");
        clientesEnFilaText = new Text("Clientes en Fila: 0");
        clientesPagandoText = new Text("Clientes Pagando: 0");
        
        estadisticasEnVivo.getChildren().addAll(statsTitulo, tiempoSimulacionText, new Separator(), clientesEnTiendaText, clientesEnFilaText, clientesPagandoText);
        
        VBox botonesLayout = new VBox(10);
        botonesLayout.setAlignment(Pos.CENTER_LEFT);
        btnFilaUnica = new Button("Fila Unica");
        btnFilaMultiple = new Button("Fila Multiple");
        btnReiniciar = new Button("Reiniciar");
        btnReiniciar.setDisable(true);
        btnFilaUnica.setMaxWidth(Double.MAX_VALUE);
        btnFilaMultiple.setMaxWidth(Double.MAX_VALUE);
        btnReiniciar.setMaxWidth(Double.MAX_VALUE);
        
        botonesLayout.getChildren().addAll(btnFilaUnica, btnFilaMultiple, new Separator(), btnReiniciar);
        
        VBox resultadosFinales = new VBox(5);
        resultadosFinales.setPadding(new Insets(10));
        resultadosFinales.setStyle("-fx-border-color: #CCCCCC; -fx-background-color: #FFFFFF;");
        Text resultadosTitulo = new Text("Resultados de la simulacion");
        resultadosTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        resultadosTextArea = new TextArea();
        resultadosTextArea.setEditable(false);
        resultadosTextArea.setFont(Font.font("Monospaced", 12));
        resultadosTextArea.setText("Seleccione un modo de simulacion");
        VBox.setVgrow(resultadosTextArea, Priority.ALWAYS);
        resultadosFinales.getChildren().addAll(resultadosTitulo, resultadosTextArea);

        leftPanel.getChildren().addAll(estadisticasEnVivo, botonesLayout, resultadosFinales);
        VBox.setVgrow(resultadosFinales, Priority.ALWAYS);

        Text titulo = new Text("Costco");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        HBox tituloBox = new HBox(titulo);
        tituloBox.setAlignment(Pos.CENTER);
        tituloBox.setPadding(new Insets(0, 0, 15, 0));
        root.setTop(tituloBox);

        root.setLeft(leftPanel);

        canvas = new Pane();
        canvas.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CCCCCC;");
        root.setCenter(canvas);

        btnFilaUnica.setOnAction(e -> iniciarSimulacion(Simulador.Modo.UNICA));
        btnFilaMultiple.setOnAction(e -> iniciarSimulacion(Simulador.Modo.MULTIPLE));
        btnReiniciar.setOnAction(e -> reiniciar());

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                actualizarGUI();
            }
        };

        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void iniciarSimulacion(Simulador.Modo modo) {
        simulador = new Simulador(modo, this);
        resultadosTextArea.setText("Simulacion en curso.");
        
        hiloSimulacion = new Thread(simulador);
        hiloSimulacion.setDaemon(true);
        hiloSimulacion.start();

        gameLoop.start();
        
        btnFilaUnica.setDisable(true);
        btnFilaMultiple.setDisable(true);
        btnReiniciar.setDisable(false);
    }

    private void reiniciar() {
        if (hiloSimulacion != null && hiloSimulacion.isAlive()) {
            hiloSimulacion.interrupt();
        }
        gameLoop.stop();
        canvas.getChildren().clear();
        tiempoSimulacionText.setText("Tiempo: 00:00");
        clientesEnTiendaText.setText("Clientes Totales en Tienda: 0");
        clientesEnFilaText.setText("Clientes en Fila: 0");
        clientesPagandoText.setText("Clientes Pagando: 0");
        resultadosTextArea.setText("Simulacion detenida.");
        
        btnFilaUnica.setDisable(false);
        btnFilaMultiple.setDisable(false);
        btnReiniciar.setDisable(true);
    }

    private void actualizarGUI() {
        if (simulador == null) return;
        
        Simulador.Snapshot snapshot = simulador.getSnapshot();
        if(snapshot == null) return;

        canvas.getChildren().clear();
        
        int horas = snapshot.tiempoActual / 60;
        int minutos = snapshot.tiempoActual % 60;
        tiempoSimulacionText.setText(String.format("Tiempo: %02d:%02d", horas, minutos));
        clientesEnTiendaText.setText("Clientes Totales en Tienda: " + snapshot.clientesEnTienda);
        clientesEnFilaText.setText("Clientes en Fila: " + snapshot.clientesEnFila);
        clientesPagandoText.setText("Clientes Pagando: " + snapshot.clientesPagando);
        
        if(snapshot.cajas.length == 0) return;
        
        double canvasWidth = canvas.getWidth();
        int cajasPorFilaSuperior = (Simulador.NUM_CAJAS + 1) / 2; // Cajas 

        double cajaWidth = 50;
        double cajaHeight = 80;
        

        double espacioTotalOcupado = cajasPorFilaSuperior * cajaWidth;
        double espacioLibre = canvasWidth - espacioTotalOcupado;
        double cajaSpacing = (espacioLibre > 20) ? espacioLibre / (cajasPorFilaSuperior + 1) : 10;
        
        double yTop = 40;
        double yBottom = yTop + cajaHeight + 60;

        for (int i = 0; i < Simulador.NUM_CAJAS; i++) {
            double x;
            double y;
            int indiceEnFila = i / 2;

            if (i % 2 == 0) { // Fila de arriba
                y = yTop;
                x = cajaSpacing + indiceEnFila * (cajaWidth + cajaSpacing);
            } else { // Fila de abajo
                y = yBottom;
                x = cajaSpacing + indiceEnFila * (cajaWidth + cajaSpacing) + (cajaWidth + cajaSpacing) / 2;
            }

            Caja.Snapshot cajaSnap = snapshot.cajas[i];

            Rectangle cajaRect = new Rectangle(x, y, cajaWidth, cajaHeight);
            cajaRect.setStroke(Color.DARKGRAY);
            cajaRect.setFill(cajaSnap.estaAbierta ? Color.GREEN : Color.BEIGE);
            canvas.getChildren().add(cajaRect);
            
            Text cajaLabel = new Text(x + (cajaWidth / 2) - 20, y + 20, "Caja " + (i + 1));
            cajaLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            canvas.getChildren().add(cajaLabel);

            if (cajaSnap.clientePagandoId != -1) {
                Circle clienteCircle = new Circle(x + cajaWidth / 2, y + 50, 15, Color.DARKMAGENTA);
                Text clienteIdText = new Text(String.valueOf(cajaSnap.clientePagandoId));
                clienteIdText.setFill(Color.WHITE);
                StackPane clientePagandoPane = new StackPane(clienteCircle, clienteIdText);
                clientePagandoPane.setLayoutX(x + (cajaWidth / 2) - 15);
                clientePagandoPane.setLayoutY(y + 50 - 15);
                canvas.getChildren().add(clientePagandoPane);
            }

            int pos = 0;
            if (cajaSnap.filaEspera != null) {
                for (Integer clienteId : cajaSnap.filaEspera) {
                    double yClienteEspera = y + cajaHeight + 30 + (pos * 40);
                    Circle clienteCircle = new Circle(x + cajaWidth / 2, yClienteEspera, 15, Color.SALMON);
                    Text clienteIdText = new Text(String.valueOf(clienteId));
                    clienteIdText.setFill(Color.BLACK);
                    StackPane clienteFilaPane = new StackPane(clienteCircle, clienteIdText);
                    clienteFilaPane.setLayoutX(x + cajaWidth / 2 - 15);
                    clienteFilaPane.setLayoutY(yClienteEspera - 15);
                    canvas.getChildren().add(clienteFilaPane);
                    pos++;
                }
            }
        }
        
        if (snapshot.modo == Simulador.Modo.UNICA) {
            double yFilaUnica = canvas.getHeight() - 50;
            if(yFilaUnica < 400) yFilaUnica = 450;
            
            Text filaLabel = new Text(cajaSpacing, yFilaUnica - 30, "Fila Unica:");
            filaLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            canvas.getChildren().add(filaLabel);
            int pos = 0;
            for (Integer clienteId : snapshot.filaUnica) {
                double xFilaUnica = cajaSpacing + pos * 40;
                if(xFilaUnica > canvasWidth - 30) continue; // Evita que se dibuje fuera
                
                Circle clienteCircle = new Circle(xFilaUnica, yFilaUnica, 15, Color.SALMON);
                Text clienteIdText = new Text(String.valueOf(clienteId));
                clienteIdText.setFill(Color.WHITE);
                StackPane clienteFilaPane = new StackPane(clienteCircle, clienteIdText);
                clienteFilaPane.setLayoutX(xFilaUnica - 15);
                clienteFilaPane.setLayoutY(yFilaUnica - 15);
                canvas.getChildren().add(clienteFilaPane);
                pos++;
            }
        }
    }

    @Override
    public void onSimulacionTerminada(String reporteFinal) {
        Platform.runLater(() -> {
            gameLoop.stop();
            resultadosTextArea.setText(reporteFinal);
            btnReiniciar.setDisable(false);
            btnFilaUnica.setDisable(true);
            btnFilaMultiple.setDisable(true);
        });
    }
}

