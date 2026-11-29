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

        // Act: invoke the method.
        boolean result = writer.hasPrimitiveForm(mockContext);

        // Assert: ByteArrayWriter should report that it has a primitive JSON form
        // (i.e., it can be written as a JSON string rather than an object).
        assertTrue("ByteArrayWriter should have a primitive form for any WriterContext", result);
    }
}
