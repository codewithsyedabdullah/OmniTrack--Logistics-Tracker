import gui.MainWindow;
import javafx.application.Application;
import javafx.stage.Stage;

// ============================================================
// CONCEPT: PROGRAM ENTRY POINT for the GUI version
// JavaFX Application ensures the GUI is created on the JavaFX Application Thread.
// ============================================================
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainWindow window = new MainWindow();
        window.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
