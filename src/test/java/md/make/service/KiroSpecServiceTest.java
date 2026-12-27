package md.make.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import md.make.dto.KiroRequest;

class KiroSpecServiceTest {

    @Test
    void normalizesSlugAndBuildsRequirementsMarkdown() throws Exception {
        CapturingRequirementsStore store = new CapturingRequirementsStore();
        KiroSpecService service = new KiroSpecService(store);
        KiroRequest request = new KiroRequest(
            "api feature!",
            "示例需求",
            "這是需求說明",
            List.of("成功儲存", "回傳建立結果")
        );

        Path file = service.createRequirements(request);

        assertEquals(Path.of("/specs/api-feature/requirements.md"), file);
        assertEquals("api-feature", store.featureSlug);
        assertTrue(store.markdown.contains("# 示例需求"));
        assertTrue(store.markdown.contains("這是需求說明"));
        assertTrue(store.markdown.contains("- [ ] 成功儲存"));
        assertTrue(store.markdown.contains("- [ ] 回傳建立結果"));
    }

    @Test
    void rejectsSlugThatNormalizesToEmpty() {
        KiroSpecService service = new KiroSpecService(new CapturingRequirementsStore());
        KiroRequest request = new KiroRequest("!!!", "標題", "說明", List.of("條件"));

        assertThrows(IllegalArgumentException.class, () -> service.createRequirements(request));
    }

    private static class CapturingRequirementsStore implements KiroRequirementsStore {
        private String featureSlug;
        private String markdown;

        @Override
        public Path write(String featureSlug, String markdown) {
            this.featureSlug = featureSlug;
            this.markdown = markdown;
            return Path.of("/specs", featureSlug, "requirements.md");
        }
    }
}
