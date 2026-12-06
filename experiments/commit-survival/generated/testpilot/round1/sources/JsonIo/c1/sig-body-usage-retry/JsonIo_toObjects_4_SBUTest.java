package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int id;

        // No‑arg constructor required by JsonIo
        public Employee() {}

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return id == employee.id && Objects.equals(name, employee.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, id);
        }
    }

    /** InputStream that records whether close() has been invoked. */
    private static class CloseDetectingInputStream extends InputStream {
        private final InputStream delegate;
        private boolean closed = false;

        CloseDetectingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public int read(byte[] b) throws IOException {
            return delegate.read(b);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return delegate.read(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a POJO and serialize it to JSON
        Employee original = new Employee("Alice", 42);
        // JsonIo now requires a WriteOptions instance; use the default builder.
        WriteOptions writeOptions = WriteOptionsBuilder.withDefaults().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Wrap the JSON bytes in a stream that can tell us when close() is called
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes("UTF-8"));
        CloseDetectingInputStream detectingStream = new CloseDetectingInputStream(bais);

        // Use default ReadOptions (closeStream defaults to true)
        ReadOptions readOptions = null; // let JsonIo pick the defaults

        // Act – deserialize from the stream
        Employee deserialized = JsonIo.toObjects(detectingStream, readOptions, Employee.class);

        // Assert – the object round‑trips correctly
        assertEquals("Deserialized object should equal the original", original, deserialized);

        // Assert – the stream was closed because the default ReadOptions closeStream = true
        assertTrue("InputStream should have been closed by JsonIo", detectingStream.isClosed());
    }
}
