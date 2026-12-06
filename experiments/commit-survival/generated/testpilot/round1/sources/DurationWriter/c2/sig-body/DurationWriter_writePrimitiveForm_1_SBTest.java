package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class DurationWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: a Duration instance and a StringWriter to capture output
        Duration duration = Duration.ofSeconds(123, 456_000_000); // yields "PT123.456S"
        StringWriter output = new StringWriter();

        // WriterContext is not used by DurationWriter, so a mock is sufficient
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        new DurationWriter().writePrimitiveForm(duration, output, context);

        // Assert: JsonWriter.writeJsonUtf8String should have written a quoted JSON string
        String expected = "\"PT123.456S\"";
        assertEquals(expected, output.toString());
    }
}
