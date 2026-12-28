package md.make.component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import md.make.service.KiroRequirementsStoreService;

@Component
public class KiroRequirementsComponent implements KiroRequirementsStoreService {

    private final Path workspaceRoot;

    public KiroRequirementsComponent(@Value("${mdmake.workspace-root:${user.dir}}") String workspaceRoot) {
        this.workspaceRoot = Path.of(workspaceRoot).toAbsolutePath().normalize();
    }

    @Override
    public Path write(String featureSlug, String markdown) throws IOException {
        Path specsRoot = workspaceRoot.resolve(".kiro/specs").normalize();
        Path specDir = specsRoot.resolve(featureSlug).normalize();
        if (!specDir.startsWith(specsRoot)) {
            throw new IllegalArgumentException("Invalid feature slug");
        }

        Files.createDirectories(specDir);
        Path requirementsFile = specDir.resolve("requirements.md");
        Files.writeString(requirementsFile, markdown, StandardCharsets.UTF_8);
        return requirementsFile;
    }
}