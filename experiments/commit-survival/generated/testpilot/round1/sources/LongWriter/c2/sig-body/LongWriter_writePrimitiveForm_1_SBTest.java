package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        LongWriter writer = new LongWriter();

        // ---- Test when longs are written as JSON strings ----
        WriterContext ctxString = Mockito.mock(WriterContext.class);
        WriteOptions optsString = Mockito.mock(WriteOptions.class);
        Mockito.when(ctxString.getWriteOptions()).thenReturn(optsString);
        Mockito.when(optsString.isWriteLongsAsStrings()).thenReturn(true);

        StringWriter outString = new StringWriter();
        writer.writePrimitiveForm(123L, outString, ctxString);
        assertEquals("\"123\"", outString.toString());

        // ---- Test when longs are written as plain numbers ----
        WriterContext ctxNumber = Mockito.mock(WriterContext.class);
        WriteOptions optsNumber = Mockito.mock(WriteOptions.class);
        Mockito.when(ctxNumber.getWriteOptions()).thenReturn(optsNumber);
        Mockito.when(optsNumber.isWriteLongsAsStrings()).thenReturn(false);

        StringWriter outNumber = new StringWriter();
        writer.writePrimitiveForm(456L, outNumber, ctxNumber);
        assertEquals("456", outNumber.toString());
    }
}
