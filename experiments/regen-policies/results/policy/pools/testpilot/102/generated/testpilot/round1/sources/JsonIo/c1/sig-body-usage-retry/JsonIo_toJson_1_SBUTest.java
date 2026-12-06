package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Simple Black‑Box Unit Test for {@link JsonIo#toJson(Object, WriteOptions)}.
 * The test verifies:
 * <ul>
 *   <li>Pretty‑print output contains line breaks and indentation.</li>
 *   <li>Long values are written as JSON strings when {@code writeLongsAsStrings(true)} is set.</li>
 *   <li>Field inclusion works – only the explicitly requested fields appear in the output.</li>
 * </ul>
 */
public class JsonIo_toJson_1_SBUTest {

    /** Simple POJO used for serialization tests. */
    public static class MyClass {
        public int id;
        public String name;
        public long bigNumber;

        public MyClass(int id, String name, long bigNumber) {
            this.id = id;
            this.name = name;
            this.bigNumber = bigNumber;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test instance
        MyClass instance = new MyClass(1, "Test", 1234567890123456789L);

        // 1️⃣ Verify pretty‑print + long‑as‑string behaviour
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();

        String prettyJson = JsonIo.toJson(instance, prettyOptions);

        // The output should be multi‑line (pretty printed)
        assertThat(prettyJson, Matchers.containsString("\n"));
        // The long field must be quoted (i.e., written as a JSON string)
        assertThat(prettyJson,
                Matchers.containsString("\"bigNumber\" : \"1234567890123456789\""));
        // Normal fields should appear unchanged
        assertThat(prettyJson, Matchers.containsString("\"id\" : 1"));
        assertThat(prettyJson, Matchers.containsString("\"name\" : \"Test\""));

        // 2️⃣ Verify field‑inclusion works (only "id" should be present)
        WriteOptions includeIdOnly = new WriteOptionsBuilder()
                // The current Json‑Io API expects a Set of field names for inclusion.
                .includeFields(MyClass.class, Collections.singleton("id"))
                .build();

        String filteredJson = JsonIo.toJson(instance, includeIdOnly);

        // The JSON should contain only the "id" field and nothing else
        assertEquals("{\"id\":1}", filteredJson);
        assertThat(filteredJson, Matchers.not(Matchers.containsString("name")));
        assertThat(filteredJson, Matchers.not(Matchers.containsString("bigNumber")));
    }
}
