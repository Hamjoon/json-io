package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();

        // Mock WriterContext and its WriteOptions to avoid NPE
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockContext.getWriteOptions()).thenReturn(mockOptions);
        // By default we do NOT want to write longs as strings
        Mockito.when(mockOptions.isWriteLongsAsStrings()).thenReturn(false);

        // Positive long value
        Writer positiveOut = new StringWriter();
        Long positiveValue = 123456789L;

        // Act
        longWriter.writePrimitiveForm(positiveValue, positiveOut, mockContext);

        // Assert
        assertEquals("123456789", positiveOut.toString());

        // Negative long value
        Writer negativeOut = new StringWriter();
        Long negativeValue = -987654321L;

        // Act
        longWriter.writePrimitiveForm(negativeValue, negativeOut, mockContext);

        // Assert
        assertEquals("-987654321", negativeOut.toString());
    }
}
