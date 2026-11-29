package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters (JsonIo uses reflection, but they are helpful for assertions)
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
        // -----------------------------------------------------------------
        // 1. Serialize a Person instance to JSON, then parse it back as a
        //    JsonObject using the "returnAsJsonObjects" option.
        // -----------------------------------------------------------------
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Parse JSON into a JsonObject representation
        JsonObject jsonObject = JsonIo.toJava(
                json,
                new ReadOptionsBuilder()
                        .returnAsJsonObjects()
                        .build())
                .asClass(JsonObject.class);

        // -----------------------------------------------------------------
        // 2. Convert the JsonObject back to a Person instance using the
        //    overloaded toJava(JsonObject, ReadOptions) method.
        // -----------------------------------------------------------------
        Person roundTrip = JsonIo.toJava(
                jsonObject,
                new ReadOptionsBuilder().build())
                .asClass(Person.class);

        // Verify that the round‑tripped object matches the original.
        assertEquals("Name should be preserved through the two‑phase conversion",
                original.getName(), roundTrip.getName());
        assertEquals("Age should be preserved through the two‑phase conversion",
                original.getAge(), roundTrip.getAge());
        assertEquals("Full object equality should hold", original, roundTrip);

        // -----------------------------------------------------------------
        // 3. Verify that passing a null JsonObject results in an
        //    IllegalArgumentException as documented.
        // -----------------------------------------------------------------
        try {
            JsonIo.toJava((JsonObject) null, new ReadOptionsBuilder().build());
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do.
        }
    }
}
