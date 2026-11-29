package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testToJava() {
        // Build a map that mimics the JSON object { "name":"Alice", "age":30 }
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // JsonReader instance – we only need a reader to call the protected toJava method.
        // Use the constructor that accepts ReadOptions (the default options are fine).
        JsonReader reader = new JsonReader(new ReadOptions());

        // Convert the map to a Person instance using the public toJava method.
        Object result = reader.toJava(Person.class, jsonMap);

        // Verify that the conversion produced a Person with the expected values.
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // Also verify that equals works as expected.
        Person expected = new Person();
        expected.name = "Alice";
        expected.age = 30;
        assertEquals("Converted Person should be equal to the expected instance", expected, person);
    }
}
