package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_STest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        NamedMethodFilter filter = new NamedMethodFilter("myTestFilter",
                method -> method.getName().equals("getSecret"));
        builder.addMethodFilter(filter);

        // Verify the filter was added
        List<MethodFilter> beforeRemoval = getMethodFilters(builder);
        assertTrue("Filter should be present after addition", containsFilterNamed(beforeRemoval, "myTestFilter"));

        // Act – remove the filter by name
        builder.removeMethodFilter("myTestFilter");

        // Assert – the filter list no longer contains a filter with that name
        List<MethodFilter> afterRemoval = getMethodFilters(builder);
        assertFalse("Filter should be removed", containsFilterNamed(afterRemoval, "myTestFilter"));
    }

    /**
     * Helper that uses reflection to obtain the internal list of MethodFilters from the builder.
     */
    @SuppressWarnings("unchecked")
    private List<MethodFilter> getMethodFilters(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        return (List<MethodFilter>) field.get(builder);
    }

    /**
     * Helper that checks whether any filter in the list is a NamedMethodFilter with the given name.
     */
    private boolean containsFilterNamed(List<MethodFilter> filters, String name) {
        return filters.stream()
                .filter(f -> f instanceof NamedMethodFilter)
                .map(f -> ((NamedMethodFilter) f).getName())
                .collect(Collectors.toList())
                .contains(name);
    }
}
