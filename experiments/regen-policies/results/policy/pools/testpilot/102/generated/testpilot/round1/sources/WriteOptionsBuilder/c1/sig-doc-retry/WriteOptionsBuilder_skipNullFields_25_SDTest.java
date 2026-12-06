package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonWriter;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#skipNullFields(boolean)}.
 */
public class WriteOptionsBuilder_skipNullFields_25_SDTest {

    // Simple POJO used for serialization tests
    public static class TestBean {
        public String present = "value";
        public String absent = null;
    }

    @Test
    public void testSkipNullFields() throws Exception {
        TestBean bean = new TestBean();

        // 1. skipNullFields(true) – null fields must be omitted
        String jsonSkip = JsonWriter.objectToJson(
                bean,
                new WriteOptionsBuilder()
                        .skipNullFields(true)
                        .build());

        // The JSON should contain the non‑null field and must NOT contain the null field name
        assertThat(jsonSkip, Matchers.containsString("\"present\""));
        assertThat(jsonSkip, Matchers.not(Matchers.containsString("\"absent\"")));

        // 2. skipNullFields(false) – null fields must be written as "field":null
        String jsonInclude = JsonWriter.objectToJson(
                bean,
                new WriteOptionsBuilder()
                        .skipNullFields(false)
                        .build());

        // The JSON should contain both fields, with the null field explicitly written as null
        assertThat(jsonInclude, Matchers.containsString("\"present\""));
        assertThat(jsonInclude, Matchers.containsString("\"absent\":null"));
    }
}
