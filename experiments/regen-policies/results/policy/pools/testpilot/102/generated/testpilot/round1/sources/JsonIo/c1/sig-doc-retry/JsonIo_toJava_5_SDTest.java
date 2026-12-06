package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDTest {

    /** Simple POJO used for conversion verification. */
    public static class Person {
        public String name;
        public int age;

        // JsonIo requires a no‑arg constructor
        public Person() {}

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
        // ------------------------------------------------------------
        // 1️⃣  Build a JsonObject (represented as a Map) that matches Person
        // ------------------------------------------------------------
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // JsonObject is the type expected by JsonIo.toJava(...)
        JsonObject jsonObject = new JsonObject(jsonMap);

        // ------------------------------------------------------------
        // 2️⃣  Create default ReadOptions (no special configuration)
        // ------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build();

        // ------------------------------------------------------------
        // 3️⃣  Convert the JsonObject to a Person instance via the builder
        // ------------------------------------------------------------
        Person result = JsonIo.toJava(jsonObject, options).asClass(Person.class);

        // ------------------------------------------------------------
        // 4️⃣  Verify the conversion produced the expected object
        // ------------------------------------------------------------
        Person expected = new Person();
        expected.name = "Alice";
        expected.age = 30;
        assertEquals("The converted Person does not match the expected values", expected, result);

        // ------------------------------------------------------------
        // 5️⃣  Verify that passing a null JsonObject throws the documented exception
        // ------------------------------------------------------------
        try {
            // Cast null to JsonObject to select the correct overload
            JsonIo.toJava((JsonObject) null, options);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException e) {
            // expected path – nothing to do
        }
    }
}
