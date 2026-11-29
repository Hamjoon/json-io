package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a fresh builder and two mock FieldFilter instances
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);

        // Act: add the first filter and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returnedBuilder1 = builder.addFieldFilter(filter1);
        assertSame("addFieldFilter should return the same builder instance for chaining", builder, returnedBuilder1);

        // Use reflection to inspect the private field that stores the filters
        Field filtersField = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(builder);

        // Assert: the list now contains exactly the first filter
        assertEquals("There should be exactly one filter after first addition", 1, filters.size());
        assertTrue("The first filter should be present in the list", filters.contains(filter1));

        // Act: add a second filter
        ReadOptionsBuilder returnedBuilder2 = builder.addFieldFilter(filter2);
        assertSame("addFieldFilter should continue to return the same builder instance", builder, returnedBuilder2);

        // Re‑fetch the list (it is the same object, but for clarity)
        @SuppressWarnings("unchecked")
        List<FieldFilter> filtersAfterSecond = (List<FieldFilter>) filtersField.get(builder);

        // Assert: both filters are present and order is preserved
        assertEquals("There should be exactly two filters after second addition", 2, filtersAfterSecond.size());
        assertEquals("First filter should remain at index 0", filter1, filtersAfterSecond.get(0));
        assertEquals("Second filter should be at index 1", filter2, filtersAfterSecond.get(1));
    }
}
