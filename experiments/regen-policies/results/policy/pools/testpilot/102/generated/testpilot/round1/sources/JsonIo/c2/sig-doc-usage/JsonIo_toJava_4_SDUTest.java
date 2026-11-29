package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDUTest {

    /** Simple POJO used for the test */
    public static class Employee {
        public String name;
        public int age;

        // Needed for JsonIo to instantiate via reflection
        public Employee() {}
    }

    /** InputStream that records whether close() has been called */
    private static class TrackingInputStream extends InputStream {
        private final InputStream delegate;
        private boolean closed = false;

        TrackingInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToJava() throws Exception {
        // JSON that includes the fully‑qualified type name so JsonIo can materialise an Employee
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_4_SDUTest$Employee\",\"name\":\"Alice\",\"age\":25}";

        // ---------- Default behaviour: stream should be closed ----------
        TrackingInputStream defaultStream = new TrackingInputStream(json.getBytes("UTF-8"));
        Employee empDefault = JsonIo.toJava(defaultStream, null).asClass(Employee.class);
        assertNotNull("Employee should not be null", empDefault);
        assertEquals("Alice", empDefault.name);
        assertEquals(25, empDefault.age);
        assertTrue("InputStream should be closed by default", defaultStream.isClosed());

        // ---------- When closeStream(false) is set, the stream stays open ----------
        TrackingInputStream keepOpenStream = new TrackingInputStream(json.getBytes("UTF-8"));
        ReadOptions keepOpenOptions = new ReadOptionsBuilder()
                .closeStream(false)   // keep the stream open after parsing
                .build();

        Employee empKeepOpen = JsonIo.toJava(keepOpenStream, keepOpenOptions).asClass(Employee.class);
        assertNotNull("Employee should not be null when keepOpen option is used", empKeepOpen);
        assertEquals("Alice", empKeepOpen.name);
        assertEquals(25, empKeepOpen.age);
        assertFalse("InputStream should remain open when closeStream(false) is set", keepOpenStream.isClosed());

        // Verify that we can still read from the stream (it should be at EOF)
        int afterRead = keepOpenStream.read();
        assertEquals("After parsing, the stream should be at EOF (read returns -1)", -1, afterRead);
    }
}
