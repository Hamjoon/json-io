package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MetaUtils_createCacheKey_7_SBTest {

    @Test
    public void testCreateCacheKey() {
        // Scenario 1: non‑empty collection with null and various object types
        List<Object> args = Arrays.asList(
                null,
                Integer.valueOf(42),
                "sample",
                new Date()
        );
        String expected = "java.lang.String"
                + ":null"
                + ":Integer"
                + ":String"
                + ":Date";
        String actual = MetaUtils.createCacheKey(String.class, args);
        assertEquals("Cache key should include class name and simple names of arguments (null handled)", expected, actual);

        // Scenario 2: empty collection – should return only the class name
        List<Object> empty = Collections.emptyList();
        String expectedEmpty = "java.util.ArrayList";
        String actualEmpty = MetaUtils.createCacheKey(ArrayList.class, empty);
        assertEquals("Cache key for empty args should be just the class name", expectedEmpty, actualEmpty);
    }
}
