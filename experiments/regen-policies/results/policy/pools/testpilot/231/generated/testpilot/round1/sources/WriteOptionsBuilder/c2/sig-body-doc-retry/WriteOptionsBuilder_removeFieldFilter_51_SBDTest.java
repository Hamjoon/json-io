package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Fixed test for WriteOptionsBuilder.removeFieldFilter().
 *
 * The original test accessed a non‑existent field named {@code fieldFilters} on
 * {@link WriteOptionsBuilder}.  The actual map of filters lives inside the
 * {@link WriteOptions} instance that the builder creates.  This test now builds a
 * {@code WriteOptions} object, inspects its internal {@code fieldFilters} map via
 * reflection, and verifies that adding and then removing a filter works as
 * expected.
 */
public class WriteOptionsBuilder_removeFieldFilter_51_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", dummyFilter);

        // Build the options and obtain the internal fieldFilters map via reflection
        WriteOptions optionsAfterAdd = builder.build();
        Map<String, FieldFilter> fieldFilters = getFieldFiltersMap(optionsAfterAdd);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", fieldFilters.containsKey("myFilter"));
        assertEquals("Stored filter should be the same instance", dummyFilter, fieldFilters.get("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Build again and obtain the (now updated) map
        WriteOptions optionsAfterRemove = builder.build();
        Map<String, FieldFilter> fieldFiltersAfterRemove = getFieldFiltersMap(optionsAfterRemove);

        // Assert: the filter map no longer contains the entry
        assertFalse("Filter should be removed after removeFieldFilter call", fieldFiltersAfterRemove.containsKey("myFilter"));
    }

    /**
     * Helper that uses reflection to fetch the private {@code fieldFilters}
     * map from a {@link WriteOptions} instance.
     *
     * @param options the WriteOptions object
     * @return the internal map of field filters
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> getFieldFiltersMap(WriteOptions options) throws Exception {
        Field mapField = WriteOptions.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        return (Map<String, FieldFilter>) mapField.get(options);
    }
}
