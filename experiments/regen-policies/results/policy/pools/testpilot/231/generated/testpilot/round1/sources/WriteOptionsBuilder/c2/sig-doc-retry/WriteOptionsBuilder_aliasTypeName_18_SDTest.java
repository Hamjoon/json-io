package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_18_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // a simple class to be aliased
        class Sample {}

        // build options with an alias for Sample
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "SAMPLE_ALIAS");

        WriteOptions options = builder.build();

        // obtain the internal alias map (public getter if present, otherwise via reflection)
        Map<?, ?> aliasMap;
        try {
            Method getter = options.getClass().getMethod("getTypeAliases");
            aliasMap = (Map<?, ?>) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            Field field = options.getClass().getDeclaredField("typeAliases");
            field.setAccessible(true);
            aliasMap = (Map<?, ?>) field.get(options);
        }

        assertNotNull("Alias map should not be null", aliasMap);
        // the key is the fully‑qualified class name, the value is the alias we supplied
        assertThat(aliasMap, Matchers.hasEntry(Sample.class.getName(), "SAMPLE_ALIAS"));
    }
}
