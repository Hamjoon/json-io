package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SDTest {

    // Simple POJO used to verify that the MethodFilter actually influences accessor selection.
    public static class Sample {
        private String value = "field";

        public String getValue() {
            return "method";
        }
    }

    @Test
    public void testAddMethodFilter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a MethodFilter that excludes the getter named "getValue".
        // --------------------------------------------------------------------
        MethodFilter filter = (Method m) -> "getValue".equals(m.getName());

        // --------------------------------------------------------------------
        // 2. Add the filter to a new WriteOptionsBuilder.
        // --------------------------------------------------------------------
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addMethodFilter("skipGetValue", filter);

        // --------------------------------------------------------------------
        // 3. Verify that the filter was stored inside the builder.
        //    The builder keeps its filters in a private Map<String,MethodFilter>.
        // --------------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) mapField.get(builder);

        assertEquals("Exactly one filter should be present", 1, map.size());
        assertTrue("Filter name should be present", map.containsKey("skipGetValue"));
        assertSame("Stored filter instance must be the same as the one added",
                filter, map.get("skipGetValue"));

        // --------------------------------------------------------------------
        // 4. Build the WriteOptions and obtain an Accessor for Sample.class.
        //    Because the filter returns true for the getter, the accessor
        //    should fall back to field access.
        // --------------------------------------------------------------------
        WriteOptions options = builder.build();
        Accessor accessor = AccessorFactory.getAccessor(Sample.class, options);

        assertNotNull("Accessor must not be null", accessor);
        assertTrue("Accessor should be based on a Field, not a Method",
                accessor.getMember() instanceof java.lang.reflect.Field);
    }
}
