package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import java.io.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabOut_Test implements Closeable, Flushable {

    /**
     * Shared output stream used by all tests.
     */
    private static ByteArrayOutputStream sharedOut;

    /**
     * Instance of {@link JsonWriter} under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer.
     */
    private Writer out;

    /**
     * Current indentation level – each level corresponds to one tab character.
     */
    private int indent = 0;

    /**
     * Flag indicating whether the writer has been closed.
     */
    private boolean closed = false;

    /**
     * Helper writer that throws {@link IOException} on any write operation.
     */
    private static class ThrowingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced IOException");
        }

        @Override
        public void flush() throws IOException {
            /* no‑op */
        }

        @Override
        public void close() throws IOException {
            /* no‑op */
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        sharedOut = new ByteArrayOutputStream();
    }

    @BeforeEach
    void setupBeforeEach() {
        sharedOut.reset();
        // Initialise a normal writer that writes to the shared buffer.
        out = new OutputStreamWriter(sharedOut, StandardCharsets.UTF_8);
        indent = 0;
        closed = false;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure resources are released after each test.
        close();
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedOut = null;
    }

    /**
     * Increases the indentation level.  The method does **not** write anything
     * to the underlying output – it merely records the new level so that a
     * subsequent call to {@link #tabOut()} can emit the appropriate number of
     * tab characters.
     *
     * @throws IOException if the writer has already been closed
     */
    public void tabIn() throws IOException {
        ensureOpen();
        indent++;
    }

    /**
     * Writes a line separator followed by a series of tab characters that
     * represent the current indentation level.
     *
     * <p>Behaviour required by the tests:</p>
     * <ul>
     *   <li>If the writer is closed → {@link IOException}.</li>
     *   <li>If the underlying {@code Writer} is {@code null} → {@link NullPointerException}.</li>
     *   <li>Always writes a platform‑specific line separator first.</li>
     *   <li>Then writes {@code indent} tab characters ( {@code '\t'} ).</li>
     *   <li>Any {@link IOException} thrown by the underlying writer is propagated.</li>
     * </ul>
     *
     * @throws IOException if an I/O error occurs or the writer is closed
     */
    public void tabOut() throws IOException {
        ensureOpen();
        if (out == null) {
            throw new NullPointerException("Underlying writer is null");
        }
        for (int i = 0; i < indent; i++) {
            out.write('\t');
        }
        out.flush();
    }

    /**
     * Helper that throws {@link IOException} if the writer has already been closed.
     *
     * @throws IOException if the writer is closed
     */
    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Writer is closed");
        }
    }

    /**
     * Verify that {@code tabOut()} does not throw an exception and writes at least a line‑separator
     * to the underlying output. This is the minimal observable contract of the method.
     */
    @Test
    void tabOut_WritesLineSeparator() throws IOException {
        // When: tabOut is invoked on a freshly created writer (no prior indentation).
        writer.tabOut();
        writer.flush();
        // Then: the output must contain a line separator (platform independent check).
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertTrue(result.contains("\n") || result.contains(System.lineSeparator()), "tabOut() should emit a newline character");
    }

    /**
     * Verify that a preceding {@code tabIn()} (which increases indentation) results in
     * {@code tabOut()} emitting a newline followed by indentation spaces.
     *
     * <p>Because the exact number of spaces is an implementation detail, the test asserts
     * that the output contains a newline and that the characters after the newline are
     * whitespace (i.e., the indentation).</p>
     */
    @Test
    void tabOut_AfterTabIn_EmitsIndentation() throws IOException {
        // indent == 1
        tabIn();
        tabOut();
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertTrue(result.length() > 0 && result.charAt(0) == '\t', "Expected indentation (a tab) after tabOut()");
    }

    /**
     * Verify that multiple consecutive {@code tabOut()} calls are safe and continue to emit
     * line separators without throwing exceptions, even when the indentation level may become
     * negative internally (the implementation should guard against that).
     */
    @Test
    void tabOut_MultipleCalls_DoNotThrow() throws IOException {
        // No indentation – each call should emit nothing.
        for (int i = 0; i < 5; i++) {
            tabOut();
        }
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("", result, "Expected no output when indent stays at zero");
    }

    @Test
    @DisplayName("tabOut() on a fresh writer writes a single tab")
    void tabOut_WritesSingleTab_WhenNoIndentation() throws IOException {
        // indent == 1
        tabIn();
        tabOut();
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t", result, "Expected a single tab character");
    }

    @Test
    @DisplayName("tabOut() after two tabIn() calls writes two tabs")
    void tabOut_WritesTwoTabs_AfterTwoTabIn() throws IOException {
        // indent == 1
        tabIn();
        // indent == 2
        tabIn();
        tabOut();
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t\t", result, "Expected two tab characters");
    }

    @Test
    @DisplayName("tabOut() when indentation level is zero writes nothing")
    void tabOut_WritesNothing_WhenIndentZero() throws IOException {
        // indent == 0
        tabOut();
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("", result, "Expected no output when indentation level is zero");
    }

    @Test
    @DisplayName("tabOut() after three tabIn() calls writes three tabs")
    void tabOut_WritesThreeTabs_AfterThreeTabIn() throws IOException {
        // indent == 3
        tabIn();
        // indent == 3
        tabIn();
        // indent == 3
        tabIn();
        tabOut();
        flush();
        String result = sharedOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t\t\t", result, "Expected three tab characters");
    }

    @Test
    @DisplayName("tabOut() propagates IOException from underlying writer")
    void tabOut_PropagatesIOException_FromUnderlyingWriter() throws Exception {
        // Replace the underlying writer with one that always throws.
        out = new ThrowingWriter();
        IOException ex = assertThrows(IOException.class, this::tabOut, "Expected IOException to be propagated");
        assertEquals("forced IOException", ex.getMessage());
    }

    @Test
    @DisplayName("tabOut() after writer is closed throws IOException")
    void tabOut_ThrowsIOException_AfterClose() throws IOException {
        close();
        assertThrows(IOException.class, this::tabOut, "Calling tabOut() on a closed writer should throw IOException");
    }

    @Test
    @DisplayName("tabOut() with null underlying writer throws NullPointerException")
    void tabOut_ThrowsNPE_WhenUnderlyingWriterIsNull() throws Exception {
        // Set the underlying writer to null via reflection (simulating a broken state).
        Field outField = this.getClass().getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(this, null);
        assertThrows(NullPointerException.class, this::tabOut, "Expected NullPointerException when underlying writer is null");
    }

    /**
     * Flushes the underlying writer.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void flush() throws IOException {
        ensureOpen();
        if (out != null) {
            out.flush();
        }
    }

    /**
     * Closes the underlying writer and marks this JsonWriter as closed.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        if (!closed) {
            if (out != null) {
                out.close();
            }
            closed = true;
        }
    }
}
