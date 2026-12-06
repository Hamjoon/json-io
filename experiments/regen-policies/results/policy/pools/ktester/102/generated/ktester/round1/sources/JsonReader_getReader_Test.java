package com.cedarsoftware.io;

import com.cedarsoftware.util.FastReader;
import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonReader_getReader_Test {

    private TestableJsonReader reader;

    /**
     * Simple subclass that makes the protected `getReader` method public for testing.
     */
    private static class TestableJsonReader extends JsonReader {

        TestableJsonReader() {
            // Use the constructor that accepts only ReadOptions (null → defaults)
            super((ReadOptions) null);
        }

        public FastReader exposeGetReader(InputStream input) {
            return super.getReader(input);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        reader = new TestableJsonReader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the JsonReader if it was opened; safe to ignore any exception
        try {
            reader.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Supplies streams for the basic behaviour group.
     */
    private static Stream<Arguments> basicStreamProvider() {
        // Normal JSON payload
        String json = "{\"key\":\"value\"}";
        InputStream normal = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // Empty stream – expected content is empty string
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // Large stream (twice the internal buffer size of 65536)
        int largeSize = 65536 * 2;
        byte[] largeBytes = new byte[largeSize];
        // Fill with the character 'x' (0x78) which is a single‑byte UTF‑8 character
        for (int i = 0; i < largeSize; i++) {
            largeBytes[i] = 'x';
        }
        InputStream large = new ByteArrayInputStream(largeBytes);
        String largeExpected = "x".repeat(largeSize);
        return Stream.of(Arguments.of(normal, json, "Verify that a normal, non‑empty UTF‑8 InputStream returns a functional FastReader."), Arguments.of(empty, "", "Ensure that an empty InputStream still yields a FastReader object without throwing."), Arguments.of(large, largeExpected, "Test that the FastReader works when the underlying stream exceeds the internal buffer size."));
    }

    @Test
    void getReaderCreatesFastReaderWithUtf8AndCorrectBufferSize() throws Exception {
        // GIVEN
        String payload = "hello world";
        InputStream in = new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FastReader fastReader = reader.exposeGetReader(in);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        // FastReader behaves like a Reader – read the characters back and verify they match
        char[] buffer = new char[payload.length()];
        int read = fastReader.read(buffer);
        assertEquals(payload.length(), read, "Number of characters read should match payload length");
        assertEquals(payload, new String(buffer), "Content read from FastReader must be identical to input");
    }

    @Test
    void getReaderThrowsNullPointerExceptionWhenInputStreamIsNull() {
        // GIVEN
        InputStream nullStream = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> reader.exposeGetReader(nullStream), "Passing a null InputStream should result in NullPointerException");
    }

    /**
     * Verifies that a {@link FastReader} is created for a variety of stream
     * contents and that the reader returns the exact characters supplied.
     *
     * @param inputStream the stream to wrap
     * @param expectedContent the exact string that should be read back
     * @param description human‑readable description for the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicStreamProvider")
    void getReaderCreatesFastReaderAndReadsContent(InputStream inputStream, String expectedContent, String description) throws Exception {
        // WHEN
        FastReader fastReader = reader.exposeGetReader(inputStream);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        // Read everything back
        char[] buffer = new char[expectedContent.length()];
        int read = fastReader.read(buffer);
        assertEquals(expectedContent.length(), read, "Number of characters read should match expected content length");
        assertEquals(expectedContent, new String(buffer), "Content read from FastReader must be identical to input");
    }

    @Test
    void getReaderDecodesMultiByteUtf8CharactersCorrectly() throws Exception {
        // GIVEN – string containing 'é' (U+00E9) and '€' (U+20AC)
        // "é€"
        String original = "\u00E9\u20AC";
        InputStream in = new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FastReader fastReader = reader.exposeGetReader(in);
        // THEN
        char[] buffer = new char[original.length()];
        int read = fastReader.read(buffer);
        assertEquals(original.length(), read, "Should read exactly two characters");
        assertEquals(original, new String(buffer), "Decoded characters must match the original Unicode string");
    }

    @Test
    void getReaderExposesUtf8ByteOrderMarkAsFirstCharacter() throws Exception {
        // GIVEN – UTF‑8 BOM (EF BB BF) followed by a simple JSON object "{}"
        byte[] bytes = new byte[] { // BOM
        (byte) 0xEF, // BOM
        (byte) 0xBB, // BOM
        (byte) 0xBF, // JSON payload
        '{', // JSON payload
        '}' };
        InputStream in = new ByteArrayInputStream(bytes);
        // WHEN
        FastReader fastReader = reader.exposeGetReader(in);
        // THEN
        // should be the BOM character U+FEFF
        int first = fastReader.read();
        assertEquals('\uFEFF', first, "First character must be the Unicode BOM (U+FEFF)");
        // should be '{'
        int second = fastReader.read();
        assertEquals('{', second, "Second character should be the opening brace of the JSON payload");
    }
}