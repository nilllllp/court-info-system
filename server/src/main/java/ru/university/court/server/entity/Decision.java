package ru.university.court.server.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.university.court.server.entity.enums.DecisionType;

import java.time.LocalDate;

@Entity
@Table(name = "decisions")
@Getter @Setter @NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Decision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private CourtCase courtCase;

    @ManyToOne
    @JoinColumn(name = "judge_id")
    private Judge judge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DecisionType type;

    @Column(nullable = false)
    private LocalDate date = LocalDate.now();

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
}