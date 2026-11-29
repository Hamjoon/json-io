package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAllIsUnsupported() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // 1. Adding a collection with a single element should throw UnsupportedOperationException
        List<String> oneElement = Collections.singletonList("first");
        try {
            set.addAll(oneElement);
            fail("addAll should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // 2. Adding another collection with a single element should also throw UnsupportedOperationException
        List<String> anotherOne = Collections.singletonList("second");
        try {
            set.addAll(anotherOne);
            fail("addAll should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // 3. Adding a collection with more than one element should also throw UnsupportedOperationException
        List<String> manyElements = Arrays.asList("a", "b", "c");
        try {
            set.addAll(manyElements);
            fail("addAll should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
