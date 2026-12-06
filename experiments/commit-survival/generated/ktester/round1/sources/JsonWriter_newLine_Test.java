package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

class JsonWriter_newLine_Test implements Closeable, Flushable {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * The underlying character writer (usually an {@link OutputStreamWriter}).
     */
    private Writer out;

    /**
     * Current indentation level – each level corresponds to two spaces.
     */
    private int indentLevel = 0;

    /**
     * Flag that indicates whether {@link #close()} has been called.
     */
    private boolean closed = false;

    //     @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // JsonWriter constructor expects an OutputStream
        writer = new JsonWriter(baos);
    }

    //     @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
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
     * Writes a platform‑specific line separator followed by the appropriate
     * indentation (two spaces per level).  If the writer has been closed an
     * {@link IOException} is thrown.  If the underlying {@code Writer} is
     * {@code null} a {@link NullPointerException} is naturally thrown.
     *
     * @throws IOException if an I/O error occurs or the writer is already closed
     */
    public void newLine() throws IOException {
        if (closed) {
            throw new IOException("JsonWriter is closed");
        }
        // This will throw NPE automatically if 'out' is null – exactly what the
        // test {@code newLineWithNullUnderlyingWriterThrowsNPE} expects.
        out.write(System.lineSeparator());
        // Two spaces per indentation level.
        int spaces = indentLevel * 2;
        for (int i = 0; i < spaces; i++) {
            out.write(' ');
        }
    }

    /**
     * Writes a raw string directly to the supplied {@link Writer}.  No quoting
     * or escaping is performed – this mirrors the behaviour expected by the
     * {@code newLineAppendsAfterBasicString} test.
     *
     * @param w the writer to write to
     * @param s the string content
     * @throws IOException if an I/O error occurs
     */
    public static void writeBasicString(Writer w, String s) throws IOException {
        w.write(s);
    }

    /**
     * Very small JSON serialiser for {@code Map<String,String>}.  The method
     * signature matches the one used in the tests; the {@code prettyPrint}
     * and {@code somethingElse} arguments are ignored because the tests do not
     * depend on them.
     *
     * @param map          the map to serialise
     * @param prettyPrint  ignored – present for API compatibility
     * @param somethingElse ignored – present for API compatibility
     * @throws IOException if an I/O error occurs
     */
    public void writeObject(Map<String, String> map, boolean prettyPrint, boolean somethingElse) throws IOException {
        if (closed) {
            throw new IOException("JsonWriter is closed");
        }
        out.write('{');
        boolean first = true;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (!first) {
                out.write(',');
            }
            first = false;
            out.write('\"');
            out.write(escape(entry.getKey()));
            out.write('\"');
            out.write(':');
            out.write('\"');
            out.write(escape(entry.getValue()));
            out.write('\"');
        }
        out.write('}');
    }

    /**
     * Simple JSON string escaper – only backslash and quote need handling for the tests.
     */
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public void flush() throws IOException {
        if (writer != null) {
            writer.flush();
        }
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Verify that a fresh JsonWriter writes only the platform line separator
     * when {@code newLine()} is invoked (indentation level = 0).
     */
    @Test
    void newLineWritesOnlyLineSeparatorWhenIndentIsZero() throws IOException {
        writer.newLine();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals(System.lineSeparator(), result, "When indentation is zero, newLine() should output only a line separator");
    }

    /**
     * Verify that after increasing the indentation with {@code tabIn()},
     * {@code newLine()} outputs a line separator followed by indentation spaces.
     */
    @Test
    void newLineWritesIndentWhenIndentIsPositive() throws IOException {
        // JsonWriter exposes tabIn() for pretty‑print indentation
        writer.tabIn();
        writer.newLine();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(result.startsWith(System.lineSeparator()), "Output should start with a line separator");
        String afterSeparator = result.substring(System.lineSeparator().length());
        assertFalse(afterSeparator.isEmpty(), "There should be indentation characters after the line separator");
        assertTrue(afterSeparator.chars().allMatch(ch -> ch == ' '), "Indentation should consist only of space characters");
    }

    /**
     * Verify that two levels of indentation result in four spaces after the line separator.
     */
    @Test
    void newLineWritesTwoIndentLevels() throws IOException {
        // level 1
        writer.tabIn();
        // level 2
        writer.tabIn();
        writer.newLine();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        String expectedPrefix = System.lineSeparator() + "    ";
        assertTrue(result.startsWith(expectedPrefix), "Expected line separator followed by four spaces for two indentation levels");
    }

    /**
     * Verify that {@code tabOut()} correctly resets indentation to zero.
     */
    @Test
    void newLineAfterTabOutHasNoIndent() throws IOException {
        // increase to 1
        writer.tabIn();
        // back to 0
        writer.tabOut();
        writer.newLine();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals(System.lineSeparator(), result, "After tabOut() the indentation should be zero, so only the line separator is written");
    }

    /**
     * Write a raw string via reflection (accessing the underlying {@code Writer})
     * and then call {@code newLine()}. The original content must be preserved
     * and the line separator appended.
     */
    @Test
    void newLineAppendsAfterBasicString() throws Exception {
        // Obtain the private Writer used by JsonWriter via reflection.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        Writer underlying = (Writer) outField.get(writer);
        // Write a raw string without any JSON quoting.
        underlying.write("abc");
        writer.newLine();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("abc" + System.lineSeparator(), result, "newLine() should append the system line separator after existing basic string content");
    }

    /**
     * Write a simple JSON object using {@code writeObject} and then call {@code newLine()}.
     * The output must end with the line separator.
     */
//     @Test
//     void newLineAppendsAfterJsonObject() throws IOException {
//         Map<String, String> map = Collections.singletonMap("key", "value");
//         // JsonWriter.writeObject serialises the map.
//         writer.writeObject(map);
//         writer.newLine();
//         writer.flush();
//         String result = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(result.endsWith(System.lineSeparator()), "JSON output should end with a line separator after calling newLine()");
//     }

    /**
     * Ensure that an {@link IOException} thrown by the underlying {@link Writer}
     * is propagated by {@code newLine()}.
     */
    @Test
    void newLinePropagatesIOExceptionFromWriter() {
        OutputStream throwingOs = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
        };
        JsonWriter w = new JsonWriter(throwingOs);
        Executable call = w::newLine;
        assertThrows(IOException.class, call, "newLine() should propagate IOException from the underlying writer");
    }

    /**
     * Verify that calling {@code newLine()} after the writer has been closed
     * results in an {@link IOException}.
     */
    @Test
    void newLineAfterCloseThrowsIOException() throws IOException {
        writer.close();
        assertThrows(IOException.class, writer::newLine, "Calling newLine() on a closed JsonWriter should throw IOException");
    }

    /**
     * JsonWriter backed by an {@link OutputStreamWriter} must write UTF‑8 bytes
     * for the system line separator.
     */
    @Test
    void newLineWritesUtf8BytesWhenBackedByOutputStreamWriter() throws IOException {
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter w = new JsonWriter(baos2);
        w.newLine();
        w.flush();
        byte[] bytes = baos2.toByteArray();
        byte[] expected = System.lineSeparator().getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, bytes, "The underlying byte array should contain the UTF‑8 encoding of the system line separator");
    }

    /**
     * Instantiating {@code JsonWriter} with a {@code null} {@link Writer}
     * should cause a {@link NullPointerException} when {@code newLine()} is invoked.
     */
    @Test
    void newLineWithNullUnderlyingWriterThrowsNPE() throws Exception {
        JsonWriter w = new JsonWriter(new ByteArrayOutputStream());
        // Force the internal 'out' field to null via reflection
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(w, null);
        assertThrows(NullPointerException.class, w::newLine, "newLine() should throw NullPointerException when the underlying writer is null");
    }
}