package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> firstType = ArrayList.class;
        String alias = "MyList";

        // Act – add first alias
        ReadOptionsBuilder returned = builder.aliasTypeName(firstType, alias);

        // Assert – method returns the same builder instance
        assertSame("aliasTypeName should return the same builder", builder, returned);

        // Use reflection to inspect the private alias map
        Field aliasMapField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Verify that the alias was stored correctly
        assertEquals("Alias map should contain the correct entry",
                alias, aliasMap.get(firstType.getName()));

        // Act – attempt to add the same alias for a different type (should fail)
        try {
            builder.aliasTypeName(LinkedList.class, alias);
            fail("Expected IllegalArgumentException when adding a duplicate alias for a different type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – verify message mentions the duplicate alias
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString(alias));
        }
    }
}
