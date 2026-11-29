package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a writer that captures the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: increase indentation, then decrease it
        jsonWriter.tabOut(); // should write a newline + one level of indentation
        jsonWriter.tabIn();  // should write a newline + one level less indentation

        // Assert: the output reflects the expected indentation changes
        // Default indentation string in JsonWriter is two spaces.
        // After tabOut we expect "\n  ", after tabIn we expect "\n".
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\n  \n", output);
    }
}
