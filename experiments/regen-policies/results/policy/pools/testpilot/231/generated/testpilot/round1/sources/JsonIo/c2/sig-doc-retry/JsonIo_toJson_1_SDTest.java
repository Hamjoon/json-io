package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDTest {

    // Simple POJO used for serialization tests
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
        // 1. Serialize with custom WriteOptions (pretty‑print + minimal type info)
        // -----------------------------------------------------------------
        Person p = new Person("Alice", 30);
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)               // enable pretty printing (newlines, indentation)
                .showTypeInfoMinimal()           // include minimal @type information
                .build();

        String prettyJson = JsonIo.toJson(p, opts);

        // Verify that pretty printing produced line breaks
        assertThat("Pretty JSON should contain line breaks", prettyJson, containsString("\n"));
        // Verify that minimal type info is present (e.g., "@type")
        assertThat("Pretty JSON should contain type metadata", prettyJson, containsString("@type"));
        // Verify that the actual data fields are present
        assertThat(prettyJson, both(containsString("\"name\"")).and(containsString("\"Alice\"")));
        assertThat(prettyJson, both(containsString("\"age\"")).and(containsString("30")));

        // -----------------------------------------------------------------
        // 2. Serialize with default options (null WriteOptions)
        // -----------------------------------------------------------------
        String defaultJson = JsonIo.toJson(p, null);

        // Default serialization should be compact (no line breaks)
        assertThat("Default JSON should be compact (no line breaks)", defaultJson, not(containsString("\n")));
        // Default serialization DOES include type metadata (JsonIo adds minimal type info by default)
        assertThat("Default JSON should contain type metadata", defaultJson, containsString("@type"));
        // Data fields must still be present
        assertThat(defaultJson, both(containsString("\"name\"")).and(containsString("\"Alice\"")));
        assertThat(defaultJson, both(containsString("\"age\"")).and(containsString("30")));
    }
}
