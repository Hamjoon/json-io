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
        public String name;               // public field for json‑io default mapping
        public Person() {}                // no‑arg constructor required
    }

    @Test
    public void testReadObject() {
        // 1. Normal object deserialization
        JsonReader objectReader = new JsonReader("{\"name\":\"Alice\"}");
        Person person = objectReader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Alice", person.name);

        // 2. Primitive conversion (String JSON → Integer)
        JsonReader intReader = new JsonReader("123");
        Integer number = intReader.readObject(Integer.class);
        assertEquals(Integer.valueOf(123), number);

        // 3. Type‑mismatch should raise JsonIoException with a clear message
        JsonReader mismatchReader = new JsonReader("\"not-a-number\"");
        try {
            mismatchReader.readObject(Integer.class);
            fail("Expected JsonIoException due to return type mismatch");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Return type mismatch"));
        }
    }
}
