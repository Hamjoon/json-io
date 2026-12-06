package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentMethodFilter(String, MethodFilter)}.
 */
public class WriteOptionsBuilder_addPermanentMethodFilter_9_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Reset the static permanent filter map so the test is isolated.
        // -----------------------------------------------------------------
        Field permField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        permField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentMap = (Map<String, MethodFilter>) permField.get(null);
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 2. Add a permanent method filter.
        // -----------------------------------------------------------------
        // NamedMethodFilter requires the target class and the method name.
        MethodFilter filter = new NamedMethodFilter(Object.class, "getSecret");
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", filter);

        // -----------------------------------------------------------------
        // 3. Verify that the static map now contains the filter we added.
        // -----------------------------------------------------------------
        assertEquals("Permanent map should contain exactly one entry", 1, permanentMap.size());
        assertSame("The stored filter must be the same instance that was added",
                filter, permanentMap.get("myFilter"));

        // -----------------------------------------------------------------
        // 4. Create a fresh WriteOptionsBuilder and ensure it inherited the
        //    permanent filter (the builder copies the static map into its own
        //    instance map during construction).
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Field builderField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        builderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> builderMap = (Map<String, MethodFilter>) builderField.get(builder);

        assertThat("Builder's methodFilters must contain the permanent filter name",
                builderMap.keySet(), Matchers.hasItem("myFilter"));
        assertSame("Builder must hold the exact same filter instance",
                filter, builderMap.get("myFilter"));
    }
}
