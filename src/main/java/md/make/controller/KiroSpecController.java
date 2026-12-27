package md.make.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/kiro")
@CrossOrigin(origins = "*")
public class KiroSpecController {

    private final Path workspaceRoot;

    public KiroSpecController(@Value("${mdmake.workspace-root:${user.dir}}") String workspaceRoot) {
        this.workspaceRoot = Path.of(workspaceRoot).toAbsolutePath().normalize();
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, String>> submitToKiro(@RequestBody KiroRequest req) throws IOException {
        if (req == null || req.featureSlug() == null || req.title() == null || req.title().isBlank()
                || req.description() == null || req.description().isBlank()
                || req.acceptanceCriteria() == null
                || req.acceptanceCriteria().stream().anyMatch(c -> c == null || c.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A slug, title, description, and valid acceptance criteria are required");
        }

        String slug = req.featureSlug().trim()
            .replaceAll("[^a-zA-Z0-9_-]", "-")
            .replaceAll("^[-_]+|[-_]+$", "");
        if (slug.isBlank() || slug.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The feature slug must contain 1 to 100 valid characters");
        }

        Path specsRoot = workspaceRoot.resolve(".kiro/specs").normalize();
        Path specDir = specsRoot.resolve(slug).normalize();
        if (!specDir.startsWith(specsRoot)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid feature slug");
        }
        Files.createDirectories(specDir);

        // 寫入 requirements.md 供 Kiro 直接讀取
        Path reqFile = specDir.resolve("requirements.md");
        Files.writeString(reqFile, req.toMarkdown(), StandardCharsets.UTF_8);

        // 選擇性：直接用 Kiro CLI / URI Scheme 打開該檔案（依你的環境調整指令）
        // new ProcessBuilder("kiro", reqFile.toString()).start();

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "status", "created",
            "path", reqFile.toString(),
            "nextStep", "在 Kiro 中輸入：請依據 " + reqFile + " 產出 design.md 與 tasks.md"
        ));
    }

    public record KiroRequest(
        String featureSlug,
        String title,
        String description,
        List<String> acceptanceCriteria
    ) {
        public String toMarkdown() {
            String criteria = acceptanceCriteria.stream()
                .map(c -> "- [ ] " + c)
                .collect(Collectors.joining("\n"));
            return """
                # %s

                ## 需求說明
                %s

                ## 驗收條件
                %s
                """.formatted(title, description, criteria);
        }
    }
}