package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SDTest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() throws IOException {
        // --------------------------------------------------------------------
        // 1. Verify normal deserialization with explicit root type (Person)
        // --------------------------------------------------------------------
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        Person p = JsonIo.toObjects(in, null, Person.class);
        assertNotNull("Deserialized object must not be null", p);
        assertEquals("Name field should be deserialized correctly", "Alice", p.name);
        assertEquals("Age field should be deserialized correctly", 30, p.age);

        // By default the stream is closed – any further read should throw IOException
        try {
            in.read();
            fail("Expected IOException because the InputStream should be closed by default");
        } catch (IOException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 2. Verify that ReadOptions can keep the stream open (closeStream = false)
        // --------------------------------------------------------------------
        InputStream in2 = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // ReadOptions is abstract; obtain a concrete instance via its builder.
        ReadOptions opts = ReadOptions.builder()
                                     .setCloseStream(false)
                                     .build();

        Person p2 = JsonIo.toObjects(in2, opts, Person.class);
        assertNotNull("Deserialized object must not be null when using ReadOptions", p2);
        assertEquals("Alice", p2.name);
        assertEquals(30, p2.age);

        // Stream should remain open – reading after deserialization should return EOF (-1) not throw
        int afterRead = in2.read();
        assertEquals("Stream should be at EOF but not closed", -1, afterRead);
    }
}
