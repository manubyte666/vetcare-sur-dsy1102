package cl.duoc;

import cl.duoc.controller.PrincipalController;
import cl.duoc.dao.AtencionDAOImpl;
import cl.duoc.repository.AtencionRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        AtencionRepository repository = new AtencionRepository(new AtencionDAOImpl());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/view/VistaPrincipal.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.inicializarConRepositorio(repository);

        Scene scene = new Scene(root, 1020, 640);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/css/estilos.css").toExternalForm());

        primaryStage.setTitle("VetCare Sur - Gestión de Atenciones Veterinarias");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
