package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_STest {

    // Simple POJO used for the alias test
    public static class Sample {
        public int value = 42;
    }

    @Test
    public void testAliasTypeName() throws Exception {
        // Build WriteOptions with an alias for the Sample class.
        // The current version of the library does not provide a static builder()
        // method, so we instantiate the builder directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(Sample.class, "MySampleAlias");
        WriteOptions options = builder.build();

        // Verify that the options object is not null
        assertNotNull("WriteOptions should not be null", options);

        // Retrieve the alias map from WriteOptions.
        // Newer versions expose a public getAliasMap() method, older versions keep it
        // as a private field named "aliasMap". We handle both cases via reflection.
        Map<Class<?>, String> aliasMap;
        try {
            Method getter = WriteOptions.class.getMethod("getAliasMap");
            //noinspection unchecked
            aliasMap = (Map<Class<?>, String>) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            Field field = WriteOptions.class.getDeclaredField("aliasMap");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<Class<?>, String>) field.get(options);
        }

        // Verify that the alias map is initialized and contains the expected entry
        assertNotNull("Alias map should be initialized", aliasMap);
        assertTrue("Alias map should contain the Sample class",
                aliasMap.containsKey(Sample.class));
        assertEquals("Alias for Sample class should match the supplied value",
                "MySampleAlias", aliasMap.get(Sample.class));
    }
}
