package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a pretty‑printing JsonWriter so that tab handling is active
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out, true);

        // Capture the initial indentation level (tabCount)
        int initialTabCount = (int) Accessor.getFieldValue(writer, "tabCount");

        // Act – increase indentation, then decrease it
        writer.tabOut();                     // should increment tabCount
        int afterTabOut = (int) Accessor.getFieldValue(writer, "tabCount");
        assertEquals("tabOut should increase indentation", initialTabCount + 1, afterTabOut);

        writer.tabIn();                      // should decrement tabCount
        int afterTabIn = (int) Accessor.getFieldValue(writer, "tabCount");
        assertEquals("tabIn should restore original indentation", initialTabCount, afterTabIn);

        // Verify that calling tabIn when already at the base level does not go negative
        writer.tabIn();                      // another tabIn – should stay at zero (or initial)
        int afterExtraTabIn = (int) Accessor.getFieldValue(writer, "tabCount");
        assertTrue("tabCount should never be negative", afterExtraTabIn >= 0);
    }
}
