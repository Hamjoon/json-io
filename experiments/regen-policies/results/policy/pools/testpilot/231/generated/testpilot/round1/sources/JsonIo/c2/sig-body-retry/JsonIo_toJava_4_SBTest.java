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
        String json = JsonIo.toJson(original, WriteOptions.builder().build()); // produce valid JSON

        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – read the object back using the default read options
        Object obj = JsonIo.toJava(in); // uses default ReadOptions internally
        assertNotNull("Deserialized object should not be null", obj);
        assertTrue("Deserialized object should be a Person", obj instanceof Person);

        Person deserialized = (Person) obj;

        // Assert – the deserialized object matches the original
        assertEquals("Deserialized Person should equal the original", original, deserialized);
    }
}
