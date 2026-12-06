package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabIn_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * Writer that throws IOException on any write operation.
     */
    private static class FailingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced");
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

    /**
     * Writer that counts how many times any write method is invoked.
     */
    private static class CountingWriter extends Writer {

        int writeCalls = 0;

        private void inc() {
            writeCalls++;
        }

        @Override
        public void write(char[] cbuf, int off, int len) {
            inc();
        }

        @Override
        public void write(int c) {
            inc();
        }

        @Override
        public void write(String str) {
            inc();
        }

        @Override
        public void write(String str, int off, int len) {
            inc();
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Writer that throws {@link IOException} on any write operation.
     */
    private static class FailingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced");
        }
    }

    /**
     * Writer that counts how many times any write method is invoked.
     */
    private static class CountingOutputStream extends OutputStream {

        int writeCalls = 0;

        private void inc() {
            writeCalls++;
        }

        @Override
        public void write(int b) {
            inc();
        }

        @Override
        public void write(byte[] b, int off, int len) {
            inc();
        }
    }

    /**
     * Adapter that forwards {@link OutputStream} writes to a {@link Writer}.
     */
    private static class WriterOutputStream extends OutputStream {

        private final Writer writer;

        WriterOutputStream(Writer writer) {
            this.writer = writer;
        }

        @Override
        public void write(int b) throws IOException {
            writer.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            writer.write(new String(b, off, len, StandardCharsets.UTF_8));
        }

        @Override
        public void flush() throws IOException {
            writer.flush();
        }

        @Override
        public void close() throws IOException {
            writer.close();
        }
    }

    /**
     * Runs before each test – creates a fresh writer that writes to an in‑memory stream.
     */
    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Build WriteOptions with pretty‑print enabled.
        WriteOptions options = new WriteOptionsBuilder().prettyPrint(true).build();
        writer = new JsonWriter(baos, options);
    }

    /**
     * Runs after each test – closes the writer and clears the stream.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        writer.close();
        baos.reset();
    }

    /**
     * Verifies that {@code tabIn()} writes a newline followed by the correct
     * indentation when pretty‑print mode is enabled.
     */
    @Test
    void tabIn_writesNewlineAndIndentation_whenPrettyPrintEnabled() throws IOException {
        writer.tabIn();
        writer.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name());
        String expectedPrefix = "\n  ";
        assertEquals(expectedPrefix, output, "tabIn() should write a newline followed by two spaces for a single indentation level");
    }

    /**
     * A sanity check – calling {@code tabIn()} must not throw an exception
     * even when the writer is constructed with the default options (no pretty‑print).
     */
    @Test
    void tabIn_doesNotThrow_whenPrettyPrintDisabled() {
        // default options → pretty‑print off
        JsonWriter defaultWriter = new JsonWriter(baos);
        Assertions.assertDoesNotThrow(() -> {
            defaultWriter.tabIn();
            defaultWriter.flush();
        });
    }

    @Test
    void tabIn_writesSingleTab_whenCalledOnce() throws IOException {
        writer.tabIn();
        writer.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t", output, "A single call to tabIn() must write exactly one tab character");
    }

    @Test
    void tabIn_writesTwoTabs_whenCalledTwice() throws IOException {
        writer.tabIn();
        writer.tabIn();
        writer.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t\t", output, "Two consecutive calls must produce two tab characters");
    }

    @Test
    void tabIn_propagatesIOException_fromUnderlyingWriter() {
        JsonWriter failingWriter = new JsonWriter(new FailingOutputStream());
        assertThrows(IOException.class, () -> failingWriter.tabIn(), "tabIn() must let IOException from the underlying writer bubble up");
    }

    @ParameterizedTest
    @CsvSource({ "5, 5", "10,10" })
    void tabIn_writesExpectedNumberOfTabs(int calls, int expectedCount) throws IOException {
        for (int i = 0; i < calls; i++) {
            writer.tabIn();
        }
        writer.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t".repeat(expectedCount), output, "tabIn() called %d times should produce %d tab characters".formatted(calls, expectedCount));
    }

    @Test
    void tabIn_appendsTab_afterPreviouslyWrittenContent() throws IOException {
        // Pre‑populate the underlying stream with "abc"
        baos.write("abc".getBytes(StandardCharsets.UTF_8));
        JsonWriter w = new JsonWriter(baos);
        w.tabIn();
        w.flush();
        assertEquals("abc\t", baos.toString(StandardCharsets.UTF_8.name()), "tabIn() must append a tab without overwriting existing data");
    }

    @Test
    void tabIn_throwsIOException_whenWriterAlreadyClosed() throws IOException {
        writer.close();
        assertThrows(IOException.class, () -> writer.tabIn(), "Calling tabIn() on a closed writer must result in IOException");
    }

    @Test
    void tabIn_writesOneHundredTabs_whenCalledOneHundredTimes() throws IOException {
        for (int i = 0; i < 100; i++) {
            writer.tabIn();
        }
        writer.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t".repeat(100), output, "100 calls to tabIn() must produce exactly 100 tab characters");
    }

    @Test
    void tabIn_performsExactlyOneWriteOperation_perInvocation() throws IOException {
        CountingOutputStream cos = new CountingOutputStream();
        JsonWriter w = new JsonWriter(cos);
        w.tabIn();
        w.flush();
        assertEquals(1, cos.writeCalls, "tabIn() should result in exactly one write call on the underlying OutputStream");
    }

    @Test
    void tabIn_throwsNullPointerException_whenWriterIsNull() {
        JsonWriter nullWriter = new JsonWriter((OutputStream) null);
        assertThrows(NullPointerException.class, () -> nullWriter.tabIn(), "Constructing JsonWriter with a null OutputStream must cause tabIn() to throw NPE");
    }
}
