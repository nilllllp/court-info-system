package ru.university.court.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * HTTP-клиент для взаимодействия с REST API сервера.
 * <p>
 * Использует {@link java.net.http.HttpClient} (встроен в JDK 17) и
 * Jackson для сериализации/десериализации JSON.
 * <p>
 * Токен JWT хранится в статическом поле {@link #token} и передаётся
 * в заголовке {@code Authorization: Bearer <token>}, если он не {@code null}.
 * Устанавливается после успешного {@code POST /api/auth/login}.
 * <p>
 * <b>Важно:</b> {@link ObjectMapper} настроен с
 * {@code FAIL_ON_UNKNOWN_PROPERTIES = false} — это позволяет клиенту
 * игнорировать поля, которых нет в DTO (например, {@code secretary},
 * {@code passwordHash}, {@code hearings} и т.д.), и не падать с
 * {@code UnrecognizedPropertyException}.
 */
public class ApiClient {

    /** Базовый URL сервера. */
    private static final String BASE = "http://localhost:8080/api";

    /** HTTP-клиент (один на всё приложение). */
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    /** Jackson ObjectMapper с поддержкой Java 8 Date/Time и игнорированием неизвестных полей. */
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /** JWT-токен текущего пользователя. */
    private static String token;

    /**
     * Устанавливает JWT-токен (после логина).
     *
     * @param t токен
     */
    public static void setToken(String t) {
        token = t;
    }

    /**
     * Возвращает текущий JWT-токен.
     *
     * @return токен или {@code null}
     */
    public static String getToken() {
        return token;
    }

    /**
     * Создаёт {@link HttpRequest.Builder} с URL и (если токен задан)
     * заголовком {@code Authorization}.
     * <p>
     * Заголовок не добавляется, если {@code token == null} — иначе сервер
     * получил бы {@code Bearer null} и вернул ошибку.
     *
     * @param path путь относительно {@link #BASE}
     * @return builder запроса
     */
    private static HttpRequest.Builder builder(String path) {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path));
        if (token != null && !token.isEmpty()) {
            b.header("Authorization", "Bearer " + token);
        }
        return b;
    }

    /**
     * Выполняет GET-запрос и возвращает объект.
     *
     * @param path путь
     * @param type класс результата
     * @param <T>  тип результата
     * @return десериализованный объект
     * @throws RuntimeException при ошибке HTTP или JSON
     */
    public static <T> T get(String path, Class<T> type) {
        try {
            HttpRequest req = builder(path).GET().build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + resp.statusCode() + ": " + resp.body());
            }
            return MAPPER.readValue(resp.body(), type);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка запроса: " + e.getMessage(), e);
        }
    }

    /**
     * Выполняет GET-запрос и возвращает список объектов.
     *
     * @param path путь
     * @param type класс элемента списка
     * @param <T>  тип элемента
     * @return список
     * @throws RuntimeException при ошибке HTTP или JSON
     */
    public static <T> List<T> getList(String path, Class<T> type) {
        try {
            HttpRequest req = builder(path).GET().build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + resp.statusCode() + ": " + resp.body());
            }
            CollectionType ct = MAPPER.getTypeFactory()
                    .constructCollectionType(List.class, type);
            return MAPPER.readValue(resp.body(), ct);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка запроса: " + e.getMessage(), e);
        }
    }

    /**
     * Выполняет POST-запрос.
     *
     * @param path путь
     * @param body тело запроса (сериализуется в JSON)
     * @param type класс результата
     * @param <T>  тип результата
     * @return десериализованный ответ
     * @throws RuntimeException при ошибке HTTP или JSON
     */
    public static <T> T post(String path, Object body, Class<T> type) {
        try {
            String json = MAPPER.writeValueAsString(body);
            HttpRequest req = builder(path)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + resp.statusCode() + ": " + resp.body());
            }
            return MAPPER.readValue(resp.body(), type);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка запроса: " + e.getMessage(), e);
        }
    }

    /**
     * Выполняет PUT-запрос.
     *
     * @param path путь
     * @param body тело запроса
     * @param type класс результата
     * @param <T>  тип результата
     * @return десериализованный ответ
     * @throws RuntimeException при ошибке HTTP или JSON
     */
    public static <T> T put(String path, Object body, Class<T> type) {
        try {
            String json = MAPPER.writeValueAsString(body);
            HttpRequest req = builder(path)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + resp.statusCode() + ": " + resp.body());
            }
            return MAPPER.readValue(resp.body(), type);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка запроса: " + e.getMessage(), e);
        }
    }

    /**
     * Выполняет DELETE-запрос.
     *
     * @param path путь
     * @throws RuntimeException при ошибке HTTP
     */
    public static void delete(String path) {
        try {
            HttpRequest req = builder(path).DELETE().build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + resp.statusCode() + ": " + resp.body());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка запроса: " + e.getMessage(), e);
        }
    }
}