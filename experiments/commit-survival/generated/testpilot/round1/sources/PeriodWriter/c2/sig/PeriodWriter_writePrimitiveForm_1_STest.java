package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.PeriodWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Period;
import static org.junit.Assert.*;

public class PeriodWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        Period period = Period.of(1, 2, 3); // P1Y2M3D
        PeriodWriter writer = new PeriodWriter();
        Writer output = new StringWriter();
        WriterContext context = org.mockito.Mockito.mock(WriterContext.class);

        // Act
        writer.writePrimitiveForm(period, output, context);

        // Assert
        String json = output.toString();
        assertEquals("\"P1Y2M3D\"", json);
    }
}
