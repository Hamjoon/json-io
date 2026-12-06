package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_36_STest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange: create a builder and specify the fields to include for Sample
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(Sample.class, Arrays.asList("a", "c"));

        // Act: obtain the internal list of FieldFilters via reflection
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) fieldFiltersField.get(builder);

        // Assert: exactly one filter was added
        assertEquals("Expected exactly one FieldFilter to be added", 1, filters.size());

        FieldFilter filter = filters.get(0);
        assertNotNull("FieldFilter should not be null", filter);

        // Verify that the filter includes only the specified fields.
        // The FieldFilter interface in json‑io defines:
        //     boolean include(Field field, Object object);
        // The second argument (the containing object) is not used for the
        // simple inclusion filter we added, so we can safely pass null.
        for (Field f : Sample.class.getDeclaredFields()) {
            boolean included = filter.include(f, null);
            if ("a".equals(f.getName()) || "c".equals(f.getName())) {
                assertTrue("Field '" + f.getName() + "' should be included", included);
            } else {
                assertFalse("Field '" + f.getName() + "' should be excluded", included);
            }
        }
    }
}
