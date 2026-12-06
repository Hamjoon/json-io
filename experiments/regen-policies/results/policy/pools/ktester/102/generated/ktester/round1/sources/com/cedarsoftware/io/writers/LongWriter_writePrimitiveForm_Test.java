package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.Writer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LongWriter_writePrimitiveForm_Test {

    private LongWriter longWriter;

    @BeforeEach
    void setupBeforeEach() {
        longWriter = new LongWriter();
    }

    private static Stream<Arguments> provideWriteLongsAsStringsTrue() {
        return Stream.of(Arguments.of(123L, "\"123\"", "Positive long should be quoted"), Arguments.of(Long.MIN_VALUE, "\"-9223372036854775808\"", "Edge case: smallest long value must be quoted"));
    }

    private static Stream<Arguments> provideWriteLongsAsStringsFalse() {
        return Stream.of(Arguments.of(0L, "0", "Zero long without quotes"), Arguments.of(-42L, "-42", "Negative long without quotes"), Arguments.of(Long.MAX_VALUE, "9223372036854775807", "Maximum long without quotes"), Arguments.of(Integer.valueOf(123), "123", "Integer is accepted – toString() is used"), Arguments.of("string value", "string value", "Plain String is written as‑is"));
    }

    /* --------------------------------------------------------------
     *  Helper to create a mocked WriterContext with configurable option
     * -------------------------------------------------------------- */
    private static WriterContext mockContext(boolean writeLongsAsStrings) {
        WriterContext context = mock(WriterContext.class);
        WriteOptions options = mock(WriteOptions.class);
        when(context.getWriteOptions()).thenReturn(options);
        when(options.isWriteLongsAsStrings()).thenReturn(writeLongsAsStrings);
        return context;
    }

    @Test
    void writePrimitiveForm_WritesLongAsString_WhenOptionEnabled() throws IOException {
        // given
        Long value = 123L;
        WriterContext context = mock(WriterContext.class);
        WriteOptions options = mock(WriteOptions.class);
        when(context.getWriteOptions()).thenReturn(options);
        when(options.isWriteLongsAsStrings()).thenReturn(true);
        StringWriter writer = new StringWriter();
        // when
        longWriter.writePrimitiveForm(value, writer, context);
        // then
        assertEquals("\"123\"", writer.toString(), "When writeLongsAsStrings is true, the long should be written as a quoted string");
    }

    @Test
    void writePrimitiveForm_WritesLongAsNumber_WhenOptionDisabled() throws IOException {
        // given
        Long value = 456L;
        WriterContext context = mock(WriterContext.class);
        WriteOptions options = mock(WriteOptions.class);
        when(context.getWriteOptions()).thenReturn(options);
        when(options.isWriteLongsAsStrings()).thenReturn(false);
        StringWriter writer = new StringWriter();
        // when
        longWriter.writePrimitiveForm(value, writer, context);
        // then
        assertEquals("456", writer.toString(), "When writeLongsAsStrings is false, the long should be written as a plain number");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – casting / null handling
     * -------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_ThrowsClassCastException_WhenOptionTrueAndNonLong() {
        // given
        WriterContext context = mockContext(true);
        StringWriter writer = new StringWriter();
        Integer badInput = Integer.valueOf(123);
        // when / then
        assertThrows(ClassCastException.class, () -> longWriter.writePrimitiveForm(badInput, writer, context), "Casting a non‑Long to primitive long should raise ClassCastException");
    }

    @Test
    void writePrimitiveForm_ThrowsNullPointerException_WhenOptionTrueAndNullObject() {
        // given
        WriterContext context = mockContext(true);
        StringWriter writer = new StringWriter();
        // when / then
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(null, writer, context), "Null object with writeLongsAsStrings=true triggers NPE during unboxing");
    }

    @Test
    void writePrimitiveForm_ThrowsNullPointerException_WhenOptionFalseAndNullObject() {
        // given
        WriterContext context = mockContext(false);
        StringWriter writer = new StringWriter();
        // when / then
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(null, writer, context), "Null object with writeLongsAsStrings=false triggers NPE on toString()");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – null arguments / I/O errors
     * -------------------------------------------------------------- */
    @Test
    void writePrimitiveForm_PropagatesIOException_FromWriter() throws IOException {
        // given
        WriterContext context = mockContext(false);
        Writer throwingWriter = mock(Writer.class);
        doThrow(new IOException("forced")).when(throwingWriter).write(anyString());
        // when / then
        assertThrows(IOException.class, () -> longWriter.writePrimitiveForm(123L, throwingWriter, context), "IOException from the underlying Writer must be propagated");
    }

    @Test
    void writePrimitiveForm_ThrowsNullPointerException_WhenContextIsNull() {
        // given
        StringWriter writer = new StringWriter();
        // when / then
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, writer, null), "Null WriterContext should cause NPE when accessed");
    }

    @Test
    void writePrimitiveForm_ThrowsNullPointerException_WhenWriterIsNull() {
        // given
        WriterContext context = mockContext(false);
        // when / then
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, null, context), "Null Writer should cause NPE when write() is invoked");
    }

    @Test
    void writePrimitiveForm_ThrowsNullPointerException_WhenWriteOptionsIsNull() {
        // given
        WriterContext context = mock(WriterContext.class);
        // simulate missing options
        when(context.getWriteOptions()).thenReturn(null);
        StringWriter writer = new StringWriter();
        // when / then
        assertThrows(NullPointerException.class, () -> longWriter.writePrimitiveForm(123L, writer, context), "Null WriteOptions should cause NPE when isWriteLongsAsStrings() is called");
    }
}
