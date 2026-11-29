package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.time.Period;

import static org.junit.Assert.assertEquals;

public class PeriodWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: create a Period and a writer to capture output
        Period period = Period.of(1, 2, 3); // results in "P1Y2M3D"
        Writer output = new StringWriter();
        WriterContext context = org.mockito.Mockito.mock(WriterContext.class); // context is not used

        // Act: invoke the method under test
        new PeriodWriter().writePrimitiveForm(period, output, context);

        // Assert: the JsonWriter should have written the period as a JSON string (quoted)
        String expected = "\"P1Y2M3D\"";
        assertEquals(expected, output.toString());
    }
}
