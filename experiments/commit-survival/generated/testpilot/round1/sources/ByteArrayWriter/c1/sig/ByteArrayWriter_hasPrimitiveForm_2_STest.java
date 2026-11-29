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
        // Arrange: create the writer and a mock WriterContext (the method does not depend on its state)
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test with a non‑null context
        boolean resultWithContext = writer.hasPrimitiveForm(mockContext);

        // Act: invoke the method under test with a null context (the implementation should tolerate null)
        boolean resultWithNull = writer.hasPrimitiveForm(null);

        // Assert: the method must always report that a primitive form is available
        assertTrue("hasPrimitiveForm should return true for a non‑null context", resultWithContext);
        assertTrue("hasPrimitiveForm should return true for a null context", resultWithNull);
    }
}
