import com.cedarsoftware.util.FastReader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonReader_getReader_Test {

    /**
     * Instance used for the protected call to {@code getReader}.
     */
//     private JsonReader jsonReader;

    class CloseAwareInputStream extends InputStream {

        private final byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        private int pos = 0;

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            return pos < data.length ? data[pos++] & 0xff : -1;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /**
     * Simple InputStream that can be closed and will throw an {@link IOException}
     * if a read is attempted after it has been closed.
     */
//     class CloseAwareInputStream extends InputStream {

        private final byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        private int pos = 0;

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            return pos < data.length ? data[pos++] & 0xff : -1;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

//     class CloseAwareInputStream extends InputStream {

        private final byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        private int pos = 0;

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            return pos < data.length ? data[pos++] & 0xff : -1;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /**
     * Simple InputStream that can be closed and will throw an {@link IOException}
     * if a read is attempted after it has been closed.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use the simplest constructor – we only need a valid instance to call the protected method.
//         jsonReader = new JsonReader(new ByteArrayInputStream(new byte[0]));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // JsonReader implements Closeable – ensure the underlying resources are released.
        if (jsonReader != null) {
            jsonReader.close();
        }
    }

    private static Stream<Arguments> provideNormalEmptyAndLargeStreams() {
        // Normal InputStream ("hello")
        InputStream normal = new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8));
        // Empty InputStream
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // Large InputStream (100 000 'a' characters)
        String largeString = "a".repeat(100000);
        InputStream large = new ByteArrayInputStream(largeString.getBytes(StandardCharsets.UTF_8));
        return Stream.of(Arguments.of("Normal InputStream", normal, "hello"), Arguments.of("Empty InputStream", empty, ""), Arguments.of("Large InputStream exceeding internal buffer", large, largeString));
    }

    @Test
    void getReader_returnsFastReaderUsingUtf8AndCanReadCorrectCharacters() throws Exception {
        // GIVEN: a UTF‑8 encoded string and an InputStream wrapping its bytes
        // Japanese characters (multi‑byte in UTF‑8)
        String original = "こんにちは世界";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(utf8Bytes);
        // WHEN: the protected getReader method is invoked
        FastReader fastReader = jsonReader.getReader(input);
        // THEN: a non‑null FastReader is returned
        assertNotNull(fastReader, "FastReader should not be null");
        // AND: the FastReader correctly reads the UTF‑8 characters back
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals(original, sb.toString(), "FastReader should decode the InputStream using UTF‑8 and return the original string");
    }

    /* -------------------------------------------------------------
    Normal, empty and large streams – parameterized tests
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} => description=''{0}''")
    @MethodSource("provideNormalEmptyAndLargeStreams")
    void getReader_readsContentCorrectly(String description, InputStream input, String expected) throws Exception {
        // WHEN: invoke the protected getReader
        FastReader fastReader = jsonReader.getReader(input);
        // THEN: FastReader should not be null
        assertNotNull(fastReader, "FastReader must not be null");
        // AND: reading all characters yields the expected string
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals(expected, sb.toString(), "FastReader should return the exact content for: " + description);
    }

    /* -------------------------------------------------------------
    Multi‑byte UTF‑8 characters
    -------------------------------------------------------------
     */
    @Test
    void getReader_multiByteUtf8CharactersAreDecodedCorrectly() throws Exception {
        // GIVEN: a UTF‑8 encoded Japanese string
        String original = "こんにちは";
        InputStream input = new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FastReader fastReader = jsonReader.getReader(input);
        // THEN
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals(original, sb.toString(), "FastReader should correctly decode multi‑byte UTF‑8 characters");
    }

    /* -------------------------------------------------------------
    Null InputStream – expect NPE
    -------------------------------------------------------------
     */
    @Test
    void getReader_nullInputStreamThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> jsonReader.getReader(null), "Passing null InputStream should result in NullPointerException");
    }

    /* -------------------------------------------------------------
    InputStream that throws IOException on read
    -------------------------------------------------------------
     */
    @Test
    void getReader_propagatesIOExceptionFromUnderlyingStream() throws Exception {
        // GIVEN: an InputStream whose read() always throws IOException
        InputStream faulty = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced");
            }
        };
        FastReader fastReader = jsonReader.getReader(faulty);
        // WHEN / THEN: reading from FastReader should propagate the IOException
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "FastReader.read() must propagate IOException from underlying InputStream");
        assertEquals("forced", ex.getMessage());
    }

    /* -------------------------------------------------------------
    Closed InputStream – expect IOException on read
    -------------------------------------------------------------
     */
    @Test
    void getReader_closedInputStreamResultsInIOExceptionOnRead() throws Exception {
        // GIVEN: a custom InputStream that throws IOException after being closed
        class CloseAwareInputStream extends InputStream {

            private final byte[] data = "test".getBytes(StandardCharsets.UTF_8);

            private int pos = 0;

            private boolean closed = false;

            @Override
            public int read() throws IOException {
                if (closed) {
                    throw new IOException("Stream is closed");
                }
                return pos < data.length ? data[pos++] & 0xff : -1;
            }

            @Override
            public void close() throws IOException {
                closed = true;
                super.close();
            }
        }
        CloseAwareInputStream stream = new CloseAwareInputStream();
        // close before creating FastReader
        stream.close();
        FastReader fastReader = jsonReader.getReader(stream);
        // WHEN / THEN: any read attempt should throw IOException
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "Reading from a FastReader backed by a closed InputStream must throw IOException");
        assertEquals("Stream is closed", ex.getMessage());
    }
}