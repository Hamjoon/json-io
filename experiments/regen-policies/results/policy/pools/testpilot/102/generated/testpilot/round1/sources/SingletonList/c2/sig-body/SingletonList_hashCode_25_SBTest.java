package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests for {@link SingletonList#hashCode()}.
 */
public class SingletonList_hashCode_25_SBTest {

    @Test
    public void testHashCode() {
        // Case 1: list is empty (element is UNINITIALIZED) – hashCode should be 1
        SingletonList<String> emptyList = new SingletonList<>();
        assertEquals("Hash code of an uninitialized SingletonList should be 1", 1, emptyList.hashCode());

        // Case 2: list contains a single element – hashCode should be based on that element
        SingletonList<String> singleElementList = new SingletonList<>();
        String element = "testElement";
        singleElementList.add(element);
        int expectedHash = Arrays.hashCode(new Object[]{element});
        assertEquals("Hash code of a SingletonList with one element should match Arrays.hashCode", expectedHash, singleElementList.hashCode());
    }
}
