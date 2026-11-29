package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo for deserialization (not used here but good practice)
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // -----------------------------------------------------------------
        // 1. Serialize with custom WriteOptions that request minimal type info.
        // -----------------------------------------------------------------
        WriteOptions options = new WriteOptionsBuilder()
                .showTypeInfoMinimal()   // include @type for non‑primitive objects
                .build();

        Person alice = new Person("Alice", 30);
        String jsonWithType = JsonIo.toJson(alice, options);

        // The JSON should contain the type marker, the field names and values.
        assertThat("JSON should contain the @type marker", jsonWithType,
                Matchers.containsString("@type"));
        assertThat("JSON should contain the class name of Person", jsonWithType,
                Matchers.containsString(Person.class.getName()));
        assertThat("JSON should contain the name field", jsonWithType,
                Matchers.containsString("Alice"));
        assertThat("JSON should contain the age field", jsonWithType,
                Matchers.containsString("30"));

        // -----------------------------------------------------------------
        // 2. Serialize with default options (null) – type information is included by default.
        // -----------------------------------------------------------------
        Person bob = new Person("Bob", 25);
        String jsonDefault = JsonIo.toJson(bob, null);

        // The default JSON includes the @type marker (JsonIo adds type info when no options are supplied).
        assertThat("Default JSON must contain @type", jsonDefault,
                Matchers.containsString("@type"));
        // It should also contain the fully‑qualified class name.
        assertThat("Default JSON should contain the class name", jsonDefault,
                Matchers.containsString(Person.class.getName()));
        // It should still contain the field data.
        assertThat("Default JSON should contain the name field", jsonDefault,
                Matchers.containsString("Bob"));
        assertThat("Default JSON should contain the age field", jsonDefault,
                Matchers.containsString("25"));
    }
}
