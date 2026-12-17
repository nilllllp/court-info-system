package ru.university.court.client.dto;

import java.time.LocalDate;

/**
 * DTO участника для JSON-обмена с сервером.
 */
public class ParticipantDto {

    /** Идентификатор. */
    public Long id;
    /** ФИО. */
    public String fullName;
    /** Дата рождения. */
    public LocalDate birthDate;
    /** Серия паспорта. */
    public String passportSeries;
    /** Номер паспорта. */
    public String passportNumber;
    /** Адрес. */
    public String address;
    /** Телефон. */
    public String phone;
    /** Email. */
    public String email;

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPassportSeries() { return passportSeries; }
    public String getPassportNumber() { return passportNumber; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
}