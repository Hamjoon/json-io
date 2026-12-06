package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Builder with the old‑way enum‑set handling enabled
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumSetOldWay(true);
        assertTrue("writeEnumSetOldWay(true) should set the internal flag to true",
                readEnumSetOldWayFlag(builderTrue));

        // Builder with the old‑way enum‑set handling disabled
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumSetOldWay(false);
        assertFalse("writeEnumSetOldWay(false) should set the internal flag to false",
                readEnumSetOldWayFlag(builderFalse));
    }

    /**
     * Retrieves the value of the internal flag that controls the “old‑way” handling of
     * {@code EnumSet}.  The flag lives either directly in {@link WriteOptionsBuilder}
     * (field name {@code writeEnumSetOldWay}) or inside the {@link WriteOptions}
     * instance held by the builder (field name {@code writeEnumSetOldWay}).
     *
     * @param builder the {@code WriteOptionsBuilder} instance to inspect
     * @return the current value of the flag
     * @throws Exception if the flag cannot be located or accessed
     */
    private static boolean readEnumSetOldWayFlag(WriteOptionsBuilder builder) throws Exception {
        // 1. Try to find the flag directly on the builder.
        Field flagField = findBooleanField(WriteOptionsBuilder.class,
                "writeEnumSetOldWay", "enumSetOldWay", "enumSetOldWayFlag", "writeEnumSetOldWayFlag");
        if (flagField != null) {
            flagField.setAccessible(true);
            return flagField.getBoolean(builder);
        }

        // 2. If not found, the builder probably delegates to a WriteOptions instance.
        //    Locate the WriteOptions field (commonly named "options" or "writeOptions").
        Field optionsField = findField(WriteOptionsBuilder.class, "options", "writeOptions", "writeOpts");
        if (optionsField == null) {
            fail("Unable to locate the WriteOptions field inside WriteOptionsBuilder");
        }
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions instance inside builder should not be null", writeOptions);

        // 3. Now locate the flag inside the WriteOptions object.
        Class<?> writeOptionsClass = writeOptions.getClass();
        Field innerFlag = findBooleanField(writeOptionsClass,
                "writeEnumSetOldWay", "enumSetOldWay", "enumSetOldWayFlag", "writeEnumSetOldWayFlag");
        if (innerFlag == null) {
            fail("Unable to locate the internal flag for writeEnumSetOldWay in WriteOptions");
        }
        innerFlag.setAccessible(true);
        return innerFlag.getBoolean(writeOptions);
    }

    /**
     * Searches a class for a boolean field whose name matches one of the supplied candidates.
     *
     * @param clazz the class to search
     * @param candidates possible field names
     * @return the matching {@link Field} or {@code null} if none found
     */
    private static Field findBooleanField(Class<?> clazz, String... candidates) {
        for (String name : candidates) {
            try {
                Field f = clazz.getDeclaredField(name);
                if (f.getType() == boolean.class) {
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }
        // As a fallback, scan all boolean fields and return the first one whose name contains "enum"
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getType() == boolean.class && f.getName().toLowerCase().contains("enum")) {
                return f;
            }
        }
        return null;
    }

    /**
     * Searches a class for a field whose name matches one of the supplied candidates,
     * regardless of its type.
     *
     * @param clazz the class to search
     * @param candidates possible field names
     * @return the matching {@link Field} or {@code null} if none found
     */
    private static Field findField(Class<?> clazz, String... candidates) {
        for (String name : candidates) {
            try {
                return clazz.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }
        // fallback: return the first non‑synthetic field
        for (Field f : clazz.getDeclaredFields()) {
            if (!f.isSynthetic()) {
                return f;
            }
        }
        return null;
    }
}
