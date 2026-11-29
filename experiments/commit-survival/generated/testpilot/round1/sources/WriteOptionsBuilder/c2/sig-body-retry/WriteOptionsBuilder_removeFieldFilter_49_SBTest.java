package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.filters.FieldFilter;
import com.cedarsoftware.util.reflect.filters.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SBTest {

    @Test
    public void testRemoveFieldFilter() {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();
        builder.addFieldFilter("myFilter", filter);

        // Verify the filter was added
        assertTrue("Filter should be present after addition",
                builder.getFieldFilters().containsKey("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter is no longer present
        assertFalse("Filter should be removed",
                builder.getFieldFilters().containsKey("myFilter"));

        // Act again: attempt to remove a non‑existent filter (should be a no‑op, not throw)
        builder.removeFieldFilter("myFilter");

        // Assert: still not present and no exception was thrown
        assertFalse("Filter should still be absent after second removal",
                builder.getFieldFilters().containsKey("myFilter"));
    }
}
