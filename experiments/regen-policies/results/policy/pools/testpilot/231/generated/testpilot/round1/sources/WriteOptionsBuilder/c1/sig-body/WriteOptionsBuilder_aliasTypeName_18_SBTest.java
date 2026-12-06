package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_SBTest {

    // a simple dummy class to use as the type argument
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – invoke the method under test
        WriteOptionsBuilder returned = builder.aliasTypeName(Dummy.class, "MyAlias");

        // assert – the method should be fluent
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // now reach the private 'aliasTypeNames' map inside the WriteOptions instance
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // verify that the map contains the expected entry
        assertNotNull("alias map should have been created", aliasMap);
        assertTrue("alias map should contain the key for Dummy class",
                aliasMap.containsKey(Dummy.class.getName()));
        assertEquals("MyAlias", aliasMap.get(Dummy.class.getName()));
    }
}
