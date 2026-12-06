package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_2_SBUTest {

    // Simple POJO used for JSON serialization
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /**
     * Helper OutputStream that delegates all writes to an underlying
     * ByteArrayOutputStream while remembering whether {@code close()} was called.
     */
    private static class CloseTrackingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        public boolean isClosed() {
            return closed;
        }

        public String getString(String charset) throws IOException {
            return delegate.toString(charset);
        }
    }

    @Test
    public void testToJson() throws Exception {
        // -------------------------------------------------
        // 1) Verify JSON content and that the stream is closed when closeStream=true
        // -------------------------------------------------
        Person p = new Person("John", 30);

        CloseTrackingOutputStream outClose = new CloseTrackingOutputStream();

        WriteOptions optsClose = new WriteOptionsBuilder()
                .prettyPrint(true)   // make output readable
                .closeStream(true)    // request the stream to be closed
                .build();

        JsonIo.toJson(outClose, p, optsClose);

        // Verify that close() was invoked
        assertThat("Stream should be closed when closeStream=true", outClose.isClosed(), is(true));

        // Verify JSON content (pretty‑printed)
        String json = outClose.getString("UTF-8");
        assertThat(json, startsWith("{"));
        assertThat(json, endsWith("}"));
        // pretty‑print adds spaces around ':' and commas, check for those patterns
        assertThat(json, containsString("\"name\" : \"John\""));
        assertThat(json, containsString("\"age\" : 30"));

        // -------------------------------------------------
        // 2) Verify that the stream is NOT closed when closeStream=false
        // -------------------------------------------------
        CloseTrackingOutputStream outNoClose = new CloseTrackingOutputStream();

        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .prettyPrint(false) // compact output
                .closeStream(false) // do NOT close the stream
                .build();

        JsonIo.toJson(outNoClose, p, optsNoClose);

        // close() should never be called
        assertThat("Stream should NOT be closed when closeStream=false", outNoClose.isClosed(), is(false));

        // Ensure all buffered data is flushed before reading
        outNoClose.flush();

        // Verify compact JSON content
        String json2 = outNoClose.getString("UTF-8");
        // compact form has no spaces around ':' and no line breaks
        assertThat(json2, is("{\"name\":\"John\",\"age\":30}"));
    }
}
