package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.StringWriter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.io.IOException;
import java.io.Writer;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class ByteArrayWriter_writePrimitiveForm_Test {

    /**
     * Instance under test – created once per test method.
     */
    private ByteArrayWriter writer;

    /**
     * Writer used to capture the JSON output.
     */
    private StringWriter output;

    /**
     * Context can be {@code null} for these tests because the implementation does not use it.
     */
    private WriterContext context;

    @BeforeEach
    void setupBeforeEach() {
        writer = new ByteArrayWriter();
        output = new StringWriter();
        // the current implementation ignores the context
        context = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the garbage collector in long test suites.
        writer = null;
        output = null;
        context = null;
    }

    /**
     * Supplies the valid test data taken from the JSON specification.
     */
    private static Stream<Arguments> validByteArrayProvider() {
        return Stream.of(Arguments.of("Empty byte array", new byte[] {}, "\"\""), Arguments.of("Single zero byte", new byte[] { 0 }, "\"AA==\""), Arguments.of("Typical five‑byte array", new byte[] { 1, 2, 3, 4, 5 }, "\"AQIDBAU=\""), Arguments.of("High‑bit bytes (0xFF,0xFE,0xFD)", new byte[] { (byte) 0xFF, (byte) 0xFE, (byte) 0xFD }, "\"//79\""), Arguments.of("Two‑byte array (mod 3 = 2)", new byte[] { 1, 2 }, "\"AQI=\""), Arguments.of("Three‑byte array (exact multiple of 3)", new byte[] { 1, 2, 3 }, "\"AQID\""), Arguments.of("Four‑byte array (mod 3 = 1)", new byte[] { 1, 2, 3, 4 }, "\"AQIDBA==\""), Arguments.of("Six zero bytes (two full groups)", new byte[] { 0, 0, 0, 0, 0, 0 }, "\"AAAAAAAA\""), Arguments.of("Seven zero bytes (mod 3 = 1) – non‑null context", new byte[] { 0, 0, 0, 0, 0, 0, 0 }, "\"AAAAAAA=\""));
    }

    @Test
    void writesBase64EncodedPrimitiveForm() throws Exception {
        // given
        byte[] bytes = { 1, 2, 3, 4 };
        // when
        writer.writePrimitiveForm(bytes, output, context);
        // then
        // The Base64 encoding of {1,2,3,4} is "AQIDBA==" and JsonWriter.writeBasicString
        // surrounds it with double quotes.
        assertThat(output.toString()).isEqualTo("\"AQIDBA==\"");
    }

    @Test
    void hasPrimitiveFormAlwaysTrue() {
        // The hasPrimitiveForm method is part of the JsonClassWriter contract.
        // The current implementation always returns true, regardless of context.
        assertThat(writer.hasPrimitiveForm(context)).isTrue();
    }

    @Test
    void writePrimitiveForm_nullObject_throwsNullPointerException() {
        // given
        byte[] nullBytes = null;
        // when / then
        assertThatThrownBy(() -> writer.writePrimitiveForm(nullBytes, output, context)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void writePrimitiveForm_wrongObjectType_throwsClassCastException() {
        // given a non‑byte[] object
        Object notAByteArray = "not a byte array";
        // when / then
        assertThatThrownBy(() -> writer.writePrimitiveForm(notAByteArray, output, context)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void writePrimitiveForm_writerThrowsIOException_propagatesException(@Mock Writer faultyWriter) throws IOException {
        // arrange: make the mock writer throw on any write call
        doThrow(new IOException("simulated I/O failure")).when(faultyWriter).write(anyString());
        byte[] data = { 1, 2, 3 };
        // act / assert
        assertThatThrownBy(() -> writer.writePrimitiveForm(data, faultyWriter, context)).isInstanceOf(IOException.class).hasMessageContaining("simulated I/O failure");
    }

    @Test
    void writePrimitiveForm_nullWriter_throwsNullPointerException() {
        // given a null Writer
        Writer nullWriter = null;
        byte[] data = { 1, 2, 3 };
        // when / then
        assertThatThrownBy(() -> writer.writePrimitiveForm(data, nullWriter, context)).isInstanceOf(NullPointerException.class);
    }
}
