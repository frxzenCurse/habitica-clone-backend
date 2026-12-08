package com.pet.habits_spring.service;

import com.pet.habits_spring.dto.TagDto;
import com.pet.habits_spring.exceptions.TagNotFoundException;
import com.pet.habits_spring.model.Tag;
import com.pet.habits_spring.model.User;
import com.pet.habits_spring.repo.TagRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepo tagRepo;
    private final UserService userService;
    private final List<String> defaultTagNames = List.of("Работа", "Спорт", "Учеба", "Здоровье");

    public List<Tag> createDefaultTags(User user) {
        return defaultTagNames.stream()
                .map(item -> Tag.builder()
                        .name(item)
                        .user(user)
                        .build()
                )
                .map(tagRepo::save)
                .toList();
    }

    public List<Tag> getUserTags(String token) {
        User user = userService.findUserByToken(token);

        return tagRepo.findAllByUserId(user.getId());
    }

    public Tag create(TagDto dto, String token) {
        User user = userService.findUserByToken(token);
        Tag tag = Tag.builder()
                .name(dto.getName())
                .user(user)
                .build();

        return tagRepo.save(tag);
    }

    public Tag update(Long id, TagDto dto) {
        Tag tag = tagRepo.findById(id)
                .orElseThrow(() -> new TagNotFoundException("Задачи с id: " + id + " не найдено!"));
        tag.setName(dto.getName());

        return tagRepo.save(tag);
    }

    public List<Tag> update(List<Tag> tags, String token) {
        User user = userService.findUserByToken(token);
        tags.forEach(item -> item.setUser(user));

        return tagRepo.saveAll(tags);
    }

    public void delete(Long id) {
        tagRepo.deleteById(id);
    }
}
