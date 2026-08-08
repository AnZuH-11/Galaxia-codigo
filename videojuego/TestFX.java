import javafx.application.Application;
import javafx.stage.Stage;

public class TestFX extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        System.out.println("JavaFX iniciado exitosamente!");
        stage.setTitle("Test");
        stage.show();
    }
    
    public static void main(String[] args) {
        System.out.println("Iniciando prueba de JavaFX...");
        launch(args);
    }
}
