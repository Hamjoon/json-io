package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * JUnit‑4 test suite for {@link MapResolver}.  The tests instantiate a concrete
 * subclass of {@code MapResolver} (named {@code TestMapResolver}) that simply
 * forwards the protected constructor of the real class.  All collaborators
 * ( {@link ReadOptions}, {@link ReferenceTracker} and {@link Converter} )
 * are supplied as Mockito mocks – this is the only practical way to create
 * usable instances without pulling in the full json‑io implementation.
 *
 * The suite is divided into three parts:
 *
 * 1.  Verification of the public API (method signatures) – this is implicit
 *     because the test code compiles against the real class.
 * 2.  “Happy‑path” tests that exercise the normal behaviour of each public
 *     method.
 * 3.  Edge‑case / exception tests that target the special branches inside
 *     {@code traverseFields} and {@code traverseCollection}.
 *
 * The tests deliberately avoid any reliance on the internal state of
 * {@code Resolver} – they only use the methods that are visible through the
 * {@code MapResolver} API.
 */
public class MapResolverTest
{
    /* --------------------------------------------------------------------- */
    /* Helper test data structures                                           */
    /* --------------------------------------------------------------------- */

    /** Simple bean used only to obtain {@link Injector} instances. */
    public static class TestBean
    {
        public int intField;
        public String stringField;
        public BigDecimal bigDecimalField;
    }

    /** Dummy class used for conversion tests inside collections. */
    public static class DummyClass
    {
        public String name = "dummy";
    }

