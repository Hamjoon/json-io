package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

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
        assertSame("addFieldFilter should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the private list that stores the filters
        Field field = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) field.get(builder);

        // Verify the internal state of the builder
        assertNotNull("Internal fieldFilters list should not be null", filters);
        assertEquals("Exactly two filters should have been added", 2, filters.size());
        assertTrue("First filter should be the one added first", filters.get(0) == filter1);
        assertTrue("Second filter should be the one added second", filters.get(1) == filter2);
    }
}
