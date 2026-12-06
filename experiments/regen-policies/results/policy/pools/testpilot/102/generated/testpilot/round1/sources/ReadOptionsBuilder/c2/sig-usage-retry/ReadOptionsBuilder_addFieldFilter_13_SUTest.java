package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertTrue;

public class ReadOptionsBuilder_addFieldFilter_13_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the mock filter to the builder
        builder.addFieldFilter(mockFilter);

        // Assert: the internal list of field filters contains the mock filter.
        // The field may be declared in a superclass, so we walk the class hierarchy.
        Field field = findFieldInHierarchy(builder.getClass(), "fieldFilters");
        assertTrue("fieldFilters field should exist", field != null);
        field.setAccessible(true);
        Object value = field.get(builder);
        assertTrue("fieldFilters should be a List", value instanceof List);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) value;
        assertThat("The added filter should be present in the builder's filter list",
                filters, hasItem(mockFilter));
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param start the class to start the search from
     * @param name  the field name to look for
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldInHierarchy(Class<?> start, String name) {
        Class<?> cls = start;
        while (cls != null) {
            try {
                return cls.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }
}
