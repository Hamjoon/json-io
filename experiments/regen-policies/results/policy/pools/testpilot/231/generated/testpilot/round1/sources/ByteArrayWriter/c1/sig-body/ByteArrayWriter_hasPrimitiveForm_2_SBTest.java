package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayWriter#hasPrimitiveForm(WriterContext)}.
 */
public class ByteArrayWriter_hasPrimitiveForm_2_SBTest {

    @Test
    public void testHasPrimitiveForm() {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act & Assert
        // The method is defined to always return true, regardless of the context.
        assertTrue("hasPrimitiveForm should return true for a mocked context", writer.hasPrimitiveForm(mockContext));

        // Also verify that a null context does not affect the result.
        assertTrue("hasPrimitiveForm should return true for a null context", writer.hasPrimitiveForm(null));
    }
}
