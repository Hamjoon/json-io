package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_SDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // ------------------------------------------------------------
        // Obtain a fresh WriteOptionsBuilder instance.
        // Newer versions expose a static builder() method; older ones
        // require a public constructor.
        // ------------------------------------------------------------
        WriteOptionsBuilder builder;
        try {
            Method staticBuilder = WriteOptionsBuilder.class.getMethod("builder");
            builder = (WriteOptionsBuilder) staticBuilder.invoke(null);
        } catch (NoSuchMethodException e) {
            // Fallback to the public no‑arg constructor.
            builder = new WriteOptionsBuilder();
        }

        // ------------------------------------------------------------
        // Configure the builder to never show type information and build.
        // ------------------------------------------------------------
        WriteOptions options = builder.showTypeInfoNever().build();

        // ------------------------------------------------------------
        // Verify that the resulting WriteOptions reflects the NEVER setting.
        // The library has changed over time:
        //   * newer versions expose a public getTypeInfo() returning an enum
        //   * some versions keep a private enum field named "typeInfo"
        //   * very old versions used a simple boolean field "showTypeInfo"
        // The test therefore checks each possibility via reflection.
        // ------------------------------------------------------------

        // 1. Try the public getter getTypeInfo()
        try {
            Method getTypeInfo = WriteOptions.class.getMethod("getTypeInfo");
            Object enumValue = getTypeInfo.invoke(options);
            // enum constant named NEVER
            Object never = Enum.valueOf((Class<Enum>) enumValue.getClass(), "NEVER");
            assertEquals("WriteOptions.getTypeInfo() should return TypeInfo.NEVER", never, enumValue);
            return; // success – no further checks needed
        } catch (NoSuchMethodException ignored) {
            // continue to next strategy
        }

        // 2. Try a private field named "typeInfo"
        try {
            Field typeInfoField = WriteOptions.class.getDeclaredField("typeInfo");
            typeInfoField.setAccessible(true);
            Object enumValue = typeInfoField.get(options);
            Object never = Enum.valueOf((Class<Enum>) enumValue.getClass(), "NEVER");
            assertEquals("WriteOptions.typeInfo field should be TypeInfo.NEVER", never, enumValue);
            return;
        } catch (NoSuchFieldException ignored) {
            // continue to next strategy
        }

        // 3. Fallback to the historic boolean flag "showTypeInfo"
        try {
            Field showFlag = WriteOptions.class.getDeclaredField("showTypeInfo");
            showFlag.setAccessible(true);
            boolean flag = showFlag.getBoolean(options);
            assertFalse("WriteOptions.showTypeInfo should be false when NEVER is configured", flag);
        } catch (NoSuchFieldException e) {
            fail("Unable to determine type‑info setting: no known field or getter found in WriteOptions");
        }
    }
}
