package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // -----------------------------------------------------------------
        // 1) Verify the default implementation of ConvertableFactory returns
        //    false for isObjectFinal().
        // -----------------------------------------------------------------
        ConvertableFactory<Object> defaultFactory = new ConvertableFactory<Object>(Object.class) {
            @Override
            public Object create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Not needed for this test
                return null;
            }

            @Override
            public void populate(JsonReader reader, JsonObject jsonObject, Object instance, Resolver resolver) {
                // Not needed for this test
            }
        };
        assertFalse("The default ConvertableFactory should report isObjectFinal() == false",
                defaultFactory.isObjectFinal());

        // -----------------------------------------------------------------
        // 2) Verify that a subclass that overrides isObjectFinal() can change
        //    the returned value to true.
        // -----------------------------------------------------------------
        ConvertableFactory<Object> overriddenFactory = new ConvertableFactory<Object>(Object.class) {
            @Override
            public Object create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Not needed for this test
                return null;
            }

            @Override
            public void populate(JsonReader reader, JsonObject jsonObject, Object instance, Resolver resolver) {
                // Not needed for this test
            }

            @Override
            public boolean isObjectFinal() {
                return true;
            }
        };
        assertTrue("A ConvertableFactory that overrides isObjectFinal() should return true",
                overriddenFactory.isObjectFinal());
    }
}
