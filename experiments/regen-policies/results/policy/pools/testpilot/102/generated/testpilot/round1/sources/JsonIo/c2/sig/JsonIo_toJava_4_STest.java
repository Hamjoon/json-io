package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_STest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters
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
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);                     // includes type metadata
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – read the JSON back using the toJava(InputStream, ReadOptions) overload
        ReadOptions options = ReadOptions.builder().build();        // default read options
        Object result = JsonIo.toJava(in, options);

        // Assert – the result should be a Person equal to the original instance
        assertTrue("Deserialized object should be a Person", result instanceof Person);
        Person deserialized = (Person) result;
        assertEquals("Deserialized Person should equal the original", original, deserialized);
    }
}
