package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SUTest {

    /** Simple POJO used for serialization tests. */
    static class MyClass {
        public int id;
        public String name;
        public long bigNumber;

        MyClass(int id, String name, long bigNumber) {
            this.id = id;
            this.name = name;
            this.bigNumber = bigNumber;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create an object with a mix of primitive and long fields.
        MyClass obj = new MyClass(42, "example", 123456789012345L);

        // 1️⃣  Test pretty‑print + field‑filtering.
        WriteOptions prettyAndFiltered = new WriteOptionsBuilder()
                .prettyPrint(true)                     // enable pretty printing
                .includeFields(MyClass.class, "id", "name") // only these fields should appear
                .build();

        String prettyJson = JsonIo.toJson(obj, prettyAndFiltered);

        // Pretty printing should introduce new‑lines and indentation.
        assertThat(prettyJson, containsString("\n"));
        assertThat(prettyJson, containsString("  \"id\""));
        // Only the selected fields must be present.
        assertThat(prettyJson, containsString("\"id\""));
        assertThat(prettyJson, containsString("\"name\""));
        assertThat(prettyJson, not(containsString("bigNumber")));

        // 2️⃣  Test long‑as‑string handling.
        WriteOptions longsAsStrings = new WriteOptionsBuilder()
                .writeLongsAsStrings(true) // force longs to be quoted
                .build();

        String longJson = JsonIo.toJson(obj, longsAsStrings);

        // The long value must be emitted as a JSON string (i.e., quoted).
        assertThat(longJson, containsString("\"bigNumber\":\"123456789012345\""));
    }
}
