package ru.university.court.server.controller;

import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.Judge;
import ru.university.court.server.service.JudgeService;

import java.util.List;

/**
 * REST-контроллер справочника судей.
 * <p>
 * Эндпоинт {@code GET /api/judges} возвращает всех судей с загруженными
 * учётными записями. Используется клиентом для заполнения
 * {@code ComboBox<Judge>} в диалогах.
 *
 * @see JudgeService
 */
@RestController
@RequestMapping("/api/judges")
public class JudgeController {

    private final JudgeService service;

    /**
     * @param service сервис судей
     */
    public JudgeController(JudgeService service) {
        this.service = service;
    }

    /**
     * Возвращает список судей.
     *
     * @return список судей с ФИО
     */
    @GetMapping
    public List<Judge> findAll() {
        return service.findAll();
    }
}