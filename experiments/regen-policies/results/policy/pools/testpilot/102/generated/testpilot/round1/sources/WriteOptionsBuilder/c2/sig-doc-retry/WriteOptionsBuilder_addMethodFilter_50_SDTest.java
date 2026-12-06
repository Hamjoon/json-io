package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a fresh builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter under a known name
        WriteOptionsBuilder returned = builder.addMethodFilter("myTestFilter", mockFilter);

        // Assert – the builder should be returned for fluent usage
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to locate the internal map that stores method filters.
        // The exact field name may vary between library versions, so we search
        // for any Map field that contains the key we just added.
        Map<String, MethodFilter> filterMap = null;

        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                //noinspection unchecked
                Map<?, ?> map = (Map<?, ?>) field.get(builder);
                if (map != null && map.containsKey("myTestFilter")) {
                    //noinspection unchecked
                    filterMap = (Map<String, MethodFilter>) map;
                    break;
                }
            }
        }

        // Verify that we successfully located the map and that it contains the expected entry
        assertNotNull("Internal method filter map should be found via reflection", filterMap);
        assertTrue("Method filter map should contain the added filter name",
                filterMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myTestFilter"));
    }
}
