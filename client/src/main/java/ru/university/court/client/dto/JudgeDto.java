package ru.university.court.client.dto;

/**
 * DTO судьи для JSON-обмена с сервером.
 */
public class JudgeDto {

    /** Идентификатор. */
    public Long id;
    /** Специализация. */
    public String specialization;
    /** Номер кабинета. */
    public String courtroom;
    /** Учётная запись. */
    public UserDto user;

    public Long getId() { return id; }
    public String getSpecialization() { return specialization; }
    public String getCourtroom() { return courtroom; }
    public UserDto getUser() { return user; }
}