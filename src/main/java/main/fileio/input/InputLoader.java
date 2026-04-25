package main.fileio.input;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.util.List;
import lombok.Getter;

@Getter
public final class InputLoader {
    private final List<CommandInput> commands;

    public InputLoader(final String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        this.commands = mapper.readValue(
            new File(filePath),
            new TypeReference<>() { }
        );
    }
}
