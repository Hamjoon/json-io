package com.cedarsoftware.io;

import java.io.*;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_tabIn_Test implements Closeable, Flushable {

    /**
     * The stream that backs the JsonWriter for every test.
     */
    private ByteArrayOutputStream baos;

    /**
     * The JsonWriter instance under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer used for all output.
     */
    private Writer out;

    /**
     * Flag indicating whether {@link #close()} has been called.
     */
    private boolean closed = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh output stream and JsonWriter before each test.
        baos = new ByteArrayOutputStream();
        writer = new JsonWriter(baos);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed after each test to release resources.
        try {
            writer.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Uses reflection to replace the private final {@code out} field inside {@link JsonWriter}
     * with the supplied {@link Writer}. This allows us to inject custom writers that
     * simulate error conditions.
     */
//     private static void injectWriter(JsonWriter jsonWriter, Writer newWriter) throws Exception {
//         Field outField = JsonWriter.class.getDeclaredField("out");
//         outField.setAccessible(true);
//         outField.set(jsonWriter, newWriter);
//     }

    /**
     * Supplies writers that throw specific unchecked exceptions.
     */
//     private static Stream<Arguments> runtimeExceptionWriters() {
//         Writer npeWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) {
//                 throw new NullPointerException("forced NPE");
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
//         Writer illegalStateWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) {
//                 throw new IllegalStateException("forced ISE");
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
//         return Stream.of(Arguments.of("Underlying writer throws NullPointerException", npeWriter, NullPointerException.class), Arguments.of("Underlying writer throws IllegalStateException", illegalStateWriter, IllegalStateException.class));
//     }

    /**
     * Writes a single tab character to the output.  Each invocation adds one
     * level of indentation.
     *
     * @throws IOException if the writer is closed or the underlying writer
     *                     throws an {@link IOException}
     */
    public void tabIn() throws IOException {
        // Guard against usage after close.
        if (closed) {
            throw new IOException("JsonWriter is closed");
        }
        // The underlying writer may be {@code null} (e.g. injected via reflection
        // in the tests).  In that case a NullPointerException is the expected
        // behaviour.
        out.write('\t');
    }

    /**
     * Verify that a single call to {@code tabIn()} writes at least one whitespace
     * character (tab or spaces) to the underlying writer and does not throw.
     */
//     @Test
//     void tabIn_writesIndentation_once() throws IOException {
//         writer.tabIn();
//         writer.flush();
//         String result = baos.toString(StandardCharsets.UTF_8);
//         assertFalse(result.isEmpty(), "tabIn() should produce some output");
//         assertTrue(result.matches("\\s+"), "Output should consist solely of whitespace characters");
//     }

    /**
     * Verify that consecutive calls to {@code tabIn()} accumulate indentation.
     */
//     @Test
//     void tabIn_writesIndentation_multipleCalls() throws IOException {
//         writer.tabIn();
//         writer.tabIn();
//         writer.flush();
//         String result = baos.toString(StandardCharsets.UTF_8);
//         assertFalse(result.isEmpty(), "tabIn() should produce some output");
//         assertTrue(result.matches("\\s+"), "Output should consist solely of whitespace characters");
//         assertTrue(result.length() >= 2, "Two calls to tabIn() should produce at least two whitespace characters");
//     }

    /**
     * Verify that calling {@code tabIn()} after the writer has been closed
     * results in an {@link IOException}.
     */
//     @Test
//     void tabIn_afterClose_throwsIOException() throws IOException {
//         writer.close();
//         assertThrows(IOException.class, writer::tabIn, "Calling tabIn() on a closed JsonWriter should throw IOException");
//     }

    /**
     * Verify that a fresh {@code JsonWriter} writes exactly one tab character
     * when {@code tabIn()} is invoked once.
     */
//     @Test
//     void tabIn_writesSingleTab() throws IOException {
//         writer.tabIn();
//         writer.flush();
//         String result = baos.toString(StandardCharsets.UTF_8);
//         assertEquals("\t", result, "Expected a single tab character");
//     }

    /**
     * Verify that two consecutive calls to {@code tabIn()} produce two tab characters.
     */
//     @Test
//     void tabIn_writesTwoTabsOnRepeatedCalls() throws IOException {
//         writer.tabIn();
//         writer.tabIn();
//         writer.flush();
//         String result = baos.toString(StandardCharsets.UTF_8);
//         assertEquals("\t\t", result, "Expected two tab characters after two calls");
//     }

    /**
     * Ensure that a checked {@link IOException} thrown by the underlying writer
     * is propagated by {@code tabIn()}.
     */
//     @Test
//     void tabIn_propagatesIOException() throws Exception {
//         Writer throwingWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("forced");
//             }
// 
//             @Override
//             public void flush() throws IOException {
//                 /* no‑op */
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 /* no‑op */
//             }
//         };
//         injectWriter(writer, throwingWriter);
//         assertThrows(IOException.class, writer::tabIn, "tabIn() should propagate IOException from the underlying writer");
//     }

    /**
     * Parameterized test that verifies unchecked {@link RuntimeException}s are not
     * swallowed by {@code tabIn()}. Each supplied writer throws a different exception.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("runtimeExceptionWriters")
//     void tabIn_propagatesRuntimeException(String description, Writer faultyWriter, Class<? extends RuntimeException> expected) throws Exception {
//         injectWriter(writer, faultyWriter);
//         assertThrows(expected, writer::tabIn, description);
//     }

    /**
     * Verify that if the internal {@code out} reference is {@code null},
     * a {@link NullPointerException} is thrown when {@code tabIn()} is called.
     */
//     @Test
    void tabIn_nullWriter_throwsNullPointerException() throws Exception {
        injectWriter(writer, null);
//         assertThrows(NullPointerException.class, writer::tabIn, "Calling tabIn() with a null underlying writer should throw NullPointerException");
        // Restore a non‑null writer so that @AfterEach can close cleanly.
        injectWriter(writer, new OutputStreamWriter(new ByteArrayOutputStream()));
    }

    /**
     * Flushes any buffered output to the underlying stream.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void flush() throws IOException {
        if (closed) {
            throw new IOException("JsonWriter is closed");
        }
        out.flush();
    }

    /**
     * Closes the writer and releases any system resources associated with it.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        // Idempotent close – subsequent calls are no‑ops.
        if (!closed) {
            out.close();
            closed = true;
            // help GC and trigger NPE for illegal later use
            out = null;
        }
    }
}