package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentMethodFilter(String, MethodFilter)}.
 */
public class WriteOptionsBuilder_addPermanentMethodFilter_10_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple MethodFilter that never filters anything
        // MethodFilter's functional method takes a Method and an Accessor, so we provide both parameters.
        MethodFilter filter = (method, accessor) -> false;

        // ----- act -----------------------------------------------------------
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filter);

        // ----- reflect into the private static map that holds the permanent filters
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) field.get(null);

        // ----- assert ---------------------------------------------------------
        assertThat("Permanent filter map should contain the added entry",
                permanentFilters, Matchers.hasKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, permanentFilters.get("myTestFilter"));

        // ----- cleanup --------------------------------------------------------
        // remove the test entry so it does not affect other tests
        permanentFilters.remove("myTestFilter");
    }
}
