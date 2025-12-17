package com.hello_world.Markdown_Note_taking_App.controller;

import com.hello_world.Markdown_Note_taking_App.dto.GrammarCheckResult;
import com.hello_world.Markdown_Note_taking_App.model.Note;
import com.hello_world.Markdown_Note_taking_App.repository.NoteRepository;
import com.hello_world.Markdown_Note_taking_App.service.GrammarService;
import com.hello_world.Markdown_Note_taking_App.service.MarkdownService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteRepository noteRepository;
    private final MarkdownService markdownService;
    private final GrammarService grammarService;


    @GetMapping("/{id}/grammar-check")
    public GrammarCheckResult checkGrammarForNote(@PathVariable Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String plainText = markdownService.toPlainText(note.getContentMarkdown());
        return grammarService.check(plainText);
    }

    @PostMapping("/grammar-check")
    public GrammarCheckResult checkGrammar(@RequestBody Map<String, String> body) {
        String markdown = body.get("text");
        String plainText = markdownService.toPlainText(markdown);
        return grammarService.check(plainText);
    }

    @PostMapping
    public Note createNote(@RequestBody Note note) {
        note.setContentHtml(markdownService.toHtml(note.getContentMarkdown()));
        return noteRepository.save(note);
    }

    @GetMapping("/html/{id}")
    String htmlPage(@PathVariable Long id) {
        Note note = noteRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return markdownService.toHtml(note.getContentMarkdown());
    }

}
