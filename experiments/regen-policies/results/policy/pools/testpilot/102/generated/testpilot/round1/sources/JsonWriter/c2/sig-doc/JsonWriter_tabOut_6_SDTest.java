package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabOut()} method of {@link JsonWriter}.
 * The method should write a newline followed by the correct amount of indentation
 * based on the current depth. The indentation string is a private static field
 * inside {@code JsonWriter}, so we obtain it via reflection.
 */
public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes into a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

        // Use reflection to obtain the private static indentation string (TAB)
        Field tabField = JsonWriter.class.getDeclaredField("TAB");
        tabField.setAccessible(true);
        String tab = (String) tabField.get(null); // static field, instance is null

        // Act: increase the depth twice, then call tabOut()
        writer.tabIn();   // depth = 1
        writer.tabIn();   // depth = 2
        writer.tabOut();  // should write newline + two tabs

        // Assert: the output should be a newline followed by two copies of the TAB string
        String expected = "\n" + tab + tab;
        assertEquals("tabOut() should write a newline followed by the correct indentation",
                     expected, stringWriter.toString());
    }
}
