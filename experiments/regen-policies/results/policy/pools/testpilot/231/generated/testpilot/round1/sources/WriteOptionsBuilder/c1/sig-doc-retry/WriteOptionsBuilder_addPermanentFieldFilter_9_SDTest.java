package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create two distinct mock FieldFilter instances
        // -----------------------------------------------------------------
        // The FieldFilter interface expects three parameters (obj, field, value)
        // so the lambda must match that signature.
        FieldFilter filterA = (obj, field, value) -> true;   // always accept
        FieldFilter filterB = (obj, field, value) -> false;  // always reject

        // -----------------------------------------------------------------
        // Act – add the first permanent filter under the name "myFilter"
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentFieldFilter("myFilter", filterA);

        // -----------------------------------------------------------------
        // Use reflection to obtain the private static map that stores the
        // permanent field filters inside WriteOptionsBuilder.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentMap = (Map<String, FieldFilter>) mapField.get(null);

        // -----------------------------------------------------------------
        // Assert – the map now contains the entry we added
        // -----------------------------------------------------------------
        assertNotNull("Permanent field filter map should not be null", permanentMap);
        assertTrue("Map should contain key 'myFilter'", permanentMap.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance we added", filterA, permanentMap.get("myFilter"));

        // -----------------------------------------------------------------
        // Act – add another filter with the same name, which should replace the old one
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentFieldFilter("myFilter", filterB);

        // -----------------------------------------------------------------
        // Assert – the map still contains the key but now points to the new filter
        // -----------------------------------------------------------------
        assertEquals("Map should still contain exactly one entry", 1, permanentMap.size());
        assertSame("Stored filter should now be the second instance", filterB, permanentMap.get("myFilter"));
    }
}
