package ru.university.court.client.dto;

import java.time.LocalDate;

/**
 * DTO судебного акта для JSON-обмена с сервером.
 */
public class DecisionDto {

    /** Идентификатор. */
    public Long id;
    /** Дело. */
    public CourtCaseDto courtCase;
    /** Судья. */
    public JudgeDto judge;
    /** Тип (строка). */
    public String type;
    /** Дата. */
    public LocalDate date;
    /** Содержание. */
    public String content;

    public Long getId() { return id; }
    public CourtCaseDto getCourtCase() { return courtCase; }
    public JudgeDto getJudge() { return judge; }
    public String getType() { return type; }
    public LocalDate getDate() { return date; }
    public String getContent() { return content; }
}