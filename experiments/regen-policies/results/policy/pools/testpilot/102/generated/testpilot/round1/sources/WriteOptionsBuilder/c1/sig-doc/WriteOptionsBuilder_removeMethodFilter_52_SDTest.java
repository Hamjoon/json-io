package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        NamedMethodFilter namedFilter = new NamedMethodFilter("myTestFilter", mockFilter);
        builder.addMethodFilter(namedFilter);

        // Verify the filter was added
        List<?> before = getMethodFilters(builder);
        assertTrue("Filter should be present before removal",
                before.stream()
                        .anyMatch(f -> f instanceof NamedMethodFilter &&
                                ((NamedMethodFilter) f).getName().equals("myTestFilter")));

        // Act: remove the filter by name
        builder.removeMethodFilter("myTestFilter");

        // Assert: the filter list no longer contains the named filter
        List<?> after = getMethodFilters(builder);
        List<String> remainingNames = after.stream()
                .filter(f -> f instanceof NamedMethodFilter)
                .map(f -> ((NamedMethodFilter) f).getName())
                .collect(Collectors.toList());

        assertFalse("Filter should have been removed", remainingNames.contains("myTestFilter"));
    }

    /**
     * Helper that uses reflection to obtain the internal method filter list from WriteOptionsBuilder.
     */
    @SuppressWarnings("unchecked")
    private List<?> getMethodFilters(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        return (List<?>) field.get(builder);
    }
}
