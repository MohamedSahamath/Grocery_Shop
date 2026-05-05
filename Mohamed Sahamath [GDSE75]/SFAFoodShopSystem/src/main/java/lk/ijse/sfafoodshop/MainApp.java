package lk.ijse.sfafoodshop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showView("view/login.fxml", "SFA Food Shop System", 520, 560);
        primaryStage.setMinWidth(520);
        primaryStage.setMinHeight(560);
        primaryStage.show();
    }

    public static void showView(String fxmlPath, String title, double width, double height) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
        Scene scene = new Scene(loader.load(), width, height);
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) { launch(args); }
}
