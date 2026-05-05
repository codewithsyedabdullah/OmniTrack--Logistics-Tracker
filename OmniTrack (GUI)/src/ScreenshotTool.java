import gui.MainWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import java.io.File;

public class ScreenshotTool extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            MainWindow window = new MainWindow();
            Scene scene = new Scene(window.getRoot(), 1150, 720);
            primaryStage.setScene(scene);
            primaryStage.show();

            // Wait a bit for layout to settle
            Thread.sleep(1000);

            WritableImage image = scene.snapshot(null);

            // Save to the current working directory
            File outputFile = new File("screenshot.png");
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", outputFile);
            System.out.println("Screenshot saved to " + outputFile.getAbsolutePath());
            Platform.exit();
        } catch (Exception e) {
            e.printStackTrace();
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
