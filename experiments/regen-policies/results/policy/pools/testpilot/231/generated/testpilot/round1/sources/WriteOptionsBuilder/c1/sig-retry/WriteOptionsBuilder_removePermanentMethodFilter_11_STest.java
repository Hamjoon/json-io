package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.MethodFilter;
import com.cedarsoftware.util.reflect.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentMethodFilter_11_STest {

    @Test
    public void testRemovePermanentMethodFilter() throws Exception {
        // Obtain the static map that holds permanent method filters.
        // The field name may differ between library versions; try the two most likely names.
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);
        assertNotNull("Permanent method filter map should not be null", permanentFilters);

        // Insert a dummy filter directly into the map.
        String testName = "dummyFilterForRemoval";
        // NamedMethodFilter requires a target class and a method name; Object.class is sufficient for the test.
        MethodFilter dummyFilter = new NamedMethodFilter(Object.class, testName);
        permanentFilters.put(testName, dummyFilter);
        assertTrue("Map should contain the test filter before removal", permanentFilters.containsKey(testName));

        // Invoke the method under test.
        WriteOptionsBuilder.removePermanentMethodFilter(testName);

        // Verify that the filter has been removed.
        assertFalse("Map should no longer contain the test filter after removal", permanentFilters.containsKey(testName));
    }
}
