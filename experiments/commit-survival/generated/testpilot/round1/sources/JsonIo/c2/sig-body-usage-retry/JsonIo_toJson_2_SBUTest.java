package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBUTest {

    /** Simple POJO used for JSON serialization */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** OutputStream that records whether close() has been called and refuses further writes after close. */
    private static class CloseTrackingOutputStream extends OutputStream {
        private final OutputStream delegate;
        private boolean closed = false;

        CloseTrackingOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            delegate.write(b);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }

        String getContent() throws IOException {
            delegate.flush();
            if (delegate instanceof ByteArrayOutputStream) {
                return ((ByteArrayOutputStream) delegate).toString("UTF-8");
            }
            return "";
        }
    }

    @Test
    public void testToJson() throws Exception {
        // -------------------------------------------------
        // 1) Verify JSON output and that the stream is closed
        // -------------------------------------------------
        Person p = new Person("Alice", 30);
        CloseTrackingOutputStream outClose = new CloseTrackingOutputStream(new ByteArrayOutputStream());

        WriteOptions optsClose = new WriteOptionsBuilder()
                .closeStream(true)          // request the stream to be closed
                .prettyPrint(true)          // make output readable (adds newlines/spaces)
                .build();

        JsonIo.toJson(outClose, p, optsClose);

        // JSON should contain both fields
        String jsonClose = outClose.getContent();
        assertTrue("JSON should contain name field", jsonClose.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain age field", jsonClose.contains("\"age\":30"));
        // prettyPrint adds at least one newline somewhere in the output
        assertTrue("Pretty printed JSON should contain a newline", jsonClose.contains("\n"));

        // Stream must be reported as closed
        assertTrue("OutputStream should be closed when closeStream=true", outClose.isClosed());

        // Attempting to write after close must throw IOException
        try {
            outClose.write('x');
            fail("Expected IOException when writing to a closed stream");
        } catch (IOException ignored) {
            // expected
        }

        // -------------------------------------------------
        // 2) Verify that when closeStream=false the stream stays open
        // -------------------------------------------------
        CloseTrackingOutputStream outOpen = new CloseTrackingOutputStream(new ByteArrayOutputStream());

        WriteOptions optsOpen = new WriteOptionsBuilder()
                .closeStream(false)         // do NOT close the stream
                .build();

        JsonIo.toJson(outOpen, p, optsOpen);

        // Stream must remain open
        assertFalse("OutputStream should remain open when closeStream=false", outOpen.isClosed());

        // We can still write to it without exception
        outOpen.write('Z'); // should succeed

        // Verify that the JSON written is still correct (ignoring pretty‑print)
        String jsonOpen = outOpen.getContent();
        assertTrue("JSON should contain name field", jsonOpen.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain age field", jsonOpen.contains("\"age\":30"));
    }
}
