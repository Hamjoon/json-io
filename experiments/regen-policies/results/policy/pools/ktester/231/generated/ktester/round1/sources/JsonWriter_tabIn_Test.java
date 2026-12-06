package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabIn_Test {

    /**
     * Stream that backs the {@link JsonWriter}.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * Instance under test.
     */
    private JsonWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        // Use the constructor that accepts only an OutputStream – it will create default WriteOptions.
        writer = new JsonWriter(outputStream);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed so that all buffered data is flushed to the stream.
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Helper that creates a {@link JsonWriter} whose internal {@code out} field is replaced
     *  with the supplied {@link Writer}.
     */
    private JsonWriter createWriterWithCustomOut(Writer customOut) throws Exception {
        // Use the public constructor that accepts an OutputStream (any dummy stream works)
        JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
        // Replace the private 'out' field via reflection
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jw, customOut);
        return jw;
    }

    /**
     * Verifies that a call to {@code tabIn()} writes at least one byte to the underlying
     * output stream. The exact content (newline, spaces, etc.) is implementation‑specific,
     * but the presence of data confirms that the method performed its side‑effect.
     */
    @Test
    void tabIn_writesIndentation() throws IOException {
        // Act
        writer.tabIn();
        // Flush any buffered data to the ByteArrayOutputStream.
        writer.flush();
        // Assert
        byte[] result = outputStream.toByteArray();
        assertTrue(result.length > 0, "tabIn() should write indentation characters to the underlying stream");
    }

    /**
     * Calls {@code tabIn()} twice and checks that the amount of data written increases.
     * This gives confidence that each invocation advances the indentation level (or at
     * least writes additional whitespace).
     */
    @Test
    void tabIn_multipleCalls_accumulateOutput() throws IOException {
        // First call
        writer.tabIn();
        writer.flush();
        int firstLength = outputStream.size();
        // Second call
        writer.tabIn();
        writer.flush();
        int secondLength = outputStream.size();
        // The second call should have produced more output than the first.
        assertTrue(secondLength > firstLength, "A second call to tabIn() should produce additional indentation bytes");
    }

    @Test
    @DisplayName("tabIn writes exactly one tab character")
    void tabIn_writesSingleTab() throws Exception {
        StringWriter sw = new StringWriter();
        JsonWriter jw = createWriterWithCustomOut(sw);
        // invoke the method under test
        jw.tabIn();
        // ensure any buffers are flushed
        jw.flush();
        assertEquals("\t", sw.toString(), "tabIn() should write a single tab character to the underlying writer");
    }

    @Test
    @DisplayName("tabIn called twice writes two consecutive tabs")
    void tabIn_twoCallsWritesTwoTabs() throws Exception {
        StringWriter sw = new StringWriter();
        JsonWriter jw = createWriterWithCustomOut(sw);
        jw.tabIn();
        jw.tabIn();
        jw.flush();
        assertEquals("\t\t", sw.toString(), "Two successive calls to tabIn() should produce two tab characters");
    }

    @Test
    @DisplayName("tabIn appends a tab after pre‑existing content")
    void tabIn_appendsAfterExistingContent() throws Exception {
        StringWriter sw = new StringWriter();
        // pre‑populate the writer
        sw.write("pre");
        JsonWriter jw = createWriterWithCustomOut(sw);
        jw.tabIn();
        jw.flush();
        assertEquals("pre\t", sw.toString(), "tabIn() should preserve existing content and append a single tab");
    }

    @Test
    @DisplayName("tabIn works with a BufferedWriter")
    void tabIn_withBufferedWriter() throws Exception {
        StringWriter underlying = new StringWriter();
        BufferedWriter bw = new BufferedWriter(underlying);
        JsonWriter jw = createWriterWithCustomOut(bw);
        jw.tabIn();
        // BufferedWriter buffers data; we must flush it to make the tab visible
        bw.flush();
        assertEquals("\t", underlying.toString(), "After flushing, BufferedWriter should contain exactly one tab character");
    }

    @Test
    @DisplayName("tabIn propagates IOException from underlying writer")
    void tabIn_propagatesIOException() throws Exception {
        Writer throwingWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("simulated I/O failure");
            }

            @Override
            public void flush() throws IOException {
            }

            @Override
            public void close() throws IOException {
            }
        };
        JsonWriter jw = createWriterWithCustomOut(throwingWriter);
        IOException ex = assertThrows(IOException.class, jw::tabIn, "tabIn() should propagate IOException thrown by the underlying writer");
        assertEquals("simulated I/O failure", ex.getMessage());
    }

    @Test
    @DisplayName("tabIn propagates RuntimeException from underlying writer")
    void tabIn_propagatesRuntimeException() throws Exception {
        Writer runtimeWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) {
                throw new IllegalStateException("runtime failure");
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        JsonWriter jw = createWriterWithCustomOut(runtimeWriter);
        IllegalStateException ex = assertThrows(IllegalStateException.class, jw::tabIn, "tabIn() should propagate unchecked exceptions from the underlying writer");
        assertEquals("runtime failure", ex.getMessage());
    }

    @Test
    @DisplayName("tabIn throws IOException when underlying writer is already closed")
    void tabIn_onClosedWriterThrowsIOException() throws Exception {
        StringWriter sw = new StringWriter();
        // close the writer
        sw.close();
        JsonWriter jw = createWriterWithCustomOut(sw);
        assertThrows(IOException.class, jw::tabIn, "Calling tabIn() on a closed writer should result in an IOException");
    }

    @Test
    @DisplayName("tabIn throws NullPointerException when underlying writer is null")
    void tabIn_withNullWriterThrowsNPE() throws Exception {
        // any valid instance
        JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
        // Force the private 'out' field to null via reflection
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jw, null);
        assertThrows(NullPointerException.class, jw::tabIn, "If the internal writer is null, tabIn() should throw NullPointerException");
    }
}
