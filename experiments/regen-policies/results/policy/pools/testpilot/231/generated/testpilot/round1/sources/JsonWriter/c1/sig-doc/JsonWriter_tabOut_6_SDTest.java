package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a writer that writes to a StringWriter so we can inspect the output
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        // Act: increase indentation once (tabIn writes a newline + a tab),
        // then decrease it (tabOut should write a newline with no tabs)
        writer.tabIn();   // tabCount becomes 1, output: "\n\t"
        writer.tabOut();  // tabCount returns to 0, output: "\n"

        // Assert: the combined output must be a newline, a tab, then another newline
        String expected = System.lineSeparator() + "\t" + System.lineSeparator();
        assertEquals("JsonWriter.tabOut should correctly outdent and emit a newline with the proper indentation",
                     expected, sw.toString());
    }
}
