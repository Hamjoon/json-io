package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_SDTest {

    /** Simple placeholder class used as the “unknown type” replacement. */
    public static class Dummy {}

    @Test
    public void testUnknownTypeClass() throws Exception {
        // -----------------------------------------------------------------
        // 1) Verify that a non‑null class is stored correctly in the built
        //    ReadOptions instance.
        // -----------------------------------------------------------------
        Object optsWithDummy = new ReadOptionsBuilder()
                .unknownTypeClass(Dummy.class)
                .build();

        Field f = optsWithDummy.getClass().getDeclaredField("unknownTypeClass");
        f.setAccessible(true);
        Object storedClass = f.get(optsWithDummy);
        assertSame("The unknown type class should be the Dummy class that was set",
                Dummy.class, storedClass);

        // -----------------------------------------------------------------
        // 2) Verify that passing null clears the setting (the field becomes null).
        // -----------------------------------------------------------------
        Object optsWithNull = new ReadOptionsBuilder()
                .unknownTypeClass(null)
                .build();

        Field f2 = optsWithNull.getClass().getDeclaredField("unknownTypeClass");
        f2.setAccessible(true);
        Object storedNull = f2.get(optsWithNull);
        assertNull("The unknown type class should be null when null is supplied", storedNull);
    }
}
