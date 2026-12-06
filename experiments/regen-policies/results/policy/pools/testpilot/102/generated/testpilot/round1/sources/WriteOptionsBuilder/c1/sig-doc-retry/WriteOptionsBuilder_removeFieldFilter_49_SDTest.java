package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests the {@code removeFieldFilter(String)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_removeFieldFilter_49_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class TestObj {
        public String secret = "hide";
        public String visible = "show";
    }

    @Test
    public void testRemoveFieldFilter() {
        // Arrange – create a test object and a builder with a named field filter that hides the "secret" field.
        TestObj obj = new TestObj();

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Filter that excludes the field named "secret".
        // The FieldFilter interface expects (Object target, Field field) -> boolean
        FieldFilter hideSecretFilter = (Object target, Field field) -> !"secret".equals(field.getName());

        // Add the filter with a known name.
        builder.addFieldFilter("hideSecret", hideSecretFilter);

        // Act – serialize with the filter present.
        String jsonWithFilter = JsonWriter.objectToJson(obj, builder.build());

        // Assert – the JSON must NOT contain the "secret" field.
        assertThat("JSON should not contain the filtered field when the filter is active",
                jsonWithFilter, Matchers.not(Matchers.containsString("secret")));

        // Act – remove the filter and serialize again.
        builder.removeFieldFilter("hideSecret");
        String jsonWithoutFilter = JsonWriter.objectToJson(obj, builder.build());

        // Assert – the JSON must now contain the "secret" field.
        assertThat("JSON should contain the previously filtered field after removal of the filter",
                jsonWithoutFilter, Matchers.containsString("secret"));
    }
}
