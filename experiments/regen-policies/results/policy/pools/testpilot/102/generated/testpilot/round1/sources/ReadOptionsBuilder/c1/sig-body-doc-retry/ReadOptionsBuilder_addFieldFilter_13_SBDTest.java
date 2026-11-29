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

        // Act – obtain the internal ReadOptions instance *before* adding any filters
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> storedFilters = (List<FieldFilter>) filtersField.get(readOptions);

        // Capture the initial number of filters (ReadOptionsBuilder may add defaults)
        int initialSize = storedFilters != null ? storedFilters.size() : 0;

        // Add the filters to the builder (testing chaining as well)
        builder.addFieldFilter(filter1)
               .addFieldFilter(filter2);

        // Re‑read the list after the additions
        @SuppressWarnings("unchecked")
        List<FieldFilter> updatedFilters = (List<FieldFilter>) filtersField.get(readOptions);

        // Assert – the list should have grown by exactly two and contain the new filters
        assertNotNull("Field filter list should not be null", updatedFilters);
        assertEquals("Field filter list should have grown by two", initialSize + 2, updatedFilters.size());
        assertSame("First newly added filter should be filter1", filter1, updatedFilters.get(initialSize));
        assertSame("Second newly added filter should be filter2", filter2, updatedFilters.get(initialSize + 1));
    }
}
