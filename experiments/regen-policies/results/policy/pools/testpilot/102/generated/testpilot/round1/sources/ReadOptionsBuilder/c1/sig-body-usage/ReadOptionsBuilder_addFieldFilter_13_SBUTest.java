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
        // Arrange: create a builder and a mock filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);

        // Act: add the filters
        builder.addFieldFilter(filter1);
        builder.addFieldFilter(filter2);

        // Use reflection to reach the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a List<FieldFilter> called fieldFilters
        Field ffField = options.getClass().getDeclaredField("fieldFilters");
        ffField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) ffField.get(options);

        // Assert: both filters are present in insertion order
        assertNotNull("fieldFilters list should not be null", fieldFilters);
        assertEquals("There should be exactly two filters added", 2, fieldFilters.size());
        assertSame("First filter should be filter1", filter1, fieldFilters.get(0));
        assertSame("Second filter should be filter2", filter2, fieldFilters.get(1));
    }
}
