package com.worch.tests.controller;

import com.worch.model.entity.Choice;
import com.worch.service.ChoiceService;
import com.worch.tests.common.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
// Пересоздает Spring контекст после всех тестов этого класса для очистки
public class ChoiceControllerTest extends AbstractIntegrationTest {

    @Autowired
    private ChoiceService choiceService;

    private String jwt;  //Токен для авторизации
    private UUID testUserId;

    @BeforeEach
    void setUp() throws Exception {
        jwt = "test_jwt_token";
        testUserId = UUID.randomUUID();
    }

    @Test
    void getAllChoices_ShouldReturnAllChoices_WhenAuthenticatedAndNoFilter() throws Exception {

        UUID choiceId = UUID.randomUUID();

        Choice choice = new Choice();
        choice.setId(choiceId);
        choice.setTitle("Test Choice");
        choice.setDescription("Test Description");

        when(choiceService.getAllChoices(null)).thenReturn(List.of(choice));

        mockMvc.perform(get("/api/choices")  // Отправляем GET запрос на /api/choices
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)) //добавляю HTTP заголовок (значение заголовка в формате Bearer token)
                .andExpect(status().isOk());
    }

    @Test
    void getAllChoices_ShouldReturnFilteredChoices_WhenCreatorIdProvided() throws Exception {

        UUID choiceId = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        Choice choice = new Choice();
        choice.setId(choiceId);

        choice.setCreatorId(creatorId);  //creatorId совпадает с фильтром
        choice.setTitle("Filtered Choice");

        //вернет наш тестовый опрос
        when(choiceService.getAllChoices(creatorId)).thenReturn(List.of(choice));

        mockMvc.perform(get("/api/choices")
                .param("creator_id", creatorId.toString()) //параметр creator_id
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt));
    }

    @Test
    void getAllChoices_ShouldReturnEmptyList_WhenNoChoicesExist() throws Exception {

        when(choiceService.getAllChoices(null)).thenReturn(List.of());
        // Сервис возвращает ПУСТОЙ список (без параметра creator_id)

        mockMvc.perform(get("/api/choices")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk()); // Статус все равно 200, а не 404
    }

    @Test
    void getAllChoices_ShouldReturnUnauthorized_WhenNoJwtProvided() throws Exception {

        mockMvc.perform(get("/api/choices")) // НЕТ заголовка Authorization
                .andExpect(status().is4xxClientError()); // Ожидаем ошибку 4xx
    }
}
