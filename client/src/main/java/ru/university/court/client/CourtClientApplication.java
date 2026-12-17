package ru.university.court.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.university.court.client.ui.LoginView;
import ru.university.court.client.ui.MainView;

/**
 * Точка входа JavaFX-клиента.
 */
public class CourtClientApplication extends Application {

    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showLogin();
    }

    public void showLogin() {
        stage.setTitle("Суд: вход");
        stage.setScene(new Scene(new LoginView(this).getRoot(), 420, 260));
        stage.show();
    }

    public void showMain(String role, String fullName) {
        stage.setTitle("Суд — " + fullName);
        stage.setScene(new Scene(new MainView(this, role, fullName).getRoot(), 1150, 720));
        stage.show();
    }
}