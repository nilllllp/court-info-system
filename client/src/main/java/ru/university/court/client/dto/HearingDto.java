package ru.university.court.client.dto;

import java.time.LocalDateTime;

/**
 * DTO заседания для JSON-обмена с сервером.
 */
public class HearingDto {

    /** Идентификатор. */
    public Long id;
    /** Дело. */
    public CourtCaseDto courtCase;
    /** Судья. */
    public JudgeDto judge;
    /** Кабинет. */
    public String courtroom;
    /** Дата и время. */
    public LocalDateTime scheduledAt;
    /** Длительность, мин. */
    public int durationMinutes;
    /** Статус (строка). */
    public String status;
    /** Результат. */
    public String result;

    public Long getId() { return id; }
    public CourtCaseDto getCourtCase() { return courtCase; }
    public JudgeDto getJudge() { return judge; }
    public String getCourtroom() { return courtroom; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getStatus() { return status; }
    public String getResult() { return result; }
}