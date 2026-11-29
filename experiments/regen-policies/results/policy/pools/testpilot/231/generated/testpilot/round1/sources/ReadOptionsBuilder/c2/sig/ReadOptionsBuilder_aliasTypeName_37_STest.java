package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple test class to use as a type for aliasing
    private static class SampleType {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(SampleType.class, "sample-alias");

        // Assert that the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to inspect the private alias maps inside ReadOptionsBuilder
        Field aliasToClassField = ReadOptionsBuilder.class.getDeclaredField("aliasToClass");
        aliasToClassField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasToClass = (Map<String, Class<?>>) aliasToClassField.get(builder);

        Field classToAliasField = ReadOptionsBuilder.class.getDeclaredField("classToAlias");
        classToAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> classToAlias = (Map<Class<?>, String>) classToAliasField.get(builder);

        // Verify that the alias was correctly registered in both maps
        assertEquals("Alias map should contain the correct class for the alias",
                SampleType.class, aliasToClass.get("sample-alias"));
        assertEquals("Class‑to‑alias map should contain the correct alias for the class",
                "sample-alias", classToAlias.get(SampleType.class));
    }
}
