package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JSON that matches the Person POJO
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // 1️⃣ Call with a null ReadOptions (default behaviour)
        Person defaultPerson = JsonIo.toObjects(json, null, Person.class);
        assertNotNull("Result should not be null when using default options", defaultPerson);
        assertEquals("Alice", defaultPerson.name);
        assertEquals(30, defaultPerson.age);

        // 2️⃣ Call with a custom ReadOptions instance
        ReadOptions customOptions = new ReadOptionsBuilder()
                .setAllowArrayFormat(true)   // any non‑default option – just to prove the overload works
                .build();

        Person customPerson = JsonIo.toObjects(json, customOptions, Person.class);
        assertNotNull("Result should not be null when using custom options", customPerson);
        assertEquals(defaultPerson.name, customPerson.name);
        assertEquals(defaultPerson.age, customPerson.age);
    }
}
