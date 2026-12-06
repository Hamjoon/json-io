package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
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

        // JsonReader parses the JSON into an intermediate representation (a Map)
        JsonReader reader = new JsonReader(json);
        Object intermediate = reader.readObject();

        // Convert the intermediate representation to a concrete Person object
        Object result = reader.toJava(Person.class, intermediate);

        // Verify the conversion produced a Person with the expected state
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.getName());
        assertEquals(30, person.getAge());
    }
}
