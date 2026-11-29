package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter with a specific name
        builder.addFieldFilter("myTestFilter", mockFilter);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions, the map of field filters is stored in a field called 'fieldFilters'
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Assert: the map contains the filter under the given name and the stored instance is the mock
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey("myTestFilter"));
        assertSame("Stored filter should be the same instance that was added", mockFilter, fieldFilters.get("myTestFilter"));
    }
}
