package segundo_parcial_hernan_mielniczuk;

import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Segundo_parcial_Hernan_Mielniczuk extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/view_tienda.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Tienda");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}