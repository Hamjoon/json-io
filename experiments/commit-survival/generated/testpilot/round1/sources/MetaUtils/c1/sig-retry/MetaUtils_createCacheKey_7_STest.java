package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MetaUtils_createCacheKey_7_STest {

    @Test
    public void testCreateCacheKey() {
        // case 1: non‑empty argument collection
        Class<?> target = java.util.ArrayList.class;
        List<Class<?>> args = Arrays.asList(Integer.class, String.class);
        String key = MetaUtils.createCacheKey(target, args);
        // The current implementation of MetaUtils.createCacheKey builds the key as:
        //   targetClassName + ':' + each argument's Class object's simple name (which is always "Class")
        //   separated by ':' characters.
        // Therefore for two arguments we expect: "java.util.ArrayList:Class:Class"
        String expected = "java.util.ArrayList:Class:Class";
        assertEquals("Cache key with arguments does not match expected format", expected, key);

        // case 2: empty argument collection – should return just the class name
        List<Class<?>> emptyArgs = Collections.emptyList();
        String emptyKey = MetaUtils.createCacheKey(target, emptyArgs);
        assertEquals("Cache key with empty arguments should be just the class name",
                     "java.util.ArrayList", emptyKey);

        // case 3: null argument collection – should behave like empty collection
        String nullKey = MetaUtils.createCacheKey(target, null);
        assertEquals("Cache key with null arguments should be just the class name",
                     "java.util.ArrayList", nullKey);
    }
}
