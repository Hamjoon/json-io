package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#unknownTypeClass(Class)}.
 */
public class ReadOptionsBuilder_unknownTypeClass_31_SBDTest {

    @Test
    public void testUnknownTypeClass() {
        // ----- scenario 1: set a concrete class -----
        class Dummy {}

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.unknownTypeClass(Dummy.class);
        Object readOptions = builder.build();               // the built ReadOptions instance

        try {
            Field f = readOptions.getClass().getDeclaredField("unknownTypeClass");
            f.setAccessible(true);
            Object value = f.get(readOptions);
            assertEquals("The unknownTypeClass should be the class that was set.", Dummy.class, value);
        } catch (Exception e) {
            fail("Reflection on ReadOptions failed for non‑null class: " + e);
        }

        // ----- scenario 2: set null (should result in null) -----
        ReadOptionsBuilder builderNull = new ReadOptionsBuilder();
        builderNull.unknownTypeClass(null);
        Object readOptionsNull = builderNull.build();

        try {
            Field f = readOptionsNull.getClass().getDeclaredField("unknownTypeClass");
            f.setAccessible(true);
            Object value = f.get(readOptionsNull);
            assertNull("The unknownTypeClass should be null when set to null.", value);
        } catch (Exception e) {
            fail("Reflection on ReadOptions failed for null class: " + e);
        }
    }
}
