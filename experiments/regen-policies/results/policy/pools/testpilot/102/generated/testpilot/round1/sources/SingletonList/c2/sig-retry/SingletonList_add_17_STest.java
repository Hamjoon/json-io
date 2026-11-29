package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtBeginningThrows() {
        // Attempt to insert at the beginning of a singleton list
        SingletonList<String> list = new SingletonList<>("first");
        list.add(0, "zero");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtEndThrows() {
        // Attempt to append to the end of a singleton list
        SingletonList<String> list = new SingletonList<>("first");
        list.add(1, "second");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtInvalidIndexThrows() {
        // Attempt to add at an invalid index
        SingletonList<String> list = new SingletonList<>("first");
        list.add(2, "invalid");
    }
}
