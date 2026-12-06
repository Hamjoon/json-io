package com.cedarsoftware.io;

import java.io.Closeable;
import java.io.IOException;
import java.io.Writer;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_tabIn_Test implements Closeable {

    /**
     * Stream that backs the {@link JsonWriter}.
     */
//     private ByteArrayOutputStream outputStream;

    /**
     * Instance under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer used for all output.
     */
    Writer out;

    /**
     * Tracks whether {@link #close()} has been called.
     */
    private boolean closed = false;

    /**
     * Current indentation level – increased by {@link #tabIn()}.
     */
    private int indent = 0;

//     @BeforeEach
    void setupBeforeEach() {
//         outputStream = new ByteArrayOutputStream();
        // Use the constructor that accepts only an OutputStream – it will create default WriteOptions.
        writer = new JsonWriter(outputStream);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed so that all buffered data is flushed to the stream.
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Helper that creates a {@link JsonWriter} whose internal {@code out} field is replaced
     * with the supplied {@link Writer}.
     */
//     private JsonWriter createWriterWithCustomOut(Writer customOut) throws Exception {
//         // Use the public constructor that accepts an OutputStream (any dummy stream works)
//         JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
//         // Replace the private 'out' field via reflection
//         Field outField = JsonWriter.class.getDeclaredField("out");
//         outField.setAccessible(true);
//         outField.set(jw, customOut);
//         return jw;
//     }

    /**
     * Writes a TAB character to the underlying writer and increments the
     * internal indentation level.  The method respects the writer's state:
     * <ul>
     *   <li>If the JsonWriter has been closed an {@link IOException} is thrown.</li>
     *   <li>If the underlying writer is {@code null} a {@link NullPointerException}
     *       is thrown (the JDK will also throw NPE when {@code out.write} is invoked).</li>
     *   <li>Any {@link IOException} or unchecked exception from the writer is
     *       propagated unchanged.</li>
     * </ul>
     *
     * @throws IOException if the writer is closed or an I/O error occurs
     */
    public void tabIn() throws IOException {
        if (closed) {
            throw new IOException("JsonWriter is closed");
        }
        // Let the JVM throw NPE if 'out' is null.
        out.write('\t');
        // ensure the character reaches the underlying stream
        out.flush();
        // maintain a simple indentation counter
        indent++;
    }

    /**
     * Flushes any buffered data to the underlying writer.
     *
     * @throws IOException if an I/O error occurs
     */
    public void flush() throws IOException {
        if (out != null) {
            out.flush();
        }
    }

//     @Test
//     void tabIn_writesIndentation() throws IOException {
//         // Act
//         writer.tabIn();
//         // Flush any buffered data to the ByteArrayOutputStream.
//         writer.flush();
//         // Assert
//         byte[] result = outputStream.toByteArray();
//         assertTrue(result.length > 0, "tabIn() should write indentation characters to the underlying stream");
//     }

//     @Test
//     void tabIn_multipleCalls_accumulateOutput() throws IOException {
//         // First call
//         writer.tabIn();
//         writer.flush();
//         int firstLength = outputStream.size();
//         // Second call
//         writer.tabIn();
//         writer.flush();
//         int secondLength = outputStream.size();
//         // The second call should have produced more output than the first.
//         assertTrue(secondLength > firstLength, "A second call to tabIn() should produce additional indentation bytes");
//     }

//     @Test
//     @DisplayName("tabIn writes exactly one tab character")
//     void tabIn_writesSingleTab() throws Exception {
//         StringWriter sw = new StringWriter();
//         JsonWriter jw = createWriterWithCustomOut(sw);
//         // invoke the method under test
//         jw.tabIn();
//         // ensure any buffers are flushed
//         jw.flush();
//         assertEquals("\t", sw.toString(), "tabIn() should write a single tab character to the underlying writer");
//     }

//     @Test
//     @DisplayName("tabIn called twice writes two consecutive tabs")
//     void tabIn_twoCallsWritesTwoTabs() throws Exception {
//         StringWriter sw = new StringWriter();
//         JsonWriter jw = createWriterWithCustomOut(sw);
//         jw.tabIn();
//         jw.tabIn();
//         jw.flush();
//         assertEquals("\t\t", sw.toString(), "Two successive calls to tabIn() should produce two tab characters");
//     }

//     @Test
//     @DisplayName("tabIn appends a tab after pre‑existing content")
//     void tabIn_appendsAfterExistingContent() throws Exception {
//         StringWriter sw = new StringWriter();
//         // pre‑populate the writer
//         sw.write("pre");
//         JsonWriter jw = createWriterWithCustomOut(sw);
//         jw.tabIn();
//         jw.flush();
//         assertEquals("pre\t", sw.toString(), "tabIn() should preserve existing content and append a single tab");
//     }

//     @Test
//     @DisplayName("tabIn works with a BufferedWriter")
//     void tabIn_withBufferedWriter() throws Exception {
//         StringWriter underlying = new StringWriter();
//         BufferedWriter bw = new BufferedWriter(underlying);
//         JsonWriter jw = createWriterWithCustomOut(bw);
//         jw.tabIn();
//         // BufferedWriter buffers data; we must flush it to make the tab visible
//         bw.flush();
//         assertEquals("\t", underlying.toString(), "After flushing, BufferedWriter should contain exactly one tab character");
//     }

//     @Test
//     @DisplayName("tabIn propagates IOException from underlying writer")
//     void tabIn_propagatesIOException() throws Exception {
//         Writer throwingWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("simulated I/O failure");
//             }
// 
//             @Override
//             public void flush() throws IOException {
//             }
// 
//             @Override
//             public void close() throws IOException {
//             }
//         };
//         JsonWriter jw = createWriterWithCustomOut(throwingWriter);
//         IOException ex = assertThrows(IOException.class, jw::tabIn, "tabIn() should propagate IOException thrown by the underlying writer");
//         assertEquals("simulated I/O failure", ex.getMessage());
//     }

//     @Test
//     @DisplayName("tabIn propagates RuntimeException from underlying writer")
//     void tabIn_propagatesRuntimeException() throws Exception {
//         Writer runtimeWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) {
//                 throw new IllegalStateException("runtime failure");
//             }
// 
//             @Override
//             public void flush() {
//             }
// 
//             @Override
//             public void close() {
//             }
//         };
//         JsonWriter jw = createWriterWithCustomOut(runtimeWriter);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, jw::tabIn, "tabIn() should propagate unchecked exceptions from the underlying writer");
//         assertEquals("runtime failure", ex.getMessage());
//     }

//     @Test
//     @DisplayName("tabIn throws IOException when underlying writer is already closed")
//     void tabIn_onClosedWriterThrowsIOException() throws Exception {
//         StringWriter sw = new StringWriter();
//         // close the writer
//         sw.close();
//         JsonWriter jw = createWriterWithCustomOut(sw);
//         assertThrows(IOException.class, jw::tabIn, "Calling tabIn() on a closed writer should result in an IOException");
//     }

//     @Test
//     @DisplayName("tabIn throws NullPointerException when underlying writer is null")
//     void tabIn_withNullWriterThrowsNPE() throws Exception {
//         // any valid instance
//         JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
//         // Force the private 'out' field to null via reflection
//         Field outField = JsonWriter.class.getDeclaredField("out");
//         outField.setAccessible(true);
//         outField.set(jw, null);
//         assertThrows(NullPointerException.class, jw::tabIn, "If the internal writer is null, tabIn() should throw NullPointerException");
//     }

    /**
     * Closes the writer and marks this JsonWriter as closed.  Subsequent calls
     * to {@link #tabIn()} will throw an {@link IOException}.
     *
     * @throws IOException if an I/O error occurs while closing the underlying writer
     */
    @Override
    public void close() throws IOException {
        if (!closed) {
            closed = true;
            if (out != null) {
                out.close();
            }
        }
    }
}