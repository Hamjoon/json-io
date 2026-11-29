package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.StringWriter;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayWriter#writePrimitiveForm(Object, java.io.Writer, WriterContext)}.
 */
public class ByteArrayWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        byte[] data = new byte[]{1, 2, 3, 4};               // known byte pattern
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class); // context is not used for primitive form

        // Act
        writer.writePrimitiveForm(data, out, ctx);

        // Assert – json‑io encodes a byte[] as a Base64 JSON string, quoted.
        // Base64 of {1,2,3,4} is "AQIDBA=="
        assertEquals("\"AQIDBA==\"", out.toString());
    }
}
