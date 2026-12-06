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
        // The actual method name in WriterContext is isWritePrimitivesEnabled()
        Mockito.when(primitiveContext.isWritePrimitivesEnabled()).thenReturn(true);
        assertTrue("hasPrimitiveForm should be true when WriterContext.isWritePrimitivesEnabled() is true",
                writer.hasPrimitiveForm(primitiveContext));

        // Context that does NOT request primitive form
        WriterContext nonPrimitiveContext = Mockito.mock(WriterContext.class);
        Mockito.when(nonPrimitiveContext.isWritePrimitivesEnabled()).thenReturn(false);
        assertFalse("hasPrimitiveForm should be false when WriterContext.isWritePrimitivesEnabled() is false",
                writer.hasPrimitiveForm(nonPrimitiveContext));
    }
}
