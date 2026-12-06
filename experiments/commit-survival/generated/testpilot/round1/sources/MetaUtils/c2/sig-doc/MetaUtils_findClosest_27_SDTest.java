package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_findClosest_27_SDTest {

    @Test
    public void testFindClosest() {
        // Prepare a map of classes to a simple String identifier
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(Number.class, "number");
        workers.put(Object.class, "object");
        workers.put(java.util.Collection.class, "collection");
        workers.put(java.util.List.class, "list");

        // 1. Integer should resolve to Number (closer than Object)
        String resultInt = MetaUtils.findClosest(Integer.class, workers, "default");
        assertEquals("number", resultInt);

        // 2. ArrayList should resolve to List (closer than Collection)
        String resultArrayList = MetaUtils.findClosest(java.util.ArrayList.class, workers, "default");
        assertEquals("list", resultArrayList);

        // 3. A class with no assignable entry should return the default value
        Map<Class<?>, String> emptyWorkers = new HashMap<>();
        emptyWorkers.put(Integer.class, "int");
        emptyWorkers.put(Double.class, "double");
        String resultString = MetaUtils.findClosest(String.class, emptyWorkers, "default");
        assertEquals("default", resultString);
    }
}
