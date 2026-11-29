package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a SingletonList containing a single element.
        // The constructor of SingletonList takes the single element as an argument.
        SingletonList<String> list = new SingletonList<>("single-element");

        // Attempt to remove the element – should throw UnsupportedOperationException.
        list.remove("single-element");
    }
}
