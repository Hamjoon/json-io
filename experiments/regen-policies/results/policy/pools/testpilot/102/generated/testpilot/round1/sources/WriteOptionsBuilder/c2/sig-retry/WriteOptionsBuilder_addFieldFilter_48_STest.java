package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Locate the internal map that stores field filters.
        // Prefer an exact field name; if it changes, fall back to a more
        // generic search that also checks the generic type of the map.
        // -----------------------------------------------------------------
        Field mapField = null;

        // 1. Try the most likely exact name.
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        } catch (NoSuchFieldException ignored) {
            // continue to generic search
        }

        // 2. If not found, search for a Map field whose generic value type is FieldFilter.
        if (mapField == null) {
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    // Check generic type if available
                    if (f.getGenericType() instanceof ParameterizedType) {
                        ParameterizedType pt = (ParameterizedType) f.getGenericType();
                        // Expect Map<String, FieldFilter>
                        if (pt.getActualTypeArguments().length == 2 &&
                            pt.getActualTypeArguments()[1] == FieldFilter.class) {
                            mapField = f;
                            break;
                        }
                    }
                }
            }
        }

        // 3. As a last resort, fall back to the original heuristic (field name contains "field").
        if (mapField == null) {
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType()) &&
                    f.getName().toLowerCase().contains("field")) {
                    mapField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the internal field‑filter map via reflection", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the map now contains the filter under the given name
        assertThat("Field filter map should contain the added filter",
                fieldFilterMap, hasEntry("myFilter", mockFilter));
    }
}
