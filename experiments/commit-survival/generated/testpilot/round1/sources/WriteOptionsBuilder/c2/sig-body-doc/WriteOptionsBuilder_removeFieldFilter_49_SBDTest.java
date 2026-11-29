package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#removeFieldFilter(String)}.
 */
public class WriteOptionsBuilder_removeFieldFilter_49_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // The builder API provides addFieldFilter(String, FieldFilter)
        builder.addFieldFilter(filterName, dummyFilter);

        // Use reflection to obtain the internal map that stores the filters
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the filter was added
        assertTrue("Filter map should contain the added filter before removal",
                filterMap.containsKey(filterName));

        // Act: remove the filter by name
        builder.removeFieldFilter(filterName);

        // Assert: the filter map no longer contains the filter
        assertFalse("Filter map should not contain the filter after removal",
                filterMap.containsKey(filterName));
    }
}
