package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SBDUTest {

    /** Simple POJO used for serialization tests. */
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
        //  * includeFields – limits the JSON to only the selected fields
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                // includeFields expects a Collection<String> in this version of JsonIo
                .includeFields(MyClass.class, Arrays.asList("a", "c"))   // exclude field 'b'
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(source, options);

        // Assert – the JSON should contain only the selected fields
        assertNotNull(json);
        // pretty‑print adds newlines and indentation
        assertThat(json, containsString("\n"));
        // field 'a' must be present with its numeric value (no quotes for int)
        assertThat(json, containsString("\"a\":42"));
        // field 'c' must be present and quoted because of writeLongsAsStrings
        assertThat(json, containsString("\"c\":\"1234567890123\""));
        // field 'b' must NOT be present
        assertThat(json, not(containsString("secret")));
        assertThat(json, not(containsString("\"b\"")));

        // Additionally, verify that the JSON is syntactically valid by parsing it back
        // (using JsonIo's read method) and checking the values.
        Object parsed = JsonIo.toJava(json, null);
        // The parsed object is a JsonObject (Map) – we can safely cast
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) parsed;
        assertEquals(42, ((Number) map.get("a")).intValue());
        // The long value should be a String because we asked to write it as a string
        assertEquals("1234567890123", map.get("c"));
        // No 'b' entry should exist
        assertFalse(map.containsKey("b"));
    }
}
