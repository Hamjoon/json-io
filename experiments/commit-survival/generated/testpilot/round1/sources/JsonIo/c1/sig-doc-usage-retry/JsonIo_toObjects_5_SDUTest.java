package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SDUTest {

    /**
     * Verify that a JsonObject produced by JsonIo (with the
     * {@code returnAsJsonObjects()} option) can be turned back into the original
     * Java object using {@code JsonIo.toObjects(JsonObject, ReadOptions, Class)}.
     */
    @Test
    public void testToObjects() {
        // --- arrange ---------------------------------------------------------
        Person original = new Person("Alice", 30);

        // Produce a JsonObject representation of the Person instance.
        // The WriteOptionsBuilder is configured to return JsonObjects instead of a JSON string.
        JsonObject jsonObject = JsonIo.toJson(
                original,
                new WriteOptionsBuilder()
                        .returnAsJsonObjects(true)   // <-- fixed method call
                        .build());

        // --- act -------------------------------------------------------------
        // Convert the JsonObject back to a Person instance.  No special ReadOptions are required.
        Person roundTrip = JsonIo.toObjects(jsonObject, (ReadOptions) null, Person.class);

        // --- assert -----------------------------------------------------------
        // The round‑tripped instance must be equal to the original.
        assertEquals("The deserialized Person should be equal to the original", original, roundTrip);
        // The JsonObject must contain the type metadata that JsonIo uses internally.
        assertTrue("JsonObject should contain a type hint", jsonObject.containsKey(JsonIo.TYPE));
    }

    // -----------------------------------------------------------------------
    // Simple POJO used for the test.  It implements equals()/hashCode() so that
    // we can compare the original and the deserialized instances.
    // -----------------------------------------------------------------------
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

        // Getters / setters (JsonIo uses reflection, but they are helpful for readability)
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
