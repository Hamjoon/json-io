package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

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

        // JsonReader expects an InputStream, so wrap the JSON string.
        InputStream jsonStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(jsonStream, options);

        // Convert the JSON to a Person instance.
        Object result = reader.toJava((Type) Person.class, null);

        // Verify that the result is a Person and that its fields match the JSON.
        assertThat(result, instanceOf(Person.class));
        Person expected = new Person("Bob", 25);
        assertEquals(expected, result);
    }
}
