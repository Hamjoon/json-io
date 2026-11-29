package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock field filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The ReadOptions class holds a List<FieldFilter> named 'fieldFilters'
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Verify that the filter was added
        assertEquals("Exactly one filter should have been added", 1, filters.size());
        assertSame("The added filter should be the same instance that was supplied", mockFilter, filters.get(0));
    }
}
