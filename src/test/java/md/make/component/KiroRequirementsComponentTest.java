package md.make.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KiroRequirementsComponentTest {

    @TempDir
    Path workspaceRoot;

    @Test
    void writesUtf8RequirementsUnderSpecDirectory() throws IOException {
        KiroRequirementsComponent component = new KiroRequirementsComponent(workspaceRoot.toString());
        String markdown = "# 需求\n\n## 驗收條件\n- [ ] 中文內容\n";

        Path file = component.write("api", markdown);

        assertEquals(workspaceRoot.resolve(".kiro/specs/api/requirements.md"), file);
        assertEquals(markdown, Files.readString(file));
    }

    @Test
    void rejectsSlugThatEscapesSpecsDirectory() {
        KiroRequirementsComponent component = new KiroRequirementsComponent(workspaceRoot.toString());

        assertThrows(IllegalArgumentException.class, () -> component.write("../outside", "content"));
    }
}