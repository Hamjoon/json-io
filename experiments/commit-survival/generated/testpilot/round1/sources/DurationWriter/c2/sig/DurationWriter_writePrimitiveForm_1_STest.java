package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.DurationWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class DurationWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: a Duration instance and a StringWriter to capture output
        Duration duration = Duration.ofSeconds(123, 456_000_000); // PT123.456S
        StringWriter output = new StringWriter();

        // WriterContext is not used by DurationWriter, so we can safely mock it
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        new DurationWriter().writePrimitiveForm(duration, output, context);

        // Assert: the writer should emit the Duration as a quoted ISO‑8601 string
        String expected = "\"" + duration.toString() + "\"";
        assertEquals(expected, output.toString());
    }
}
