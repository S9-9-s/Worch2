package com.worch.controllers;

import com.worch.model.entity.Choice;
import com.worch.service.ChoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/choices")
@RequiredArgsConstructor
public class ChoiceController {

    private final ChoiceService choiceService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Choice>> getAllChoices(
            //фильтрация по creatorId (логика в сервисе)
            //метод в репозитории
            @RequestParam(required = false, name = "creator_id") UUID creatorId) {
        //получаем список опросов
        List<Choice> choices = choiceService.getAllChoices(creatorId);
        return ResponseEntity.ok(choices);
    }
}
