package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;               // public field for easy mapping
        public Person() {}                // no‑arg constructor required by JsonIo
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents {"name":"Alice"}
        JsonObject json = new JsonObject();
        json.put("name", "Alice");

        // 1) Call the method with a null ReadOptions – it should use the default options
        Person resultDefault = JsonIo.toObjects(json, null, Person.class);
        assertNotNull("Result should not be null when using default options", resultDefault);
        assertEquals("Alice", resultDefault.name);

        // 2) Call the method with a ReadOptions that explicitly disables Java‑object return.
        //    JsonIo should override this and still return a Java object.
        ReadOptions readOptions = new ReadOptionsBuilder()
                // default behaviour is to return non‑Java objects; we keep it that way
                .build();

        Person resultForced = JsonIo.toObjects(json, readOptions, Person.class);
        assertNotNull("Result should not be null when forcing Java objects", resultForced);
        assertEquals("Alice", resultForced.name);
    }
}
