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
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter and capture the returned builder
        WriteOptionsBuilder returnedBuilder = builder.addFieldFilter(filterName, mockFilter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Use reflection to inspect the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsInstance = optionsField.get(builder);
        assertNotNull("WriteOptionsBuilder should contain a non‑null options object", optionsInstance);

        // Inside the options object, retrieve the 'fieldFilters' map
        Field fieldFiltersField = optionsInstance.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(optionsInstance);
        assertNotNull("fieldFilters map should be initialized", fieldFilters);

        // Verify that the filter was stored under the correct name and is the same instance we added
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("Stored filter should be the same instance that was added", mockFilter, fieldFilters.get(filterName));
    }
}
