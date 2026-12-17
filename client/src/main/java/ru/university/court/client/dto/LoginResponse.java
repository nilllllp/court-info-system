package ru.university.court.client.dto;

/**
 * Ответ сервера на {@code POST /api/auth/login}.
 */
public class LoginResponse {

    /** JWT-токен. */
    public String token;
    /** Роль пользователя. */
    public String role;
    /** ФИО пользователя. */
    public String fullName;

    public String getToken() { return token; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
}