package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_5_STest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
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
            int result = (name == null ? 0 : name.hashCode());
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() {
        // Arrange – create a POJO and serialize it to a JsonObject
        Person original = new Person("Alice", 30);

        // JsonIo now requires explicit WriteOptions for toJson
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);   // JSON string

        // Parse the JSON string back into a JsonObject (the library returns a JsonObject for JSON objects)
        JsonObject jsonObject = (JsonObject) JsonIo.fromJson(json);

        // Default read options are fine for this test
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – convert the JsonObject back to a Java object
        Object result = JsonIo.toJava(jsonObject, readOptions);

        // Assert – the result should be a Person equal to the original instance
        assertTrue("Result should be an instance of Person", result instanceof Person);
        assertEquals("Deserialized Person should equal the original", original, result);
    }
}
