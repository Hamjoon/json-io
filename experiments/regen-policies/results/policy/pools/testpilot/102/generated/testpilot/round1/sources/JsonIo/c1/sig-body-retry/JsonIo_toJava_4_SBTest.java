package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBTest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // equals / hashCode for easy assertion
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
        // Arrange – create a JSON representation of a Person
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = WriteOptions.builder().build();   // default write options
        String json = JsonIo.toJson(original, writeOptions);          // produce valid JSON

        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – read the object back using the overload that supplies default read options
        Object result = JsonIo.toJava(in);
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a Person", result instanceof Person);

        Person deserialized = (Person) result;

        // Assert – the deserialized object matches the original
        assertEquals("Deserialized Person should equal the original", original, deserialized);
    }
}
