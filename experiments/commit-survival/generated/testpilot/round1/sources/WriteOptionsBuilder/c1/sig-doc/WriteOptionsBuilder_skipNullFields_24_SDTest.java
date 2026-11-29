package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code skipNullFields(boolean)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_skipNullFields_24_SDTest {

    /** Simple bean with one populated field and one null field. */
    public static class Bean {
        public String present = "value";
        public String absent = null;
    }

    @Test
    public void testSkipNullFields() {
        Bean bean = new Bean();

        // ---- skipNullFields = true  (null fields should be omitted) ----
        WriteOptions optionsSkip = WriteOptionsBuilder.builder()
                .skipNullFields(true)
                .build();

        String jsonSkip = JsonWriter.objectToJson(bean, optionsSkip);

        // The JSON must contain the non‑null field.
        assertThat(jsonSkip, Matchers.containsString("\"present\":\"value\""));
        // The JSON must NOT contain the null field name.
        assertThat(jsonSkip, Matchers.not(Matchers.containsString("\"absent\"")));

        // ---- skipNullFields = false (null fields should be written) ----
        WriteOptions optionsWrite = WriteOptionsBuilder.builder()
                .skipNullFields(false)
                .build();

        String jsonWrite = JsonWriter.objectToJson(bean, optionsWrite);

        // The JSON must contain both fields.
        assertThat(jsonWrite, Matchers.containsString("\"present\":\"value\""));
        // The null field must be present with a null value.
        assertThat(jsonWrite, Matchers.containsString("\"absent\":null"));
    }
}
