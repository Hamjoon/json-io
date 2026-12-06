package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SDTest {

    // Simple class used for the filter test
    public static class TestClass {
        public String getSecret() {
            return "top‑secret";
        }

        public String getValue() {
            return "normal";
        }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static PERMANENT_METHOD_FILTERS map and clear it
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentMap = (Map<String, MethodFilter>) mapField.get(null);
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 2. Add a permanent named method filter for TestClass.getSecret()
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter("secretFilter", TestClass.class, "getSecret");

        // -----------------------------------------------------------------
        // 3. Verify that the filter is stored in the static map
        // -----------------------------------------------------------------
        assertEquals("Map should contain exactly one entry", 1, permanentMap.size());
        assertTrue("Map should contain the key 'secretFilter'", permanentMap.containsKey("secretFilter"));

        MethodFilter filter = permanentMap.get("secretFilter");
        assertNotNull("Filter instance must not be null", filter);
        assertTrue("Filter must be a NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // 4. Verify the internal state of the NamedMethodFilter (name, class, method)
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Use reflection because the fields are private
        Field nameField = NamedMethodFilter.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("secretFilter", nameField.get(namedFilter));

        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        assertEquals(TestClass.class, clazzField.get(namedFilter));

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        assertEquals("getSecret", methodNameField.get(namedFilter));

        // -----------------------------------------------------------------
        // 5. Verify filter behaviour: the specified method is filtered out,
        //    all other methods are allowed.
        // -----------------------------------------------------------------
        Method secretMethod = TestClass.class.getMethod("getSecret");
        Method valueMethod = TestClass.class.getMethod("getValue");

        // The filter should reject the secret method (return false)
        assertFalse("NamedMethodFilter should reject the specified method",
                namedFilter.accept(secretMethod));

        // The filter should accept any other method (return true)
        assertTrue("NamedMethodFilter should accept other methods",
                namedFilter.accept(valueMethod));
    }
}
