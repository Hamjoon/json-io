package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeNames(java.util.Map)}.
 */
public class WriteOptionsBuilder_aliasTypeNames_14_SBTest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map with a couple of alias → type name pairs
        Map<String, String> aliases = new HashMap<>();
        aliases.put("AliasA", "com.example.TypeA");
        aliases.put("AliasB", "com.example.TypeB");

        // Spy on a fresh builder so we can verify internal calls
        WriteOptionsBuilder builder = Mockito.spy(new WriteOptionsBuilder());

        // Invoke the method under test
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // The method should be fluent – it must return the same builder instance
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Verify that addUniqueAlias was called once for each entry in the map
        for (Map.Entry<String, String> entry : aliases.entrySet()) {
            Mockito.verify(builder).addUniqueAlias(entry.getKey(), entry.getValue());
        }
    }
}
