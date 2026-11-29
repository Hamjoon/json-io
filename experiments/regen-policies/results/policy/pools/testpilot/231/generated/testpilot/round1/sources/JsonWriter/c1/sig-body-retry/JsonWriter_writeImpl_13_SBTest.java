package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws Exception {
        // Prepare a writer that writes into a ByteArrayOutputStream so we can inspect the output.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // 1. Null value must be written as the literal "null".
        writer.writeImpl(null, true);
        assertEquals("null", out.toString(StandardCharsets.UTF_8.name()));

        // Reset the underlying buffer for the next assertion.
        out.reset();

        // 2. Instances of security‑sensitive classes (ProcessBuilder) must also be written as "null".
        writer.writeImpl(new ProcessBuilder(), true);
        assertEquals("null", out.toString(StandardCharsets.UTF_8.name()));

        // Reset again.
        out.reset();

        // 3. A normal, non‑restricted object (an Integer) should be written as its JSON representation.
        writer.writeImpl(5, true);
        assertEquals("5", out.toString(StandardCharsets.UTF_8.name()));

        // Reset again.
        out.reset();

        // 4. A simple collection (ArrayList) should be written as a JSON array.
        writer.writeImpl(Arrays.asList(1, 2, 3), true);
        // The exact format depends on JsonWriter defaults; we only assert that it starts with '[' and ends with ']'.
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertThat(json, Matchers.startsWith("["));
        assertThat(json, Matchers.endsWith("]"));
    }
}
