package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();

        // Mock WriterContext and provide a non‑null WriteOptions instance.
        WriterContext context = Mockito.mock(WriterContext.class);
        WriteOptions writeOptions = new WriteOptions();               // default options: writeLongsAsStrings = false
        Mockito.when(context.getWriteOptions()).thenReturn(writeOptions);

        // Act – write a Long value
        Long longValue = 9_876_543_210L;
        writer.writePrimitiveForm(longValue, output, context);

        // Assert – the writer should output the plain numeric string (no quotes, no type suffix)
        assertEquals("9876543210", output.toString());

        // Act – write a primitive long (autoboxed) value
        output.getBuffer().setLength(0); // clear the buffer
        long primitiveLong = -1_234_567_890L;
        writer.writePrimitiveForm(primitiveLong, output, context);

        // Assert – the same plain numeric string representation is produced
        assertEquals("-1234567890", output.toString());
    }
}
