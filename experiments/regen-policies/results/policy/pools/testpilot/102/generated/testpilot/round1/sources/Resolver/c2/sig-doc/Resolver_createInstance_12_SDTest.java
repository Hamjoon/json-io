package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(com.cedarsoftware.io.JsonObject)}.
 */
public class Resolver_createInstance_12_SDTest {

    /** Simple POJO used for instance creation verification. */
    public static class Foo {
        public Foo() { }
    }

    @Test
    public void testCreateInstance() {
        // ------------------------------------------------------------
        // Arrange – a mock JsonReader (its behaviour is not needed here)
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // ------------------------------------------------------------
        // 1) When the JsonObject contains an explicit '@type' entry,
        //    Resolver must honour that type even if a different javaType
        //    was supplied to the Resolver constructor.
        // ------------------------------------------------------------
        Resolver resolverWithOverride = new Resolver(mockReader, Object.class);
        JsonObject jsonWithType = new JsonObject();
        jsonWithType.put("@type", Foo.class.getName());

        Object overriddenInstance = resolverWithOverride.createInstance(jsonWithType);
        assertThat("Instance should be of the type declared in '@type'",
                overriddenInstance, Matchers.instanceOf(Foo.class));

        // ------------------------------------------------------------
        // 2) When the JsonObject does NOT contain '@type', Resolver must
        //    fall back to the javaType supplied at construction time.
        // ------------------------------------------------------------
        Resolver resolverWithDefault = new Resolver(mockReader, Foo.class);
        JsonObject jsonWithoutType = new JsonObject(); // empty map

        Object defaultInstance = resolverWithDefault.createInstance(jsonWithoutType);
        assertThat("Instance should be of the default javaType supplied to Resolver",
                defaultInstance, Matchers.instanceOf(Foo.class));
    }
}
