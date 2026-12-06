package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LongWriter_writePrimitiveForm_Test {

    private LongWriter longWriter;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private WriterContext // deep stub to allow chaining getWriteOptions().isWriteLongsAsStrings()
    mockContext;

    /* --------------------------------------------------------------
     *  Helper class for parameterised numeric tests
     * -------------------------------------------------------------- */
    private static final class NumericTestCase {

        // can be primitive long autoboxed, or Long wrapper
        final Object value;

        final boolean writeAsString;

        final String expectedOutput;

        NumericTestCase(Object value, boolean writeAsString, String expectedOutput) {
            this.value = value;
            this.writeAsString = writeAsString;
            this.expectedOutput = expectedOutput;
        }

        @Override
        public String toString() {
            return "value=" + value + ", writeAsString=" + writeAsString + ", expected=" + expectedOutput;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        longWriter = new LongWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock between tests to avoid cross‑test interference.
        reset(mockContext);
    }

    /* --------------------------------------------------------------
     *  Parameterised numeric tests (covers many of the JSON cases)
     * -------------------------------------------------------------- */
    private static Stream<NumericTestCase> numericCases() {
        return Stream.of(// writeLongsAsStrings = true
        new NumericTestCase(123L, true, "\"123\""), new NumericTestCase(0L, true, "\"0\""), new NumericTestCase(Long.MIN_VALUE, true, "\"-9223372036854775808\""), // writeLongsAsStrings = false
        new NumericTestCase(-456L, false, "-456"), new NumericTestCase(Long.MAX_VALUE, false, "9223372036854775807"), // wrapper object
        new NumericTestCase(Long.valueOf(789L), false, "789"));
    }

    @Test
    void writePrimitiveForm_writesLongAsStringWhenOptionEnabled() throws IOException {
        // given
        long value = 42L;
        Writer output = new StringWriter();
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(true);
        // when
        longWriter.writePrimitiveForm(value, output, mockContext);
        // then
        assertEquals("\"42\"", output.toString(), "When writeLongsAsStrings is true the long should be quoted.");
    }

    @Test
    void writePrimitiveForm_writesLongAsNumberWhenOptionDisabled() throws IOException {
        // given
        long value = 42L;
        Writer output = new StringWriter();
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(false);
        // when
        longWriter.writePrimitiveForm(value, output, mockContext);
        // then
        assertEquals("42", output.toString(), "When writeLongsAsStrings is false the long should be written without quotes.");
    }

    @ParameterizedTest(name = "[{index}] value={0}, asString={1}")
    @MethodSource("numericCases")
    void writePrimitiveForm_numericScenarios(NumericTestCase tc) throws IOException {
        // given
        Writer output = new StringWriter();
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(tc.writeAsString);
        // when
        longWriter.writePrimitiveForm(tc.value, output, mockContext);
        // then
        assertEquals(tc.expectedOutput, output.toString(), () -> "Unexpected output for value=" + tc.value + " with writeLongsAsStrings=" + tc.writeAsString);
    }

    @Test
    void writePrimitiveForm_nullObject_throwsNullPointerException() {
        Writer output = new StringWriter();
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(true);
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(null, output, mockContext), "Passing a null object should result in NPE when casting to long.");
    }

    @Test
    void writePrimitiveForm_nonLongObject_throwsClassCastException() {
        Writer output = new StringWriter();
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(false);
        assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm("not a long", output, mockContext), "Supplying a non‑Long object must cause a ClassCastException.");
    }

    @Test
    void writePrimitiveForm_writerThrowsIOException_propagatesException() throws IOException {
        // a Writer that always throws IOException on write()
        Writer faultyWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("boom");
            }

            @Override
            public void flush() throws IOException {
            }

            @Override
            public void close() throws IOException {
            }
        };
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(false);
        IOException ex = assertThrows(IOException.class, () -> longWriter.writePrimitiveForm(123L, faultyWriter, mockContext), "IOException from the Writer must be propagated.");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void writePrimitiveForm_nullWriteOptions_throwsNullPointerException() {
        Writer output = new StringWriter();
        // mock getWriteOptions() to return null
        when(mockContext.getWriteOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, output, mockContext), "When WriteOptions is null a NPE should be thrown while accessing isWriteLongsAsStrings().");
    }

    @Test
    void writePrimitiveForm_nullWriterContext_throwsNullPointerException() {
        Writer output = new StringWriter();
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, output, null), "Passing a null WriterContext must cause NPE when invoking getWriteOptions().");
    }

    @Test
    void writePrimitiveForm_nullWriter_throwsNullPointerException() {
        when(mockContext.getWriteOptions().isWriteLongsAsStrings()).thenReturn(false);
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, null, mockContext), "Passing a null Writer must cause NPE when write() is invoked.");
    }
}
