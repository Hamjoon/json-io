package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_STest {

    @Test
    public void testRemoveMethodFilter() {
        // create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a named method filter so we have something to remove later
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, "get*");
        builder.addMethodFilter("myFilter", filter);

        // verify the filter is present before removal
        assertTrue("Filter should be present before removal",
                builder.getMethodFilters().containsKey("myFilter"));

        // remove the filter and verify the fluent API returns the same builder instance
        WriteOptionsBuilder returnedBuilder = builder.removeMethodFilter("myFilter");
        assertSame("removeMethodFilter should return the same builder instance", builder, returnedBuilder);

        // verify the filter is no longer present after removal
        assertFalse("Filter should be absent after removal",
                builder.getMethodFilters().containsKey("myFilter"));
    }
}
