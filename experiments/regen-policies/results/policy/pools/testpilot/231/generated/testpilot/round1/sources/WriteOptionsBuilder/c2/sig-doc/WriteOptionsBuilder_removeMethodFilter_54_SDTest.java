package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_54_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // a filter that would exclude any method named "toString"
        MethodFilter toStringFilter = (method, accessor) -> method.getName().equals("toString");
        NamedMethodFilter namedFilter = new NamedMethodFilter("removeToString", toStringFilter);

        builder.addMethodFilter(namedFilter);

        // Use reflection to obtain the internal filter list
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filtersBefore = (List<MethodFilter>) filtersField.get(builder);

        // Verify that the named filter is present before removal
        boolean containsNamed = filtersBefore.stream()
                .anyMatch(f -> f instanceof NamedMethodFilter &&
                        ((NamedMethodFilter) f).getName().equals("removeToString"));
        assertTrue("Named filter should be present before removal", containsNamed);

        // Act – remove the filter by name
        builder.removeMethodFilter("removeToString");

        // Retrieve the filter list again
        @SuppressWarnings("unchecked")
        List<MethodFilter> filtersAfter = (List<MethodFilter>) filtersField.get(builder);

        // Assert – the named filter is no longer in the chain
        boolean stillContainsNamed = filtersAfter.stream()
                .anyMatch(f -> f instanceof NamedMethodFilter &&
                        ((NamedMethodFilter) f).getName().equals("removeToString"));
        assertFalse("Named filter should have been removed", stillContainsNamed);

        // The default method filter should still be present (it is added by default in the builder)
        boolean containsDefault = filtersAfter.stream()
                .anyMatch(f -> f.getClass().getSimpleName().equals("DefaultMethodFilter"));
        assertTrue("DefaultMethodFilter should still be present after removal", containsDefault);
    }
}
