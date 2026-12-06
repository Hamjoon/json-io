package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a builder and define an alias for a fully‑qualified class name
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "java.util.ArrayList";
        String alias    = "ListAlias";

        // Act – invoke the method under test and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert – the method should return the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        // Retrieve the alias map via reflection (ReadOptions does not expose a public getter)
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getFieldValue(options, "aliasMap");

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map must not be null", aliasMap);
        assertEquals("Alias map should contain the correct type name for the alias",
                     typeName, aliasMap.get(alias));
    }

    /**
     * Utility method to read a (possibly private) field value via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
