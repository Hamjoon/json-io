package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#findClosest(Class, Map, Object)}.
 */
public class MetaUtils_findClosest_27_SDTest {

    @Test
    public void testFindClosest() {
        // Prepare a map with several classes and associated values.
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(Object.class, "object");
        workers.put(Number.class, "number");
        workers.put(Integer.class, "integer");

        // 1. Exact match – the most specific class should win.
        String resultExact = MetaUtils.findClosest(Integer.class, workers, "default");
        assertEquals("integer", resultExact);

        // 2. Subclass of Number but not Integer – Number should be chosen.
        String resultDouble = MetaUtils.findClosest(Double.class, workers, "default");
        assertEquals("number", resultDouble);

        // 3. Unrelated class – Object is the ultimate superclass.
        String resultString = MetaUtils.findClosest(String.class, workers, "default");
        assertEquals("object", resultString);

        // 4. When the map is empty the supplied default must be returned.
        Map<Class<?>, String> empty = new HashMap<>();
        String resultDefault = MetaUtils.findClosest(Boolean.class, empty, "default");
        assertEquals("default", resultDefault);
    }
}
