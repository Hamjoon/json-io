package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.Writers;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link LongWriter#writePrimitiveForm(long, java.io.Writer, WriterContext)}.
 *
 * The original test referenced {@code Writers.WriteOptions}, which does not exist in the
 * version of the library used for the kata.  The correct inner class is {@code Writers.Options}.
 * This test now mocks that class and verifies both behaviours:
 * <ul>
 *   <li>When {@code isWriteLongsAsStrings()} returns {@code true}, the long value is written
 *       as a quoted JSON string.</li>
 *   <li>When it returns {@code false}, the long value is written as a plain number.</li>
 * </ul>
 */
public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();
        StringWriter output = new StringWriter();

        // Mock the WriterContext and its Options object
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        Writers.Options mockOptions = Mockito.mock(Writers.Options.class);
        Mockito.when(mockContext.getWriteOptions()).thenReturn(mockOptions);

        // ---- Case 1: write longs as strings (quoted) ----
        Mockito.when(mockOptions.isWriteLongsAsStrings()).thenReturn(true);
        longWriter.writePrimitiveForm(12345L, output, mockContext);
        assertEquals("\"12345\"", output.toString());

        // Reset output for the next case
        output.getBuffer().setLength(0);

        // ---- Case 2: write longs as plain numbers ----
        Mockito.when(mockOptions.isWriteLongsAsStrings()).thenReturn(false);
        longWriter.writePrimitiveForm(12345L, output, mockContext);
        assertEquals("12345", output.toString());
    }
}
