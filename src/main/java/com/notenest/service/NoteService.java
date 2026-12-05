package com.notenest.service;

import com.notenest.dto.NoteRequest;
import com.notenest.dto.NoteResponse;
import com.notenest.entity.Note;
import com.notenest.entity.Subject;
import com.notenest.entity.User;
import com.notenest.exception.ResourceNotFoundException;
import com.notenest.repository.NoteRepository;
import com.notenest.repository.SubjectRepository;
import com.notenest.repository.UserRepository;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class NoteService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_SEARCH_LENGTH = 100;

    private final NoteRepository noteRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public NoteService(NoteRepository noteRepository,
                       SubjectRepository subjectRepository,
                       UserRepository userRepository,
                       FileStorageService fileStorageService) {
        this.noteRepository = noteRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public NoteResponse upload(NoteRequest request, MultipartFile file, String uploaderEmail) {
        User uploader = findUser(uploaderEmail);
        Subject subject = findSubject(request.subjectId());
        String storedName = fileStorageService.storePdf(file);
        try {
            Note note = new Note(
                    request.title().trim(),
                    cleanOptional(request.description()),
                    request.topic().trim(),
                    cleanFilename(file.getOriginalFilename()),
                    storedName,
                    file.getSize(),
                    subject,
                    uploader);
            return NoteResponse.from(noteRepository.saveAndFlush(note), true);
        } catch (RuntimeException e) {
            fileStorageService.delete(storedName);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Page<NoteResponse> search(String keyword, String topic, Long departmentId, Long semesterId,
                                     Long subjectId, int page, int size, String viewerEmail, boolean viewerIsAdmin) {
        Page<Note> result = noteRepository.search(
                like(keyword), like(topic), departmentId, semesterId, subjectId, pageable(page, size));
        return result.map(note -> NoteResponse.from(note, canModify(note, viewerEmail, viewerIsAdmin)));
    }

    @Transactional(readOnly = true)
    public Page<NoteResponse> myNotes(String email, int page, int size) {
        User user = findUser(email);
        return noteRepository.findByUploadedById(user.getId(), pageable(page, size))
                .map(note -> NoteResponse.from(note, true));
    }

    @Transactional(readOnly = true)
    public NoteResponse get(Long id, String viewerEmail, boolean viewerIsAdmin) {
        Note note = findNote(id);
        return NoteResponse.from(note, canModify(note, viewerEmail, viewerIsAdmin));
    }

    @Transactional(readOnly = true)
    public Note getForDownload(Long id) {
        return findNote(id);
    }

    @Transactional
    public NoteResponse update(Long id, NoteRequest request, String email) {
        Note note = findNote(id);
        if (!isOwner(note, email)) {
            throw new AccessDeniedException("You can only edit your own notes");
        }
        note.setTitle(request.title().trim());
        note.setDescription(cleanOptional(request.description()));
        note.setTopic(request.topic().trim());
        if (!note.getSubject().getId().equals(request.subjectId())) {
            note.setSubject(findSubject(request.subjectId()));
        }
        return NoteResponse.from(noteRepository.saveAndFlush(note), true);
    }

    @Transactional
    public void delete(Long id, String email, boolean isAdmin) {
        Note note = findNote(id);
        if (!isAdmin && !isOwner(note, email)) {
            throw new AccessDeniedException("You can only delete your own notes");
        }
        String storedName = note.getStoredFilename();
        noteRepository.delete(note);
        noteRepository.flush();
        fileStorageService.delete(storedName);
    }

    private Note findNote(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    private boolean isOwner(Note note, String email) {
        return note.getUploadedBy().getEmail().equalsIgnoreCase(email);
    }

    private boolean canModify(Note note, String email, boolean isAdmin) {
        return isAdmin || isOwner(note, email);
    }

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private String like(String text) {
        if (text == null || text.isBlank()) {
            return "%";
        }
        String trimmed = text.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() > MAX_SEARCH_LENGTH) {
            trimmed = trimmed.substring(0, MAX_SEARCH_LENGTH);
        }
        return "%" + trimmed + "%";
    }

    private String cleanOptional(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }

    private String cleanFilename(String original) {
        if (original == null) {
            return "note.pdf";
        }
        String name = original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1);
        name = name.replaceAll("\\p{Cntrl}", "").trim();
        if (name.isEmpty()) {
            return "note.pdf";
        }
        return name.length() > 255 ? name.substring(0, 255) : name;
    }
}
