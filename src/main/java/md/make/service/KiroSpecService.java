package md.make.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import md.make.dto.KiroRequest;

@Service
public class KiroSpecService {

    private final KiroRequirementsStore requirementsWriter;

    public KiroSpecService(KiroRequirementsStore requirementsWriter) {
        this.requirementsWriter = requirementsWriter;
    }

    public Path createRequirements(KiroRequest request) throws IOException {
        String featureSlug = normalizeSlug(request.featureSlug());
        return requirementsWriter.write(featureSlug, toMarkdown(request));
    }

    private String normalizeSlug(String featureSlug) {
        String slug = featureSlug.trim()
            .replaceAll("[^a-zA-Z0-9_-]", "-")
            .replaceAll("^[-_]+|[-_]+$", "");
        if (slug.isBlank() || slug.length() > 100) {
            throw new IllegalArgumentException("The feature slug must contain 1 to 100 valid characters");
        }
        return slug;
    }

    private String toMarkdown(KiroRequest request) {
        String criteria = request.acceptanceCriteria().stream()
            .map(c -> "- [ ] " + c)
            .collect(Collectors.joining("\n"));
        return """
            # %s

            ## 需求說明
            %s

            ## 驗收條件
            %s
            """.formatted(request.title(), request.description(), criteria);
    }
}
