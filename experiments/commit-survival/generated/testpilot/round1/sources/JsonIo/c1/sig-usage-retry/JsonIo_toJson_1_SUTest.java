package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SUTest {

    // Simple POJO used for the test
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
        // Arrange – create a test object
        MyClass obj = new MyClass(42, "answer", 1234567890123L);

        // ------------------------------------------------------------
        // 1) Verify that WriteOptions#writeLongsAsStrings(true) causes
        //    long values to be rendered as JSON strings.
        // ------------------------------------------------------------
        WriteOptions longAsStringOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        String jsonWithLongAsString = JsonIo.toJson(obj, longAsStringOptions);

        // The JSON must contain the long value quoted as a string.
        assertThat("Long value should be quoted as a JSON string",
                jsonWithLongAsString, containsString("\"bigNumber\":\"1234567890123\""));

        // ------------------------------------------------------------
        // 2) Verify that WriteOptions#includeFields(...) limits the output
        //    to the specified fields only.
        // ------------------------------------------------------------
        WriteOptions includeFieldsOptions = new WriteOptionsBuilder()
                .includeFields(MyClass.class, Set.of("id", "name"))
                .build();

        String jsonWithSelectedFields = JsonIo.toJson(obj, includeFieldsOptions);

        // The JSON must contain the selected fields…
        assertThat(jsonWithSelectedFields, containsString("\"id\":42"));
        assertThat(jsonWithSelectedFields, containsString("\"name\":\"answer\""));
        // …and must NOT contain the excluded field.
        assertThat(jsonWithSelectedFields, not(containsString("bigNumber")));

        // ------------------------------------------------------------
        // 3) Combine both options to ensure they work together.
        // ------------------------------------------------------------
        WriteOptions combinedOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .includeFields(MyClass.class, Set.of("bigNumber"))
                .build();

        String jsonCombined = JsonIo.toJson(obj, combinedOptions);

        // Only the bigNumber field should be present and it must be a quoted string.
        assertThat(jsonCombined, containsString("\"bigNumber\":\"1234567890123\""));
        assertThat(jsonCombined, not(containsString("\"id\"")));
        assertThat(jsonCombined, not(containsString("\"name\"")));
    }
}
