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

    /** Simple POJO used for deserialization */
    public static class Person {
        public String name;
        public int age;

        // Needed for JsonIo reflection
        public Person() {}
    }

    /** InputStream that records whether close() has been called */
    private static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        public TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        public boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToJava() throws Exception {
        // ----- happy path: deserialize JSON into a Person instance -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        TrackingInputStream in = new TrackingInputStream(json.getBytes("UTF-8"));
        // Use the builder to obtain a concrete ReadOptions instance (default closeStream = true)
        ReadOptions options = new ReadOptionsBuilder().build();

        // JsonIo.toJava returns a builder; we complete the conversion with asClass(...)
        Person person = JsonIo.toJava(in, options).asClass(Person.class);

        assertNotNull("Deserialized object should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
        assertTrue("InputStream should be closed after toJava completes", in.isClosed());

        // ----- error path: null InputStream should throw IllegalArgumentException -----
        try {
            // Cast null to InputStream to disambiguate the overloaded method
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
