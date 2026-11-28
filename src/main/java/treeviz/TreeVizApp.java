package treeviz;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class TreeVizApp extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("TreeViz – Mô phỏng cấu trúc cây");
        stage.setScene(new Scene(new BorderPane(), 1000, 650));
        stage.show();
    }
}