package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(filter);

        // Assert: the method should return the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        try {
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            assertNotNull("The internal options object should not be null", options);

            // Inside the options object, inspect the 'fieldFilters' list
            Field filtersField = options.getClass().getDeclaredField("fieldFilters");
            filtersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);
            assertNotNull("The fieldFilters list should not be null", filters);

            // The builder may initialise the list with default filters, so we only verify that
            // our filter was added (i.e., the list contains the supplied instance).
            assertTrue("The added filter should be present in the fieldFilters list",
                    filters.contains(filter));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying field filter addition: " + e);
        }
    }
}
