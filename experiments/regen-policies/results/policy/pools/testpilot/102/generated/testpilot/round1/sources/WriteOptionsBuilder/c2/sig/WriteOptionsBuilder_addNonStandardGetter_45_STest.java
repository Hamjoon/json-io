package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_STest {

    // Simple POJO with a private field and a non‑standard getter method.
    public static class Sample {
        private int value = 5;               // default field value

        // Non‑standard getter that we will register via the builder.
        public int customGetter() {
            return 42;
        }
    }

    @Test
    public void testAddNonStandardGetter() {
        // Instance to be serialized.
        Sample sample = new Sample();

        // 1️⃣ Serialize without any custom options – should use the field value (5).
        String defaultJson = JsonWriter.objectToJson(sample);
        assertThat("Default serialization should contain the field value 5",
                defaultJson, containsString("\"value\":5"));

        // 2️⃣ Build WriteOptions that map the field name "value" to the method "customGetter".
        WriteOptions options = new WriteOptionsBuilder()
                .addNonStandardGetter(Sample.class, "value", "customGetter")
                .build();

        // 3️⃣ Serialize with the custom options – should now use the method result (42).
        String customJson = JsonWriter.objectToJson(sample, options);
        assertThat("Custom serialization should contain the method result 42",
                customJson, containsString("\"value\":42"));

        // 4️⃣ Ensure that the JSON does not still contain the original field value.
        assertThat("Custom JSON must not contain the original field value 5",
                customJson, not(containsString("\"value\":5")));
    }
}
