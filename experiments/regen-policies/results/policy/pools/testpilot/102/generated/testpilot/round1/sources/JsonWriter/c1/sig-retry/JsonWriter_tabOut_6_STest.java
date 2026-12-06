package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#tabOut()}.
 */
public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture output and a JsonWriter in pretty‑print mode.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos, true);

        // Force a known indentation level (the field is private, so we use reflection).
        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(jsonWriter, 2);   // two indentation levels

        // Act: invoke the method under test.
        jsonWriter.tabOut();

        // Assert: the output should consist of a line‑feed followed by at least two
        // indentation characters (spaces or tabs). The exact characters are implementation
        // dependent, so we accept either spaces or tabs.
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertThat("tabOut should write a newline and indentation",
                result, Matchers.matchesPattern("^\\n[ \\t]{2,}$"));
    }
}
