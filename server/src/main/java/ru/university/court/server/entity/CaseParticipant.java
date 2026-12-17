package ru.university.court.server.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.university.court.server.entity.enums.ParticipantRole;

/**
 * Связь «дело — участник» с указанием роли участника в деле.
 * <p>
 * Реализует отношение M:N между {@link CourtCase} и {@link Participant}.
 * Уникальность тройки {@code (case_id, participant_id, role)}
 * обеспечивается ограничением {@code UNIQUE}.
 *
 * @see ParticipantRole
 */
@Entity
@Table(name = "case_participants",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"case_id", "participant_id", "role"}))
@Getter @Setter @NoArgsConstructor
public class CaseParticipant {

    /** Уникальный идентификатор. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Дело. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private CourtCase courtCase;

    /** Участник. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;

    /** Роль участника в этом деле. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantRole role;
}