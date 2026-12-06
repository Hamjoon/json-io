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
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter and capture the returned builder
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the private 'fieldFilters' map from the options object
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the map contains the filter we added
        assertTrue("fieldFilters map should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("fieldFilters map should contain the exact filter instance added",
                mockFilter, fieldFilters.get(filterName));
    }
}
