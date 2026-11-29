package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.StringWriter;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: create a Duration and a StringWriter to capture output
        Duration duration = Duration.ofSeconds(123, 456_789_000); // yields "PT2M3.456789S"
        StringWriter writer = new StringWriter();
        WriterContext context = null; // not used by DurationWriter

        // Act: invoke the method under test
        new DurationWriter().writePrimitiveForm(duration, writer, context);

        // Assert: the writer should contain a JSON string literal of the Duration's toString()
        String expected = "\"PT2M3.456789S\"";
        assertEquals("The JSON output should be the quoted Duration string", expected, writer.toString());
    }
}
