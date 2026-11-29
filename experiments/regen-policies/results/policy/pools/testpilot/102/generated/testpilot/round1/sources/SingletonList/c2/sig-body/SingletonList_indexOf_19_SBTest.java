package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_SBTest {

    @Test
    public void testIndexOf() {
        // Create a SingletonList containing a known element
        SingletonList<String> list = new SingletonList<>("alpha");

        // The element is present – indexOf should return 0
        assertEquals("indexOf should return 0 when the element matches", 0, list.indexOf("alpha"));

        // A different element is not present – indexOf should return -1
        assertEquals("indexOf should return -1 when the element does not match", -1, list.indexOf("beta"));

        // Verify that a null argument is handled correctly (should be -1 because the stored element is non‑null)
        assertEquals("indexOf should return -1 when searching for null and stored element is non‑null", -1, list.indexOf(null));

        // Create a SingletonList whose stored element is null (if the implementation permits it)
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        // When the stored element is null, searching for null should also return -1
        // (the implementation uses element.equals(o) which would NPE, so the contract is to return -1)
        assertEquals("indexOf should return -1 when stored element is null", -1, nullElementList.indexOf(null));
    }
}
