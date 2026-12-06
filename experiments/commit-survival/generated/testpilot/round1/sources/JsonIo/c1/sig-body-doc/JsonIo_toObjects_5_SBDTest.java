package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (used by JsonIo via reflection)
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
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() {
        // 1. Create a POJO instance.
        Person original = new Person("Alice", 30);

        // 2. Serialize the POJO to a JSON string.
        String json = JsonIo.toJson(original);

        // 3. Parse the JSON string back into a JsonObject (Map‑of‑Maps) using the
        //    returnAsJsonObjects option.
        ReadOptions jsonObjectOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        JsonObject jsonObject = JsonIo.toObjects(json, jsonObjectOptions, JsonObject.class);

        // 4. Convert the JsonObject back into a concrete Person instance using the
        //    toObjects(JsonObject, ReadOptions, Class<T>) overload.
        Person roundTrip = JsonIo.toObjects(jsonObject, null, Person.class);

        // 5. Verify that the round‑tripped object is equal to the original.
        assertEquals("Round‑tripped Person should be equal to the original", original, roundTrip);
    }
}
