package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Writer;
import java.util.stream.Stream;

class JsonWriter_writeJsonUtf8String_Test {

    /**
     * A {@link Writer} implementation that always throws {@link IOException}
     * on any write operation. Used to verify that {@code writeJsonUtf8String}
     * propagates the exception.
     */
    private static final class FailingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("Simulated write failure");
        }

        @Override
        public void write(int c) throws IOException {
            throw new IOException("Simulated write failure");
        }

        @Override
        public void flush() throws IOException {
            // No‑op
        }

        @Override
        public void close() throws IOException {
            // No‑op
        }
    }

    /**
     * Helper holder for the parameterized test.
     */
    private static final class ArgumentsHolder {

        final StringWriter writer;

        final String input;

        final String expected;

        ArgumentsHolder(StringWriter writer, String input, String expected) {
            this.writer = writer;
            this.input = input;
            this.expected = expected;
        }
    }

    private static Stream<ArgumentsHolder> normalAndEscapingProvider() {
        return Stream.of(// normal strings
        new ArgumentsHolder(new StringWriter(), "hello", "\"hello\""), new ArgumentsHolder(new StringWriter(), "", "\"\""), // mixed special characters
        new ArgumentsHolder(new StringWriter(), "He said, \"Hello!\"\nNew line and \\ backslash", "\"He said, \\\"Hello!\\\"\\nNew line and \\\\ backslash\""), // tab, backslash, quote
        new ArgumentsHolder(new StringWriter(), "\tTab\\\"Quote", "\"\\tTab\\\\\\\"Quote\""));
    }

    /**
     * Verify that a plain string is wrapped in double quotes.
     */
    @Test
    void writesSimpleString() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "hello";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"hello\"", writer.toString(), "The output should be the input string surrounded by double quotes");
    }

    /**
     * Verify that double‑quote characters inside the string are escaped.
     */
    @Test
    void escapesDoubleQuote() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "he\"llo";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"he\\\"llo\"", writer.toString(), "Double quotes inside the string must be escaped with a backslash");
    }

    /**
     * Verify that back‑slash characters are escaped.
     */
    @Test
    void escapesBackslash() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "c:\\path\\to\\file";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"c:\\\\path\\\\to\\\\file\"", writer.toString(), "Backslashes inside the string must be escaped with a backslash");
    }

    /**
     * Verify that common control characters are escaped according to JSON rules.
     */
    @Test
    void escapesControlCharacters() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "line1\nline2\r\t\b\f";
        JsonWriter.writeJsonUtf8String(writer, input);
        // Expected JSON escape sequences: \n, \r, \t, \b, \f
        assertEquals("\"line1\\nline2\\r\\t\\b\\f\"", writer.toString(), "Control characters must be escaped using JSON escape sequences");
    }

    /**
     * Verify that a {@code null} input string results in a {@link NullPointerException}.
     */
    @Test
    void nullStringThrowsNPE() {
        StringWriter writer = new StringWriter();
        assertThrows(NullPointerException.class, () -> JsonWriter.writeJsonUtf8String(writer, null), "Method should throw NPE when the string argument is null");
    }

    @Test
    @DisplayName("Empty string produces two double‑quote characters")
    void writesEmptyString() throws IOException {
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, "");
        assertEquals("\"\"", writer.toString(), "An empty input must result in an empty JSON string literal");
    }

    @Test
    @DisplayName("String containing double quotes, newline and backslash is escaped correctly")
    void escapesMixedSpecialCharacters() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "He said, \"Hello!\"\nNew line and \\ backslash";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"He said, \\\"Hello!\\\"\\nNew line and \\\\ backslash\"", writer.toString(), "Mixed special characters must be escaped according to JSON rules");
    }

    @Test
    @DisplayName("Tab, backslash and double‑quote are escaped properly")
    void escapesTabBackslashQuote() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "\tTab\\\"Quote";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"\\tTab\\\\\\\"Quote\"", writer.toString(), "Tab, backslash and quote must be escaped correctly");
    }

    @Test
    @DisplayName("All ASCII control characters are escaped using \\uXXXX notation")
    void escapesAllAsciiControlChars() throws IOException {
        StringWriter writer = new StringWriter();
        // characters: 0x00, 0x1F, 0x1E
        String input = "\u0000\u001F\u001E";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"\\u0000\\u001f\\u001e\"", writer.toString(), "Control characters must be escaped as Unicode \\uXXXX sequences");
    }

    @Test
    @DisplayName("Unicode characters outside ASCII range are written unchanged")
    void writesUnicodeCharactersUnescaped() throws IOException {
        StringWriter writer = new StringWriter();
        String input = "Café ☕️ 😊";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"Café ☕️ 😊\"", writer.toString(), "Unicode characters should be emitted directly (UTF‑8) without escaping");
    }

    @Test
    @DisplayName("Surrogate pair (emoji) is written correctly")
    void writesEmojiSurrogatePair() throws IOException {
        StringWriter writer = new StringWriter();
        // U+1F600
        String input = "😀";
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"😀\"", writer.toString(), "Emoji (surrogate pair) must be emitted as a single character");
    }

    @Test
    @DisplayName("Passing a null Writer results in NullPointerException")
    void nullWriterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> JsonWriter.writeJsonUtf8String(null, "any"), "Method should throw NPE when the Writer argument is null");
    }

    @Test
    @DisplayName("IOException thrown by the underlying Writer is propagated")
    void ioExceptionPropagation() {
        Writer failingWriter = new FailingWriter();
        IOException ex = assertThrows(IOException.class, () -> JsonWriter.writeJsonUtf8String(failingWriter, "test"), "IOException from the Writer must be propagated");
        assertEquals("Simulated write failure", ex.getMessage(), "Exception message should be the one thrown by the failing writer");
    }

    @ParameterizedTest(name = "[{index}] input=\"{1}\" → expected={2}")
    @MethodSource("normalAndEscapingProvider")
    @DisplayName("Parameterized test for normal and escaped strings")
    void parameterizedNormalAndEscaping(ArgumentsHolder holder) throws IOException {
        JsonWriter.writeJsonUtf8String(holder.writer, holder.input);
        assertEquals(holder.expected, holder.writer.toString());
    }
}
