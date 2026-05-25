package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.net.URL;

public class App extends Application {

    // Maximum records kept in the queue / chart to prevent overcrowding
    private static final int MAX_QUEUE_SIZE = 20;

    private static final String YAHOO_URL = "https://query2.finance.yahoo.com/v8/finance/chart/%5EDJI";

    private final Queue<StockRecord> stockQueue = new LinkedList<>();
    private XYChart.Series<String, Number> series;
    private ScheduledExecutorService scheduledExecutorService;

    // ------------------------------------------------------------------ //
    //  Inner class - one stock snapshot stored in the queue               //
    // ------------------------------------------------------------------ //
    static class StockRecord {
        final String timestamp;   // local time when the record was captured
        final BigDecimal price;       // DJIA close / latest price

        StockRecord(String timestamp, BigDecimal price) {
            this.timestamp = timestamp;
            this.price = price;
        }

        @Override
        public String toString() {
            return "StockRecord{ timestamp='" + timestamp + "', price=$"
                    + String.format("%,.2f", price) + " }";
        }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Dow Jones Industrial Average Live Data Tracker");
        
        // Define axes
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Time");
        xAxis.setAnimated(false); // animations on axis often mess up labels dynamically

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Stock Price (USD)");
        yAxis.setForceZeroInRange(false); // we want the chart viewport to fit the real price
        yAxis.setAnimated(false);

        // Create the line chart
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Real-Time DJIA Tracker");
        lineChart.setAnimated(false); // Manage data changes manually cleanly

        // Define the series
        series = new XYChart.Series<>();
        series.setName("DJIA Price");
        lineChart.getData().add(series);

        VBox vbox = new VBox(lineChart);
        vbox.setPadding(new Insets(15));
        vbox.setStyle("-fx-background-color: #121212;");

        Scene scene = new Scene(vbox, 900, 600);

        // Try reading our custom CSS
        URL cssLocation = getClass().getResource("/style.css");
        if (cssLocation != null) {
            scene.getStylesheets().add(cssLocation.toExternalForm());
        }

        primaryStage.setScene(scene);
        primaryStage.show();

        // Setup background task to query Yahoo Finance
        scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                BigDecimal latestPrice = fetchDJIAPrice();
                String timestamp = LocalDateTime.now().format(formatter);
                StockRecord record = new StockRecord(timestamp, latestPrice);
                
                // Add to queue
                if (stockQueue.size() >= MAX_QUEUE_SIZE) {
                    stockQueue.poll();
                }
                stockQueue.offer(record);
                
                System.out.println("Fetched new price: " + record);

                // Update the UI on the JavaFX Application Thread
                Platform.runLater(() -> {
                    // Update series from the queue (refreshing currently stored stock prices)
                    series.getData().clear();
                    for (StockRecord r : stockQueue) {
                        series.getData().add(new XYChart.Data<>(r.timestamp, r.price));
                    }
                });

            } catch (Exception e) {
                System.err.println("Failed to fetch price: " + e.getMessage());
            }
        }, 0, 5, TimeUnit.SECONDS);
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        if (scheduledExecutorService != null) {
            scheduledExecutorService.shutdownNow();
        }
    }

    // ------------------------------------------------------------------ //
    //  Fetch the latest DJIA price from Yahoo Finance                    //
    // ------------------------------------------------------------------ //
    private static BigDecimal fetchDJIAPrice() throws IOException {
        URL url = new URL(YAHOO_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setRequestProperty("Accept", "application/json");

        if (conn.getResponseCode() != 200) {
            throw new IOException("Yahoo API returned HTTP " + conn.getResponseCode());
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        conn.disconnect();

        String json = response.toString();
        String searchKey = "\"regularMarketPrice\":";
        int index = json.indexOf(searchKey);
        if (index == -1) {
            throw new IOException("Could not find regularMarketPrice in Yahoo response.");
        }

        int start = index + searchKey.length();
        int end = json.indexOf(",", start);
        if (end == -1) {
            end = json.indexOf("}", start);
        }

        String priceStr = json.substring(start, end);
        try {
            return new BigDecimal(priceStr);
        } catch (NumberFormatException e) {
            throw new IOException("Failed to parse price: " + priceStr);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
