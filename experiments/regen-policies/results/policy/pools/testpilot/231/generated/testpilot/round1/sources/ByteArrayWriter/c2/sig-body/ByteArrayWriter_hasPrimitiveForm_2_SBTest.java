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
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act
        boolean hasPrimitive = writer.hasPrimitiveForm(context);

        // Assert
        assertTrue("ByteArrayWriter should report having a primitive form", hasPrimitive);
    }
}
