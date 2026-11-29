package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDTest {

    /** Simple POJO used for deserialization */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    /** InputStream that records whether close() has been called */
    public static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        public TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            super.close();
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToJava() {
        // ----- Normal deserialization and automatic stream closing -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        TrackingInputStream trackingIn = new TrackingInputStream(bytes);

        // Use default ReadOptions (null) – JsonIo should close the stream after reading
        Person person = JsonIo.toJava(trackingIn, (ReadOptions) null).asClass(Person.class);

        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
        assertTrue("InputStream should be closed after toJava()", trackingIn.isClosed());

        // ----- IllegalArgumentException when InputStream is null -----
        try {
            // Cast null to InputStream to disambiguate the overloaded toJava method
            JsonIo.toJava((InputStream) null, (ReadOptions) null);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
