package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a simple FieldFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean shouldExclude(java.lang.reflect.Field f) {
                // exclude nothing – just a placeholder implementation
                return false;
            }
        };

        // Act: add the filter to the builder
        builder.addFieldFilter("myTestFilter", filter);

        // Use reflection to obtain the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, obtain the private 'fieldFilters' map
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Assert: the map contains the filter under the correct name and the stored instance matches
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey("myTestFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, fieldFilters.get("myTestFilter"));
    }
}
