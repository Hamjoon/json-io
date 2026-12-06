package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDTest {

    /** Simple POJO used for JSON deserialization */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Person() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    /** InputStream that records whether close() has been called */
    private static class TrackCloseInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        TrackCloseInputStream(byte[] buf) {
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
    public void testToJava() throws Exception {
        // --- 1. Normal deserialization -------------------------------------------------
        String json = "{\"name\":\"Alice\",\"age\":30}";
        TrackCloseInputStream in = new TrackCloseInputStream(json.getBytes("UTF-8"));

        // Use default ReadOptions (null) – the stream should be closed after parsing
        Person p = JsonIo.toJava(in, (ReadOptions) null).asClass(Person.class);
        assertNotNull("Deserialized person should not be null", p);
        assertEquals("Alice", p.getName());
        assertEquals(30, p.getAge());
        assertTrue("InputStream should be closed after toJava", in.isClosed());

        // --- 2. Verify that a null InputStream throws IllegalArgumentException ----------
        try {
            // Cast null to InputStream to disambiguate the overloaded toJava methods
            JsonIo.toJava((InputStream) null, (ReadOptions) null);
            fail("Expected IllegalArgumentException for null InputStream");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // --- 3. Verify that custom ReadOptions (e.g., keep stream open) works ----------
        // Re‑create the stream because the previous one is closed
        TrackCloseInputStream in2 = new TrackCloseInputStream(json.getBytes("UTF-8"));
        // Build ReadOptions with closeStream set to false
        ReadOptions opts = ReadOptionsBuilder.builder()
                                             .closeStream(false)
                                             .build();

        Person p2 = JsonIo.toJava(in2, opts).asClass(Person.class);
        assertNotNull(p2);
        assertEquals("Alice", p2.getName());
        assertEquals(30, p2.getAge());
        assertFalse("InputStream should remain open when closeStream(false)", in2.isClosed());

        // Clean up manually
        in2.close();
    }
}
