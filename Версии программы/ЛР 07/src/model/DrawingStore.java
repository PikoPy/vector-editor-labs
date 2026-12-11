package model;

import java.io.IOException;
import java.nio.file.Path;

public interface DrawingStore {
    Drawing load(Path path) throws IOException;
    void save(Path path, NonEmptyDrawing drawing) throws IOException;
}
