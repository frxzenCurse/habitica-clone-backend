package com.pet.habits_spring.controller;

import com.pet.habits_spring.dto.TagDto;
import com.pet.habits_spring.model.Tag;
import com.pet.habits_spring.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping("/user")
    public ResponseEntity<List<Tag>> getUserTags(@RequestHeader(value = "Authorization") String authHeader) {
        return ResponseEntity.ok(tagService.getUserTags(authHeader));
    }

    @PostMapping("/")
    public ResponseEntity<Tag> create(
            @RequestHeader(value = "Authorization") String authHeader,
            @Validated @RequestBody TagDto request
    ) {
        return ResponseEntity.ok(tagService.create(request, authHeader));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tag> update(
            @PathVariable Long id,
            @RequestBody TagDto request
    ) {
        return ResponseEntity.ok(tagService.update(id, request));
    }


    @PutMapping("/list")
    public ResponseEntity<List<Tag>> update(
            @RequestHeader(value = "Authorization") String authHeader,
            @RequestBody List<Tag> tags
    ) {
        return ResponseEntity.ok(tagService.update(tags, authHeader));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tagService.delete(id);
    }
}
