package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Use reflection to reach the internal ReadOptions instance held by the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // The ReadOptions class holds a List<FieldFilter> named 'fieldFilters'
        Field filtersListField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersListField.get(readOptions);

        // Assert: the list contains the filter we added
        assertNotNull("fieldFilters list should not be null", filters);
        assertTrue("fieldFilters should contain the added filter", filters.contains(mockFilter));
    }
}
