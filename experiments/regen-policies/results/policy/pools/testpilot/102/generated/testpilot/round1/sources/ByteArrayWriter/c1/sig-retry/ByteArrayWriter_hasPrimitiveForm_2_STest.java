package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayWriter_hasPrimitiveForm_2_STest {

    @Test
    public void testHasPrimitiveForm() {
        // Context that requests primitive form
        WriterContext primitiveContext = mock(WriterContext.class);
        // The actual method name in WriterContext is isWritePrimitivesEnabled()
        when(primitiveContext.isWritePrimitivesEnabled()).thenReturn(true);

        // Context that does NOT request primitive form
        WriterContext nonPrimitiveContext = mock(WriterContext.class);
        when(nonPrimitiveContext.isWritePrimitivesEnabled()).thenReturn(false);

        ByteArrayWriter writer = new ByteArrayWriter();

        // Verify that the writer reports primitive form when the flag is true
        assertTrue("Expected primitive form when WriterContext.isWritePrimitivesEnabled() is true",
                writer.hasPrimitiveForm(primitiveContext));

        // Verify that the writer does NOT report primitive form when the flag is false
        assertFalse("Expected non‑primitive form when WriterContext.isWritePrimitivesEnabled() is false",
                writer.hasPrimitiveForm(nonPrimitiveContext));
    }
}
