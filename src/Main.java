import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        StudyTimerController controller = new StudyTimerController(stage);
        controller.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
