package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import java.util.Base64;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayWriter_writePrimitiveForm_Test {

    private ByteArrayWriter byteArrayWriter;

    @Mock
    private Writer writerMock;

    @Mock
    private WriterContext contextMock;

    @BeforeEach
    void setupBeforeEach() {
        byteArrayWriter = new ByteArrayWriter();
    }

    /**
     * Supplies a stream of byte arrays for the parameterized test.
     */
    private static Stream<byte[]> byteArrayProvider() {
        return Stream.of(// typical multi‑byte array
        new byte[] { 10, 20, 30, 40 }, // empty array
        new byte[0], // single zero byte
        new byte[] { 0 }, // mixture of signed values
        new byte[] { -1, 0, 1, 127, -128 }, // edge values
        new byte[] { (byte) 0xFF, (byte) 0x00 });
    }

    @Test
    void writePrimitiveForm_encodesByteArray() throws IOException {
        // GIVEN
        byte[] input = new byte[] { 10, 20, 30, 40 };
        String expectedBase64 = Base64.getEncoder().encodeToString(input);
        // Mock static JsonWriter.writeBasicString
        try (MockedStatic<JsonWriter> jsonWriterMock = mockStatic(JsonWriter.class)) {
            // WHEN
            byteArrayWriter.writePrimitiveForm(input, writerMock, contextMock);
            // THEN
            jsonWriterMock.verify(() -> JsonWriter.writeBasicString(writerMock, expectedBase64), times(1));
        }
    }

    @Test
    void writePrimitiveForm_encodesEmptyByteArray() throws IOException {
        // GIVEN
        byte[] input = new byte[0];
        // should be ""
        String expectedBase64 = Base64.getEncoder().encodeToString(input);
        try (MockedStatic<JsonWriter> jsonWriterMock = mockStatic(JsonWriter.class)) {
            // WHEN
            byteArrayWriter.writePrimitiveForm(input, writerMock, contextMock);
            // THEN
            jsonWriterMock.verify(() -> JsonWriter.writeBasicString(writerMock, expectedBase64), times(1));
        }
    }

    @Test
    void writePrimitiveForm_propagatesIOException() throws IOException {
        // GIVEN
        byte[] input = new byte[] { 1, 2, 3 };
        try (MockedStatic<JsonWriter> jsonWriterMock = mockStatic(JsonWriter.class)) {
            jsonWriterMock.when(() -> JsonWriter.writeBasicString(any(Writer.class), anyString())).thenThrow(new IOException("forced IO error"));
            // WHEN / THEN
            IOException ex = assertThrows(IOException.class, () -> byteArrayWriter.writePrimitiveForm(input, writerMock, contextMock));
            assertEquals("forced IO error", ex.getMessage());
        }
    }

    /**
     * Parameterized test that verifies the method correctly Base64‑encodes various
     * byte arrays and forwards the result to {@code JsonWriter.writeBasicString}.
     */
    @ParameterizedTest(name = "encode byte array {0}")
    @MethodSource("byteArrayProvider")
    void writePrimitiveForm_encodesByteArrayCorrectly(byte[] input) throws IOException {
        // GIVEN
        String expectedBase64 = Base64.getEncoder().encodeToString(input);
        // Mock the static JsonWriter method
        try (MockedStatic<JsonWriter> jsonWriterMock = mockStatic(JsonWriter.class)) {
            // WHEN
            byteArrayWriter.writePrimitiveForm(input, writerMock, contextMock);
            // THEN
            jsonWriterMock.verify(() -> JsonWriter.writeBasicString(writerMock, expectedBase64), times(1));
        }
    }

    /**
     * The implementation casts the first argument to {@code byte[]}. Supplying {@code null}
     * therefore results in a {@link NullPointerException}. This test confirms that behaviour.
     */
    @Test
    void writePrimitiveForm_nullByteArray_throwsNullPointerException() {
        // GIVEN
        byte[] input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> byteArrayWriter.writePrimitiveForm(input, writerMock, contextMock));
    }

    /**
     * If the {@code Writer} argument is {@code null}, the static call will receive a null
     * reference and throw a {@link NullPointerException}. The test ensures the exception
     * is not swallowed by the method under test.
     */
    @Test
    void writePrimitiveForm_nullWriter_throwsNullPointerException() throws IOException {
        // GIVEN
        byte[] input = new byte[] { 5, 6 };
        try (MockedStatic<JsonWriter> jsonWriterMock = mockStatic(JsonWriter.class)) {
            // The static method will be called with a null writer; we let it behave normally
            // (it will throw NPE when it tries to use the writer). No need to stub.
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> byteArrayWriter.writePrimitiveForm(input, null, contextMock));
        }
    }
}
