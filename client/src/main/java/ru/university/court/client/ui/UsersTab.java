package ru.university.court.client.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ru.university.court.client.ApiClient;
import ru.university.court.client.dto.UserDto;

import java.util.Map;
import java.util.function.Function;

/**
 * Вкладка «Пользователи» — управление учётными записями (только ADMIN).
 */
public class UsersTab {

    /** Корневой контейнер вкладки. */
    private final VBox root = new VBox(8);

    /** Таблица пользователей. */
    private final TableView<UserDto> table = new TableView<>();

    /**
     * Создаёт вкладку.
     */
    public UsersTab() {
        TextField search = new TextField();
        search.setPromptText("Поиск по логину или ФИО");
        Button find = new Button("Найти");
        Button changeRole = new Button("Сменить роль");
        Button toggle = new Button("Вкл/Выкл");
        Button delete = new Button("Удалить");

        find.setOnAction(e -> load(search.getText()));
        changeRole.setOnAction(e -> {
            UserDto u = table.getSelectionModel().getSelectedItem();
            if (u == null) { alert("Выберите пользователя."); return; }
            ChoiceDialog<String> dlg = new ChoiceDialog<>(u.getRole(),
                    "ADMIN", "SECRETARY", "JUDGE", "CITIZEN");
            dlg.setTitle("Смена роли");
            dlg.showAndWait().ifPresent(r -> {
                try {
                    ApiClient.put("/users/" + u.getId() + "/role",
                            Map.of("role", r), UserDto.class);
                    load(search.getText());
                } catch (RuntimeException ex) {
                    alert("Не удалось изменить роль: " + ex.getMessage());
                }
            });
        });
        toggle.setOnAction(e -> {
            UserDto u = table.getSelectionModel().getSelectedItem();
            if (u == null) { alert("Выберите пользователя."); return; }
            try {
                ApiClient.put("/users/" + u.getId() + "/enabled",
                        Map.of("enabled", !u.isEnabled()), UserDto.class);
                load(search.getText());
            } catch (RuntimeException ex) {
                alert("Не удалось изменить статус: " + ex.getMessage());
            }
        });
        delete.setOnAction(e -> {
            UserDto u = table.getSelectionModel().getSelectedItem();
            if (u == null) { alert("Выберите пользователя."); return; }
            try {
                ApiClient.delete("/users/" + u.getId());
                load(search.getText());
            } catch (RuntimeException ex) {
                alert("Не удалось удалить: " + ex.getMessage());
            }
        });

        HBox controls = new HBox(8, search, find, changeRole, toggle, delete);
        controls.setPadding(new Insets(8));

        table.getColumns().add(col("Логин", UserDto::getUsername));
        table.getColumns().add(col("ФИО", UserDto::getFullName));
        table.getColumns().add(col("Email", UserDto::getEmail));
        table.getColumns().add(col("Роль", UserDto::getRole));
        table.getColumns().add(col("Активен", u -> u.isEnabled() ? "да" : "нет"));

        root.getChildren().addAll(controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load("");
    }

    /**
     * @param title заголовок
     * @param f     функция извлечения строки
     * @return колонка
     */
    private TableColumn<UserDto, String> col(String title, Function<UserDto, String> f) {
        TableColumn<UserDto, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    /**
     * @param q строка поиска
     */
    private void load(String q) {
        try {
            table.setItems(FXCollections.observableArrayList(
                    ApiClient.getList("/users?q=" + q, UserDto.class)));
        } catch (RuntimeException e) {
            alert("Ошибка загрузки: " + e.getMessage());
        }
    }

    /**
     * @param text текст сообщения
     */
    private void alert(String text) {
        new Alert(Alert.AlertType.WARNING, text).showAndWait();
    }

    /**
     * @return корневой контейнер вкладки
     */
    public Parent getRoot() {
        return root;
    }
}