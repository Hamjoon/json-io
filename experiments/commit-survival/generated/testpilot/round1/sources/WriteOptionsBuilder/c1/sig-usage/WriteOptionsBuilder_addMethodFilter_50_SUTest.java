package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addMethodFilter_50_SUTest {

    /**
     * Verify that a MethodFilter added via {@code WriteOptionsBuilder#addMethodFilter}
     * is consulted during serialization. The test registers a filter that excludes the
     * {@code getSecret()} method. The resulting JSON must contain the {@code value}
     * property but must not contain the {@code secret} property.
     */
    @Test
    public void testAddMethodFilter() {
        // --------------------------------------------------------------------
        // 1. Arrange – a simple POJO with two getter methods.
        // --------------------------------------------------------------------
        class Sample {
            private final String secret;
            private final String value;

            Sample(String secret, String value) {
                this.secret = secret;
                this.value = value;
            }

            public String getSecret() {
                return secret;
            }

            public String getValue() {
                return value;
            }
        }

        Sample sample = new Sample("top‑secret", "visible");

        // --------------------------------------------------------------------
        // 2. Create a MethodFilter that excludes the method named "getSecret".
        // --------------------------------------------------------------------
        MethodFilter excludeSecretFilter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                return "getSecret".equals(method.getName());
            }
        };

        // --------------------------------------------------------------------
        // 3. Build WriteOptions with the filter registered.
        // --------------------------------------------------------------------
        WriteOptions options = new WriteOptionsBuilder()
                .addMethodFilter("excludeSecret", excludeSecretFilter)
                .build();

        // --------------------------------------------------------------------
        // 4. Serialize the object using the options.
        // --------------------------------------------------------------------
        String json = JsonWriter.objectToJson(sample, options);

        // --------------------------------------------------------------------
        // 5. Assert that the JSON contains the "value" property but not "secret".
        // --------------------------------------------------------------------
        assertThat("JSON should contain the visible property", json, containsString("\"value\":\"visible\""));
        assertThat("JSON must NOT contain the excluded secret property", json, not(containsString("secret")));
        assertThat("JSON must NOT contain the getter name getSecret", json, not(containsString("getSecret")));
    }
}
