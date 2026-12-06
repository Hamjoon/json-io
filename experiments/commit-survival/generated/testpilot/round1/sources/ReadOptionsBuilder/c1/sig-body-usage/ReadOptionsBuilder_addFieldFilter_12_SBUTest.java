package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the returned builder is the same instance (fluent)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the internal ReadOptions instance held by the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // The ReadOptions class holds a List<FieldFilter> called 'fieldFilters'
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(readOptions);

        // Verify that the filter we added is present in the list
        assertNotNull("fieldFilters list should not be null", filters);
        assertTrue("fieldFilters should contain the added filter", filters.contains(mockFilter));
    }
}
