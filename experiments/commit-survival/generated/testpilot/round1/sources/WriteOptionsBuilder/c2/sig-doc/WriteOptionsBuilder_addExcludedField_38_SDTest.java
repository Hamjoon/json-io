package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addExcludedField_38_SDTest {

    @Test
    public void testAddExcludedField() {
        // Simple POJO with two public fields
        class Sample {
            public String keep = "keepValue";
            public String hide = "hideValue";
        }

        // Build WriteOptions that excludes the field "hide" from Sample
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addExcludedField(Sample.class, "hide");

        // Serialize an instance of Sample using the options built above
        String json = JsonWriter.objectToJson(new Sample(), builder.build());

        // The JSON must contain the kept field and must NOT contain the excluded field
        assertThat("JSON should contain the kept field", json, Matchers.containsString("keep"));
        assertThat("JSON should NOT contain the excluded field", json, Matchers.not(Matchers.containsString("hide")));
    }
}
