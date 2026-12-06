package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed
        boolean firstAddResult = list.add("first");
        assertTrue("Adding the first element should return true", firstAddResult);
        assertEquals("List size should be 1 after first add", 1, list.size());
        assertEquals("The element stored should be the one added", "first", list.get(0));

        // Second add should fail (SingletonList can hold only one element)
        boolean secondAddResult = list.add("second");
        assertFalse("Adding a second element should return false", secondAddResult);
        assertEquals("List size should remain 1 after failed add", 1, list.size());
        assertEquals("The original element should remain unchanged", "first", list.get(0));
    }
}
