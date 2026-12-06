package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code JsonIo.toObjects(JsonObject, ReadOptions, Class<T>)} method.
 */
public class JsonIo_toObjects_10_STest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and turn it into a JsonObject
        Person original = new Person("Alice", 30);
        JsonObject jsonObject = JsonIo.toJsonObject(original, new WriteOptions());

        // Act – read the JsonObject back into a Person instance
        ReadOptions options = ReadOptionsBuilder.readOptions().build();
        Person deserialized = JsonIo.toObjects(jsonObject, options, Person.class);

        // Assert – the deserialized object should be equal to the original
        assertEquals("Deserialized object should equal the original", original, deserialized);
        assertThat("Name should be correctly restored", deserialized.name, Matchers.equalTo("Alice"));
        assertThat("Age should be correctly restored", deserialized.age, Matchers.is(30));
    }
}
