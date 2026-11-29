package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder;   // <-- added import
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person() {} // default ctor for JsonIo

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // -------------------------------------------------
        // 1. Serialize with default (null) WriteOptions
        // -------------------------------------------------
        Person p = new Person("John", 30);
        String jsonDefault = JsonIo.toJson(p, null);

        // The JSON should contain the fields but no type metadata
        assertNotNull("Resulting JSON must not be null", jsonDefault);
        assertTrue("JSON should contain the name field", jsonDefault.contains("\"name\":\"John\""));
        assertTrue("JSON should contain the age field", jsonDefault.contains("\"age\":30"));
        assertFalse("JSON should NOT contain type information when default options are used",
                jsonDefault.contains("@type"));

        // -------------------------------------------------
        // 2. Serialize with pretty‑print and minimal type info
        // -------------------------------------------------
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .showTypeInfoMinimal()
                .build();

        String jsonPretty = JsonIo.toJson(p, options);

        assertNotNull("Pretty JSON must not be null", jsonPretty);
        // pretty‑print adds newlines and indentation
        assertTrue("Pretty JSON should contain line breaks", jsonPretty.contains("\n"));
        // minimal type info adds a @type entry with the fully‑qualified class name
        String expectedType = Person.class.getName(); // e.g. com.cedarsoftware.io.JsonIo_toJson_1_SDTest$Person
        assertTrue("Pretty JSON should contain type metadata",
                jsonPretty.contains("\"@type\":\"" + expectedType + "\""));
        // fields must still be present
        assertTrue("Pretty JSON should contain the name field", jsonPretty.contains("\"name\":\"John\""));
        assertTrue("Pretty JSON should contain the age field", jsonPretty.contains("\"age\":30"));

        // -------------------------------------------------
        // 3. Round‑trip verification (optional sanity check)
        // -------------------------------------------------
        // Deserialize the pretty JSON back to a Person and verify values
        Person roundTrip = (Person) JsonIo.toJava(jsonPretty, new ReadOptionsBuilder().build());
        assertNotNull("Deserialized object must not be null", roundTrip);
        assertEquals("Name should survive round‑trip", "John", roundTrip.name);
        assertEquals("Age should survive round‑trip", 30, roundTrip.age);
    }
}
