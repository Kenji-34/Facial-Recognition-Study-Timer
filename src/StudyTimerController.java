import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class StudyTimerController {

    private Stage stage;
    private int seconds = 0;
    private boolean running = false;
    private Timeline timer;
    private Label timerLabel;
    private Label statusLabel;
    private HttpClient client = HttpClient.newHttpClient();

    public StudyTimerController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        timerLabel = new Label("00:00:00");
        timerLabel.setStyle("-fx-font-size: 48px; -fx-font-weight: bold;");

        statusLabel = new Label("Waiting for human...");
        statusLabel.setStyle("-fx-font-size: 18px;");

        VBox root = new VBox(20, timerLabel, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #1e1e2e; -fx-padding: 40;");
        timerLabel.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: white;");
        statusLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #aaaaaa;");

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            seconds++;
            updateTimerLabel();
        }));
        timer.setCycleCount(Timeline.INDEFINITE);

        // Poll Python server every 2 seconds
        Timeline poller = new Timeline(new KeyFrame(Duration.seconds(2), e -> checkForHuman()));
        poller.setCycleCount(Timeline.INDEFINITE);
        poller.play();

        Scene scene = new Scene(root, 400, 250);
        stage.setTitle("Study Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void checkForHuman() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:5000/status"))
                    .build();
            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        boolean human = response.body().contains("true");
                        javafx.application.Platform.runLater(() -> {
                            if (human && !running) {
                                running = true;
                                timer.play();
                                statusLabel.setText("Human detected - timer running");
                                statusLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #a6e3a1;");
                            } else if (!human && running) {
                                running = false;
                                timer.pause();
                                statusLabel.setText("No human detected - timer paused");
                                statusLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #f38ba8;");
                            }
                        });
                    });
        } catch (Exception e) {
            System.out.println("Could not reach Python server: " + e.getMessage());
        }
    }

    private void updateTimerLabel() {
        int h = seconds / 3600;
        int m = (seconds % 3600) / 60;
        int s = seconds % 60;
        timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
    }
}