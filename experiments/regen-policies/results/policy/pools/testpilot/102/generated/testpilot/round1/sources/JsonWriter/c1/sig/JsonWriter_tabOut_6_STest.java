package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonWriter#tabOut()}.
 */
public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a StringWriter to capture output and a JsonWriter in pretty‑print mode.
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter, true);

        // Force a known indentation level (the field is private, so we use reflection).
        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(jsonWriter, 2);   // two indentation levels

        // Act: invoke the method under test.
        jsonWriter.tabOut();

        // Assert: the output should consist of a line‑feed followed by at least two
        // indentation characters (spaces or tabs).  The exact characters are implementation
        // dependent, so we accept either spaces or tabs.
        String result = stringWriter.toString();
        assertThat("tabOut should write a newline and indentation",
                result, Matchers.matchesPattern("^\\n[ \\t]{2,}$"));
    }
}
