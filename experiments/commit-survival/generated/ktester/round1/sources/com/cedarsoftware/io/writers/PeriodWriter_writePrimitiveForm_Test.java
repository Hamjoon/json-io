package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import java.io.IOException;
import java.io.StringWriter;
import java.time.Period;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonWriter;
import java.io.Writer;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PeriodWriter_writePrimitiveForm_Test {

    private PeriodWriter periodWriter;

    @Mock
    private WriterContext // No behavior needed for this test
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        periodWriter = new PeriodWriter();
    }

    private static Stream<Arguments> provideNormalAndBoundaryPeriods() {
        return Stream.of(// Normal operation
        Arguments.of(Period.of(1, 2, 3), "\"P1Y2M3D\""), Arguments.of(Period.ZERO, "\"P0D\""), Arguments.of(Period.of(-1, -2, -3), "\"P-1Y-2M-3D\""), // Boundary values
        Arguments.of(Period.ofYears(Integer.MAX_VALUE), "\"P2147483647Y\""), Arguments.of(Period.ofMonths(-12), "\"P-12M\""), Arguments.of(Period.ofDays(0), "\"P0D\""), // Mixed zero components
        Arguments.of(Period.of(0, 5, 0), "\"P5M\""), Arguments.of(Period.of(-2, 0, 7), "\"P-2Y7D\""));
    }

    @Test
    void writePrimitiveForm_writesStandardPeriod() throws IOException {
        // GIVEN
        // "P1Y2M3D"
        Period period = Period.of(1, 2, 3);
        StringWriter output = new StringWriter();
        // WHEN
        periodWriter.writePrimitiveForm(period, output, mockContext);
        // THEN
        // JsonWriter.writeBasicString surrounds the value with double quotes
        assertEquals("\"P1Y2M3D\"", output.toString());
    }

    @Test
    void writePrimitiveForm_writesZeroPeriod() throws IOException {
        // GIVEN
        // "P0D"
        Period period = Period.ZERO;
        StringWriter output = new StringWriter();
        // WHEN
        periodWriter.writePrimitiveForm(period, output, mockContext);
        // THEN
        assertEquals("\"P0D\"", output.toString());
    }

    @Test
    void writePrimitiveForm_writesNegativePeriod() throws IOException {
        // GIVEN
        // "P-1Y-2M-3D"
        Period period = Period.of(-1, -2, -3);
        StringWriter output = new StringWriter();
        // WHEN
        periodWriter.writePrimitiveForm(period, output, mockContext);
        // THEN
        assertEquals("\"P-1Y-2M-3D\"", output.toString());
    }

    @Test
    void writePrimitiveForm_throwsWhenWriterIsNull() {
        // GIVEN
        Period period = Period.ofDays(5);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> periodWriter.writePrimitiveForm(period, null, mockContext));
    }

    @Test
    void writePrimitiveForm_throwsWhenObjectIsNotPeriod() {
        // GIVEN
        String notAPeriod = "not a period";
        StringWriter output = new StringWriter();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> periodWriter.writePrimitiveForm(notAPeriod, output, mockContext));
    }

    /* -------------------------------------------------------------
     *  Normal operation – parameterised tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ period={0}, expected={1}")
    @MethodSource("provideNormalAndBoundaryPeriods")
    void writePrimitiveForm_writesExpectedString(Period period, String expectedJson) throws IOException {
        // GIVEN
        StringWriter output = new StringWriter();
        // WHEN
        periodWriter.writePrimitiveForm(period, output, mockContext);
        // THEN
        assertEquals(expectedJson, output.toString(), () -> "Period " + period + " should be written as " + expectedJson);
    }

    @Test
    void writePrimitiveForm_throwsWhenObjectIsNull() {
        // GIVEN
        StringWriter output = new StringWriter();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> periodWriter.writePrimitiveForm(null, output, mockContext));
    }

    /* -------------------------------------------------------------
     *  IOException propagation
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_propagatesIOExceptionFromWriter() {
        // GIVEN
        Period period = Period.ofDays(5);
        Writer failingWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("simulated write failure");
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
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> periodWriter.writePrimitiveForm(period, failingWriter, mockContext));
        assertEquals("simulated write failure", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Unchecked exception propagation
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_propagatesUncheckedExceptionFromWriter() {
        // GIVEN
        Period period = Period.ofDays(1);
        Writer illegalStateWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) {
                throw new IllegalStateException("illegal state during write");
            }

            @Override
            public void flush() {
                // no‑op
            }

            @Override
            public void close() {
                // no‑op
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> periodWriter.writePrimitiveForm(period, illegalStateWriter, mockContext));
        assertEquals("illegal state during write", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Non‑null WriterContext is ignored – sanity check
     * ------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_ignoresNonNullWriterContext() throws IOException {
        // GIVEN
        // "P3M4D"
        Period period = Period.of(0, 3, 4);
        StringWriter output = new StringWriter();
        // Use the mocked (non‑null) WriterContext – its internal state is irrelevant for this test
        WriterContext realContext = mockContext;
        // WHEN
        periodWriter.writePrimitiveForm(period, output, realContext);
        // THEN
        assertEquals("\"P3M4D\"", output.toString(), "WriterContext should not influence the written value");
    }
}