    /**
     * Concrete subclass exposing the protected constructor of {@link MapResolver}.
     * No additional behaviour – we only need an instantiable object.
     */
    private static class TestMapResolver extends MapResolver
    {
        TestMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter)
        {
            super(readOptions, references, converter);
        }
    }

    private ReadOptions readOptions;
    private ReferenceTracker referenceTracker;
    private Converter converter;
    private TestMapResolver resolver;

    @Before
    public void setUp()
    {
        /* -----------------------------------------------------------------
         * Create Mockito mocks for the three collaborators.  Only the
         * methods that are exercised by the resolver are stubbed.
         * ----------------------------------------------------------------- */
        readOptions = mock(ReadOptions.class);
        referenceTracker = mock(ReferenceTracker.class);
        converter = mock(Converter.class);

        resolver = new TestMapResolver(readOptions, referenceTracker, converter);
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public method signatures – implicit test (compilation)            */
    /* --------------------------------------------------------------------- */
    // The following methods are public in MapResolver:
    //   void traverseFields(JsonObject jsonObj)
    //   void assignField(JsonObject jsonObj, Injector injector, Object rhs)
    //   (the rest are protected and therefore not part of the public API)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic “happy‑path” tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_NullTargetAndNullValue()
    {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("a", null);                // field with a null RHS
        jsonObj.setTarget(null);               // simulate a map without a target object

        resolver.traverseFields(jsonObj);

        assertNull(jsonObj.get("a"));
        assertNull(jsonObj.getTarget());       // target must be cleared by the method
    }

    @Test
    public void testTraverseFields_ArrayIsPreserved()
    {
        Object[] array = new Object[] { "one", 2, true };
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("arr", array);
        jsonObj.setTarget(new Object());       // any non‑null target

        resolver.traverseFields(jsonObj);

        assertArrayEquals(array, (Object[]) jsonObj.get("arr"));
    }

    @Test
    public void testTraverseFields_JsonObjectReferenceIsResolved()
    {
        // --- Prepare the referenced JsonObject (the object that has @id = 42) ---
        JsonObject referenced = new JsonObject();
        referenced.put("value", "referenced");
        referenced.setTarget("TARGET");        // simulate the final Java object

        // The ReferenceTracker must return the referenced object when asked for id 42
        when(referenceTracker.get(42L)).thenReturn(referenced);

        // --- Prepare the field that contains a JsonObject with @ref = 42 ---
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 42L);            // the JSON library stores the reference id under this key
        // The helper method getReferenceId() looks for the key "@ref"
        // (implementation details are hidden, but we can set it directly)
        // For the purpose of the test we rely on the library's internal convention:
        refHolder.put("@type", "java.lang.Object"); // just to make it a valid JsonObject

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("field", refHolder);
        jsonObj.setTarget(new Object());

        resolver.traverseFields(jsonObj);

        // After traversal the field should contain the referenced JsonObject (not the wrapper)
        assertSame(referenced, jsonObj.get("field"));
    }

    @Test
    public void testTraverseFields_PrimitiveConversionViaInjector()
    {
        // Build an injector for the int field of TestBean
        Field intField = TestBean.class.getDeclaredFields()[0];
        Injector injector = Injector.create(intField, "intField");

        // Simulate a JsonObject with a long value that should be converted to int
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("intField", 123L);
        jsonObj.setTarget(new TestBean());

        // Stub the deep injector map so the resolver finds our injector
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", injector);
        when(readOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);

        // Stub the converter – simply cast the Long to Integer
        when(converter.convert(123L, intField.getType())).thenReturn(123);

        resolver.traverseFields(jsonObj);

        assertEquals(123, jsonObj.get("intField"));
    }

    @Test
    public void testTraverseFields_EmptyStringConvertedToNull()
    {
        // Injector for a non‑String field (int)
        Field intField = TestBean.class.getDeclaredFields()[0];
        Injector injector = Injector.create(intField, "intField");

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("intField", "   ");   // blank string should become null
        jsonObj.setTarget(new TestBean());

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", injector);
        when(readOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);
        // No conversion is required – the resolver will set null directly

        resolver.traverseFields(jsonObj);

        assertNull(jsonObj.get("intField"));
    }

    @Test
    public void testTraverseCollection_EmptyArrayIsHandledGracefully()
    {
        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(new Object[0]);   // empty collection representation

        resolver.traverseCollection(jsonObj);

        // The method should simply return – we check that the object is marked finished
        // (the internal flag is not exposed, but we can be sure no exception was thrown)
    }

    @Test
    public void testTraverseCollection_JsonObjectConvertedInsideArray()
    {
        // Prepare a JsonObject that claims to map to DummyClass
        JsonObject element = new JsonObject();
        element.setJavaType(DummyClass.class);   // pretend the JSON had an @type entry

        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(new Object[] { element });

        // Converter must claim it can convert Map → DummyClass and perform the conversion
        when(converter.isConversionSupportedFor(Map.class, DummyClass.class)).thenReturn(true);
        when(converter.convert(element, DummyClass.class)).thenReturn(new DummyClass());

        resolver.traverseCollection(jsonObj);

        Object[] after = jsonObj.getJsonArray();
        assertEquals(1, after.length);
        assertTrue(after[0] instanceof DummyClass);
        assertEquals("dummy", ((DummyClass) after[0]).name);
    }

    @Test
    public void testTraverseCollection_ReferenceInsideArrayIsResolved()
    {
        // Create a referenced JsonObject with a target value
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 99L);
        referenced.setTarget("RESOLVED");

        // Reference tracker returns the referenced object for id 99
        when(referenceTracker.get(99L)).thenReturn(referenced);

        // The element inside the collection is a JsonObject that only contains @ref
        JsonObject element = new JsonObject();
        element.put("@ref", 99L);
        element.setJavaType(String.class);  // type of the target we expect

        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(new Object[] { element });

        // The converter claims it can convert Map → String, but we don't need it because
        // the resolver will replace the element with the target directly.
        when(converter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
        when(converter.convert(referenced, String.class)).thenReturn("RESOLVED");

        resolver.traverseCollection(jsonObj);

        Object[] after = jsonObj.getJsonArray();
        assertEquals(1, after.length);
        assertEquals("RESOLVED", after[0]);
    }

    @Test
    public void testTraverseArray_DelegatesToTraverseCollection()
    {
        // Re‑use the collection test – we just need to make sure the call chain works.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(new Object[] { "one", "two" });

        // No special conversion – the method should simply finish without error.
        resolver.traverseArray(jsonObj);
    }

    @Test
    public void testReadWithFactoryIfExists_AlwaysReturnsNull()
    {
        assertNull(resolver.readWithFactoryIfExists(new Object(), Object.class));
    }

    @Test
    public void testAssignField_IsNoOp()
    {
        JsonObject jsonObj = new JsonObject();
        Injector injector = mock(Injector.class);
        resolver.assignField(jsonObj, injector, "value"); // should not throw
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case tests – covering special branches inside the resolver   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_NonReferenceableClassIsConvertedViaSetValue()
    {
        // Create a field of type BigDecimal (non‑referenceable)
        Field bdField = TestBean.class.getDeclaredField("bigDecimalField");
        Injector injector = Injector.create(bdField, "bigDecimalField");

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("bigDecimalField", "123.45");
        jsonObj.setTarget(new TestBean());

        // The injector map must contain our injector
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("bigDecimalField", injector);
        when(readOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);
        // The ReadOptions must say the class is non‑referenceable
        when(readOptions.isNonReferenceableClass(BigDecimal.class)).thenReturn(true);

        // The converter will turn the string into a BigDecimal
        when(converter.convert("123.45", BigDecimal.class)).thenReturn(new BigDecimal("123.45"));

        resolver.traverseFields(jsonObj);

        // Because the class is non‑referenceable, the resolver calls setValue()
        // on the JsonObject that holds the field.
        JsonObject fieldObj = (JsonObject) jsonObj.get("bigDecimalField");
        assertNotNull(fieldObj);
        assertEquals(new BigDecimal("123.45"), fieldObj.getValue());
    }

    @Test
    public void testTraverseFields_ArrayElementIsJsonObjectThatGetsPushed()
    {
        // Build a JsonObject representing an array element (not a reference)
        JsonObject inner = new JsonObject();
        inner.put("innerKey", "innerValue");

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("arrayField", new Object[] { inner });
        jsonObj.setTarget(new Object());

        // We cannot directly verify the internal push stack, but we can verify that
        // after traversal the original array is still present (the resolver does not
        // replace it with anything else).
        resolver.traverseFields(jsonObj);
        Object[] after = (Object[]) jsonObj.get("arrayField");
        assertEquals(1, after.length);
        assertSame(inner, after[0]);
    }

    @Test
    public void testTraverseFields_InjectorPresentButNoConversionNeeded()
    {
        // Field of type String – the resolver should leave the value unchanged.
        Field stringField = TestBean.class.getDeclaredField("stringField");
        Injector injector = Injector.create(stringField, "stringField");

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("stringField", "hello");
        jsonObj.setTarget(new TestBean());

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("stringField", injector);
        when(readOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);
        // No conversion required for String
        resolver.traverseFields(jsonObj);

        assertEquals("hello", jsonObj.get("stringField"));
    }

    @Test
    public void testTraverseCollection_ElementIsArrayWrappedInJsonObject()
    {
        // Collection array contains a raw Object[] which must be wrapped.
        Object[] rawArray = new Object[] { "a", "b" };
        JsonObject jsonObj = new JsonObject();
        jsonObj.setJsonArray(new Object[] { rawArray });

        // No conversion expectations – just ensure no exception.
        resolver.traverseCollection(jsonObj);

        Object[] after = jsonObj.getJsonArray();
        assertEquals(1, after.length);
        // The element should still be the original raw array (the resolver only pushes it)
        assertSame(rawArray, after[0]);
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods used by the tests                                      */
    /* --------------------------------------------------------------------- */

    /**
     * Convenience method to set the reference id on a {@link JsonObject}.
     * The real json‑io library stores the id under the key "@ref".
     */
    private static void setReferenceId(JsonObject obj, Long id)
    {
        obj.put("@ref", id);
    }

    /**
     * Convenience method to set the java type on a {@link JsonObject}.
     * The library uses the key "@type" internally – we mimic that.
     */
    private static void setJavaType(JsonObject obj, Class<?> type)
    {
        obj.put("@type", type.getName());
    }
}
