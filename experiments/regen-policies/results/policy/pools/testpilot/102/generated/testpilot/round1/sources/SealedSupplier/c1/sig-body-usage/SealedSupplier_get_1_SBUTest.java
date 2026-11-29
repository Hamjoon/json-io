package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealedSupplier_get_1_SBUTest {

    @Test
    public void testGet() {
        // 1. Verify that a non‑null sealed value is returned correctly.
        SealedSupplier<String> stringSupplier = new SealedSupplier<>("hello");
        assertEquals("hello", stringSupplier.get());

        // 2. Verify that a null sealed value is handled correctly.
        SealedSupplier<Object> nullSupplier = new SealedSupplier<>(null);
        assertNull(nullSupplier.get());

        // 3. Verify that the supplier returns the exact same reference for mutable objects.
        List<Integer> mutableList = new ArrayList<>();
        mutableList.add(1);
        SealedSupplier<List<Integer>> listSupplier = new SealedSupplier<>(mutableList);
        assertSame(mutableList, listSupplier.get());

        // 4. Changing the mutable object after sealing should be visible through the supplier
        //    because the supplier holds the original reference.
        mutableList.add(2);
        assertEquals(Arrays.asList(1, 2), listSupplier.get());
    }
}
