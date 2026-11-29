package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static map that holds the permanent method filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean start for the test key.
        permanentFilters.remove("testFilter");

        // First filter registration.
        MethodFilter filter1 = new NamedMethodFilter(Object.class, "methodA");
        WriteOptionsBuilder.addPermanentMethodFilter("testFilter", filter1);

        assertTrue("The permanent filter map should contain the key after first registration",
                permanentFilters.containsKey("testFilter"));
        assertSame("The stored filter should be the one that was added first",
                filter1, permanentFilters.get("testFilter"));

        // Register a second filter with the same name – it should replace the previous one.
        MethodFilter filter2 = new NamedMethodFilter(Object.class, "methodB");
        WriteOptionsBuilder.addPermanentMethodFilter("testFilter", filter2);

        assertTrue("The permanent filter map should still contain the key after replacement",
                permanentFilters.containsKey("testFilter"));
        assertSame("The stored filter should be the most recently added filter",
                filter2, permanentFilters.get("testFilter"));
    }
}
