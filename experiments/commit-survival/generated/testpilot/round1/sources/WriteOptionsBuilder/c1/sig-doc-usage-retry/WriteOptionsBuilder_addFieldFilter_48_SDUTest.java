package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDUTest {

    /**
     * Utility that walks the class hierarchy looking for a declared field with one of the supplied names.
     *
     * @param clazz the class to start the search from
     * @param names possible field names
     * @return the {@link Field} object that matches the first name found
     * @throws NoSuchFieldException if none of the names exist in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String... names) throws NoSuchFieldException {
        for (String name : names) {
            Class<?> current = clazz;
            while (current != null) {
                try {
                    Field f = current.getDeclaredField(name);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    // try the superclass
                    current = current.getSuperclass();
                }
            }
        }
        throw new NoSuchFieldException("None of the fields " + String.join(", ", names) + " were found");
    }

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter under a known name
        builder.addFieldFilter("testFilter", mockFilter);

        // Assert: the internal filter map contains the entry we added.
        // The field that stores the map is private; locate it via reflection,
        // searching the whole class hierarchy because the field may be declared
        // in a superclass.
        Field mapField = findFieldInHierarchy(WriteOptionsBuilder.class,
                "fieldFilters",          // current name used by the library
                "fieldFilterMap",        // historic name used by older versions
                "filters");              // fallback for any future rename

        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        assertNotNull("Filter map should not be null", filterMap);
        assertTrue("Filter map should contain the added key", filterMap.containsKey("testFilter"));
        assertSame("Filter map should contain the exact filter instance added",
                mockFilter, filterMap.get("testFilter"));
    }
}
