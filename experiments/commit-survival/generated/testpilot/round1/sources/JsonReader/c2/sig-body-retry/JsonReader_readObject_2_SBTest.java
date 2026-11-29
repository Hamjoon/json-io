package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonReader#readObject(String, Class)} covering normal deserialization,
 * primitive conversion and type‑mismatch error handling.
 */
public class JsonReader_readObject_2_SBTest {

    /** Simple POJO used for JSON → object mapping. */
    public static class Person {
        public String name;
    }

    @Test
    public void testReadObject() {
        // 1️⃣ Normal object deserialization
        String personJson = "{\"name\":\"Alice\"}";
        Person person = JsonReader.readObject(personJson, Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Alice", person.name);

        // 2️⃣ Primitive conversion (JSON number → Integer)
        Integer intValue = JsonReader.readObject("123", Integer.class);
        assertEquals(Integer.valueOf(123), intValue);

        // 3️⃣ Type‑mismatch should raise JsonIoException with a clear message
        try {
            // Attempt to read a String JSON as a Double – should fail
            JsonReader.readObject("\"not a number\"", Double.class);
            fail("Expected JsonIoException due to return type mismatch");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the mismatch
            assertThat(e.getMessage(), Matchers.containsString("Return type mismatch"));
        }
    }
}
