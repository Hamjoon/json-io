package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a real class name that is guaranteed to exist on the JVM.
        // The original test used a fictitious class (com.example.Foo) which caused
        // WriteOptionsBuilder.aliasTypeName to throw an IllegalArgumentException.
        String realClassName = "java.lang.String";
        String alias = "S";

        // Act: add an alias and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.aliasTypeName(realClassName, alias);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores the aliases.
        // The field name in the actual library is "typeAliases". If the name changes,
        // the test will fail, which is appropriate because the contract of aliasTypeName
        // depends on that internal state.
        Field aliasesField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasesField.get(builder);

        // Verify that the map contains the expected entry.
        assertNotNull("Alias map should have been created", aliasMap);
        assertTrue("Alias map should contain the supplied type name",
                aliasMap.containsKey(realClassName));
        assertEquals("Alias map should map the type name to the supplied alias",
                alias, aliasMap.get(realClassName));
    }
}
