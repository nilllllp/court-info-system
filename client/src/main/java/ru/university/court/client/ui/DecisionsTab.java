package ru.university.court.client.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ru.university.court.client.ApiClient;
import ru.university.court.client.dto.CourtCaseDto;
import ru.university.court.client.dto.DecisionDto;
import ru.university.court.client.dto.JudgeDto;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public class DecisionsTab {

    private final VBox root = new VBox(8);
    private final TableView<DecisionDto> table = new TableView<>();

    public DecisionsTab(String role) {
        TextField search = new TextField();
        search.setPromptText("Поиск: номер дела, содержание");
        Button find = new Button("Найти");
        Button add = new Button("Добавить");
        Button edit = new Button("Изменить");
        Button delete = new Button("Удалить");

        boolean canEdit = "ADMIN".equals(role) || "JUDGE".equals(role);
        add.setDisable(!canEdit);
        edit.setDisable(!canEdit);
        delete.setDisable(!canEdit);

        find.setOnAction(e -> load(search.getText()));
        add.setOnAction(e -> openDialog(null));
        edit.setOnAction(e -> {
            DecisionDto d = table.getSelectionModel().getSelectedItem();
            if (d == null) { alert("Выберите решение."); return; }
            openDialog(d);
        });
        delete.setOnAction(e -> {
            DecisionDto d = table.getSelectionModel().getSelectedItem();
            if (d == null) { alert("Выберите решение."); return; }
            try {
                ApiClient.delete("/decisions/" + d.getId());
                load(search.getText());
            } catch (RuntimeException ex) {
                alert("Не удалось удалить: " + ex.getMessage());
            }
        });

        HBox controls = new HBox(8, search, find, add, edit, delete);
        controls.setPadding(new Insets(8));

        table.getColumns().add(col("Дело",
                d -> d.getCourtCase() == null ? "" : d.getCourtCase().getCaseNumber()));
        table.getColumns().add(col("Тип", DecisionDto::getType));
        table.getColumns().add(col("Судья",
                d -> d.getJudge() == null || d.getJudge().getUser() == null
                        ? "" : d.getJudge().getUser().getFullName()));
        table.getColumns().add(col("Дата",
                d -> d.getDate() == null ? "" : d.getDate().toString()));
        table.getColumns().add(col("Содержание", DecisionDto::getContent));

        root.getChildren().addAll(controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load("");
    }

    private TableColumn<DecisionDto, String> col(String title,
                                                 Function<DecisionDto, String> f) {
        TableColumn<DecisionDto, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private void load(String q) {
        try {
            table.setItems(FXCollections.observableArrayList(
                    ApiClient.getList("/decisions?q=" + q, DecisionDto.class)));
        } catch (RuntimeException e) {
            alert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void openDialog(DecisionDto editing) {
        List<CourtCaseDto> cases;
        List<JudgeDto> judges;
        try {
            cases = ApiClient.getList("/cases?q=", CourtCaseDto.class);
            judges = ApiClient.getList("/judges", JudgeDto.class);
        } catch (RuntimeException e) {
            alert("Не удалось загрузить справочники: " + e.getMessage());
            return;
        }

        Dialog<DecisionDto> dialog = new Dialog<>();
        dialog.setTitle(editing == null ? "Новое решение" : "Редактирование решения");
        ButtonType ok = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        ComboBox<CourtCaseDto> caseBox = new ComboBox<>(
                FXCollections.observableArrayList(cases));
        caseBox.setConverter(new StringConverter<>() {
            @Override public String toString(CourtCaseDto c) {
                return c == null ? "" : c.getCaseNumber() + " — " + c.getTitle();
            }
            @Override public CourtCaseDto fromString(String s) { return null; }
        });
        if (editing != null && editing.getCourtCase() != null
                && editing.getCourtCase().getId() != null) {
            Long cid = editing.getCourtCase().getId();
            cases.stream()
                    .filter(c -> cid.equals(c.getId()))
                    .findFirst()
                    .ifPresent(caseBox::setValue);
        }

        ComboBox<JudgeDto> judgeBox = new ComboBox<>(
                FXCollections.observableArrayList(judges));
        judgeBox.setConverter(new StringConverter<>() {
            @Override public String toString(JudgeDto j) {
                return j == null || j.getUser() == null
                        ? "" : j.getUser().getFullName();
            }
            @Override public JudgeDto fromString(String s) { return null; }
        });
        if (editing != null && editing.getJudge() != null
                && editing.getJudge().getId() != null) {
            Long jid = editing.getJudge().getId();
            judges.stream()
                    .filter(j -> jid.equals(j.getId()))
                    .findFirst()
                    .ifPresent(judgeBox::setValue);
        }

        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList(
                "DECISION", "RULING", "VERDICT"));
        type.setValue(editing == null ? "DECISION" : editing.getType());
        DatePicker date = new DatePicker(
                editing == null ? LocalDate.now() : editing.getDate());
        TextArea content = new TextArea(editing == null ? "" : editing.getContent());
        content.setPrefRowCount(6);

        dialog.getDialogPane().setContent(new VBox(6,
                new Label("Дело"), caseBox,
                new Label("Судья"), judgeBox,
                new Label("Тип"), type,
                new Label("Дата"), date,
                new Label("Содержание"), content));

        dialog.setResultConverter(bt -> {
            if (bt != ok) return null;
            if (caseBox.getValue() == null) {
                alert("Выберите дело.");
                return null;
            }
            DecisionDto d = editing == null ? new DecisionDto() : editing;

            CourtCaseDto caseRef = new CourtCaseDto();
            caseRef.id = caseBox.getValue().getId();
            d.courtCase = caseRef;

            if (judgeBox.getValue() != null) {
                JudgeDto judgeRef = new JudgeDto();
                judgeRef.id = judgeBox.getValue().getId();
                d.judge = judgeRef;
            } else {
                d.judge = null;
            }

            d.type = type.getValue();
            d.date = date.getValue();
            d.content = content.getText().trim();
            return d;
        });

        dialog.showAndWait().ifPresent(d -> {
            if (d.getCourtCase() == null || d.getContent() == null
                    || d.getContent().isBlank() || d.getDate() == null) {
                alert("Укажите дело, дату и содержание."); return;
            }
            try {
                if (d.getId() == null) {
                    ApiClient.post("/decisions", d, DecisionDto.class);
                } else {
                    ApiClient.put("/decisions/" + d.getId(), d, DecisionDto.class);
                }
                load("");
            } catch (RuntimeException e) {
                alert("Не удалось сохранить: " + e.getMessage());
            }
        });
    }

    private void alert(String text) {
        new Alert(Alert.AlertType.WARNING, text).showAndWait();
    }

    public Parent getRoot() {
        return root;
    }
}