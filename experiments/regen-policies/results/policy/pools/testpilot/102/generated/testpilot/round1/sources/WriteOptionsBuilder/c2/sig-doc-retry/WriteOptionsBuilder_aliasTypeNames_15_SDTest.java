package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of class‑name → alias
        Map<String, String> original = new HashMap<>();
        original.put("java.util.Date", "MyDate");
        original.put("java.lang.Integer", "IntAlias");

        // Create a builder and set the alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method must return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Mutate the original map after the call – the builder must have made a defensive copy
        original.put("java.lang.String", "StrAlias");
        original.remove("java.util.Date");

        // Build the final WriteOptions
        WriteOptions options = builder.build();

        // -----------------------------------------------------------------
        // Retrieve the stored alias map from WriteOptions via reflection.
        // The field name in the library is not part of the public API,
        // so we try the known possible names.
        // -----------------------------------------------------------------
        Map<String, String> storedAliases = null;
        String[] possibleFieldNames = {"typeAliases", "aliasMap", "aliasTypeNames"};
        for (String fieldName : possibleFieldNames) {
            try {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> map = (Map<String, String>) f.get(options);
                storedAliases = map;
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        assertNotNull("Could not locate the alias map field inside WriteOptions", storedAliases);

        // The stored map must reflect the state of the map at the time of the call,
        // not the later modifications.
        assertEquals("Stored alias map should contain exactly the entries supplied before mutation",
                     2, storedAliases.size());
        assertEquals("MyDate", storedAliases.get("java.util.Date"));
        assertEquals("IntAlias", storedAliases.get("java.lang.Integer"));
        assertNull("Alias for java.lang.String should not be present", storedAliases.get("java.lang.String"));
    }
}
