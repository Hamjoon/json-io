package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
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
        // Arrange: create the writer under test and a mock WriterContext.
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test.
        boolean primitiveForm = writer.hasPrimitiveForm(mockContext);

        // Assert: ByteArrayWriter should always report that it can write a primitive form
        // (a Base64‑encoded string) for a byte array, regardless of the WriterContext.
        assertTrue("ByteArrayWriter should report primitive form support", primitiveForm);
    }
}
