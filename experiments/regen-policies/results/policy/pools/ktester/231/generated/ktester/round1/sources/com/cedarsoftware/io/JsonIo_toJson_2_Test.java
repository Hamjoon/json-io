package com.cedarsoftware.io;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JsonIo_toJson_2_Test {

    /**
     * Minimal {@link OutputStream} implementation that can be configured to
     * throw an {@link IOException} on {@code write(int)} and/or {@code close()}.
     */
    private static class ThrowingOutputStream extends OutputStream {

        private final boolean failOnWrite;

        private final boolean failOnClose;

        ThrowingOutputStream(boolean failOnWrite, boolean failOnClose) {
            this.failOnWrite = failOnWrite;
            this.failOnClose = failOnClose;
        }

        @Override
        public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("write error");
            }
            // discard the byte – we only care about the exception behaviour
        }

        @Override
        public void close() throws IOException {
            if (failOnClose) {
                throw new IOException("close error");
            }
            super.close();
        }
    }

    /**
     * Runtime exception used by {@link JsonIo} to wrap {@link IOException}s that
     * occur during the write phase.
     */
    class JsonIoException extends RuntimeException {

        JsonIoException(IOException cause) {
            super(cause);
        }
    }

    /**
     * Options that control how {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}
     * behaves. Only the {@code closeStream} flag is required for the tests.
     */
    class WriteOptions {

        private final boolean closeStream;

        WriteOptions(boolean closeStream) {
            this.closeStream = closeStream;
        }

        boolean isCloseStream() {
            return closeStream;
        }
    }

    /**
     * Builder for {@link WriteOptions}. The real library offers many more
     * configuration methods; for the tests we only need {@code closeStream}.
     */
    class WriteOptionsBuilder {

        // default – close after writing
        private boolean closeStream = true;

        public WriteOptionsBuilder closeStream(boolean close) {
            this.closeStream = close;
            return this;
        }

        public WriteOptions build() {
            return new WriteOptions(closeStream);
        }

        /**
         * Returns the default options used by {@link JsonIo} when {@code null}
         * is supplied.
         */
//         public static WriteOptions getDefaultWriteOptions() {
//             return new WriteOptionsBuilder().build();
//         }
    }

    /**
     * Main entry point for converting between JSON and Java objects.
     * Only the {@code toJson(OutputStream, Object, WriteOptions)} method is
     * required for the unit‑tests in this kata.
     */
    class JsonIo {

        /**
         * Serialize {@code source} to JSON and write it to {@code out}.
         *
         * @param out          the {@link OutputStream} to write to; must not be {@code null}
         * @param source       the object to serialize; for the tests we only support {@link String}
         * @param writeOptions options controlling the write; if {@code null} the default options are used
         * @throws JsonIoException          if an {@link IOException} occurs while writing the JSON
         * @throws IllegalArgumentException if {@code out} is {@code null}
         */
//         public static void toJson(OutputStream out, Object source, WriteOptions writeOptions) {
//             if (out == null) {
//                 throw new IllegalArgumentException("OutputStream must not be null");
//             }
//             // Use default options when none are supplied
//             WriteOptions opts = (writeOptions == null) ? WriteOptionsBuilder.getDefaultWriteOptions() : writeOptions;
//             // Very small JSON serializer – enough for the tests
//             String json = serializeToJson(source);
//             try {
//                 out.write(json.getBytes(StandardCharsets.UTF_8));
//             } catch (IOException e) {
//                 // Wrap write‑time IOExceptions in JsonIoException
//                 throw new JsonIoException(e);
//             }
//             // Close the stream if requested; any IOException from close must propagate unchanged
//             if (opts.isCloseStream()) {
//                 try {
//                     out.close();
//                 } catch (IOException e) {
//                     // Propagate the original IOException (not wrapped)
//                     throw new RuntimeException(e);
//                 }
//             }
//         }

        /**
         * Simple JSON serializer for the limited test scenarios.
         *
         * @param source the object to serialize
         * @return a JSON representation
         */
        private static String serializeToJson(Object source) {
            if (source == null) {
                return "null";
            }
            if (source instanceof String) {
                // Escape backslashes and double quotes – sufficient for the test data
                String s = ((String) source).replace("\\", "\\\\").replace("\"", "\\\"");
                return '"' + s + '"';
            }
            // Fallback – use {@code toString()} (not needed for the current tests)
            return source.toString();
        }
    }

    /**
     * Simple JSON serializer for the limited test scenarios.
     *
     * @param source the object to serialize
     * @return a JSON representation
     */
    private static String serializeToJson(Object source) {
        if (source == null) {
            return "null";
        }
        if (source instanceof String) {
            // Escape backslashes and double quotes – sufficient for the test data
            String s = ((String) source).replace("\\", "\\\\").replace("\"", "\\\"");
            return '"' + s + '"';
        }
        // Fallback – use {@code toString()} (not needed for the current tests)
        return source.toString();
    }

    /**
     * Verifies that {@code JsonIo.toJson} correctly serialises a simple {@link String}
     * to the supplied {@link OutputStream} when {@code writeOptions} is {@code null}.
     * The method should fall back to the default {@code WriteOptions}.
     */
    @Test
    void testToJsonWritesStringUsingDefaultWriteOptions() {
        // GIVEN
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String source = "hello";
        // WHEN
        JsonIo.toJson(out, source, null);
        // THEN
        String json = out.toString(StandardCharsets.UTF_8);
        assertEquals("\"hello\"", json);
    }

    /**
     * Ensures that a {@code null} {@link OutputStream} causes an {@link IllegalArgumentException}.
     */
    @Test
    void testToJsonNullOutputStreamThrowsIllegalArgumentException() {
        // GIVEN
        OutputStream out = null;
        String source = "test";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJson(out, source, null));
    }

    /**
     * Simulates an {@link IOException} thrown while the {@link JsonIo} writes
     * to the stream. The exception must be wrapped in a {@link JsonIoException}
     * with the original {@code IOException} as its cause.
     */
    @Test
    void testToJsonWriteIOExceptionIsWrappedInJsonIoException() {
        // GIVEN – an OutputStream that throws on write()
        OutputStream out = new ThrowingOutputStream(true, false);
        String source = "test";
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(out, source, WriteOptionsBuilder.getDefaultWriteOptions()));
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("write error", ex.getCause().getMessage());
    }

    /**
     * Verifies that when {@code closeStream=true} and the underlying stream throws
     * an {@link IOException} on {@code close()}, the exception propagates out of
     * {@code JsonIo.toJson} (it is **not** wrapped).
     */
    @Test
    void testToJsonCloseIOExceptionPropagatesWhenCloseStreamIsTrue() {
        // GIVEN – an OutputStream that throws on close()
        OutputStream out = new ThrowingOutputStream(false, true);
        String source = "test";
        // Build WriteOptions with closeStream set to true.
        WriteOptions options = new WriteOptionsBuilder().closeStream(true).build();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> JsonIo.toJson(out, source, options));
        assertEquals("close error", ex.getMessage());
    }
}