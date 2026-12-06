package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a pretty‑printing JsonWriter so that tab handling is active
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out, true);

        // Helper to read the private 'tabCount' field via reflection
        Field tabCountField = JsonWriter.class.getDeclaredField("tabCount");
        tabCountField.setAccessible(true);

        // Capture the initial indentation level (tabCount)
        int initialTabCount = (int) tabCountField.get(writer);

        // Act – increase indentation, then decrease it
        writer.tabOut();                     // should increment tabCount
        int afterTabOut = (int) tabCountField.get(writer);
        assertEquals("tabOut should increase indentation",
                initialTabCount + 1, afterTabOut);

        writer.tabIn();                      // should decrement tabCount
        int afterTabIn = (int) tabCountField.get(writer);
        assertEquals("tabIn should restore original indentation",
                initialTabCount, afterTabIn);

        // Verify that calling tabIn when already at the base level does not go negative
        writer.tabIn();                      // another tabIn – should stay at zero (or initial)
        int afterExtraTabIn = (int) tabCountField.get(writer);
        assertTrue("tabCount should never be negative", afterExtraTabIn >= 0);
    }
}
