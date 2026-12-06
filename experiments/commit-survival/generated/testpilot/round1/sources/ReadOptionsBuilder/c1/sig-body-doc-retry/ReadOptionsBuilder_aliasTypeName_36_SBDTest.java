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

        // -----------------------------------------------------------------
        // Locate the internal alias map via reflection.
        // The exact field name may differ between library versions, so we
        // search for any field of type java.util.Map that contains the
        // expected entry (String.class.getName() -> "Str").
        // -----------------------------------------------------------------
        boolean aliasFound = false;
        Class<?> cls = builder.getClass();

        while (cls != null && !aliasFound) {
            for (Field f : cls.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object mapObj = f.get(builder);
                    if (mapObj instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<Object, Object> map = (Map<Object, Object>) mapObj;
                        if ("Str".equals(map.get(String.class.getName()))) {
                            aliasFound = true;
                            break;
                        }
                    }
                }
            }
            cls = cls.getSuperclass();
        }

        assertTrue("The internal alias map should contain the alias for java.lang.String",
                aliasFound);
    }
}
