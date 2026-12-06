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
public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", dummyFilter);

        // Use reflection to obtain the internal map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", dummyFilter, filterMap.get("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter map no longer contains the key
        assertFalse("Filter map should no longer contain the removed filter", filterMap.containsKey("myFilter"));
        // Also verify that the map size decreased (if there were no other filters)
        // This is a defensive check; the map may contain other defaults, so we only assert non‑presence.
    }
}
