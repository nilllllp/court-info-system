package ru.university.court.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ru.university.court.client.ApiClient;

import java.util.Map;

/**
 * Страница «Статистика» — агрегированные показатели системы.
 * <p>
 * Загружает данные через:
 * <ul>
 *   <li>{@code GET /api/statistics/users};</li>
 *   <li>{@code GET /api/statistics/average-days};</li>
 *   <li>{@code GET /api/statistics/cases-by-status}.</li>
 * </ul>
 */
public class StatisticsView {

    /** Корневой контейнер страницы. */
    private final VBox root = new VBox(8);

    /**
     * Создаёт страницу и загружает статистику.
     */
    public StatisticsView() {
        root.setPadding(new Insets(12));
        try {
            Map<String, Object> users = ApiClient.get("/statistics/users", Map.class);
            Map<String, Object> avg = ApiClient.get("/statistics/average-days", Map.class);
            Map<String, Object> statuses = ApiClient.get("/statistics/cases-by-status", Map.class);

            root.getChildren().add(new Label("Всего пользователей: " + users.get("count")));
            root.getChildren().add(new Label("Среднее время до заседания: " + avg.get("averageDays")));
            root.getChildren().add(new Label("Дела по статусам:"));
            statuses.forEach((k, v) -> root.getChildren().add(new Label("  " + k + ": " + v)));
        } catch (RuntimeException e) {
            root.getChildren().add(new Label("Ошибка загрузки статистики: " + e.getMessage()));
        }
    }

    /**
     * @return корневой контейнер страницы
     */
    public Parent getRoot() {
        return root;
    }
}