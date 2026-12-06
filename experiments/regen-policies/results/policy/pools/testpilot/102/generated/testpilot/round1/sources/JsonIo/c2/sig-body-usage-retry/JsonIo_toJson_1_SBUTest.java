package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SBUTest {

    // Simple POJO used for the test
    public static class MyClass {
        public long id;
        public String name;
        private String secret; // should be excluded by includeFields

        public MyClass(long id, String name, String secret) {
            this.id = id;
            this.name = name;
            this.secret = secret;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create an instance with known values
        MyClass obj = new MyClass(1234567890123L, "testName", "shouldBeHidden");

        // Build WriteOptions:
        //   • prettyPrint – to get multi‑line output
        //   • writeLongsAsStrings – to force long values to be quoted
        //   • includeFields – to limit serialization to the two public fields
        Set<String> fields = new HashSet<>(Arrays.asList("id", "name"));
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .includeFields(MyClass.class, fields)
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(obj, options);

        // Assert – the JSON should be pretty printed (contains newlines)
        assertThat("JSON should contain line breaks for pretty printing", json, containsString("\n"));

        // Assert – the long field must be rendered as a JSON string (quoted)
        assertThat("Long field should be quoted as a string", json, containsString("\"id\":\"1234567890123\""));

        // Assert – the name field must be present and correctly quoted
        assertThat("Name field should be present", json, containsString("\"name\":\"testName\""));

        // Assert – the secret field must NOT be present because we limited the fields
        assertThat("Secret field must be omitted", json, not(containsString("secret")));

        // Optional: verify overall structure (starts with { and ends with })
        assertTrue("JSON should start with '{' and end with '}'",
                json.trim().startsWith("{") && json.trim().endsWith("}"));
    }
}
