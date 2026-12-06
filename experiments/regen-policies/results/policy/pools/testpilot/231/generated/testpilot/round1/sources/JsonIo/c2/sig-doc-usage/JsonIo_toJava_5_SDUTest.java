package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by Json-io
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (used by Json-io via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && (name != null ? name.equals(person.name) : person.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToJava() {
        // Build a JsonObject (Map) that mimics the structure produced by Json-io
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("@type", Person.class.getName()); // type hint for Json-io
        jsonMap.put("name", "Bob");
        jsonMap.put("age", 25);

        // Normal conversion using default ReadOptions
        ReadOptions opts = new ReadOptionsBuilder().build();
        Person result = JsonIo.toJava(jsonMap, opts).asClass(Person.class);

        // Verify that the fields were correctly populated
        assertEquals("Bob", result.getName());
        assertEquals(25, result.getAge());

        // Verify that the returned object equals a manually constructed instance
        assertEquals(new Person("Bob", 25), result);

        // Verify that passing a null JsonObject throws IllegalArgumentException
        try {
            JsonIo.toJava(null, opts);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
