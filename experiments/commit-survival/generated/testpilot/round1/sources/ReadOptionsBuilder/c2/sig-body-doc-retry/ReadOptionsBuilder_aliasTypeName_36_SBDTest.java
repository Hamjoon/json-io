package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add an alias for java.lang.String
        builder.aliasTypeName(String.class, "Str");

        // The alias map lives inside the ReadOptions instance that the builder holds.
        // First obtain the private 'options' field from the builder,
        // then obtain the private 'typeAliases' field from that ReadOptions instance.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        Field aliasField = readOptions.getClass().getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(readOptions);

        // Assert – the map contains the expected entry
        assertNotNull("Alias map should have been created", aliasMap);
        assertEquals("Alias for java.lang.String should be stored",
                "Str", aliasMap.get(String.class.getName()));

        // Act – chain another call and verify the returned builder is the same instance
        ReadOptionsBuilder returned = builder.aliasTypeName(Integer.class, "Int");
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Assert – the second alias is present
        assertEquals("Alias for java.lang.Integer should be stored",
                "Int", aliasMap.get(Integer.class.getName()));

        // Act – add the same alias again (should be a no‑op, not a duplicate)
        builder.aliasTypeName(String.class, "Str");

        // Assert – map size has not increased
        assertEquals("Map should contain exactly two entries after re‑adding the same alias",
                2, aliasMap.size());
    }
}
