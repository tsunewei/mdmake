package md.make.service;

import java.io.IOException;
import java.nio.file.Path;

public interface KiroRequirementsStoreService {

    Path write(String featureSlug, String markdown) throws IOException;
}