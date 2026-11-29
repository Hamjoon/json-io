package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange – writer and output buffer
        LongWriter longWriter = new LongWriter();
        Writer output = new StringWriter();

        // ---- Scenario 1: writeLongsAsStrings = true ----
        WriteOptions writeOptionsTrue = mock(WriteOptions.class);
        when(writeOptionsTrue.isWriteLongsAsStrings()).thenReturn(true);
        WriterContext contextTrue = mock(WriterContext.class);
        when(contextTrue.getWriteOptions()).thenReturn(writeOptionsTrue);

        // Act
        longWriter.writePrimitiveForm(Long.valueOf(12345L), output, contextTrue);

        // Assert
        assertEquals("\"12345\"", output.toString());

        // ---- Scenario 2: writeLongsAsStrings = false ----
        // Reset the output buffer
        output = new StringWriter();

        WriteOptions writeOptionsFalse = mock(WriteOptions.class);
        when(writeOptionsFalse.isWriteLongsAsStrings()).thenReturn(false);
        WriterContext contextFalse = mock(WriterContext.class);
        when(contextFalse.getWriteOptions()).thenReturn(writeOptionsFalse);

        // Act
        longWriter.writePrimitiveForm(Long.valueOf(-9876L), output, contextFalse);

        // Assert
        assertEquals("-9876", output.toString());
    }
}
