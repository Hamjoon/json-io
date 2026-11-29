package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBTest {

    @Test
    public void testToObjects() {
        // Arrange: create a simple POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        // JsonIo.toJson requires a WriteOptions argument in the version used for the test
        String json = JsonIo.toJson(original, WriteOptions.builder().build());

        // Act: deserialize the JSON back to a Person using toObjects
        // The version used provides a no‑arg constructor for ReadOptions
        Person deserialized = JsonIo.toObjects(json, new ReadOptions(), Person.class);

        // Assert: the deserialized object should be equal to the original
        assertEquals(original, deserialized);
    }

    // Simple POJO used for the test
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters (optional for JsonIo but good practice)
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

        // Equality based on fields
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && (name != null ? name.equals(person.name) : person.name == null);
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }
}
