package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDUTest {

    /** Simple POJO used for serialization tests. */
    public static class SimpleBean {
        public long id;
        public String name;

        public SimpleBean() {} // default ctor for completeness

        public SimpleBean(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a bean with a long value that will be affected by the option
        SimpleBean bean = new SimpleBean(1234567890123L, "example");

        // Act – serialize with custom WriteOptions (pretty‑print + longs as strings)
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();

        String prettyJson = JsonIo.toJson(bean, prettyOptions);

        // Assert – pretty JSON contains line breaks and indentation
        assertThat(prettyJson, containsString("\n"));
        assertThat(prettyJson, containsString("  \"id\""));
        // Long value must be quoted because of writeLongsAsStrings(true)
        assertThat(prettyJson, containsString("\"1234567890123\""));
        // Name field should be present and correctly quoted
        assertThat(prettyJson, containsString("\"name\":\"example\""));

        // Act – serialize with default options (null)
        String compactJson = JsonIo.toJson(bean, null);

        // Assert – compact JSON should be a single line without indentation
        assertThat(compactJson, not(containsString("\n")));
        assertThat(compactJson, not(containsString("  ")));
        // Long value must appear as a number, not a quoted string
        assertThat(compactJson, containsString("\"id\":1234567890123"));
        // Name field still correctly serialized
        assertThat(compactJson, containsString("\"name\":\"example\""));
    }
}
