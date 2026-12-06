package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MetaUtils_createCacheKey_7_SBTest {

    @Test
    public void testCreateCacheKey() {
        // Case 1: non‑empty collection with various element types including null
        List<Object> mixed = Arrays.asList(
                "text",                 // String
                42,                     // Integer
                null,                   // null
                new ArrayList<>()       // ArrayList
        );
        String expectedMixed = "java.lang.String:String:Integer:null:ArrayList";
        String actualMixed = MetaUtils.createCacheKey(String.class, mixed);
        assertEquals("Cache key with mixed arguments is incorrect", expectedMixed, actualMixed);

        // Case 2: empty collection – should return only the class name
        List<Object> empty = Collections.emptyList();
        String expectedEmpty = "java.lang.Integer";
        String actualEmpty = MetaUtils.createCacheKey(Integer.class, empty);
        assertEquals("Cache key with empty arguments should be just the class name", expectedEmpty, actualEmpty);
    }
}
