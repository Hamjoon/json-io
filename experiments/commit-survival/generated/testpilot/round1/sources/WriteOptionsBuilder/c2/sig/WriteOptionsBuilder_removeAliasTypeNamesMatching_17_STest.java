package com.cedarsoftware.io;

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

/**
 * Tests for {@link WriteOptionsBuilder#removeAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_STest {

    /** Simple POJO used for serialization tests. */
    public static class TestBean {
        public int value = 42;
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() {
        // Arrange – create a bean instance
        TestBean bean = new TestBean();

        // Act – serialize with default options (no alias removal)
        String jsonWithAlias = JsonWriter.objectToJson(bean, new WriteOptionsBuilder().build());

        // Assert – default JSON must contain the "$type" alias field
        assertThat("Default JSON should contain a $type alias", jsonWithAlias, Matchers.containsString("$type"));

        // Act – serialize with a pattern that matches the bean's class name
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .removeAliasTypeNamesMatching(".*TestBean"); // regex matches the full class name
        String jsonWithoutAlias = JsonWriter.objectToJson(bean, builder.build());

        // Assert – the "$type" field must be removed from the output
        assertThat("JSON with alias removal should NOT contain $type", jsonWithoutAlias, Matchers.not(Matchers.containsString("$type")));

        // Additionally, ensure that the actual data is still present
        assertThat("Serialized value should still be present", jsonWithoutAlias, Matchers.containsString("\"value\":42"));
    }
}
