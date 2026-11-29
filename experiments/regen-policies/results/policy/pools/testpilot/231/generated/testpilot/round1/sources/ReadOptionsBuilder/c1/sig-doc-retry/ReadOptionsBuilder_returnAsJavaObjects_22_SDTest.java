package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Test that {@link ReadOptionsBuilder#returnAsJavaObjects()} causes JsonReader to
 * deserialize JSON back into the original Java type rather than a generic {@link Map}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testReturnAsJavaObjects() {
        // -----------------------------------------------------------------
        // Arrange – create a POJO and serialize it to JSON
        // -----------------------------------------------------------------
        Person original = new Person("Alice", 30);

        // JsonWriter in this version requires a WriteOptions instance.
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonWriter.objectToJson(original, writeOptions);

        // -----------------------------------------------------------------
        // Act – deserialize without any special options (default behaviour)
        // -----------------------------------------------------------------
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        Object defaultResult = JsonReader.jsonToJava(json, defaultOptions);

        // -----------------------------------------------------------------
        // Assert – default result should be a generic Map, not a Person
        // -----------------------------------------------------------------
        assertTrue("Default deserialization should produce a Map",
                defaultResult instanceof Map);

        // -----------------------------------------------------------------
        // Act – deserialize with the returnAsJavaObjects() option enabled
        // -----------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJavaObjects()
                .rootClass(Person.class)   // tell the reader the expected root type
                .build();

        Object javaResult = JsonReader.jsonToJava(json, options);

        // -----------------------------------------------------------------
        // Assert – the result should be an instance of Person and contain the same data
        // -----------------------------------------------------------------
        assertTrue("With returnAsJavaObjects the result should be a Person",
                javaResult instanceof Person);
        Person roundTrip = (Person) javaResult;
        assertEquals("Name should be preserved", original.name, roundTrip.name);
        assertEquals("Age should be preserved", original.age, roundTrip.age);
    }
}
