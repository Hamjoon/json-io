package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.StringWriter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.Writer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class JsonWriter_writeJsonUtf8String_Test {

    /**
     * A {@link Writer} that throws {@link IOException} on any write operation.
     */
    private static class FailingWriter extends Writer {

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
     * A {@link Writer} that succeeds on the very first write (used for the
     * opening quote) and then fails on any subsequent write.
     */
    private static class PartialFailingWriter extends Writer {

        private boolean firstWriteDone = false;

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            if (!firstWriteDone) {
                // pretend we wrote the data
                firstWriteDone = true;
                return;
            }
            throw new IOException("Simulated failure after first write");
        }

        @Override
        public void write(int c) throws IOException {
            if (!firstWriteDone) {
                firstWriteDone = true;
                return;
            }
            throw new IOException("Simulated failure after first write");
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
     * Supplies a stream of test data – each entry contains the input string
     * and the exact JSON representation that {@code writeJsonUtf8String}
     * should produce.
     */
    private static Stream<Arguments> provideStrings() {
        return Stream.of(// Simple ASCII
        arguments("hello", "\"hello\""), // Special characters
        arguments("He said \"hi\"", "\"He said \\\"hi\\\"\""), arguments("C:\\path", "\"C:\\\\path\""), arguments("a/b", "\"a/b\""), // Control characters – dedicated escapes
        arguments("\b", "\"\\b\""), arguments("\f", "\"\\f\""), arguments("\n", "\"\\n\""), arguments("\r", "\"\\r\""), arguments("\t", "\"\\t\""), // Control characters – generic Unicode escape
        arguments("\u0001", "\"\\u0001\""), arguments("\u007f", "\"\\u007f\""), // vertical tab
        arguments("\u000b", "\"\\u000b\""), // unit separator
        arguments("\u001f", "\"\\u001f\""), // Multiple dedicated control characters together
        arguments("\b\n\r", "\"\\b\\n\\r\""), // Unicode handling
        arguments("é", "\"é\""), arguments("😀", "\"😀\""), // boundary non‑ASCII
        arguments("\u0080", "\"\u0080\""), // U+10348 supplementary character
        arguments("𐍈", "\"𐍈\""), // Mixed content
        arguments("Quote:\" Backspace:\b Unicode:é Emoji:😀", "\"Quote:\\\" Backspace:\\b Unicode:é Emoji:😀\""), // Empty and whitespace strings
        arguments("", "\"\""), arguments(" ", "\" \""), // Backslashes and forward slashes together
        arguments("\\/\\\\", "\"\\\\/\\\\\\\\\""));
    }

    @Test
    @DisplayName("writeJsonUtf8String writes \"null\" for a null string")
    void testNullStringWritesNull() throws IOException {
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, null);
        assertEquals("null", writer.toString());
    }

    @Test
    @DisplayName("Control characters are escaped correctly")
    void testControlCharactersEscaped() throws IOException {
        String input = "\b\f\n\r\t";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        // Expected: "\"\\b\\f\\n\\r\\t\""
        assertEquals("\"\\b\\f\\n\\r\\t\"", writer.toString());
    }

    @Test
    @DisplayName("Double quote and backslash are escaped")
    void testQuoteAndBackslashEscaped() throws IOException {
        String input = "\"\\";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        // Expected: "\"\\\"\\\\\""
        assertEquals("\"\\\"\\\\\"", writer.toString());
    }

    @Test
    @DisplayName("Forward slash is not escaped")
    void testForwardSlashNotEscaped() throws IOException {
        String input = "/";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"/\"", writer.toString());
    }

    @Test
    @DisplayName("Non‑ASCII BMP character is written directly")
    void testNonAsciiBmpCharacter() throws IOException {
        // U+00E9
        String input = "é";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"é\"", writer.toString());
    }

    @Test
    @DisplayName("Supplementary Unicode character (emoji) is written directly")
    void testSupplementaryUnicodeCharacter() throws IOException {
        // U+1F600
        String input = "😀";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("\"😀\"", writer.toString());
    }

    @Test
    @DisplayName("Mixed content string produces correctly escaped JSON string")
    void testMixedString() throws IOException {
        // Contains: quote, backslash, control char, slash, non‑ASCII, emoji
        String input = "\"\\\b/é😀";
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        // Expected: "\"\\\"\\\\\\b/é😀\""
        assertEquals("\"\\\"\\\\\\b/é😀\"", writer.toString());
    }

    @Test
    @DisplayName("Passing a null Writer throws NullPointerException")
    void testNullWriterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> JsonWriter.writeJsonUtf8String(null, "any"));
    }

    @Test
    @DisplayName("IOException on the first write propagates")
    void testIOExceptionOnFirstWrite() {
        Writer failingWriter = new FailingWriter();
        assertThrows(IOException.class, () -> JsonWriter.writeJsonUtf8String(failingWriter, "test"));
    }

    @Test
    @DisplayName("IOException during later writes propagates")
    void testIOExceptionDuringWrite() {
        Writer partialFailing = new PartialFailingWriter();
        assertThrows(IOException.class, () -> JsonWriter.writeJsonUtf8String(partialFailing, "abc"));
    }

    @ParameterizedTest(name = "[{index}] input=\"{0}\" → expected={1}")
    @MethodSource("provideStrings")
    @DisplayName("writeJsonUtf8String produces correct JSON string")
    void testWriteJsonUtf8String(String input, String expected) throws IOException {
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals(expected, writer.toString());
    }
}
