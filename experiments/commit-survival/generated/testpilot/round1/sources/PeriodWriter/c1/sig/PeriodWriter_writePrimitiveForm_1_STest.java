package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.PeriodWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.StringWriter;
import java.time.Period;
import java.io.IOException;

public class PeriodWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange: create a Period instance and a StringWriter to capture output
        Period period = Period.of(1, 2, 3); // corresponds to "P1Y2M3D"
        StringWriter output = new StringWriter();
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        new PeriodWriter().writePrimitiveForm(period, output, context);

        // Assert: the writer should contain the quoted ISO‑8601 period string
        assertEquals("\"P1Y2M3D\"", output.toString());
    }
}
