package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and build the WriteOptions instance
        builder.addFieldFilter("myFilter", mockFilter);
        WriteOptions options = builder.build();

        // Assert – the options contain the filter under the supplied name
        assertNotNull("WriteOptions should not be null", options);

        // The WriteOptions class does not expose a public getter for the field‑filter map.
        // Use reflection to obtain the internal map for verification.
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) getPrivateField(options, "fieldFilters");

        assertNotNull("Field filter map should not be null", filterMap);
        assertThat("Filter map should contain the added filter name", filterMap, hasKey("myFilter"));
        assertSame("The stored filter must be the same instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws NoSuchFieldException   if the field does not exist
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Class<?> clazz = target.getClass();
        Field field = null;
        // Walk the class hierarchy in case the field is declared in a superclass
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
