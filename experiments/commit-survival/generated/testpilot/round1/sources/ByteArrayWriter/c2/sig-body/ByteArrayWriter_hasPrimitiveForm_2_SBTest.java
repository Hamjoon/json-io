package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayWriter_hasPrimitiveForm_2_SBTest {

    @Test
    public void testHasPrimitiveForm() {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act
        boolean result = writer.hasPrimitiveForm(mockContext);

        // Assert
        assertTrue("ByteArrayWriter#hasPrimitiveForm should always return true", result);
    }
}
