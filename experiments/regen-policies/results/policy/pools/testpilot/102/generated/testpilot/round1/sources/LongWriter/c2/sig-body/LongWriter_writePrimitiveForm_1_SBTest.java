package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LongWriter#writePrimitiveForm(Object, Writer, WriterContext)}.
 */
public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();

        // Use a deep‑stubbed WriterContext so we can stub the chained call
        WriterContext context = Mockito.mock(WriterContext.class, Mockito.RETURNS_DEEP_STUBS);
        Long value = 123L;

        // ---- Branch: write longs as strings (quoted) ----
        Mockito.when(context.getWriteOptions().isWriteLongsAsStrings()).thenReturn(true);
        writer.writePrimitiveForm(value, output, context);
        assertThat(output.toString(), is("\"123\""));

        // Reset the output for the next branch
        output.getBuffer().setLength(0);

        // ---- Branch: write longs as plain numbers ----
        Mockito.when(context.getWriteOptions().isWriteLongsAsStrings()).thenReturn(false);
        writer.writePrimitiveForm(value, output, context);
        assertThat(output.toString(), is("123"));
    }
}
