package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayWriter#hasPrimitiveForm(WriterContext)}.
 */
public class ByteArrayWriter_hasPrimitiveForm_2_SBTest {

    @Test
    public void testHasPrimitiveForm() {
        // Arrange: create a ByteArrayWriter and a mock WriterContext
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        boolean result = writer.hasPrimitiveForm(mockContext);

        // Assert: the method should always return true regardless of the context
        assertThat("ByteArrayWriter.hasPrimitiveForm should return true", result, is(true));
    }
}
