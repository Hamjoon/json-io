package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Obtain the private static map that holds the permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);
        assertNotNull("BASE_FIELD_FILTERS map should not be null", baseFieldFilters);

        // Ensure a clean state for the test key
        String testKey = "myTestFilter";
        baseFieldFilters.remove(testKey);

        // First filter instance
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, filter1);

        // Verify that the map now contains the entry with the correct instance
        assertTrue("Map should contain the test key after first addition", baseFieldFilters.containsKey(testKey));
        assertSame("Stored filter should be the first mock instance", filter1, baseFieldFilters.get(testKey));

        // Second filter instance (to test overwriting behavior)
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, filter2);

        // Verify that the entry has been replaced with the new instance
        assertTrue("Map should still contain the test key after second addition", baseFieldFilters.containsKey(testKey));
        assertSame("Stored filter should be the second mock instance after overwrite", filter2, baseFieldFilters.get(testKey));
    }
}
