package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        Long value = 12345L;

        // ---- Case 1: write longs as strings (quoted) ----
        WriteOptions optionsAsString = mock(WriteOptions.class);
        when(optionsAsString.isWriteLongsAsStrings()).thenReturn(true);
        WriterContext contextAsString = mock(WriterContext.class);
        when(contextAsString.getWriteOptions()).thenReturn(optionsAsString);
        Writer outputAsString = new StringWriter();

        // Act
        writer.writePrimitiveForm(value, outputAsString, contextAsString);

        // Assert
        assertThat(outputAsString.toString(), is("\"12345\""));

        // ---- Case 2: write longs as numbers (unquoted) ----
        WriteOptions optionsAsNumber = mock(WriteOptions.class);
        when(optionsAsNumber.isWriteLongsAsStrings()).thenReturn(false);
        WriterContext contextAsNumber = mock(WriterContext.class);
        when(contextAsNumber.getWriteOptions()).thenReturn(optionsAsNumber);
        Writer outputAsNumber = new StringWriter();

        // Act
        writer.writePrimitiveForm(value, outputAsNumber, contextAsNumber);

        // Assert
        assertThat(outputAsNumber.toString(), is("12345"));
    }
}
