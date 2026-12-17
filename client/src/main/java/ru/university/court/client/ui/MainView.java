package ru.university.court.client.ui;

import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import ru.university.court.client.CourtClientApplication;

/**
 * Главное окно клиента для авторизованного пользователя.
 * <p>
 * Состав вкладок зависит от роли, полученной из ответа
 * {@code POST /api/auth/login}:
 * <ul>
 *   <li>{@code CITIZEN}: «Дела», «Участники», «Заседания», «Решения»;</li>
 *   <li>{@code SECRETARY}, {@code JUDGE}, {@code ADMIN}: добавляется
 *       «Статистика»;</li>
 *   <li>{@code ADMIN}: дополнительно «Пользователи».</li>
 * </ul>
 *
 * @see CasesTab
 * @see ParticipantsTab
 * @see HearingsTab
 * @see DecisionsTab
 * @see UsersTab
 * @see StatisticsView
 */
public class MainView {

    /** Корневой контейнер. */
    private final BorderPane root = new BorderPane();

    /**
     * @param app      ссылка на приложение (выход в окно входа)
     * @param role     роль пользователя (из JWT-ответа)
     * @param fullName ФИО пользователя
     */
    public MainView(CourtClientApplication app, String role, String fullName) {
        MenuBar menuBar = new MenuBar();

        Menu system = new Menu("Система");
        MenuItem logout = new MenuItem("Выйти");
        logout.setOnAction(e -> app.showLogin());
        MenuItem exit = new MenuItem("Закрыть");
        exit.setOnAction(e -> System.exit(0));
        system.getItems().addAll(logout, new SeparatorMenuItem(), exit);

        Menu help = new Menu("Справка");
        MenuItem about = new MenuItem("Об авторе");
        about.setOnAction(e -> {
            TabPane tabs = (TabPane) root.getCenter();
            Tab tab = new Tab("Об авторе", new AboutView().getRoot());
            tabs.getTabs().add(tab);
            tabs.getSelectionModel().select(tab);
        });
        help.getItems().add(about);

        menuBar.getMenus().addAll(system, help);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().add(new Tab("Дела", new CasesTab(role).getRoot()));
        tabs.getTabs().add(new Tab("Участники", new ParticipantsTab(role).getRoot()));
        tabs.getTabs().add(new Tab("Заседания", new HearingsTab(role).getRoot()));
        tabs.getTabs().add(new Tab("Решения", new DecisionsTab(role).getRoot()));

        if (!"CITIZEN".equals(role)) {
            tabs.getTabs().add(new Tab("Статистика", new StatisticsView().getRoot()));
        }
        if ("ADMIN".equals(role)) {
            tabs.getTabs().add(new Tab("Пользователи", new UsersTab().getRoot()));
        }

        root.setTop(menuBar);
        root.setCenter(tabs);
    }

    /**
     * Возвращает корневой контейнер главного окна.
     *
     * @return {@link BorderPane}
     */
    public Parent getRoot() {
        return root;
    }
}