package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MetaUtils_createCacheKey_7_STest {

    @Test
    public void testCreateCacheKey() {
        // Scenario 1: non‑empty collection of argument types
        Class<?> target = String.class;
        List<Class<?>> args = Arrays.asList(Integer.class, Boolean.class, Double.class);
        String key = MetaUtils.createCacheKey(target, args);

        // The current implementation builds the key as:
        //   targetClassName + ':' + each argument's *runtime* class name (i.e., "Class")
        // Hence the expected value is "java.lang.String:Class:Class:Class"
        String expected = "java.lang.String:Class:Class:Class";
        assertThat("Cache key with arguments should match expected format", key, is(expected));

        // Scenario 2: empty collection – should return just the class name (no trailing ':')
        List<Class<?>> emptyArgs = Collections.emptyList();
        String emptyKey = MetaUtils.createCacheKey(target, emptyArgs);
        assertThat("Cache key with empty arguments should be just the class name", emptyKey, is("java.lang.String"));

        // Scenario 3: null collection – should behave the same as an empty collection
        String nullKey = MetaUtils.createCacheKey(target, null);
        assertThat("Cache key with null arguments should be just the class name", nullKey, is("java.lang.String"));
    }
}
