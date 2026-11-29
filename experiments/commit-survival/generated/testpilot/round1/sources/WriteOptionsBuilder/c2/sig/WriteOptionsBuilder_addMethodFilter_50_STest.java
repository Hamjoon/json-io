package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

public class WriteOptionsBuilder_addMethodFilter_50_STest {

    @Test
    public void testAddMethodFilter() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act
        WriteOptionsBuilder returned = builder.addMethodFilter(filterName, mockFilter);

        // Assert fluent return
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to verify the internal map contains the added filter
        try {
            java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(builder);
            assertNotNull("Internal methodFilters map should not be null", methodFilters);
            assertThat("Method filter should be stored under the given name",
                    methodFilters, hasEntry(filterName, mockFilter));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access internal methodFilters map: " + e);
        }
    }
}
