package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SBDUTest {

    /** Simple POJO used for the test */
    public static class MyClass {
        public int a;
        public String b;
        public long c;

        public MyClass(int a, String b, long c) {
            this.a = a;
            this.b = b;
            this.c = c;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create an instance with known values
        MyClass source = new MyClass(42, "secret", 1234567890123L);

        // Build write options:
        //  * prettyPrint – makes the output multi‑line with indentation
        //  * writeLongsAsStrings – forces long values to be quoted
        //  * includeFields – limits the serialized fields to "a" and "c"
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .includeFields(MyClass.class, "a", "c")
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(source, options);

        // Assert – the JSON should contain only the selected fields
        assertThat(json, allOf(
                containsString("\"a\" : 42"),
                containsString("\"c\" : \"1234567890123\"") // long written as a quoted string
        ));

        // The excluded field "b" must not appear
        assertThat(json, not(containsString("b")));

        // Pretty‑print should introduce newlines and indentation
        // (at least one newline after the opening brace)
        assertTrue("Expected pretty‑printed JSON to contain line breaks", json.contains("\n"));
        // Verify that indentation (two spaces) appears before a field name
        assertTrue("Expected indentation before field names", json.contains("  \"a\""));
    }
}
