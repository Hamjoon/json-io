package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange – create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the permanent filter under a known name
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", mockFilter);

        // Obtain the private static map that stores permanent filters (field name may vary across versions)
        Map<String, FieldFilter> permanentFilters = locatePermanentFiltersMap();

        // Assert – the map contains the entry we just added
        assertThat(permanentFilters, Matchers.hasEntry("myTestFilter", mockFilter));

        // Cleanup – remove the test entry so it does not affect other tests
        permanentFilters.remove("myTestFilter");
    }

    /**
     * Uses reflection to locate the static map that holds the permanent field filters.
     * The exact field name may differ between library versions, so we try a set of
     * likely names and fall back to any static Map field.
     *
     * @return the map storing permanent field filters
     * @throws Exception if the map cannot be found
     */
    @SuppressWarnings("unchecked")
    private static Map<String, FieldFilter> locatePermanentFiltersMap() throws Exception {
        Class<?> clazz = WriteOptionsBuilder.class;

        // Common field names used in different versions of the library
        String[] possibleNames = {
                "permanentFieldFilters",
                "PERMANENT_FIELD_FILTERS",
                "permanentFieldFilterMap",
                "PERMANENT_FIELD_FILTER_MAP"
        };

        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return (Map<String, FieldFilter>) f.get(null);
            } catch (NoSuchFieldException ignored) {
                // try the next candidate name
            }
        }

        // As a safety net, return the first static field of type Map we encounter
        for (Field f : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (Map<String, FieldFilter>) f.get(null);
            }
        }

        throw new NoSuchFieldException("Unable to locate the permanent field filters map in WriteOptionsBuilder");
    }
}
