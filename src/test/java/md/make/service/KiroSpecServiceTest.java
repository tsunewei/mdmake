package md.make.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import md.make.dto.KiroSpecRequestDto;

class KiroSpecServiceTest {

    @Test
    void normalizesSlugAndBuildsRequirementsMarkdown() throws Exception {
        CapturingRequirementsStoreService storeService = new CapturingRequirementsStoreService();
        KiroSpecService service = new KiroSpecService(storeService);
        KiroSpecRequestDto request = new KiroSpecRequestDto(
            "api feature!",
            "示例需求",
            "這是需求說明",
            List.of("成功儲存", "回傳建立結果")
        );

        Path file = service.createRequirements(request);

        assertEquals(Path.of("/specs/api-feature/requirements.md"), file);
        assertEquals("api-feature", storeService.featureSlug);
        assertTrue(storeService.markdown.contains("# 示例需求"));
        assertTrue(storeService.markdown.contains("這是需求說明"));
        assertTrue(storeService.markdown.contains("- [ ] 成功儲存"));
        assertTrue(storeService.markdown.contains("- [ ] 回傳建立結果"));
    }

    @Test
    void rejectsSlugThatNormalizesToEmpty() {
        KiroSpecService service = new KiroSpecService(new CapturingRequirementsStoreService());
        KiroSpecRequestDto request = new KiroSpecRequestDto("!!!", "標題", "說明", List.of("條件"));

        assertThrows(IllegalArgumentException.class, () -> service.createRequirements(request));
    }

    private static class CapturingRequirementsStoreService implements KiroRequirementsStoreService {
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