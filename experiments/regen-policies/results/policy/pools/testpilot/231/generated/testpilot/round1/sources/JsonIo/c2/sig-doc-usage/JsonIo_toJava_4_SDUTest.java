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
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** InputStream that records whether close() has been called */
    private static class TrackingInputStream extends ByteArrayInputStream {
        boolean closed = false;

        TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1. Prepare JSON representing a Person instance
        // -----------------------------------------------------------------
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_4_SDUTest$Person\",\"name\":\"Alice\",\"age\":30}";
        // The @type entry is required by JsonIo when deserialising to a concrete class.
        // If the library is configured to not require type information, the test can be
        // adjusted accordingly. For the purpose of this test we include it.

        // -----------------------------------------------------------------
        // 2. Create a tracking InputStream and default ReadOptions
        // -----------------------------------------------------------------
        TrackingInputStream in = new TrackingInputStream(json.getBytes());
        ReadOptions opts = new ReadOptionsBuilder().build();

        // -----------------------------------------------------------------
        // 3. Perform the conversion
        // -----------------------------------------------------------------
        Person result = JsonIo.toJava(in, opts).asClass(Person.class);

        // -----------------------------------------------------------------
        // 4. Verify the deserialized object
        // -----------------------------------------------------------------
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);

        // -----------------------------------------------------------------
        // 5. Verify that the InputStream was closed by default
        // -----------------------------------------------------------------
        assertTrue("InputStream should be closed after toJava()", in.closed);

        // -----------------------------------------------------------------
        // 6. Verify that passing a null InputStream throws IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            JsonIo.toJava((InputStream) null, opts);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
