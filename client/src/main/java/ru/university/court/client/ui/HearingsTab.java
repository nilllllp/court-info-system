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
import ru.university.court.client.dto.HearingDto;
import ru.university.court.client.dto.JudgeDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

public class HearingsTab {

    private final VBox root = new VBox(8);
    private final TableView<HearingDto> table = new TableView<>();
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public HearingsTab(String role) {
        TextField search = new TextField();
        search.setPromptText("Поиск: номер дела, кабинет");
        Button find = new Button("Найти");
        Button add = new Button("Добавить");
        Button edit = new Button("Изменить");
        Button delete = new Button("Удалить");

        boolean canEdit = "ADMIN".equals(role) || "SECRETARY".equals(role) || "JUDGE".equals(role);
        add.setDisable(!canEdit);
        edit.setDisable(!canEdit);
        delete.setDisable(!canEdit);

        find.setOnAction(e -> load(search.getText()));
        add.setOnAction(e -> openDialog(null));
        edit.setOnAction(e -> {
            HearingDto h = table.getSelectionModel().getSelectedItem();
            if (h == null) { alert("Выберите заседание."); return; }
            openDialog(h);
        });
        delete.setOnAction(e -> {
            HearingDto h = table.getSelectionModel().getSelectedItem();
            if (h == null) { alert("Выберите заседание."); return; }
            try {
                ApiClient.delete("/hearings/" + h.getId());
                load(search.getText());
            } catch (RuntimeException ex) {
                alert("Не удалось удалить: " + ex.getMessage());
            }
        });

        HBox controls = new HBox(8, search, find, add, edit, delete);
        controls.setPadding(new Insets(8));

        table.getColumns().add(col("Дело",
                h -> h.getCourtCase() == null ? "" : h.getCourtCase().getCaseNumber()));
        table.getColumns().add(col("Судья",
                h -> h.getJudge() == null || h.getJudge().getUser() == null
                        ? "" : h.getJudge().getUser().getFullName()));
        table.getColumns().add(col("Дата и время",
                h -> h.getScheduledAt() == null ? "" : h.getScheduledAt().format(FMT)));
        table.getColumns().add(col("Кабинет", HearingDto::getCourtroom));
        table.getColumns().add(col("Статус", HearingDto::getStatus));

        root.getChildren().addAll(controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load("");
    }

    private TableColumn<HearingDto, String> col(String title,
                                                Function<HearingDto, String> f) {
        TableColumn<HearingDto, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private void load(String q) {
        try {
            table.setItems(FXCollections.observableArrayList(
                    ApiClient.getList("/hearings?q=" + q, HearingDto.class)));
        } catch (RuntimeException e) {
            alert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void openDialog(HearingDto editing) {
        List<CourtCaseDto> cases;
        List<JudgeDto> judges;
        try {
            cases = ApiClient.getList("/cases?q=", CourtCaseDto.class);
            judges = ApiClient.getList("/judges", JudgeDto.class);
        } catch (RuntimeException e) {
            alert("Не удалось загрузить справочники: " + e.getMessage());
            return;
        }

        Dialog<HearingDto> dialog = new Dialog<>();
        dialog.setTitle(editing == null ? "Новое заседание" : "Изменение заседания");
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

        TextField courtroom = new TextField(editing == null ? "" : editing.getCourtroom());
        DatePicker date = new DatePicker(
                editing == null ? java.time.LocalDate.now()
                        : editing.getScheduledAt().toLocalDate());
        TextField time = new TextField(editing == null ? "10:00"
                : editing.getScheduledAt().format(DateTimeFormatter.ofPattern("HH:mm")));
        Spinner<Integer> duration = new Spinner<>(15, 480,
                editing == null ? 60 : editing.getDurationMinutes(), 15);
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(
                "SCHEDULED", "HELD", "POSTPONED", "CANCELLED"));
        status.setValue(editing == null ? "SCHEDULED" : editing.getStatus());
        TextField result = new TextField(editing == null ? "" : editing.getResult());

        dialog.getDialogPane().setContent(new VBox(6,
                new Label("Дело"), caseBox,
                new Label("Судья"), judgeBox,
                new Label("Кабинет"), courtroom,
                new Label("Дата"), date,
                new Label("Время (ЧЧ:ММ)"), time,
                new Label("Длительность, мин"), duration,
                new Label("Статус"), status,
                new Label("Результат"), result));

        dialog.setResultConverter(bt -> {
            if (bt != ok) return null;
            if (caseBox.getValue() == null) {
                alert("Выберите дело.");
                return null;
            }
            HearingDto h = editing == null ? new HearingDto() : editing;

            CourtCaseDto caseRef = new CourtCaseDto();
            caseRef.id = caseBox.getValue().getId();
            h.courtCase = caseRef;

            if (judgeBox.getValue() != null) {
                JudgeDto judgeRef = new JudgeDto();
                judgeRef.id = judgeBox.getValue().getId();
                h.judge = judgeRef;
            } else {
                h.judge = null;
            }

            h.courtroom = courtroom.getText().trim();
            h.durationMinutes = duration.getValue();
            h.status = status.getValue();
            h.result = result.getText().trim();
            try {
                h.scheduledAt = LocalDateTime.of(date.getValue(),
                        java.time.LocalTime.parse(time.getText().trim()));
            } catch (RuntimeException ex) {
                alert("Время должно быть в формате ЧЧ:ММ.");
                return null;
            }
            return h;
        });

        dialog.showAndWait().ifPresent(h -> {
            if (h.getCourtCase() == null || h.getScheduledAt() == null
                    || h.getCourtroom() == null || h.getCourtroom().isBlank()) {
                alert("Укажите дело, дату/время и кабинет."); return;
            }
            try {
                if (h.getId() == null) {
                    ApiClient.post("/hearings", h, HearingDto.class);
                } else {
                    ApiClient.put("/hearings/" + h.getId(), h, HearingDto.class);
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