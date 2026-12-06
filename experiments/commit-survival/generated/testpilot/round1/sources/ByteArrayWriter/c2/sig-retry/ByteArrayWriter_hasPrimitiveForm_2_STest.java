package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.util.io.WriterContext;   // corrected import
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayWriter_hasPrimitiveForm_2_STest {

    @Test
    public void testHasPrimitiveForm() {
        ByteArrayWriter byteArrayWriter = new ByteArrayWriter();

        // Case 1: WriterContext reports being the root – expect primitive form.
        WriterContext rootContext = mock(WriterContext.class);
        when(rootContext.isRoot()).thenReturn(true);
        assertTrue("Expected primitive form when context is root",
                byteArrayWriter.hasPrimitiveForm(rootContext));

        // Case 2: WriterContext reports not being the root – expect non‑primitive form.
        WriterContext nonRootContext = mock(WriterContext.class);
        when(nonRootContext.isRoot()).thenReturn(false);
        assertFalse("Expected non‑primitive form when context is not root",
                byteArrayWriter.hasPrimitiveForm(nonRootContext));
    }
}
