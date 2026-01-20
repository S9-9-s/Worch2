package com.worch.tests.service;

import com.worch.model.entity.Choice;
import com.worch.repository.ChoiceRepository;
import com.worch.service.ChoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ChoiceServiceTest {

    @InjectMocks
    //создаем реальный Service в который будет вставлен мок Repository
    private ChoiceService choiceService;

    @Mock
    private ChoiceRepository choiceRepository;

    @BeforeEach
    void init() {
        // активирует @ - перед каждым тестом
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllChoices_ShouldReturnAllChoices_WhenCreatorIdIsNull() {

        UUID id1 = UUID.randomUUID(); //Cоздаем случайный ID
        UUID id2 = UUID.randomUUID();

        Choice choice1 = new Choice(); //Создаем тестовый объект Choice
        choice1.setId(id1);
        choice1.setTitle("Choice 1");

        Choice choice2 = new Choice();
        choice2.setId(id2);
        choice2.setTitle("Choice 2");


        List<Choice> expectedChoices = List.of(choice1, choice2);  //Ожидаемый список из 2 объектов

        when(choiceRepository.findAll()).thenReturn(expectedChoices);

        List<Choice> result = choiceService.getAllChoices(null); //Вызываем тестируемый метод

        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(choice1, choice2);
        verify(choiceRepository).findAll(); //Проверяем, что метод findAll() был вызван 1 раз
    }

    @Test
    void getAllChoices_ShouldReturnFilteredChoices_WhenCreatorIdIsProvided() {

        UUID creatorId = UUID.randomUUID();
        UUID choiceId = UUID.randomUUID();

        Choice choice = new Choice();
        choice.setId(choiceId);
        choice.setCreatorId(creatorId); // creatorId нужен для опроса
        choice.setTitle("Creator's Choice");

        List<Choice> expectedChoices = List.of(choice); //Ожидаем один отфильтрованный опрос

        when(choiceRepository.findByCreatorId(creatorId)).thenReturn(expectedChoices);

        List<Choice> result = choiceService.getAllChoices(creatorId);  //Передаем creatorId в метод

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(choiceId); //сервис вернул тот же объект, который должен был вернуть репозиторий
        assertThat(result.get(0).getCreatorId()).isEqualTo(creatorId); // фильтрация работает правильно - вернулся опрос именно с запрошенным creatorId
        verify(choiceRepository).findByCreatorId(creatorId); // Проверяем, что метод фильтрации был вызван
    }

    @Test
    void getAllChoices_ShouldReturnEmptyList_WhenCreatorIdDoesNotExist() {

        UUID creatorId = UUID.randomUUID(); //ID которого якобы нет в базе

        when(choiceRepository.findByCreatorId(creatorId)).thenReturn(List.of());

        List<Choice> result = choiceService.getAllChoices(creatorId);  //Передаем несуществующий creatorId

        assertThat(result).isEmpty();
        verify(choiceRepository).findByCreatorId(creatorId);
    }

}
