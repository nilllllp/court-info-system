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
import ru.university.court.client.dto.CourtCaseDto;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Вкладка «Дела» — основной рабочий экран секретаря и администратора.
 * <p>
 * Загружает данные через {@code GET /api/cases?q=...}, сохраняет через
 * {@code POST /api/cases} (создание) или {@code PUT /api/cases/{id}}
 * (обновление), удаляет через {@code DELETE /api/cases/{id}}.
 * Кнопки CRUD блокируются для ролей, не имеющих прав.
 */
public class CasesTab {

    /** Корневой контейнер вкладки. */
    private final VBox root = new VBox(8);

    /** Таблица дел. */
    private final TableView<CourtCaseDto> table = new TableView<>();

    /** Роль пользователя. */
    private final String role;

    /**
     * @param role роль пользователя (определяет доступность CRUD)
     */
    public CasesTab(String role) {
        this.role = role;

        TextField search = new TextField();
        search.setPromptText("Поиск: номер, категория, название");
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
            CourtCaseDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Выберите дело."); return; }
            openDialog(selected);
        });
        delete.setOnAction(e -> {
            CourtCaseDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Выберите дело."); return; }
            new Alert(Alert.AlertType.CONFIRMATION,
                    "Удалить дело " + selected.getCaseNumber() + "?",
                    ButtonType.YES, ButtonType.NO).showAndWait()
                    .filter(bt -> bt == ButtonType.YES)
                    .ifPresent(bt -> {
                        try {
                            ApiClient.delete("/cases/" + selected.getId());
                            load(search.getText());
                        } catch (RuntimeException ex) {
                            alert("Не удалось удалить: " + ex.getMessage());
                        }
                    });
        });

        HBox controls = new HBox(8, search, find, add, edit, delete);
        controls.setPadding(new Insets(8));

        table.getColumns().add(col("Номер", CourtCaseDto::getCaseNumber));
        table.getColumns().add(col("Категория", CourtCaseDto::getCategory));
        table.getColumns().add(col("Название", CourtCaseDto::getTitle));
        table.getColumns().add(col("Статус", CourtCaseDto::getStatus));
        table.getColumns().add(col("Судья",
                c -> c.getJudge() == null || c.getJudge().getUser() == null
                        ? "" : c.getJudge().getUser().getFullName()));
        table.getColumns().add(col("Поступило",
                c -> c.getReceivedDate() == null ? "" : c.getReceivedDate().toString()));

        root.getChildren().addAll(controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load("");
    }

    /**
     * Создаёт колонку таблицы.
     *
     * @param title заголовок
     * @param f     функция извлечения строки
     * @return колонка
     */
    private TableColumn<CourtCaseDto, String> col(String title,
                                                  Function<CourtCaseDto, String> f) {
        TableColumn<CourtCaseDto, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    /**
     * Загружает дела в таблицу.
     *
     * @param q строка поиска
     */
    private void load(String q) {
        try {
            List<CourtCaseDto> list = ApiClient.getList(
                    "/cases?q=" + q, CourtCaseDto.class);
            table.setItems(FXCollections.observableArrayList(list));
        } catch (RuntimeException e) {
            alert("Ошибка загрузки: " + e.getMessage());
        }
    }

    /**
     * Открывает диалог создания или редактирования дела.
     *
     * @param editing {@code null} для создания; существующее дело — для редактирования
     */
    private void openDialog(CourtCaseDto editing) {
        Dialog<CourtCaseDto> dialog = new Dialog<>();
        dialog.setTitle(editing == null ? "Новое дело" : "Редактирование дела");
        ButtonType ok = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextField number = new TextField(editing == null ? "" : editing.getCaseNumber());
        TextField category = new TextField(editing == null ? "" : editing.getCategory());
        TextField title = new TextField(editing == null ? "" : editing.getTitle());
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(
                "IN_PROGRESS", "CONSIDERED", "SUSPENDED", "TRANSFERRED"));
        status.setValue(editing == null ? "IN_PROGRESS" : editing.getStatus());
        DatePicker received = new DatePicker(
                editing == null ? LocalDate.now() : editing.getReceivedDate());

        dialog.getDialogPane().setContent(new VBox(6,
                new Label("Номер"), number,
                new Label("Категория"), category,
                new Label("Название"), title,
                new Label("Статус"), status,
                new Label("Дата поступления"), received));

        dialog.setResultConverter(bt -> {
            if (bt != ok) return null;
            CourtCaseDto c = editing == null ? new CourtCaseDto() : editing;
            c.caseNumber = number.getText().trim();
            c.category = category.getText().trim();
            c.title = title.getText().trim();
            c.status = status.getValue();
            c.receivedDate = received.getValue();
            return c;
        });

        dialog.showAndWait().ifPresent(c -> {
            if (c.caseNumber == null || c.caseNumber.isBlank()
                    || c.category == null || c.category.isBlank()
                    || c.title == null || c.title.isBlank()) {
                alert("Заполните номер, категорию и название."); return;
            }
            try {
                if (c.id == null) {
                    ApiClient.post("/cases", c, CourtCaseDto.class);
                } else {
                    ApiClient.put("/cases/" + c.id, c, CourtCaseDto.class);
                }
                load("");
            } catch (RuntimeException e) {
                alert("Не удалось сохранить: " + e.getMessage());
            }
        });
    }

    /**
     * Показывает информационное сообщение.
     *
     * @param text текст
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