package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJava(JsonObject, ReadOptions)} overload.
 */
public class JsonIo_toJava_5_SBDTest {

    /** Simple POJO used for conversion verification. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ----- Normal conversion from a JsonObject (Map) to a POJO -----
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Bob");
        jsonMap.put("age", 25);

        // JsonObject in json‑io is a subclass of Map, so we can wrap the map directly.
        JsonObject jsonObject = new JsonObject(jsonMap);

        ReadOptions readOptions = new ReadOptionsBuilder().build();

        Person person = JsonIo.toJava(jsonObject, readOptions).asClass(Person.class);
        assertNotNull("Converted person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // ----- Verify that a null JsonObject triggers the documented exception -----
        try {
            // Cast null to JsonObject to disambiguate the overload.
            JsonIo.toJava((JsonObject) null, readOptions);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
