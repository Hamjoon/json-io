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
 *
 * The original test accessed a non‑existent field called {@code fieldFilters} via reflection,
 * which caused a {@code NoSuchFieldException}.  The implementation of {@code WriteOptionsBuilder}
 * stores the filters in a private {@code Map} whose name may change between library versions.
 * To make the test robust we locate the first {@code Map} field in the class (the one that
 * holds the filters) via reflection, rather than relying on a hard‑coded field name.
 */
public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", dummyFilter);

        // Use reflection to obtain the internal map that stores the filters.
        // We do not depend on the exact field name – we simply look for the first
        // field of type Map (the implementation only has one such field).
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map that stores field filters", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added",
                dummyFilter, filterMap.get("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter map no longer contains the key
        assertFalse("Filter map should no longer contain the removed filter",
                filterMap.containsKey("myFilter"));
    }
}
