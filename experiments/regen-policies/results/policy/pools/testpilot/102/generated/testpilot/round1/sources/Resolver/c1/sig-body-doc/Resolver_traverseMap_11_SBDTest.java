package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.*;
import java.util.*;

public class Resolver_traverseMap_11_SBDTest {

    /**
     * Subclass of {@link Resolver} that records calls to {@code buildCollection}
     * and exposes the {@code mapsToRehash} list for verification.
     */
    private static class TestResolver extends Resolver {
        // records the arrays passed to buildCollection
        final List<Object[]> builtCollections = new ArrayList<>();

        @Override
        protected void buildCollection(Object[] arr) {
            builtCollections.add(arr);
        }

        // expose the protected list used by traverseMap
        List<Object> getMapsToRehash() {
            return super.mapsToRehash;
        }
    }

    @Test
    public void testTraverseMap() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a JsonObject instance with known keys and values.
        // --------------------------------------------------------------------
        // JsonObject is a static inner class of JsonReader.
        Class<?> jsonObjClass = Class.forName("com.cedarsoftware.io.JsonReader$JsonObject");
        Constructor<?> ctor = jsonObjClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object jsonObj = ctor.newInstance();

        // set the 'isFinished' flag to false (default is false, but set explicitly)
        Field finishedField = jsonObjClass.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);

        // locate the two Object[] fields (keys and items) and set them
        Field[] objectArrayFields = Arrays.stream(jsonObjClass.getDeclaredFields())
                .filter(f -> f.getType().equals(Object[].class))
                .toArray(Field[]::new);
        assertThat("JsonObject should have exactly two Object[] fields", objectArrayFields.length, is(2));

        // first array = keys, second array = items (order is not important for the test)
        Object[] keys = new Object[] {"k1", "k2"};
        Object[] items = new Object[] {"v1", "v2"};

        objectArrayFields[0].setAccessible(true);
        objectArrayFields[0].set(jsonObj, keys);
        objectArrayFields[1].setAccessible(true);
        objectArrayFields[1].set(jsonObj, items);

        // --------------------------------------------------------------------
        // 2. Create a TestResolver and invoke the protected traverseMap method.
        // --------------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", jsonObjClass);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, jsonObj);

        // --------------------------------------------------------------------
        // 3. Verify that the JsonObject was marked as finished.
        // --------------------------------------------------------------------
        assertTrue("JsonObject should be marked finished after traverseMap",
                finishedField.getBoolean(jsonObj));

        // --------------------------------------------------------------------
        // 4. Verify that buildCollection was called for both keys and items,
        //    in the order they appear in the JsonObject.
        // --------------------------------------------------------------------
        assertThat("Two collections should have been built", resolver.builtCollections, hasSize(2));
        // The first built collection must be the keys array, the second the items array.
        assertThat(resolver.builtCollections.get(0), sameInstance(keys));
        assertThat(resolver.builtCollections.get(1), sameInstance(items));

        // --------------------------------------------------------------------
        // 5. Verify that the JsonObject was added to the resolver's mapsToRehash list.
        // --------------------------------------------------------------------
        List<Object> rehashList = resolver.getMapsToRehash();
        assertThat("mapsToRehash should contain the processed JsonObject", rehashList, contains(jsonObj));
    }
}
