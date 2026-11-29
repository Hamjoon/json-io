package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Arrange: create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Act: attempt to remove the element (should throw UnsupportedOperationException)
        set.remove("element");

        // No need for assertions because the expected exception annotation handles verification
    }
}
