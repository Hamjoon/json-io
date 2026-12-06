package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBUTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}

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
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1) Verify that a JsonObject root is correctly converted to a Java POJO
        // -----------------------------------------------------------------
        Person original = new Person("Alice", 30);
        // JsonIo.toJson requires a WriteOptions argument
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Parse the JSON as a JsonObject (i.e. return JSON objects, not Java objects)
        Object jsonRoot = JsonIo.toJava(json,
                new ReadOptionsBuilder()
                        .returnAsJsonObjects()   // we want a JsonObject as the root
                        .build())
                .asClass(Object.class);          // the wrapper returns the raw object

        assertTrue("Root should be a JsonObject", jsonRoot instanceof JsonObject);

        // Now create a JsonReader that returns Java objects (default behaviour)
        JsonReader javaReader = new JsonReader(new ReadOptionsBuilder().build());

        // Convert the JsonObject back to a Person instance
        Object javaResult = javaReader.toJava(Person.class, jsonRoot);
        assertTrue("Result should be a Person", javaResult instanceof Person);
        assertEquals("Deserialized Person should equal the original", original, javaResult);

        // -----------------------------------------------------------------
        // 2) Verify that primitive conversion works (String -> Integer)
        // -----------------------------------------------------------------
        Object primitiveResult = javaReader.toJava(Integer.TYPE, "123");
        assertTrue("Result should be an Integer", primitiveResult instanceof Integer);
        assertEquals("Converted integer value should match", 123, primitiveResult);
    }
}
