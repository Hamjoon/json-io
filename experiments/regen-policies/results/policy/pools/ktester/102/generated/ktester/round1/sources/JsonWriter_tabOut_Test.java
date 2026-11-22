package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabOut_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * Create a fresh {@link JsonWriter} for every test.
     */
    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Use the constructor that takes only an OutputStream – it creates a writer
        // with the default {@code WriteOptions} (pretty‑print is enabled by default in the
        // library, which means tab/indent handling is exercised).
        writer = new JsonWriter(baos);
    }

    /**
     * Close the writer after each test to release resources.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Supplies the two normal‑behaviour scenarios from the JSON matrix.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalIndentProvider() {
        return Stream.of(// default – a single tab character
        arguments("\t"), // four spaces
        arguments("    "));
    }

    /**
     * Verifies that {@code tabOut()} writes a line‑break.  The exact indentation
     * characters are implementation‑specific, but a newline must be present.
     */
    @Test
    void tabOutWritesNewline() throws IOException {
        // Increase indentation first so that {@code tabOut()} has something to "out".
        // this will write a newline + indentation
        writer.tabIn();
        // this should write another newline (and reduce indent)
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        // The result must contain at least two newline characters (one from tabIn,
        // one from tabOut).  Using {@code contains} is sufficient for the behavioural
        // contract we are testing.
        long newlineCount = result.chars().filter(ch -> ch == '\n').count();
        assertTrue(newlineCount >= 2, "Expected at least two newline characters after tabIn/tabOut, got: " + newlineCount);
    }

    /**
     * Calls {@code tabOut()} without a preceding {@code tabIn()} and ensures that
     * no exception is thrown and that a newline is still emitted.  The method
     * should be robust against a negative indentation level.
     */
    @Test
    void tabOutWithoutPriorTabInDoesNotThrow() throws IOException {
        // Directly invoke tabOut – the implementation should handle the case
        // where the internal indent counter is already zero.
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        // Even when called at the top level a newline should be written.
        assertTrue(result.contains("\n"), "Expected a newline character after calling tabOut() without prior tabIn()");
    }

    /**
     * Calls {@code tabOut()} multiple times in a row.  The method must remain
     * idempotent with respect to exception throwing and must continue to emit
     * newlines.
     */
    @Test
    void multipleTabOutCallsAreSafe() throws IOException {
        // bring indent level to 1
        writer.tabIn();
        // back to 0
        writer.tabOut();
        // stay at 0 (should not fail)
        writer.tabOut();
        // again
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        // There should be at least three newline characters (one from tabIn and three from tabOut).
        long newlineCount = result.chars().filter(ch -> ch == '\n').count();
        assertTrue(newlineCount >= 4, "Expected at least four newline characters after multiple tabOut calls, got: " + newlineCount);
    }

    /**
     * Parameterised test that checks the concrete characters written by
     * {@code tabOut()} when the writer is configured with different indent
     * strings.  The default configuration uses a tab character; the second
     * case switches to four spaces.
     *
     * @param indentString the string that {@link WriteOptions} should use for a single indent level
     */
    @ParameterizedTest(name = "tabOut writes configured indent \"{0}\"")
    @MethodSource("normalIndentProvider")
    void tabOutWritesConfiguredIndent(String indentString) throws Exception {
        // Use a ByteArrayOutputStream so we can read the exact characters back.
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter localWriter = new JsonWriter(baos2);
        // Adjust the WriteOptions.indent field via reflection.
        Object writeOptions = localWriter.getWriteOptions();
        Field indentField = writeOptions.getClass().getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.set(writeOptions, indentString);
        // Invoke the method under test.
        localWriter.tabOut();
        localWriter.flush();
        String result = baos2.toString(StandardCharsets.UTF_8.name());
        // According to the specification, a single indent string should be emitted.
        assertEquals(indentString, result, "tabOut() should write exactly the configured indent string");
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying {@link Writer}
     * is propagated by {@code tabOut()}.
     */
    @Test
    void tabOutPropagatesIOExceptionFromUnderlyingWriter() throws Exception {
        // A Writer that always throws IOException on any write operation.
        Writer failingWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void flush() throws IOException {
                /* no‑op */
            }

            @Override
            public void close() throws IOException {
                /* no‑op */
            }
        };
        // Construct a JsonWriter and replace its private 'out' field with the failing writer.
        JsonWriter brokenWriter = new JsonWriter(new ByteArrayOutputStream());
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(brokenWriter, failingWriter);
        assertThrows(IOException.class, brokenWriter::tabOut, "tabOut() should propagate IOException from the underlying Writer");
    }

    /**
     * If the internal {@code out} field is {@code null}, calling {@code tabOut()}
     * must result in a {@link NullPointerException}.  This situation can arise
     * when a {@code JsonWriter} is instantiated with a {@code null} writer.
     */
    @Test
    void tabOutWithNullWriterThrowsNullPointerException() throws Exception {
        JsonWriter nullWriter = new JsonWriter(new ByteArrayOutputStream());
        // Force the private writer reference to null.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(nullWriter, null);
        assertThrows(NullPointerException.class, nullWriter::tabOut, "Calling tabOut() when the internal Writer is null should throw NPE");
    }

    /**
     * After {@link JsonWriter#close()} the underlying stream is closed.
     * Subsequent calls to {@code tabOut()} must throw an {@link IOException}.
     */
    @Test
    void tabOutAfterCloseThrowsIOException() throws IOException {
        // close the writer created in @BeforeEach
        writer.close();
        assertThrows(IOException.class, writer::tabOut, "Calling tabOut() after the JsonWriter has been closed should throw IOException");
    }
}
