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
        // Case 1: element is uninitialized – hashCode should be 1
        SingletonList<Object> uninitialized = new SingletonList<>();
        assertEquals("Hash code for uninitialized SingletonList should be 1", 1, uninitialized.hashCode());

        // Case 2: element is initialized – hashCode should delegate to Arrays.hashCode
        String element = "test-element";
        SingletonList<String> initialized = new SingletonList<>(element);
        int expected = Arrays.hashCode(new Object[]{element});
        assertEquals("Hash code for initialized SingletonList does not match Arrays.hashCode", expected, initialized.hashCode());
    }
}
