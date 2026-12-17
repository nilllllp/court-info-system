package ru.university.court.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Страница «Об авторе» — статические сведения об авторе курсовой работы.
 * <p>
 * Открывается из меню «Справка» → «Об авторе» как отдельная вкладка
 * в {@link MainView}. Содержит: ФИО автора, группу, учебное заведение,
 * контактные данные, краткое описание опыта работы с использованными
 * технологиями и даты начала и завершения работ.
 * <p>
 * Данные заданы статически и не хранятся в БД. Страница не требует
 * подключения к серверу и открывается мгновенно.
 */
public class AboutView {

    /** Корневой контейнер страницы. */
    private final VBox root = new VBox(6);

    /**
     * Создаёт страницу «Об авторе» с заполненными данными.
     */
    public AboutView() {
        root.setPadding(new Insets(12));
        root.getChildren().addAll(
                new Label("Об авторе"),
                new Label("ФИО: Баранов Степан Николаевич"),
                new Label("Группа: ТРПО24-1"),
                new Label("Учебное заведение: Финансовый университет при правительстве РФ"),
                new Label("Контакты: ivanov@example.com"),
                new Label("Опыт: Java 17, JavaFX 21, Spring Boot 3, Hibernate 6, PostgreSQL 16, Maven, JUnit 5."));
    }

    /**
     * Возвращает корневой контейнер страницы.
     *
     * @return {@link VBox}
     */
    public Parent getRoot() {
        return root;
    }
}