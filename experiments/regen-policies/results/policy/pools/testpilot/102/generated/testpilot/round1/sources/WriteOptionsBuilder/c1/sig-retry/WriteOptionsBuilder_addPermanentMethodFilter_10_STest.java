package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act – add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // -----------------------------------------------------------------
        // Find the internal static map that stores permanent method filters.
        // The exact field name is an implementation detail and may change,
        // therefore we locate the first static field whose type is assignable
        // from java.util.Map. This makes the test robust against future
        // refactorings of the field name.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Map field that holds permanent method filters", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(null);
        assertNotNull("The permanent method filter map should not be null", filterMap);

        // Assert – the map contains the newly added filter under the correct key
        assertTrue("The filter map should contain the key we added", filterMap.containsKey(filterName));
        assertSame("The filter stored in the map should be the same instance we passed",
                mockFilter, filterMap.get(filterName));

        // Clean‑up – remove the test entry so that other tests are not affected
        filterMap.remove(filterName);
    }
}
