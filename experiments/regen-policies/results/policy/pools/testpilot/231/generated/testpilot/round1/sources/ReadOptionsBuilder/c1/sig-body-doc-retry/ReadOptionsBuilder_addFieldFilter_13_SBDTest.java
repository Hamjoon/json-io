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

        // Use reflection to inspect the internal ReadOptions instance before adding the filter
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The ReadOptions class holds a List<FieldFilter> named 'fieldFilters'
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filtersBefore = (List<FieldFilter>) filtersField.get(options);
        int initialSize = filtersBefore.size();

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Retrieve the list again after the addition
        @SuppressWarnings("unchecked")
        List<FieldFilter> filtersAfter = (List<FieldFilter>) filtersField.get(options);
        int newSize = filtersAfter.size();

        // Verify that exactly one filter was added
        assertEquals("The filter list size should increase by one", initialSize + 1, newSize);
        // Verify that the added filter is present in the list
        assertTrue("The added filter should be present in the list", filtersAfter.contains(mockFilter));
    }
}
