package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SUTest {

    // Simple POJO used for the conversion test
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonReader
        public Person() {}

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // JsonReader needs a ReadOptions instance (default options are fine)
        ReadOptions options = new ReadOptions();
        JsonReader reader = new JsonReader(options);

        // Parse the JSON into a generic Map (the intermediate representation)
        @SuppressWarnings("unchecked")
        Map<String, Object> intermediate = reader.readObject(json, Map.class);

        // Convert the intermediate representation to a concrete Person object
        Person result = reader.toJava(Person.class, intermediate);

        // Verify the conversion produced a Person with the expected state
        assertTrue("Result should be an instance of Person", result instanceof Person);
        assertEquals("Alice", result.getName());
        assertEquals(30, result.getAge());
    }
}
