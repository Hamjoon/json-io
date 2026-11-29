package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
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

        // Use reflection to locate the private alias map (field name may vary across versions)
        Field aliasMapField = findAliasMapField();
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
            assertThat(expected.getMessage(), Matchers.containsString(alias));
        }
    }

    /**
     * Finds the private field inside {@link ReadOptionsBuilder} that holds the type‑alias map.
     * The field name has changed in different library versions (e.g., {@code typeAliases},
     * {@code typeAliasMap}, {@code aliases}). This helper searches for the first field of type
     * {@code Map<String,String>} and returns it.
     *
     * @return the {@link Field} representing the alias map
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field findAliasMapField() throws NoSuchFieldException {
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Additional sanity check: generic types are erased at runtime, so we just accept any Map.
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate the type‑alias map field in ReadOptionsBuilder");
    }
}
