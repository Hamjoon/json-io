package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // The JsonWriter keeps its current indentation level in a private field
        // called "tabCount". Initialise it to 2 so that we can observe a decrement.
        Field tabCountField = JsonWriter.class.getDeclaredField("tabCount");
        tabCountField.setAccessible(true);
        tabCountField.setInt(writer, 2);

        // Act – invoke the method under test
        writer.tabIn();

        // Assert – the output should contain a line‑separator followed by a single tab
        // (because the original count of 2 was decremented to 1).
        String actualOutput = baos.toString(StandardCharsets.UTF_8.name());
        String expectedOutput = System.lineSeparator() + "\t";
        assertEquals("tabIn should write a newline followed by one tab character",
                expectedOutput, actualOutput);

        // Also verify that the internal indentation counter was decremented.
        int afterCount = tabCountField.getInt(writer);
        assertEquals("tabCount should be decremented by 1", 1, afterCount);
    }
}
