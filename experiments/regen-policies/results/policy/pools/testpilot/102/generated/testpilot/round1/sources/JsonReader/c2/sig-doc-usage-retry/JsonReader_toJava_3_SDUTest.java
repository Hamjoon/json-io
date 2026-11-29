package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDUTest {

    // Simple POJO used for the conversion test
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonReader
        public Person() {}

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
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Build default read options (required by the current JsonReader constructor)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Create a JsonReader with those options
        JsonReader parser = new JsonReader(options);

        // Parse the JSON into the generic Object representation used by JsonReader
        // The generic representation is a Map<String,Object> when the target type is Object.class
        Object root = parser.readObject(Object.class, new StringReader(json));

        // Convert the generic representation to a concrete Person instance
        // The method under test: JsonReader#toJava(Type, Object)
        Type targetType = Person.class;
        Person result = (Person) parser.toJava(targetType, root);

        // Verify that the conversion produced the expected Person object
        Person expected = new Person();
        expected.setName("Alice");
        expected.setAge(30);
        assertEquals("Converted Person does not match expected values", expected, result);
        assertEquals("Name field was not set correctly", "Alice", result.getName());
        assertEquals("Age field was not set correctly", 30, result.getAge());
    }
}
