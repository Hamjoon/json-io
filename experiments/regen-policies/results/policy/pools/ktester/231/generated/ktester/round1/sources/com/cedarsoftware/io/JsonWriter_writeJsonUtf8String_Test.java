package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Writer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeJsonUtf8String_Test {

    /**
     * Helper that runs the method under test and returns the written string.
     */
    private static String write(String input) throws IOException {
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        return writer.toString();
    }

    /**
     * Helper that runs the method under test with a supplied {@link Writer}.
     */
    private static void writeToWriter(Writer writer, String input) throws IOException {
        JsonWriter.writeJsonUtf8String(writer, input);
    }

    @Test
    void writeNullOutputsLiteralNull() throws IOException {
        assertEquals("null", write(null));
    }

    @Test
    void writeEmptyStringOutputsTwoQuotes() throws IOException {
        assertEquals("\"\"", write(""));
    }

    @Test
    void writeControlCharactersAreEscaped() throws IOException {
        // \b \f \n \r \t and a custom control char (0x01)
        String src = "\b\f\n\r\t" + (char) 0x01;
        String expected = "\"\\b\\f\\n\\r\\t\\u0001\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeQuoteAndBackslashAreEscaped() throws IOException {
        String src = "\"\\";
        String expected = "\"\\\"\\\\\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeSlashIsNotEscapedByDefault() throws IOException {
        String src = "/";
        String expected = "\"/\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeNonAsciiBelowSurrogateIsWrittenDirectly() throws IOException {
        // character é (U+00E9)
        String src = "é";
        String expected = "\"é\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeSupplementaryCharacterIsWrittenDirectly() throws IOException {
        // 😀 (U+1F600) represented as a surrogate pair
        String src = "\uD83D\uDE00";
        String expected = "\"\uD83D\uDE00\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeMixedStringProducesCorrectEscaping() throws IOException {
        // Mix of everything: control, quote, backslash, slash, non‑ASCII, emoji
        String src = "\b\"\\/\u00E9\uD83D\uDE00";
        // Expected: \b -> \\b, " -> \\\" , \ -> \\\\ , / -> / , é -> direct, 😀 -> direct
        String expected = "\"\\b\\\"\\\\/é\uD83D\uDE00\"";
        assertEquals(expected, write(src));
    }

    @Test
    void writeWithNullWriterThrowsNullPointerException() {
        Writer nullWriter = null;
        assertThrows(NullPointerException.class, () -> writeToWriter(nullWriter, "any"));
    }
}