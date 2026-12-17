package ru.university.court.server.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.university.court.server.entity.enums.CaseStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Судебное дело — основной объект учёта.
 * <p>
 * Связано с судьёй, секретарём, участниками (через
 * {@link CaseParticipant}) и заседаниями. Номер дела уникален.
 *
 * @see CaseStatus
 * @see ru.university.court.server.service.CaseService
 */
@Entity
@Table(name = "court_cases")
@Getter @Setter @NoArgsConstructor
public class CourtCase {

    /** Уникальный идентификатор. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Номер дела. Уникален. */
    @Column(name = "case_number", nullable = false, unique = true)
    private String caseNumber;

    /** Категория дела. */
    @Column(nullable = false)
    private String category;

    /** Краткое название. */
    @Column(nullable = false)
    private String title;

    /** Текущий статус. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStatus status = CaseStatus.IN_PROGRESS;

    /** Судья, рассматривающий дело. */
    @ManyToOne
    @JoinColumn(name = "judge_id")
    private Judge judge;

    /** Секретарь, ведущий дело. */
    @ManyToOne
    @JoinColumn(name = "secretary_id")
    private User secretary;

    /** Дата поступления дела. */
    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate = LocalDate.now();

    /** Дата закрытия дела ({@code null}, если дело не закрыто). */
    @Column(name = "closed_date")
    private LocalDate closedDate;

    /** Участники дела (с ролями). */
    @JsonIgnore
    @OneToMany(mappedBy = "courtCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseParticipant> participants = new ArrayList<>();

    /** Заседания по делу. */
    @JsonIgnore
    @OneToMany(mappedBy = "courtCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Hearing> hearings = new ArrayList<>();
}