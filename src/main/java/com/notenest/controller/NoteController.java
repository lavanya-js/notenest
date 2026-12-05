package com.notenest.controller;

import com.notenest.dto.NoteRequest;
import com.notenest.dto.NoteResponse;
import com.notenest.dto.PageResponse;
import com.notenest.entity.Note;
import com.notenest.service.FileStorageService;
import com.notenest.service.NoteService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;
    private final FileStorageService fileStorageService;

    public NoteController(NoteService noteService, FileStorageService fileStorageService) {
        this.noteService = noteService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NoteResponse> upload(@Valid @ModelAttribute NoteRequest request,
                                               @RequestParam("file") MultipartFile file,
                                               Authentication authentication) {
        NoteResponse created = noteService.upload(request, file, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public PageResponse<NoteResponse> search(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String topic,
                                             @RequestParam(required = false) Long departmentId,
                                             @RequestParam(required = false) Long semesterId,
                                             @RequestParam(required = false) Long subjectId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "9") int size,
                                             Authentication authentication) {
        return PageResponse.from(noteService.search(keyword, topic, departmentId, semesterId, subjectId,
                page, size, authentication.getName(), isAdmin(authentication)));
    }

    @GetMapping("/mine")
    public PageResponse<NoteResponse> mine(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "9") int size,
                                           Authentication authentication) {
        return PageResponse.from(noteService.myNotes(authentication.getName(), page, size));
    }

    @GetMapping("/{id}")
    public NoteResponse get(@PathVariable Long id, Authentication authentication) {
        return noteService.get(id, authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Note note = noteService.getForDownload(id);
        Path path = fileStorageService.load(note.getStoredFilename());
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(note.getOriginalFilename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(path));
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable Long id,
                               @Valid @RequestBody NoteRequest request,
                               Authentication authentication) {
        return noteService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id, Authentication authentication) {
        noteService.delete(id, authentication.getName(), isAdmin(authentication));
        return Map.of("message", "Note deleted");
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
