package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.time.Period;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PeriodWriter#writePrimitiveForm(Object, java.io.Writer, WriterContext)}.
 */
public class PeriodWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: a Period instance and a StringWriter to capture output
        Period period = Period.of(1, 2, 3); // yields "P1Y2M3D"
        StringWriter output = new StringWriter();

        // WriterContext is not used by PeriodWriter, but we provide a mock to satisfy the signature
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        new PeriodWriter().writePrimitiveForm(period, output, mockContext);

        // Assert: JsonWriter.writeBasicString wraps the string in double quotes
        // Period.toString() => "P1Y2M3D", so the JSON representation should be "\"P1Y2M3D\""
        assertEquals("\"P1Y2M3D\"", output.toString());
    }
}
