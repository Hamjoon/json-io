package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;

        // default constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() {
        // Arrange – create a POJO and turn it into a JsonObject using JsonIo
        Person original = new Person("Alice", 30);

        // Build default write options (no special features)
        WriteOptions writeOptions = new WriteOptionsBuilder().build();

        // Convert the POJO to a JsonObject
        JsonObject jsonObject = JsonIo.toJson(original, writeOptions); // JsonObject representation

        // Build default read options (no special features)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – convert the JsonObject back to a Java object via JsonIo.toJava(...)
        Person roundTrip = JsonIo.toJava(jsonObject, readOptions).asClass(Person.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized Person should equal the original", original, roundTrip);
        // Additional field‑level checks for clarity
        assertEquals("Name field should be preserved", original.getName(), roundTrip.getName());
        assertEquals("Age field should be preserved", original.getAge(), roundTrip.getAge());
    }
}
