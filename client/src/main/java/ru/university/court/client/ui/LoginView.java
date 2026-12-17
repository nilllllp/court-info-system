package ru.university.court.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import ru.university.court.client.ApiClient;
import ru.university.court.client.CourtClientApplication;
import ru.university.court.client.dto.LoginResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Экран входа в систему.
 * <p>
 * Отправляет {@code POST /api/auth/login} с логином и паролем.
 * При успехе сохраняет JWT в {@link ApiClient} и открывает
 * {@link MainView}.
 */
public class LoginView {

    private final VBox root;

    public LoginView(CourtClientApplication app) {
        TextField username = new TextField();
        username.setPromptText("Логин");
        PasswordField password = new PasswordField();
        password.setPromptText("Пароль");
        Button login = new Button("Войти");
        login.setMaxWidth(Double.MAX_VALUE);

        login.setOnAction(e -> {
            try {
                Map<String, String> body = new HashMap<>();
                body.put("username", username.getText());
                body.put("password", password.getText());

                LoginResponse resp = ApiClient.post("/auth/login", body, LoginResponse.class);

                if (resp == null || resp.getToken() == null) {
                    new Alert(Alert.AlertType.ERROR,
                            "Сервер вернул пустой токен").showAndWait();
                    return;
                }

                ApiClient.setToken(resp.getToken());
                app.showMain(resp.getRole(), resp.getFullName());
            } catch (RuntimeException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "Неверный логин или пароль.\n" + ex.getMessage()).showAndWait();
            }
        });

        root = new VBox(10, new Label("Суд: вход"), username, password, login);
        root.setPadding(new Insets(20));
    }

    public Parent getRoot() {
        return root;
    }
}