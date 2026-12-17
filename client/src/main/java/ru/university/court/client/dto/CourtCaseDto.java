package ru.university.court.client.dto;

import java.time.LocalDate;

/**
 * DTO судебного дела для JSON-обмена с сервером.
 * <p>
 * Поля соответствуют полям сущности {@code CourtCase} на сервере.
 * Геттеры используются для доступа из UI-классов (Jackson сериализует
 * публичные поля, геттеры нужны для удобства).
 */
public class CourtCaseDto {

    /** Идентификатор. */
    public Long id;
    /** Номер дела. */
    public String caseNumber;
    /** Категория. */
    public String category;
    /** Название. */
    public String title;
    /** Статус (строка). */
    public String status;
    /** Дата поступления. */
    public LocalDate receivedDate;
    /** Судья. */
    public JudgeDto judge;

    public Long getId() { return id; }
    public String getCaseNumber() { return caseNumber; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public LocalDate getReceivedDate() { return receivedDate; }
    public JudgeDto getJudge() { return judge; }
}