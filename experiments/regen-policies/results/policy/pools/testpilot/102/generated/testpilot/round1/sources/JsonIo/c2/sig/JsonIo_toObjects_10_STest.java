package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_STest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters (JsonIo uses reflection, but they are helpful for readability)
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
    public void testToObjects() {
        // Arrange: create a POJO and serialize it to a JsonObject
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = WriteOptions.builder().build();
        JsonObject jsonObject = JsonIo.toJson(original, writeOptions);

        // Act: deserialize the JsonObject back to a Person instance
        ReadOptions readOptions = ReadOptions.builder().build();
        Person deserialized = JsonIo.toObjects(jsonObject, readOptions, Person.class);

        // Assert: the deserialized object should be equal to the original
        assertEquals("Deserialized Person should be equal to the original", original, deserialized);
    }
}
