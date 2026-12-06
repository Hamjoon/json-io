package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeMethodFilter_52_SDTest {

    @Test
    public void testRemoveMethodFilter() throws Exception {
        // Arrange: create a builder and add a method filter with a name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        builder.addMethodFilter("myTestFilter", mockFilter);

        // Verify the filter was added
        List<?> before = getMethodFilters(builder);
        assertTrue("Filter should be present before removal",
                before.stream().anyMatch(f -> f == mockFilter));

        // Act: remove the filter by name
        builder.removeMethodFilter("myTestFilter");

        // Assert: the filter list no longer contains the filter we added
        List<?> after = getMethodFilters(builder);
        List<Object> remaining = after.stream().collect(Collectors.toList());

        assertFalse("Filter should have been removed", remaining.contains(mockFilter));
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
