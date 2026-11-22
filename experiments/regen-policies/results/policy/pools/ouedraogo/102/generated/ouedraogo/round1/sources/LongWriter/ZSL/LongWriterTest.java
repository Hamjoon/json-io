package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import java.io.IOException;
import java.io.StringWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LongWriterTest {

    /**
     * Helper method to create a WriterContext mock that returns a WriteOptions mock
     * with the desired {@code writeLongsAsStrings} flag.
     */
    private WriterContext createContext(boolean writeLongsAsStrings) {
        // Mock WriteOptions
        WriteOptions writeOptions = mock(WriteOptions.class);
        when(writeOptions.isWriteLongsAsStrings()).thenReturn(writeLongsAsStrings);

        // Mock WriterContext and inject the WriteOptions mock
        WriterContext context = mock(WriterContext.class);
        when(context.getWriteOptions()).thenReturn(writeOptions);
        return context;
    }

    @Test
    public void writePrimitiveForm_WritesLongAsString_WhenOptionEnabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        Long value = 123456789L;
        StringWriter out = new StringWriter();
        WriterContext context = createContext(true); // option enabled

        // Act
        writer.writePrimitiveForm(value, out, context);

        // Assert
        String result = out.toString();
        assertThat(result, is("\"123456789\""));
    }

    @Test
    public void writePrimitiveForm_WritesLongAsNumber_WhenOptionDisabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        Long value = -987654321L;
        StringWriter out = new StringWriter();
        WriterContext context = createContext(false); // option disabled

        // Act
        writer.writePrimitiveForm(value, out, context);

        // Assert
        String result = out.toString();
        assertThat(result, is("-987654321"));
    }

    @Test
    public void writePrimitiveForm_ThrowsClassCastException_ForNonLongObject() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        String notALong = "not a long";
        StringWriter out = new StringWriter();
        WriterContext context = createContext(false); // option does not matter

        // Act & Assert
        try {
            writer.writePrimitiveForm(notALong, out, context);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Expected path – verify the message contains the offending class name
            assertThat(e.getMessage(), containsString("java.lang.String"));
        }
    }

    @Test
    public void writePrimitiveForm_HandlesZeroCorrectly_WhenOptionEnabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        Long zero = 0L;
        StringWriter out = new StringWriter();
        WriterContext context = createContext(true);

        // Act
        writer.writePrimitiveForm(zero, out, context);

        // Assert
        assertEquals("\"0\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_HandlesZeroCorrectly_WhenOptionDisabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        Long zero = 0L;
        StringWriter out = new StringWriter();
        WriterContext context = createContext(false);

        // Act
        writer.writePrimitiveForm(zero, out, context);

        // Assert
        assertEquals("0", out.toString());
    }

    @Test
    public void writePrimitiveForm_DoesNotAlterWriterState_OnException() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        String notALong = "bad";
        StringWriter out = new StringWriter();
        WriterContext context = createContext(false);

        // Act
        try {
            writer.writePrimitiveForm(notALong, out, context);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
            // Expected
        }

        // Assert – the writer should remain empty because the exception occurs
        // before any write operation.
        assertEquals("", out.toString());
    }
}
