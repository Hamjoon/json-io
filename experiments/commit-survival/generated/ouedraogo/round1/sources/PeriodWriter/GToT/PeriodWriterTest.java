package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Period;

import static org.junit.Assert.*;

public class PeriodWriterTest {

    /**
     * Helper method to create a JsonWriter that writes to a dummy OutputStream.
     * The JsonWriter also implements WriterContext, which satisfies the
     * writePrimitiveForm signature.
     */
    private WriterContext createWriterContext() {
        return new JsonWriter(new ByteArrayOutputStream());
    }

    @Test
    public void testWritePrimitiveForm_NormalPeriod() throws IOException {
        // Arrange
        Period period = Period.of(1, 2, 3); // "P1Y2M3D"
        StringWriter output = new StringWriter();
        WriterContext context = createWriterContext();
        PeriodWriter writer = new PeriodWriter();

        // Act
        writer.writePrimitiveForm(period, output, context);

        // Assert – JsonWriter.writeBasicString writes a JSON string literal,
        // i.e. the value surrounded by double‑quotes.
        assertEquals("\"P1Y2M3D\"", output.toString());
    }

    @Test
    public void testWritePrimitiveForm_ZeroPeriod() throws IOException {
        // Arrange
        Period period = Period.ZERO; // "P0D"
        StringWriter output = new StringWriter();
        WriterContext context = createWriterContext();
        PeriodWriter writer = new PeriodWriter();

        // Act
        writer.writePrimitiveForm(period, output, context);

        // Assert
        assertEquals("\"P0D\"", output.toString());
    }

    @Test
    public void testWritePrimitiveForm_NegativeValues() throws IOException {
        // Arrange
        Period period = Period.of(-1, -2, -3); // "P-1Y-2M-3D"
        StringWriter output = new StringWriter();
        WriterContext context = createWriterContext();
        PeriodWriter writer = new PeriodWriter();

        // Act
        writer.writePrimitiveForm(period, output, context);

        // Assert
        assertEquals("\"P-1Y-2M-3D\"", output.toString());
    }

    @Test
    public void testWritePrimitiveForm_NullPeriod_ThrowsNPE() {
        // Arrange
        StringWriter output = new StringWriter();
        WriterContext context = createWriterContext();
        PeriodWriter writer = new PeriodWriter();

        // Act & Assert
        try {
            writer.writePrimitiveForm(null, output, context);
            fail("Expected NullPointerException when Period argument is null");
        } catch (NullPointerException e) {
            // Expected path – d.toString() is invoked on a null reference.
        } catch (IOException e) {
            fail("IOException should not be thrown when argument is null");
        }
    }

    @Test
    public void testWritePrimitiveForm_NullWriterContext_AllowsNull() throws IOException {
        // Arrange
        Period period = Period.of(5, 0, 0);
        StringWriter output = new StringWriter();
        PeriodWriter writer = new PeriodWriter();

        // Act – context is not used by the implementation, so null is acceptable.
        writer.writePrimitiveForm(period, output, null);

        // Assert
        assertEquals("\"P5Y\"", output.toString());
    }

    @Test
    public void testWritePrimitiveForm_OutputWriterThrowsIOException() {
        // Arrange
        Period period = Period.of(0, 1, 0);
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void flush() throws IOException {
                // no‑op
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }
        };
        WriterContext context = createWriterContext();
        PeriodWriter writer = new PeriodWriter();

        // Act & Assert
        try {
            writer.writePrimitiveForm(period, failingWriter, context);
            fail("Expected IOException to be propagated from the Writer");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    @Test
    public void testExtractString_DelegatesToSuperclassImplementation() {
        // The concrete implementation of extractString is in the superclass.
        // We only verify that the method is callable and returns the same
        // string that Period.toString() would produce (wrapped as a plain string,
        // not a JSON literal).

        Period period = Period.of(2, 4, 6);
        PeriodWriter writer = new PeriodWriter();

        String extracted = writer.extractString(period);
        // The contract of PrimitiveUtf8StringWriter is to return the raw string
        // representation; we therefore expect exactly the Period's toString().
        assertEquals(period.toString(), extracted);
    }
}
