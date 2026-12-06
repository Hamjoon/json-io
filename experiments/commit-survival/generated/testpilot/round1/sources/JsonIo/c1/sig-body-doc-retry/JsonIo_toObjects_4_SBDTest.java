package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    /** InputStream that records whether close() has been called. */
    private static class CloseTrackingInputStream extends InputStream {
        private final InputStream delegate;
        private boolean closed = false;

        CloseTrackingInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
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
        // Prepare a POJO and its JSON representation.
        Person original = new Person("Alice", 30);
        WriteOptions writeOpts = WriteOptionsBuilder.builder().build();
        String json = JsonIo.toJson(original, writeOpts);
        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);

        // ---------- Scenario 1: closeStream = true ----------
        CloseTrackingInputStream inClose = new CloseTrackingInputStream(jsonBytes);
        ReadOptions optsClose = ReadOptions.builder().closeStream(true).build();

        Person fromJsonClose = JsonIo.toObjects(inClose, optsClose, Person.class);
        assertEquals("Deserialized object must equal the original", original, fromJsonClose);
        assertTrue("InputStream should have been closed when closeStream=true", inClose.isClosed());

        // ---------- Scenario 2: closeStream = false ----------
        CloseTrackingInputStream inNoClose = new CloseTrackingInputStream(jsonBytes);
        ReadOptions optsNoClose = ReadOptions.builder().closeStream(false).build();

        Person fromJsonNoClose = JsonIo.toObjects(inNoClose, optsNoClose, Person.class);
        assertEquals("Deserialized object must equal the original", original, fromJsonNoClose);
        assertFalse("InputStream should remain open when closeStream=false", inNoClose.isClosed());

        // Verify that the stream is still readable when not closed.
        int firstByte = inNoClose.read();
        assertTrue("Stream should still be readable after toObjects with closeStream=false", firstByte != -1);
    }
}
