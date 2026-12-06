package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBDUTest {

    /** Simple POJO used for deserialization verification. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Build default read options (equivalent to passing null)
        ReadOptions opts = new ReadOptionsBuilder().build();

        // Perform the conversion
        Person result = JsonIo.toJava(json, opts).asClass(Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);

        // Additional sanity checks: null JSON should yield a default‑constructed object
        // Cast null to String to disambiguate the overloaded toJava method.
        Person nullResult = JsonIo.toJava((String) null, null).asClass(Person.class);
        assertNotNull("Result should not be null even for null JSON", nullResult);
        // With an empty JSON string the fields remain at their default values
        assertNull(nullResult.name);
        assertEquals(0, nullResult.age);
    }
}
