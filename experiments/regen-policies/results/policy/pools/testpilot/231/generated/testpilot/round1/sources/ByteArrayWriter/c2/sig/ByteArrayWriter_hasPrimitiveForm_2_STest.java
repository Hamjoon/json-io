package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayWriter#hasPrimitiveForm(WriterContext)}.
 */
public class ByteArrayWriter_hasPrimitiveForm_2_STest {

    @Test
    public void testHasPrimitiveForm() {
        ByteArrayWriter writer = new ByteArrayWriter();

        // Context that requests primitive form
        WriterContext primitiveContext = Mockito.mock(WriterContext.class);
        Mockito.when(primitiveContext.isWritePrimitives()).thenReturn(true);
        assertTrue("hasPrimitiveForm should be true when WriterContext.isWritePrimitives() is true",
                writer.hasPrimitiveForm(primitiveContext));

        // Context that does NOT request primitive form
        WriterContext nonPrimitiveContext = Mockito.mock(WriterContext.class);
        Mockito.when(nonPrimitiveContext.isWritePrimitives()).thenReturn(false);
        assertFalse("hasPrimitiveForm should be false when WriterContext.isWritePrimitives() is false",
                writer.hasPrimitiveForm(nonPrimitiveContext));
    }
}
