package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

/**
 * Tests for {@link WriteOptionsBuilder#removeFieldFilter(String)}.
 */
public class WriteOptionsBuilder_removeFieldFilter_49_STest {

    /** Simple bean used for serialization tests. */
    public static class TestBean {
        public String visible = "visibleValue";
        public String secret = "secretValue";
    }

    @Test
    public void testRemoveFieldFilter() {
        // Create a bean instance.
        TestBean bean = new TestBean();

        // Define a field filter that excludes the field named "secret".
        FieldFilter secretExcludingFilter = new FieldFilter() {
            @Override
            public boolean accept(Object obj, java.lang.reflect.Field field) {
                return !"secret".equals(field.getName());
            }
        };

        // Build WriteOptions with the filter added under the name "secretFilter".
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("secretFilter", secretExcludingFilter);

        // Serialize with the filter present – the "secret" field must be omitted.
        String jsonWithFilter = JsonWriter.toJson(bean, builder.build());
        assertThat("JSON should not contain the secret field when filter is active",
                jsonWithFilter, not(containsString("secret")));

        // Remove the filter by name.
        builder.removeFieldFilter("secretFilter");

        // Serialize again – the "secret" field should now appear.
        String jsonAfterRemoval = JsonWriter.toJson(bean, builder.build());
        assertThat("JSON should contain the secret field after the filter is removed",
                jsonAfterRemoval, containsString("secret"));
        // Also verify that the visible field is still present.
        assertThat(jsonAfterRemoval, containsString("visible"));
    }
}
