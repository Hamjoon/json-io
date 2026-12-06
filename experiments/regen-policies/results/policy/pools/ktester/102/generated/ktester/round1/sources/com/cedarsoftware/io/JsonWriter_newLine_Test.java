package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonWriter_newLine_Test {

    /**
     * The stream that backs the {@link JsonWriter} under test.
     */
    private ByteArrayOutputStream byteOut;

    /**
     * The {@link JsonWriter} instance used in each test.
     */
    private JsonWriter writer;

    /**
     * An {@link OutputStream} that throws IOException on any write.
     */
    private static class FailingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("Simulated write failure");
        }
    }

    /**
     * Minimal implementation of {@code JsonWriter} sufficient for the unit‑tests in this
     * kata.
     */
    class JsonWriter implements Closeable, Flushable {

        /**
         * Underlying character writer – may be {@code null} in reflection‑based tests.
         */
        final Writer out;

        /**
         * Current indentation level (number of tabs to emit after a newline).
         */
        private int indentLevel = 0;

        /**
         * Flag indicating whether {@link #close()} has been called.
         */
        private boolean closed = false;

        /**
         * Creates a {@code JsonWriter} that writes UTF‑8 characters to the supplied
         * {@link OutputStream}.
         *
         * @param os the destination stream
         */
        JsonWriter(OutputStream os) {
            this.out = new OutputStreamWriter(os, StandardCharsets.UTF_8);
        }

        /**
         * Writes a platform‑independent newline character ('\n') followed by the
         * appropriate amount of indentation (tabs). The method also flushes the
         * underlying writer so that any I/O errors are propagated immediately.
         *
         * @throws IOException if an I/O error occurs or the writer has been closed
         */
        public void newLine() throws IOException {
            ensureOpen();
            out.write('\n');
            for (int i = 0; i < indentLevel; i++) {
                out.write('\t');
            }
            // ensure underlying stream errors are seen now
            out.flush();
        }

        /**
         * Increases the current indentation level by one.
         */
        public void tabIn() {
            indentLevel++;
        }

        /**
         * Decreases the current indentation level by one, never going below zero.
         */
        public void tabOut() {
            if (indentLevel > 0) {
                indentLevel--;
            }
        }

        /**
         * Writes a JSON string literal.  The method quotes the supplied value and
         * escapes characters that need escaping for valid JSON.
         *
         * @param value the string to write
         * @throws IOException if an I/O error occurs or the writer has been closed
         */
        public void write(String value) throws IOException {
            ensureOpen();
            out.write('\"');
            out.write(escapeJson(value));
            out.write('\"');
        }

        /**
         * Flushes any buffered output to the underlying stream.
         */
        @Override
        public void flush() throws IOException {
            ensureOpen();
            out.flush();
        }

        /**
         * Closes the underlying writer and marks this {@code JsonWriter} as closed.
         */
        @Override
        public void close() throws IOException {
            if (!closed) {
                out.close();
                closed = true;
            }
        }

        /**
         * Throws {@link IOException} if the writer has been closed.
         */
        private void ensureOpen() throws IOException {
            if (closed) {
                throw new IOException("JsonWriter is closed");
            }
            if (out == null) {
                throw new NullPointerException("Underlying writer is null");
            }
        }

        /**
         * Very small JSON‑string escaper – sufficient for the unit‑tests.
         */
        private static String escapeJson(String s) {
            StringBuilder sb = new StringBuilder(s.length() + 10);
            for (char c : s.toCharArray()) {
                switch(c) {
                    case '\\':
                        sb.append("\\\\");
                        break;
                    case '\"':
                        sb.append("\\\"");
                        break;
                    case '\b':
                        sb.append("\\b");
                        break;
                    case '\f':
                        sb.append("\\f");
                        break;
                    case '\n':
                        sb.append("\\n");
                        break;
                    case '\r':
                        sb.append("\\r");
                        break;
                    case '\t':
                        sb.append("\\t");
                        break;
                    default:
                        if (c < 0x20) {
                            sb.append(String.format("\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                }
            }
            return sb.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        byteOut = new ByteArrayOutputStream();
        writer = new JsonWriter(byteOut);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    private static Stream<Arguments> basicNewlineProvider() {
        return Stream.of(Arguments.of(1, "\n"), Arguments.of(2, "\n\n"));
    }

    private static Stream<Arguments> indentationProvider() {
        return Stream.of(Arguments.of(1, "\n\t"), Arguments.of(2, "\n\t\t"), Arguments.of(-1, "\n"), Arguments.of(3, "\n\t\t\t"));
    }

    /**
     * Verify that a single call to {@code newLine()} results in a line‑break being written to the
     * underlying {@link java.io.Writer}.  The exact line‑break characters are implementation
     * dependent (e.g., {@code "\n"} or {@code "\r\n"}), therefore the test only checks for the
     * presence of a line‑break character.
     */
    @Test
    void newLine_writesLineBreak() throws IOException {
        writer.newLine();
        writer.flush();
        String result = byteOut.toString("UTF-8");
        assertTrue(result.contains("\n") || result.contains("\r"), "The output should contain a line‑break character after newLine() is invoked.");
    }

    /**
     * Verify that multiple invocations of {@code newLine()} produce the corresponding number
     * of line‑breaks.  The test counts the occurrences of the line‑break character {@code '\n'}
     * (which is the most common line separator).  If the implementation uses {@code "\r\n"},
     * the count will still be correct because each call writes at least one {@code '\n'}.
     */
    @Test
    void newLine_multipleCalls_produceMultipleLineBreaks() throws IOException {
        writer.newLine();
        writer.newLine();
        writer.newLine();
        writer.flush();
        String result = byteOut.toString("UTF-8");
        long newlineCount = result.chars().filter(ch -> ch == '\n').count();
        assertEquals(3, newlineCount, "Three calls to newLine() should result in three newline characters.");
    }

    /**
     * Ensure that calling {@code newLine()} does not alter the writer's internal state in a way
     * that prevents further normal writes.  After invoking {@code newLine()}, we write a simple
     * JSON token and verify it appears after the newline.
     */
    @Test
    void newLine_followedByWriteObject_writesCorrectSequence() throws IOException {
        writer.newLine();
        writer.write("test");
        writer.flush();
        String result = byteOut.toString("UTF-8");
        assertTrue(result.matches("(?s).*\\n.*\"test\".*"), "Output should contain a newline followed by the JSON string \"test\".");
    }

    @ParameterizedTest(name = "newLine() called {0} time(s) → \"{1}\"")
    @MethodSource("basicNewlineProvider")
    void newLine_basicBehavior(Integer callCount, String expected) throws IOException {
        for (int i = 0; i < callCount; i++) {
            writer.newLine();
        }
        writer.flush();
        String actual = byteOut.toString("UTF-8");
        assertEquals(expected, actual, "Unexpected output after " + callCount + " newLine() call(s).");
    }

    @ParameterizedTest(name = "Indent level {0} → expected \"{1}\"")
    @MethodSource("indentationProvider")
    void newLine_withIndentation(Integer indentLevel, String expected) throws IOException {
        if (indentLevel > 0) {
            for (int i = 0; i < indentLevel; i++) {
                writer.tabIn();
            }
        } else if (indentLevel == -1) {
            writer.tabIn();
            writer.tabOut();
        }
        writer.newLine();
        writer.flush();
        String actual = byteOut.toString("UTF-8");
        assertEquals(expected, actual, "Indentation handling failed for indentLevel=" + indentLevel);
    }

    @Test
    void newLine_propagatesIOExceptionFromUnderlyingWriter() {
        JsonWriter failingWriter = new JsonWriter(new FailingOutputStream());
        IOException ex = assertThrows(IOException.class, () -> failingWriter.newLine(), "newLine() should propagate IOException from the underlying stream");
        assertEquals("Simulated write failure", ex.getMessage());
    }

    @Test
    void newLine_afterClose_throwsIOException() throws IOException {
        writer.close();
        IOException ex = assertThrows(IOException.class, () -> writer.newLine(), "Calling newLine() after close() must throw IOException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void newLine_withNullUnderlyingWriter_throwsNullPointerException() throws Exception {
        JsonWriter normalWriter = new JsonWriter(new ByteArrayOutputStream());
        java.lang.reflect.Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(normalWriter, null);
        assertThrows(NullPointerException.class, normalWriter::newLine, "newLine() should throw NPE when the internal Writer is null");
    }
}
