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
import ru.university.court.client.dto.ParticipantDto;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * Вкладка «Участники» — учёт физических лиц, участвующих в делах.
 * <p>
 * Данные загружаются через {@code GET /api/participants?q=...},
 * сохраняются через {@code POST} / {@code PUT}, удаляются через
 * {@code DELETE /api/participants/{id}}.
 */
public class ParticipantsTab {

    /** Корневой контейнер вкладки. */
    private final VBox root = new VBox(8);

    /** Таблица участников. */
    private final TableView<ParticipantDto> table = new TableView<>();

    /**
     * @param role роль пользователя (определяет доступность CRUD)
     */
    public ParticipantsTab(String role) {
        TextField search = new TextField();
        search.setPromptText("Поиск: ФИО, телефон, email");
        Button find = new Button("Найти");
        Button add = new Button("Добавить");
        Button edit = new Button("Изменить");
        Button delete = new Button("Удалить");

        boolean canEdit = "ADMIN".equals(role) || "SECRETARY".equals(role);
        add.setDisable(!canEdit);
        edit.setDisable(!canEdit);
        delete.setDisable(!canEdit);

        find.setOnAction(e -> load(search.getText()));
        add.setOnAction(e -> openDialog(null));
        edit.setOnAction(e -> {
            ParticipantDto p = table.getSelectionModel().getSelectedItem();
            if (p == null) { alert("Выберите участника."); return; }
            openDialog(p);
        });
        delete.setOnAction(e -> {
            ParticipantDto p = table.getSelectionModel().getSelectedItem();
            if (p == null) { alert("Выберите участника."); return; }
            try {
                ApiClient.delete("/participants/" + p.getId());
                load(search.getText());
            } catch (RuntimeException ex) {
                alert("Не удалось удалить: " + ex.getMessage());
            }
        });

        HBox controls = new HBox(8, search, find, add, edit, delete);
        controls.setPadding(new Insets(8));

        table.getColumns().add(col("ФИО", ParticipantDto::getFullName));
        table.getColumns().add(col("Дата рождения",
                p -> p.getBirthDate() == null ? "" : p.getBirthDate().toString()));
        table.getColumns().add(col("Паспорт",
                p -> p.getPassportSeries() == null ? "" :
                        p.getPassportSeries() + " " + p.getPassportNumber()));
        table.getColumns().add(col("Адрес", ParticipantDto::getAddress));
        table.getColumns().add(col("Телефон", ParticipantDto::getPhone));
        table.getColumns().add(col("Email", ParticipantDto::getEmail));

        root.getChildren().addAll(controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load("");
    }

    /**
     * @param title заголовок
     * @param f     функция извлечения строки
     * @return колонка
     */
    private TableColumn<ParticipantDto, String> col(String title,
                                                    Function<ParticipantDto, String> f) {
        TableColumn<ParticipantDto, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    /**
     * @param q строка поиска
     */
    private void load(String q) {
        try {
            table.setItems(FXCollections.observableArrayList(
                    ApiClient.getList("/participants?q=" + q, ParticipantDto.class)));
        } catch (RuntimeException e) {
            alert("Ошибка загрузки: " + e.getMessage());
        }
    }

    /**
     * @param editing {@code null} для создания; существующий участник — для редактирования
     */
    private void openDialog(ParticipantDto editing) {
        Dialog<ParticipantDto> dialog = new Dialog<>();
        dialog.setTitle(editing == null ? "Новый участник" : "Редактирование");
        ButtonType ok = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextField fullName = new TextField(editing == null ? "" : editing.getFullName());
        DatePicker birth = new DatePicker(
                editing == null ? LocalDate.now().minusYears(30) : editing.getBirthDate());
        TextField series = new TextField(editing == null ? "" : editing.getPassportSeries());
        TextField number = new TextField(editing == null ? "" : editing.getPassportNumber());
        TextField address = new TextField(editing == null ? "" : editing.getAddress());
        TextField phone = new TextField(editing == null ? "" : editing.getPhone());
        TextField email = new TextField(editing == null ? "" : editing.getEmail());

        dialog.getDialogPane().setContent(new VBox(6,
                new Label("ФИО"), fullName,
                new Label("Дата рождения"), birth,
                new Label("Серия паспорта"), series,
                new Label("Номер паспорта"), number,
                new Label("Адрес"), address,
                new Label("Телефон"), phone,
                new Label("Email"), email));

        dialog.setResultConverter(bt -> {
            if (bt != ok) return null;
            ParticipantDto p = editing == null ? new ParticipantDto() : editing;
            p.fullName = fullName.getText().trim();
            p.birthDate = birth.getValue();
            p.passportSeries = series.getText().trim();
            p.passportNumber = number.getText().trim();
            p.address = address.getText().trim();
            p.phone = phone.getText().trim();
            p.email = email.getText().trim();
            return p;
        });

        dialog.showAndWait().ifPresent(p -> {
            if (p.fullName == null || p.fullName.isBlank()) {
                alert("ФИО обязательно."); return;
            }
            try {
                if (p.id == null) {
                    ApiClient.post("/participants", p, ParticipantDto.class);
                } else {
                    ApiClient.put("/participants/" + p.id, p, ParticipantDto.class);
                }
                load("");
            } catch (RuntimeException e) {
                alert("Не удалось сохранить: " + e.getMessage());
            }
        });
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