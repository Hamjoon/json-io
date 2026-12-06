package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.fail;

public class ReadOptionsBuilder_addFieldFilter_13_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Assert – the internal list of filters now contains the mock filter
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) locateListField(builder);
        assertThat("The added FieldFilter should be present in the builder's filter list",
                filters, hasItem(mockFilter));
    }

    /**
     * Locate the first non‑null List field inside the given object.
     * This is used to reach the internal collection that stores FieldFilters
     * without relying on the exact field name (which may change across versions).
     */
    @SuppressWarnings("unchecked")
    private static List<?> locateListField(Object target) throws IllegalAccessException {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(target);
                    if (value != null) {
                        return (List<?>) value;
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        fail("Unable to locate a non‑null List field in " + target.getClass());
        return null; // unreachable
    }
}
