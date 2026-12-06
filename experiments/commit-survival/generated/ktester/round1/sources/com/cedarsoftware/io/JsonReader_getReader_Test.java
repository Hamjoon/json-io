package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.FastReader;

@ExtendWith(MockitoExtension.class)
class JsonReader_getReader_Test {

    private JsonReaderExposer readerExposer;

    /**
     * A thin concrete subclass that exposes the protected {@code getReader} method for testing.
     */
    private static class JsonReaderExposer extends JsonReader {

        JsonReaderExposer(InputStream in, ReadOptions options) {
            super(in, options);
        }

        /**
         * Public wrapper that simply forwards to the protected implementation in the base class.
         */
        FastReader getReaderPublic(InputStream in) {
            return super.getReader(in);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The JsonReader constructor substitutes a default ReadOptions instance when the
        // supplied value is null, so we can safely pass null here.
        ReadOptions defaultOptions = null;
        // The underlying InputStream is irrelevant for the tests that call getReaderPublic directly,
        // but we must supply something to satisfy the superclass constructor.
        InputStream dummy = new ByteArrayInputStream(new byte[0]);
        readerExposer = new JsonReaderExposer(dummy, defaultOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the JsonReader is closed after each test to release any resources.
        try {
            readerExposer.close();
        } catch (Exception ignored) {
        }
    }

    @Test
    void testGetReaderReturnsFastReaderAndReadsDataCorrectly() throws Exception {
        // GIVEN
        String original = "Hello, JsonReader!";
        InputStream input = new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FastReader fastReader = readerExposer.getReaderPublic(input);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        // Read the whole content via FastReader and compare.
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals(original, sb.toString(), "Content read through FastReader must match the original");
    }

    @Test
    void testGetReaderUsesUtf8Encoding() throws Exception {
        // GIVEN
        // The character 'é' (U+00E9) encoded in UTF‑8 is 0xC3 0xA9.
        byte[] utf8Bytes = new byte[] { (byte) 0xC3, (byte) 0xA9 };
        InputStream input = new ByteArrayInputStream(utf8Bytes);
        // WHEN
        FastReader fastReader = readerExposer.getReaderPublic(input);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        // Read a single character and verify it is the expected Unicode character.
        int first = fastReader.read();
        assertEquals('é', first, "FastReader must interpret the stream using UTF‑8 encoding");
        // Ensure there is no extra data.
        assertEquals(-1, fastReader.read(), "No further characters should be present");
    }

    @Test
    void testGetReaderDecodesUtf8StringWithNonAsciiCharacter() throws Exception {
        // GIVEN: the word "café" encoded in UTF‑8.
        String expected = "café";
        InputStream input = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FastReader fastReader = readerExposer.getReaderPublic(input);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        // Read the full content.
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals(expected, sb.toString(), "FastReader must decode UTF‑8 bytes and return the exact string \"café\"");
    }

    @Test
    void testGetReaderWithNullInputStreamThrowsNullPointerException() {
        // GIVEN
        InputStream nullStream = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> readerExposer.getReaderPublic(nullStream), "Passing a null InputStream should result in a NullPointerException");
    }

    @Test
    void testGetReaderOnEmptyInputStreamReturnsEndOfStreamImmediately() throws Exception {
        // GIVEN: an empty stream.
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // WHEN
        FastReader fastReader = readerExposer.getReaderPublic(empty);
        // THEN
        assertNotNull(fastReader, "FastReader should not be null");
        assertEquals(-1, fastReader.read(), "FastReader should indicate end‑of‑stream (-1) on the first read for an empty InputStream");
    }
}
