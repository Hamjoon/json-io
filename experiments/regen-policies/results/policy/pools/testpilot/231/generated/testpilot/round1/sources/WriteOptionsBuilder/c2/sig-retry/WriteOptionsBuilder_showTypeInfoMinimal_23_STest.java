package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_STest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable minimal type‑info handling
        builder.showTypeInfoMinimal();

        // The builder creates a WriteOptions instance via build()
        WriteOptions options = builder.build();

        // Assert – the options object is not null
        assertNotNull("WriteOptions should be created", options);

        // Use reflection to verify the internal state (public getters may not be public in all versions)
        Class<?> optClass = options.getClass();

        // 1. Verify that type‑info is enabled
        Method isShowTypeInfo = optClass.getDeclaredMethod("isShowTypeInfo");
        isShowTypeInfo.setAccessible(true);
        boolean showTypeInfo = (boolean) isShowTypeInfo.invoke(options);
        assertTrue("showTypeInfo should be true after showTypeInfoMinimal()", showTypeInfo);

        // 2. Verify that the type‑info mode is MINIMAL
        Method getTypeInfo = optClass.getDeclaredMethod("getTypeInfo");
        getTypeInfo.setAccessible(true);
        Object typeInfo = getTypeInfo.invoke(options);
        // The enum constant name for minimal mode is expected to be "MINIMAL"
        assertEquals("TypeInfo should be MINIMAL after showTypeInfoMinimal()", "MINIMAL", typeInfo.toString());
    }
}
