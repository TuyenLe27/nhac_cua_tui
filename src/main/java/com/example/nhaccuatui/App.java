package com.example.nhaccuatui;

import com.example.nhaccuatui.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    private static Stage stage;
    private static User currentUser;

    @Override
    public void start(Stage primaryStage) throws IOException {
        stage = primaryStage;
        setRoot("login");
        primaryStage.setTitle("NhacCuaTui - NCT");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/example/nhaccuatui/fxml/" + fxml + ".fxml"));
        Scene scene = new Scene(loader.load(), 1200, 700);
        stage.setScene(scene);
    }

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User user) { currentUser = user; }

    public static void main(String[] args) {
        // TẮT HOÀN TOÀN CẢNH BÁO CSS TỪ MODENA
        java.util.logging.Logger logger = java.util.logging.Logger.getLogger("javafx");
        logger.setLevel(java.util.logging.Level.OFF);
        logger.addHandler(new java.util.logging.Handler() {
            @Override public void publish(java.util.logging.LogRecord record) {}
            @Override public void flush() {}
            @Override public void close() throws SecurityException {}
        });

        launch();
    }
}