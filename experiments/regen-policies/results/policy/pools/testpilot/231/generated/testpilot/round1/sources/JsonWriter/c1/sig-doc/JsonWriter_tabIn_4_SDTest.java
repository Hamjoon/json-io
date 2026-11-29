package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: create a JsonWriter that pretty‑prints to a StringWriter
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out, true); // true => pretty‑print mode

        // Use reflection to set the internal indentation level (tabCount) to a known value.
        // The field name in JsonWriter is "tabCount" (as used in the library source).
        Field tabCountField = JsonWriter.class.getDeclaredField("tabCount");
        tabCountField.setAccessible(true);
        tabCountField.setInt(writer, 2); // start with two tabs of indentation

        // Act: invoke the method under test
        writer.tabIn();

        // Assert: the output should contain a newline followed by one tab (since tabIn
        // reduces the indentation level by one before writing).
        String expected = "\n\t";
        assertEquals("JsonWriter.tabIn() should write a newline followed by the reduced indentation",
                expected, out.toString());

        // Also verify that the internal tabCount has been decremented.
        int currentTabCount = tabCountField.getInt(writer);
        assertEquals("Internal tabCount should be decremented by tabIn()", 1, currentTabCount);
    }
}
