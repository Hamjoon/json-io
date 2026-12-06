package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_STest {

    @Test
    public void testRemoveMethodFilter() {
        // Create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Add a named method filter so we have something to remove later
        NamedMethodFilter filter = new NamedMethodFilter("get*");
        builder.addMethodFilter("myFilter", filter);

        // Verify the filter is present before removal
        WriteOptions beforeRemoval = builder.build();
        assertTrue("Filter should be present before removal",
                beforeRemoval.getMethodFilters().containsKey("myFilter"));

        // Remove the filter and verify the fluent API returns the same builder instance
        WriteOptionsBuilder returnedBuilder = builder.removeMethodFilter("myFilter");
        assertSame("removeMethodFilter should return the same builder instance", builder, returnedBuilder);

        // Verify the filter is no longer present after removal
        WriteOptions afterRemoval = builder.build();
        assertFalse("Filter should be absent after removal",
                afterRemoval.getMethodFilters().containsKey("myFilter"));
    }
}
