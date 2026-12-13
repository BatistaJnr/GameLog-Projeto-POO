package com.gamelog.controller;

import com.gamelog.domain.UserProfile;
import com.gamelog.repository.UserProfileRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class UserProfileController {

    private static final Long DEFAULT_PROFILE_ID = 1L;
    private static final long MAX_AVATAR_BYTES = 5 * 1024 * 1024; // 5 MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    private final UserProfileRepository repository;

    public UserProfileController(UserProfileRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public UserProfile getProfile() {
        return repository.findById(DEFAULT_PROFILE_ID)
                .orElseGet(() -> repository.save(new UserProfile(
                        DEFAULT_PROFILE_ID,
                        "FabinhoGamer",
                        "POO • 2026",
                        "Catálogo pessoal, backlog e listas gamer",
                        "🎮"
                )));
    }

    @PutMapping
    public UserProfile updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        UserProfile profile = getProfile();
        profile.setDisplayName(request.displayName().trim());
        profile.setTag(request.tag() != null ? request.tag().trim() : "");
        profile.setBio(request.bio() != null ? request.bio().trim() : "");
        if (request.avatar() != null && !request.avatar().isBlank()) {
            profile.setAvatar(request.avatar().trim());
        }
        return repository.save(profile);
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserProfile uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma imagem válida.");
        }
        if (file.getSize() > MAX_AVATAR_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A imagem deve ter no máximo 5 MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato inválido. Use PNG, JPG, WEBP ou GIF.");
        }

        String ext = switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };

        try {
            Path uploadDir = Paths.get("data", "uploads").toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);

            UserProfile profile = getProfile();

            // Remove arquivo antigo se era um upload local
            String currentAvatar = profile.getAvatar();
            if (currentAvatar != null && currentAvatar.startsWith("/uploads/")) {
                Path oldFile = uploadDir.resolve(currentAvatar.substring("/uploads/".length())).normalize();
                if (oldFile.startsWith(uploadDir)) {
                    Files.deleteIfExists(oldFile);
                }
            }

            String filename = "avatar-" + UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            profile.setAvatar("/uploads/" + filename);
            return repository.save(profile);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao salvar a foto de perfil.");
        }
    }

    public record UpdateProfileRequest(
            @NotBlank(message = "O nome é obrigatório") @Size(max = 80) String displayName,
            @Size(max = 60) String tag,
            @Size(max = 300) String bio,
            @Size(max = 500) String avatar
    ) {
    }
}