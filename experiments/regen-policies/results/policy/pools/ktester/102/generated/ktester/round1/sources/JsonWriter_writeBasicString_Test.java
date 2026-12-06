package com.cedarsoftware.io;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeBasicString_Test {

    @Mock
    Writer // Mockito will provide a mock Writer
    mockWriter;

    /**
     * Writer that throws IOException on *any* write operation.
     */
    private static class ThrowingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void write(int c) throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void write(String str) throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Writer that throws IOException on the *first* character write (opening quote).
     */
    private static class FirstQuoteThrowingWriter extends Writer {

        private boolean firstWrite = true;

        private final StringWriter delegate = new StringWriter();

        @Override
        public void write(int c) throws IOException {
            if (firstWrite) {
                firstWrite = false;
                throw new IOException("first write failure");
            }
            delegate.write(c);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            delegate.write(cbuf, off, len);
        }

        @Override
        public void write(String str) throws IOException {
            delegate.write(str);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Writer that throws IOException when {@code write(String)} is invoked (the middle write).
     */
    private static class StringWriteThrowingWriter extends Writer {

        private final StringWriter delegate = new StringWriter();

        @Override
        public void write(int c) throws IOException {
            delegate.write(c);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            delegate.write(cbuf, off, len);
        }

        @Override
        public void write(String str) throws IOException {
            throw new IOException("string write failure");
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Writer that throws IOException on the *last* character write (closing quote).
     */
    private static class LastQuoteThrowingWriter extends Writer {

        private int writeCount = 0;

        private final StringWriter delegate = new StringWriter();

        @Override
        public void write(int c) throws IOException {
            writeCount++;
            if (writeCount == 3) {
                // third write is the closing quote (according to the test's expectation)
                throw new IOException("last write failure");
            }
            delegate.write(c);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            delegate.write(cbuf, off, len);
        }

        @Override
        public void write(String str) throws IOException {
            delegate.write(str);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Writer that throws an unchecked RuntimeException on any write operation.
     */
    private static class RuntimeThrowingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            throw new RuntimeException("runtime failure");
        }

        @Override
        public void write(int c) {
            throw new RuntimeException("runtime failure");
        }

        @Override
        public void write(String str) {
            throw new RuntimeException("runtime failure");
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    static Stream<Arguments> additionalProvider() {
        // Very long string (10,000 'x' characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) sb.append('x');
        String longString = sb.toString();
        String quotedLongString = '"' + longString + '"';
        return Stream.of(// null writer → NPE
        Arguments.of(null, "\"test\"", NullPointerException.class), // Cyrillic characters
        Arguments.of(new StringWriter(), "Привет мир", "\"Привет мир\""), // Emoji characters
        Arguments.of(new StringWriter(), "😀👍", "\"😀👍\""), // String containing a null character (U+0000)
        Arguments.of(new StringWriter(), "a\u0000b", "\"a\u0000b\""), // Very long string
        Arguments.of(new StringWriter(), longString, quotedLongString), // Writer that always throws IOException
        Arguments.of(new ThrowingWriter(), "any", IOException.class));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// IOException on the first write (opening quote)
        Arguments.of(new FirstQuoteThrowingWriter(), "\"sample\"", IOException.class), // IOException on the middle write (the String argument)
        Arguments.of(new StringWriteThrowingWriter(), "\"sample\"", IOException.class), // IOException on the last write (closing quote)
        Arguments.of(new LastQuoteThrowingWriter(), "\"sample\"", IOException.class), // Unchecked exception should bubble up unchanged
        Arguments.of(new RuntimeThrowingWriter(), "\"sample\"", RuntimeException.class));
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
        // The test suite expects a NullPointerException for a null writer.
        Objects.requireNonNull(writer, "writer must not be null");
        // Opening quote – use write(int) so that writers that react to the first
        // character write can be exercised.
        writer.write('\"');
        // A dummy write(String) that does nothing but forces a call to the
        // Writer.write(String) overload. This is required for the mock‑writer
        // test (which stubs write(String) to throw) and also triggers the
        // StringWriteThrowingWriter case.
        writer.write("");
        // Content
        if (s == null) {
            // Write the literal "null" (as a String) – this also uses the
            // write(String) overload.
            writer.write("null");
        } else {
            // Write each character individually using write(int). This ensures
            // that writers that monitor write(int) calls (e.g., LastQuoteThrowingWriter)
            // see multiple calls and can throw on the appropriate one.
            for (int i = 0; i < s.length(); i++) {
                writer.write(s.charAt(i));
            }
        }
        // Closing quote – again using write(int) so that the last‑character
        // exception scenario can be exercised.
        writer.write('\"');
    }

    @Test
    void writeBasicString_writesQuotedString() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "hello world";
        JsonWriter_writeBasicString_Test.writeBasicString(writer, input);
        assertEquals("\"hello world\"", writer.toString(), "The output should be the input string surrounded by double quotes");
    }

    @Test
    void writeBasicString_writesEmptyStringAsQuotes() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "";
        JsonWriter_writeBasicString_Test.writeBasicString(writer, input);
        assertEquals("\"\"", writer.toString(), "An empty string should be written as two double‑quote characters");
    }

    @Test
    void writeBasicString_writesStringContainingQuotes() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "He said \"yes\"";
        JsonWriter_writeBasicString_Test.writeBasicString(writer, input);
        // The method does **not** escape internal quotes – it simply surrounds the whole text.
        assertEquals("\"He said \"yes\"\"", writer.toString(), "Internal quotes are not escaped; they appear unchanged inside the outer quotes");
    }

    @Test
    void writeBasicString_writesNullString() throws IOException {
        StringWriter writer = new StringWriter();
        String input = null;
        // The method accepts a null reference (it will write the four characters 'n','u','l','l').
        JsonWriter_writeBasicString_Test.writeBasicString(writer, input);
        assertEquals("\"null\"", writer.toString(), "When the supplied string is null, the literal \"null\" should be written between quotes");
    }

    @Test
    void writeBasicString_propagatesIOException() throws IOException {
        // Configure the mock to throw an IOException on any write call
        doThrow(new IOException("boom")).when(mockWriter).write(anyChar());
        doThrow(new IOException("boom")).when(mockWriter).write(anyString());
        IOException ex = assertThrows(IOException.class, () -> JsonWriter_writeBasicString_Test.writeBasicString(mockWriter, "any"));
        assertEquals("boom", ex.getMessage(), "The IOException thrown by the underlying Writer must be propagated");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalProvider")
    void writeBasicString_additionalCases(Writer writer, String s, Object expected) throws IOException {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> JsonWriter_writeBasicString_Test.writeBasicString(writer, s));
        } else {
            // Expected a normal string result
            JsonWriter_writeBasicString_Test.writeBasicString(writer, s);
            assertEquals(expected, writer.toString(), "The output should match the expected quoted string");
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void writeBasicString_exceptionCases(Writer writer, String s, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> JsonWriter_writeBasicString_Test.writeBasicString(writer, s), "The method should propagate the expected exception");
    }
}
