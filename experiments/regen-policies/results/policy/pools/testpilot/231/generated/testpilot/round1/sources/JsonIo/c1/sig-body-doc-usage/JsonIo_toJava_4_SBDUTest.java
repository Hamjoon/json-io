package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDUTest {

    /** Simple POJO used for deserialization tests. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJava() {
        // ----- Happy path: deserialize a valid JSON stream -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions opts = new ReadOptionsBuilder().build();

        Person person = JsonIo.toJava(in, opts).asClass(Person.class);
        assertNotNull("Deserialized object should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // ----- Error path: null InputStream should throw IllegalArgumentException -----
        try {
            JsonIo.toJava((InputStream) null, opts);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
