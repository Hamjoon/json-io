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
        // Arrange – create two mock field filters
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);

        // Act – add the filters to a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addFieldFilter(filter1)
               .addFieldFilter(filter2);   // test chaining as well

        // Use reflection to obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // Use reflection again to get the list that stores the field filters
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> storedFilters = (List<FieldFilter>) filtersField.get(readOptions);

        // Assert – the list should contain both filters in the order they were added
        assertNotNull("Field filter list should not be null", storedFilters);
        assertEquals("Exactly two filters should have been added", 2, storedFilters.size());
        assertSame("First filter should be filter1", filter1, storedFilters.get(0));
        assertSame("Second filter should be filter2", filter2, storedFilters.get(1));
    }
}
