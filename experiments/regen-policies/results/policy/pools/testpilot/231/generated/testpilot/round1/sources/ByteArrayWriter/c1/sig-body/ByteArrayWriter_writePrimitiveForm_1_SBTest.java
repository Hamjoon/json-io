package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.StringWriter;
import java.util.Base64;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests the {@code writePrimitiveForm} method of {@link ByteArrayWriter}.
 */
public class ByteArrayWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: sample byte array and the expected Base64 representation
        byte[] sample = new byte[] {0, 1, 2, 3, 4, 5, (byte) 255};
        String expectedBase64 = Base64.getEncoder().encodeToString(sample);
        String expectedOutput = "\"" + expectedBase64 + "\"";

        StringWriter output = new StringWriter();
        WriterContext context = Mockito.mock(WriterContext.class);
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act: invoke the method under test
        writer.writePrimitiveForm(sample, output, context);

        // Assert: the writer should have produced a quoted Base64 string
        assertEquals(expectedOutput, output.toString());
    }
}
