package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonReader#readObject(java.lang.reflect.Type)} method.
 */
public class JsonReader_readObject_2_SBDTest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // -----------------------------------------------------------------
        // 1. Normal deserialization – JSON string → Person instance
        // -----------------------------------------------------------------
        String json = "{\"name\":\"Bob\",\"age\":25}";
        JsonReader reader = new JsonReader(new ReadOptions(json));
        Person person = reader.readObject(Person.class);

        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Name should be deserialized correctly", "Bob", person.name);
        assertEquals("Age should be deserialized correctly", 25, person.age);

        // -----------------------------------------------------------------
        // 2. Passing a null root type – should result in a JsonIoException
        // -----------------------------------------------------------------
        JsonReader nullRootReader = new JsonReader(new ReadOptions(json));
        try {
            nullRootReader.readObject(null);
            fail("Expected JsonIoException when root type is null");
        } catch (Exception e) {
            // JsonReader validates the root type and throws a JsonIoException (or a subclass of RuntimeException)
            assertThat("Exception type should be JsonIoException or its subclass",
                    e, Matchers.instanceOf(JsonIoException.class));
            assertThat("Exception message should mention root type",
                    e.getMessage().toLowerCase(), Matchers.containsString("root"));
        }
    }
}
