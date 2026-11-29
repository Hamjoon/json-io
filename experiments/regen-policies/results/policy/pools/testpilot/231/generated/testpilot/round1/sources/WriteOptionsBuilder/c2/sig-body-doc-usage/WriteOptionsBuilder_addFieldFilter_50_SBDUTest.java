package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter and a fresh builder
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add the filter under a specific name
        builder.addFieldFilter("my-filter", mockFilter);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'fieldFilters' map
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Assert: the map contains the entry we added and the stored filter is the same instance
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the key 'my-filter'", fieldFilters.containsKey("my-filter"));
        assertSame("Stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get("my-filter"));
    }
}
