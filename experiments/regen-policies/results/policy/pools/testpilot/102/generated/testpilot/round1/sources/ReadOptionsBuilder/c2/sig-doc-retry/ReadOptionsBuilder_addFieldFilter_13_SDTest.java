package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 *
 * The original test failed because {@code ReadOptionsBuilder} no longer
 * contains a direct {@code fieldFilters} field. The filters are now stored
 * inside the internal {@code ReadOptions} instance that the builder holds.
 * This test now accesses that internal {@code ReadOptions} object via
 * reflection and then inspects its {@code fieldFilters} list.
 */
public class ReadOptionsBuilder_addFieldFilter_13_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and two mock field filters
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);

        // Act: add the filters, chaining the calls
        ReadOptionsBuilder returned = builder.addFieldFilter(filter1).addFieldFilter(filter2);

        // Assert: the builder returns itself for fluent chaining
        assertSame("addFieldFilter should return the same builder instance for chaining",
                builder, returned);

        // -----------------------------------------------------------------
        // The builder now stores the filters inside its internal ReadOptions
        // instance (named "options"). We need to reach that object via
        // reflection and then obtain the private "fieldFilters" list.
        // -----------------------------------------------------------------
        // 1. Get the internal ReadOptions instance from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // 2. From the ReadOptions instance, get the private List<FieldFilter> fieldFilters
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(readOptions);

        // Verify the internal state of the builder
        assertNotNull("Internal fieldFilters list should not be null", filters);
        assertEquals("Exactly two filters should have been added", 2, filters.size());
        assertTrue("First filter should be the one added first", filters.get(0) == filter1);
        assertTrue("Second filter should be the one added second", filters.get(1) == filter2);
    }
}
