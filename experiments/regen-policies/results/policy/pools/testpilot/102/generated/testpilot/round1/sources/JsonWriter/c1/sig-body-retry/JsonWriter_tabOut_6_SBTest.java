package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabOut()} method of {@link JsonWriter}.
 * The method should write a line separator followed by the
 * current indentation after decreasing the internal depth by one.
 */
public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws IOException, ReflectiveOperationException {
        // Arrange – create a writer that writes into a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Force pretty‑print mode and a two‑space indent string
        setField(jsonWriter, "prettyPrint", true);
        setField(jsonWriter, "indent", "  ");

        // Simulate that we are currently at depth 2
        setField(jsonWriter, "depth", 2);

        // Act – call the method under test
        jsonWriter.tabOut();

        // Assert – after tabOut the depth is reduced to 1, so we expect
        // a line separator followed by a single indent unit (two spaces)
        String expected = System.lineSeparator() + "  ";
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals(expected, actual);
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
