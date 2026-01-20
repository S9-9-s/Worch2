package com.worch.service;

import com.worch.model.entity.Choice;
import com.worch.repository.ChoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChoiceService {
    private final ChoiceRepository choiceRepository;

    public List<Choice> getAllChoices(UUID creatorId) {
        if (creatorId != null) {
            //если передан creatorId - ищу только его опросы
            return choiceRepository.findByCreatorId(creatorId);
        } else {
            //иначе - возвращаем все опросы
            return choiceRepository.findAll();
        }
    }
}
