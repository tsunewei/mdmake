package md.make.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import md.make.dto.KiroSpecRequestDto;
import md.make.service.KiroSpecService;
import md.make.utility.GeneralUtility;

@RestController
@RequestMapping("/api/kiro")
@CrossOrigin(origins = "*")
public class KiroSpecController {

    private final KiroSpecService kiroSpecService;

    public KiroSpecController(KiroSpecService kiroSpecService) {
        this.kiroSpecService = kiroSpecService;
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, String>> submitKiroSpec(@RequestBody KiroSpecRequestDto request) {
        validateRequest(request);

        Path requirementsFile;
        try {
            requirementsFile = kiroSpecService.createRequirements(request);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to write requirements file", exception);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "status", "created",
            "path", requirementsFile.toString(),
            "nextStep", "在 Kiro 中輸入：請依據 " + requirementsFile + " 產出 design.md 與 tasks.md"
        ));
    }

    private void validateRequest(KiroSpecRequestDto request) {
        if (request == null
                || GeneralUtility.isNullOrBlank(request.featureSlug())
                || GeneralUtility.isNullOrBlank(request.title())
                || GeneralUtility.isNullOrBlank(request.description())
                || GeneralUtility.hasAnyNullOrBlank(request.acceptanceCriteria())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A slug, title, description, and valid acceptance criteria are required");
        }
    }
}