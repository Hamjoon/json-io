package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SDUTest {

    /** Simple POJO used for deserialization */
    public static class Employee {
        public String name;
        public int age;

        // default constructor required by JsonIo
        public Employee() { }
    }

    /** InputStream that records whether close() was called */
    private static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // JSON representing an Employee instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        byte[] bytes = json.getBytes("UTF-8");

        // Wrap the bytes in a tracking InputStream so we can verify that JsonIo closes it
        TrackingInputStream in = new TrackingInputStream(bytes);

        // Call the method under test – using default ReadOptions (null) and explicit root type
        Employee emp = JsonIo.toObjects(in, (ReadOptions) null, Employee.class);

        // Verify the deserialized object
        assertNotNull("Deserialized employee should not be null", emp);
        assertEquals("Name should be deserialized correctly", "Alice", emp.name);
        assertEquals("Age should be deserialized correctly", 30, emp.age);

        // Verify that the InputStream was closed by JsonIo (default behavior)
        assertTrue("InputStream should be closed after toObjects", in.isClosed());
    }
}
