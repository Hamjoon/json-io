package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addFieldFilter("my-filter", mockFilter);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, obtain the 'fieldFilters' map
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Assert: the map contains the filter under the correct name
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        // The builder may contain default filters; we only need to ensure our filter is present.
        assertTrue("Filter name should be present", fieldFilters.containsKey("my-filter"));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get("my-filter"));
        // Optional sanity check: at least one filter should be present (our filter)
        assertTrue("There should be at least one filter in the map", fieldFilters.size() >= 1);
    }
}
