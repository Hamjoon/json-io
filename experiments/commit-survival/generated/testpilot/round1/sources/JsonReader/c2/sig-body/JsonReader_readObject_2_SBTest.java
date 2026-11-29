package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonReader#readObject(Class)} covering normal deserialization,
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
        JsonReader personReader = new JsonReader(personJson);
        Person person = personReader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Alice", person.name);

        // 2️⃣ Primitive conversion (JSON number → Integer)
        JsonReader intReader = new JsonReader("123");
        Integer intValue = intReader.readObject(Integer.class);
        assertEquals(Integer.valueOf(123), intValue);

        // 3️⃣ Type‑mismatch should raise JsonIoException with a clear message
        JsonReader mismatchReader = new JsonReader("\"not a number\"");
        try {
            // Attempt to read a String JSON as a Double – should fail
            mismatchReader.readObject(Double.class);
            fail("Expected JsonIoException due to return type mismatch");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the mismatch
            assertThat(e.getMessage(), Matchers.containsString("Return type mismatch"));
        }
    }
}
