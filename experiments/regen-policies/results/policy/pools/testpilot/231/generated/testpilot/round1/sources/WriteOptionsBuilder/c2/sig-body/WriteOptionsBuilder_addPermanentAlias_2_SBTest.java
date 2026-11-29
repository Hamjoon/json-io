package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: pick a class and an alias
        Class<?> testClass = String.class;
        String alias1 = "MyStringAlias";
        String alias2 = "MyStringAlias2";

        // Access the private static map that holds the permanent aliases
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state for this test
        String original = aliasMap.remove(testClass.getName());

        try {
            // Act: add the first alias
            WriteOptionsBuilder.addPermanentAlias(testClass, alias1);

            // Assert: the map contains the expected entry
            assertTrue("Alias map should contain the class name after adding alias",
                    aliasMap.containsKey(testClass.getName()));
            assertEquals("Alias value should match the one added", alias1, aliasMap.get(testClass.getName()));

            // Act: add a second alias for the same class (should overwrite)
            WriteOptionsBuilder.addPermanentAlias(testClass, alias2);

            // Assert: the map now contains the new alias
            assertEquals("Alias should be overwritten with the new value", alias2, aliasMap.get(testClass.getName()));
        } finally {
            // Cleanup: restore original state to avoid side‑effects for other tests
            if (original != null) {
                aliasMap.put(testClass.getName(), original);
            } else {
                aliasMap.remove(testClass.getName());
            }
        }
    }
}
