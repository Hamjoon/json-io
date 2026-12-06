package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter with a name
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there should be a Map<String, FieldFilter> called 'fieldFilters'
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Verify that the map contains the filter under the correct name and that the stored instance is the mock
        assertTrue("fieldFilters map should contain the added filter name", fieldFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", mockFilter, fieldFilters.get("myFilter"));
    }
}
