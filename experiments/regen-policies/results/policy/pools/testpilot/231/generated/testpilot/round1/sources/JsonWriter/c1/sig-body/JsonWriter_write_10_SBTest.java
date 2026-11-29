package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#write(Object)} method, exercising the logic that decides whether
 * type information should be emitted in the generated JSON.
 */
public class JsonWriter_write_10_SBTest {

    /** Simple POJO used for serialization tests. */
    public static class MyBean {
        public int id;
        public String name;

        public MyBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // 1) Default writer – should emit type information ("@type")
        // --------------------------------------------------------------------
        JsonWriter defaultWriter = new JsonWriter();               // uses default WriteOptions
        MyBean bean = new MyBean(42, "answer");
        defaultWriter.write(bean);
        String jsonWithType = defaultWriter.toString();

        // The default configuration includes type metadata.
        assertThat("JSON should contain type metadata", jsonWithType,
                Matchers.containsString("@type"));

        // --------------------------------------------------------------------
        // 2) Writer configured to never show type – should NOT emit "@type"
        // --------------------------------------------------------------------
        WriteOptions noTypeOptions = WriteOptions.builder()
                .neverShowType()          // disable type metadata globally
                .build();

        JsonWriter noTypeWriter = new JsonWriter(noTypeOptions);
        noTypeWriter.write(bean);
        String jsonWithoutType = noTypeWriter.toString();

        // The custom options suppress type metadata.
        assertThat("JSON should NOT contain type metadata when neverShowType is set",
                jsonWithoutType, Matchers.not(Matchers.containsString("@type")));

        // --------------------------------------------------------------------
        // 3) Sanity check – the rest of the JSON structure is still correct
        // --------------------------------------------------------------------
        assertThat("JSON should contain the bean's fields", jsonWithoutType,
                Matchers.allOf(
                        Matchers.containsString("\"id\":42"),
                        Matchers.containsString("\"name\":\"answer\"")
                ));
    }
}
