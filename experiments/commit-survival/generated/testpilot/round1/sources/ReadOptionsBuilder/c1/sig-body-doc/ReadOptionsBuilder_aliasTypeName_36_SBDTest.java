package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "Str");

        // Assert that the builder returns itself for chaining
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to locate the internal alias map (named 'typeAliases' in the library)
        Field aliasField = null;
        Class<?> cls = builder.getClass();
        while (cls != null) {
            try {
                aliasField = cls.getDeclaredField("typeAliases");
                break;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Unable to locate the internal alias map field (typeAliases)", aliasField);
        aliasField.setAccessible(true);

        Object mapObj = aliasField.get(builder);
        assertTrue("Internal alias map should be a java.util.Map", mapObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapObj;

        // Verify that the alias was correctly stored
        assertEquals("Alias for java.lang.String should be 'Str'",
                "Str", aliasMap.get(String.class.getName()));
    }
}
