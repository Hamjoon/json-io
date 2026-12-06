package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonReader_toJava_3_SUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by Json-io
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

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
        // Json-io requires the fully‑qualified class name in the @type field.
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonReader_toJava_3_SUTest$Person\",\"name\":\"Bob\",\"age\":25}";

        // Build default read options (no special features needed for this test)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Create the JsonReader instance with the JSON string and options
        JsonReader reader = new JsonReader(json, options);

        // Invoke the method under test: convert the JSON to a Person instance.
        // The second argument (root) may be null – JsonReader will use the parsed JSON string.
        Object result = reader.toJava((Type) Person.class, null);

        // Verify that the result is a Person and that its fields match the JSON.
        assertThat(result, instanceOf(Person.class));
        Person expected = new Person("Bob", 25);
        assertEquals(expected, result);
    }
}
