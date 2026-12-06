package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SBDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public int id;
        public String name;
        public long value;

        public Person(int id, String name, long value) {
            this.id = id;
            this.name = name;
            this.value = value;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person p = new Person(42, "Alice", 1234567890123L);

        // 1️⃣ Verify pretty‑print and long‑as‑string options
        WriteOptions prettyAndStringLongs = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();

        String jsonPretty = JsonIo.toJson(p, prettyAndStringLongs);

        // The output should contain line‑breaks (pretty‑print) and the long value quoted as a string
        assertThat("JSON should be pretty‑printed (contain a newline)", jsonPretty, containsString("\n"));
        assertThat("Long value should be written as a JSON string", jsonPretty,
                containsString("\"value\":\"1234567890123\""));

        // 2️⃣ Verify includeFields option – only the 'name' field should appear
        // The WriteOptionsBuilder in the current version uses the method `include` for field inclusion.
        WriteOptions includeOnlyName = new WriteOptionsBuilder()
                .include(Person.class, "name")
                .build();

        String jsonInclude = JsonIo.toJson(p, includeOnlyName);

        // The JSON must contain the 'name' field and must NOT contain 'id' or 'value'
        assertThat("JSON should contain the included field 'name'", jsonInclude, containsString("\"name\":\"Alice\""));
        assertThat("JSON should NOT contain the excluded field 'id'", jsonInclude, not(containsString("id")));
        assertThat("JSON should NOT contain the excluded field 'value'", jsonInclude, not(containsString("value")));

        // 3️⃣ Verify default behaviour when writeOptions is null (no exception and a non‑null string)
        String jsonDefault = JsonIo.toJson(p, null);
        assertNotNull("Default toJson should never return null", jsonDefault);
        // The default output should contain all three fields (as primitive values)
        assertThat(jsonDefault, allOf(
                containsString("\"id\":42"),
                containsString("\"name\":\"Alice\""),
                containsString("\"value\":1234567890123")
        ));
    }
}
