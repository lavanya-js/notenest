package com.notenest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.notenest.dto.NoteRequest;
import com.notenest.entity.Note;
import com.notenest.entity.Role;
import com.notenest.entity.Subject;
import com.notenest.entity.User;
import com.notenest.exception.ResourceNotFoundException;
import com.notenest.repository.NoteRepository;
import com.notenest.repository.SubjectRepository;
import com.notenest.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.AdditionalAnswers;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;

class NoteServiceTest {

    private static final String OWNER_EMAIL = "owner@example.com";
    private static final String OTHER_EMAIL = "other@example.com";
    private static final String STORED_NAME = "11111111-2222-3333-4444-555555555555.pdf";

    private NoteRepository noteRepository;
    private SubjectRepository subjectRepository;
    private UserRepository userRepository;
    private FileStorageService fileStorageService;
    private NoteService service;

    private Note note;
    private User owner;

    @BeforeEach
    void setUp() {
        noteRepository = mock(NoteRepository.class);
        subjectRepository = mock(SubjectRepository.class);
        userRepository = mock(UserRepository.class);
        fileStorageService = mock(FileStorageService.class);
        service = new NoteService(noteRepository, subjectRepository, userRepository, fileStorageService);

        Role studentRole = new Role("ROLE_STUDENT");
        owner = new User("Owner Student", OWNER_EMAIL, "hash", studentRole);

        Subject subject = mock(Subject.class, RETURNS_DEEP_STUBS);
        when(subject.getId()).thenReturn(1L);

        note = new Note("Old title", "Old description", "Old topic", "notes.pdf", STORED_NAME, 100L, subject, owner);

        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteRepository.saveAndFlush(any(Note.class))).then(AdditionalAnswers.returnsFirstArg());
    }

    private NoteRequest request() {
        return new NoteRequest("New title", "New description", "New topic", 1L);
    }

    @Test
    void ownerCanEditOwnNote() {
        service.update(1L, request(), OWNER_EMAIL);

        assertEquals("New title", note.getTitle());
        assertEquals("New topic", note.getTopic());
    }

    @Test
    void otherStudentCannotEditNote() {
        assertThrows(AccessDeniedException.class, () -> service.update(1L, request(), OTHER_EMAIL));

        assertEquals("Old title", note.getTitle());
    }

    @Test
    void adminCannotEditSomeoneElsesNote() {
        // editing is owner-only: the service has no admin override for update
        assertThrows(AccessDeniedException.class, () -> service.update(1L, request(), "admin@example.com"));

        assertEquals("Old title", note.getTitle());
    }

    @Test
    void ownerCanDeleteOwnNoteAndItsFile() {
        service.delete(1L, OWNER_EMAIL, false);

        verify(noteRepository).delete(note);
        verify(fileStorageService).delete(STORED_NAME);
    }

    @Test
    void otherStudentCannotDeleteNote() {
        assertThrows(AccessDeniedException.class, () -> service.delete(1L, OTHER_EMAIL, false));

        verify(noteRepository, never()).delete(any(Note.class));
        verify(fileStorageService, never()).delete(any());
    }

    @Test
    void adminCanDeleteAnyNote() {
        service.delete(1L, "admin@example.com", true);

        verify(noteRepository).delete(note);
        verify(fileStorageService).delete(STORED_NAME);
    }

    @Test
    void unknownNoteGivesNotFound() {
        when(noteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L, OWNER_EMAIL, false));
    }

    @Test
    void uploadWithUnknownSubjectStoresNoFile() {
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(subjectRepository.findById(99L)).thenReturn(Optional.empty());
        MockMultipartFile file = new MockMultipartFile("file", "a.pdf", "application/pdf", "%PDF-1.4".getBytes());

        assertThrows(ResourceNotFoundException.class,
                () -> service.upload(new NoteRequest("T", null, "Topic", 99L), file, OWNER_EMAIL));

        verify(fileStorageService, never()).storePdf(any());
    }
}
