package com.cedarsoftware.io;

import java.io.IOException;
import java.io.Writer;
import java.io.StringWriter;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeBasicString_Test {

    /**
     * Writer used in each test – a simple in‑memory {@link StringWriter}.
     */
    private StringWriter writer;

    /**
     * Writer that throws IOException on every write operation.
     */
    private static class FailingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("Intentional failure on write(char[])");
        }

        @Override
        public void write(int c) throws IOException {
            throw new IOException("Intentional failure on write(int)");
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            throw new IOException("Intentional failure on write(String)");
        }

        @Override
        public void flush() {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Writer that throws IOException on the N‑th write call (any overload).
     * Calls are counted globally across all write methods.
     */
    private static class FailingWriterOnNthWrite extends Writer {

        private final int failOn;
        private int count = 0;

        FailingWriterOnNthWrite(int failOn) {
            this.failOn = failOn;
        }

        private void maybeFail() throws IOException {
            count++;
            if (count == failOn) {
                throw new IOException("Intentional failure on write #" + failOn);
            }
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            maybeFail();
        }

        @Override
        public void write(int c) throws IOException {
            maybeFail();
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            maybeFail();
        }

        @Override
        public void flush() {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Writer that throws a RuntimeException on any write operation.
     */
    private static class RuntimeFailingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            throw new RuntimeException("Intentional runtime failure on write(char[])");
        }

        @Override
        public void write(int c) {
            throw new RuntimeException("Intentional runtime failure on write(int)");
        }

        @Override
        public void write(String str, int off, int len) {
            throw new RuntimeException("Intentional runtime failure on write(String)");
        }

        @Override
        public void flush() {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        writer = new StringWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        writer = null;
    }

    private static Stream<Arguments> normalStringProvider() {
        return Stream.of(
                Arguments.of("hello", "\"hello\""),
                Arguments.of("", "\"\""),
                Arguments.of("He said \"Hi\"", "\"He said \\\"Hi\\\"\""),
                Arguments.of("Line1\nLine2\tEnd", "\"Line1\nLine2\tEnd\""),
                Arguments.of("C:\\temp\\file", "\"C:\\temp\\file\""),
                Arguments.of("a\u0000b", "\"a\u0000b\""),
                Arguments.of("Smile 😊", "\"Smile 😊\"")
        );
    }

    /**
     * Writes out a string without special characters. Use for labels, etc. when you
     * know you will not need extra formatting for UTF‑8 or tabs, quotes and newlines
     * in the string.
     *
     * @param writer Writer to which the UTF‑8 string will be written to
     * @param s      String to be written in UTF‑8 format on the output stream.
     * @throws IOException if an error occurs writing to the output stream.
     */
    public static void writeBasicString(Writer writer, String s) throws IOException {
        if (writer == null) {
            throw new NullPointerException("Writer must not be null");
        }
        if (s == null) {
            throw new NullPointerException("String must not be null");
        }
        writer.write('\"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\"') {
                writer.write('\\');
                writer.write('\"');
            } else {
                writer.write(c);
            }
        }
        writer.write('\"');
    }

    @Test
    void writeBasicString_writesQuotesAroundRegularString() throws IOException {
        String input = "hello world";
        JsonWriter.writeBasicString(writer, input);
        assertEquals("\"hello world\"", writer.toString(),
                "The output should be the input string wrapped in double quotes");
    }

    @Test
    void writeBasicString_writesQuotesAroundEmptyString() throws IOException {
        String input = "";
        JsonWriter.writeBasicString(writer, input);
        assertEquals("\"\"", writer.toString(),
                "An empty string should result in two quotes with nothing between them");
    }

    @Test
    void writeBasicString_writesQuotesAroundStringContainingQuotes() throws IOException {
        String input = "He said, \"yes\"";
        JsonWriter.writeBasicString(writer, input);
        // The method escapes internal double‑quotes.
        assertEquals("\"He said, \\\"yes\\\"\"", writer.toString(),
                "Internal quotes are escaped with a backslash");
    }

    @Test
    void writeBasicString_nullString_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> JsonWriter.writeBasicString(writer, null),
                "Passing a null string should result in a NullPointerException");
    }

    @ParameterizedTest(name = "{index}: writeBasicString({0}) → {1}")
    @MethodSource("normalStringProvider")
    void writeBasicString_writesExpectedOutput(String input, String expected) throws IOException {
        JsonWriter.writeBasicString(writer, input);
        assertEquals(expected, writer.toString(),
                () -> "Expected the writer to contain the quoted string");
    }

    @Test
    void writeBasicString_nullWriter_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> JsonWriter.writeBasicString(null, "test"),
                "Passing a null writer should cause a NullPointerException before any write");
    }

    @Test
    void writeBasicString_writerThrowsIOExceptionOnAnyWrite_propagatesIOException() {
        Writer failingWriter = new FailingWriter();
        assertThrows(IOException.class,
                () -> JsonWriter.writeBasicString(failingWriter, "test"),
                "Any IOException from the writer must be propagated");
    }

    @Test
    void writeBasicString_writerThrowsIOExceptionOnSecondWrite_propagatesIOException() {
        Writer failingWriter = new FailingWriterOnNthWrite(2);
        assertThrows(IOException.class,
                () -> JsonWriter.writeBasicString(failingWriter, "any"),
                "IOException on the second write call must propagate");
    }

    @Test
    void writeBasicString_writerThrowsIOExceptionOnThirdWrite_propagatesIOException() {
        Writer failingWriter = new FailingWriterOnNthWrite(3);
        assertThrows(IOException.class,
                () -> JsonWriter.writeBasicString(failingWriter, "any"),
                "IOException on the third write call must propagate");
    }

    @Test
    void writeBasicString_writerThrowsRuntimeException_propagatesRuntimeException() {
        Writer failingWriter = new RuntimeFailingWriter();
        assertThrows(RuntimeException.class,
                () -> JsonWriter.writeBasicString(failingWriter, "sample"),
                "Unchecked exceptions must bubble up unchanged");
    }

    @Test
    void writeBasicString_veryLongString_isWrappedCorrectly() throws IOException {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        JsonWriter.writeBasicString(writer, longString);
        String result = writer.toString();
        assertEquals(10_000 + 2, result.length(),
                "Result length should be input length plus two surrounding quotes");
        assertTrue(result.startsWith("\"") && result.endsWith("\""),
                "Result should start and end with a double‑quote");
        assertEquals(longString, result.substring(1, result.length() - 1),
                "The content between the quotes must match the original long string");
    }
}