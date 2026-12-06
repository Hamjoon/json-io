package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – a simple filter that excludes a field named "secret"
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean shouldExclude(java.lang.reflect.Field f) {
                return "secret".equals(f.getName());
            }
        };

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addFieldFilter("secretFilter", filter);

        // Assert – the method returns the same builder instance
        assertSame("addFieldFilter should return the same builder for chaining", builder, returned);

        // Use reflection to inspect the internal state of WriteOptionsBuilder
        // 1. Get the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object must not be null", options);

        // 2. From the options object, get the private 'fieldFilters' map
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);
        assertNotNull("The fieldFilters map must not be null", fieldFilters);

        // 3. Verify that the filter was stored under the correct name
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey("secretFilter"));
        assertSame("The stored filter must be the same instance that was added", filter, fieldFilters.get("secretFilter"));
    }
}
