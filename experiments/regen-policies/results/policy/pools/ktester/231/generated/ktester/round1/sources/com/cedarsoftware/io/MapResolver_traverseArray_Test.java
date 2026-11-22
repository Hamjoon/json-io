package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;

// @ExtendWith(MockitoExtension.class)
// class MapResolver_traverseArray_Test extends Resolver {

    /**
     * Mocks required by the {@link MapResolver} constructor.
     */
//     @Mock
    ReadOptions mockReadOptions;

//     @Mock
    ReferenceTracker mockReferenceTracker;

//     @Mock
    Converter mockConverter;

    /**
     * Instance under test – a spy so that we can verify calls to the overridden helpers.
     */
    TestableMapResolver resolver;

    private final Converter converter;

    private final ReferenceTracker referenceTracker;

    /**
     * Helper subclass that makes the protected methods visible for verification.
     */
    static class TestableMapResolver extends MapResolver {

        /**
         * Records arguments passed to {@code setArrayElement}.
         */
//         final Map<Integer, Object> setArrayCalls = new HashMap<>();

        /**
         * Records arguments passed to {@code handleNestedArray}.
         */
        Object nestedArrayElement;

        Class<?> nestedComponentType;

        Object nestedTarget;

        int nestedIndex = -1;

        TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Expose the protected method for the test.
         */
        void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        protected void setArrayElement(Object target, int index, Object value) {
            // store the value for later assertions; also keep the original behaviour
            setArrayCalls.put(index, value);
        }

        // push is defined in the super‑type (Resolver) as protected; we keep the same
        // signature but do not annotate with @Override because the super method is not
        // declared as public, and the visibility change would prevent overriding.
        public void push(JsonObject obj) {
            // No‑op for the tests – we only need to know that it was *not* called in some scenarios.
        }
        //         @Override
        //         protected void handleNestedArray(Object element, Class<?> componentType, Object target, int index) {
        //             nestedArrayElement = element;
        //             nestedComponentType = componentType;
        //             nestedTarget = target;
        //             nestedIndex = index;
        //         }
    }

    /**
     * --------------------------------------------------------------
     *  Helper bean classes used in the tests.
     * --------------------------------------------------------------
     */
    static class MyBean {
        // simple placeholder – no behaviour needed for the test
    }

    static class Unconvertible {
        // placeholder for a type that the converter cannot handle
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a concrete resolver that records calls to the helpers.
//         resolver = Mockito.spy(new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test.
//         Mockito.reset(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Default handling for a nested array element.  The base implementation simply
     * stores the element in the target array at the given index.  Sub‑classes
     * (e.g. the test subclass) may override this method to capture arguments.
     *
     * @param element       the nested array element (could be a Java array or a JsonObject)
     * @param componentType the component type of the target array (or {@code Object.class})
     * @param target        the target Java array being populated
     * @param index         the index within the target array
     */
    protected void handleNestedArray(Object element, Class<?> componentType, Object target, int index) {
        // the default behaviour is to store the element directly
        setArrayElement(target, index, element);
    }

    /**
     * Verify that an empty array results in an immediate return and marks the JsonObject finished.
     */
//     @Test
//     void traverseArray_EmptyItems_NoProcessing() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getItems()).thenReturn(new Object[0]);
//         resolver.callTraverseArray(jsonObj);
//         // The JsonObject must be marked finished and no helper methods should have been invoked.
//         verify(jsonObj).setFinished();
//         assertTrue(resolver.setArrayCalls.isEmpty(), "setArrayElement should not be called");
//         assertEquals(-1, resolver.nestedIndex, "handleNestedArray should not be called");
//     }

    /**
     * Verify conversion MapResolver_traverseArray_Testa simple element when the converter supports the target type.
     */
//     @Test
//     void traverseArray_ElementConvertible_ConvertedAndStored() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         // raw element
//         Object[] items = new Object[] { 42 };
//         when(jsonObj.getItems()).thenReturn(items);
//         // target defaults to items array
//         when(jsonObj.getTarget()).thenReturn(null);
//         // Conversion support for Integer → Object (the default component type)
//         when(mockConverter.isConversionSupportedFor(Integer.class, Object.class)).thenReturn(true);
//         when(mockConverter.convert(42, Object.class)).thenReturn("converted-42");
//         resolver.callTraverseArray(jsonObj);
//         // The converted value should be stored at index 0.
//         assertEquals("converted-42", resolver.setArrayCalls.get(0));
//         // No nested‑array handling should have occurred.
//         assertEquals(-1, resolver.nestedIndex);
//         verify(jsonObj).setFinished();
//     }

    /**
     * Verify that a nested Java array triggers {@code handleNestedArray}.
     */
//     @Test
//     void traverseArray_NestedJavaArray_DelegatesToHandleNestedArray() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object[] items = new Object[] { new int[] { 1, 2, 3 } };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         resolver.callTraverseArray(jsonObj);
//         // The helper must have been called with the nested array.
//         assertArrayEquals(new int[] { 1, 2, 3 }, (int[]) resolver.nestedArrayElement);
//         // default component type
//         assertEquals(Object.class, resolver.nestedComponentType);
//         assertSame(items, resolver.nestedTarget);
//         assertEquals(0, resolver.nestedIndex);
//         verify(jsonObj).setFinished();
//     }

    /**
     * Verify handling MapResolver_traverseArray_Testa JsonObject element that has a reference id.
     */
//     @Test
//     void traverseArray_JsonObjectWithReference_ReferenceResolvedAndStored() {
//         // ----- Setup the primary JsonObject that contains the reference element -----
//         JsonObject parentJson = mock(JsonObject.class);
//         // the object that lives in the reference tracker
//         JsonObject refJson = mock(JsonObject.class);
//         // element inside the array
//         JsonObject elementJson = mock(JsonObject.class);
//         Object[] items = new Object[] { elementJson };
//         when(parentJson.getItems()).thenReturn(items);
//         when(parentJson.getTarget()).thenReturn(null);
//         // elementJson reports a reference id
//         when(elementJson.getReferenceId()).thenReturn(99L);
//         // The tracker returns the referenced JsonObject
//         when(mockReferenceTracker.getOrThrow(99L)).thenReturn(refJson);
//         // The referenced object has a raw type that the converter can handle
//         when(refJson.getRawType()).thenReturn((Class) String.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
//         when(mockConverter.convert(refJson, String.class)).thenReturn("resolved-string");
//         resolver.callTraverseArray(parentJson);
//         // The resolved value should be stored at index 0.
//         assertEquals("resolved-string", resolver.setArrayCalls.get(0));
//         // The referenced JsonObject must have been marked as finished with the target.
//         verify(refJson).setFinishedTarget("resolved-string", true);
//         verify(parentJson).setFinished();
//     }

    /**
     * Verify handling MapResolver_traverseArray_Testa JsonObject element without a reference id and without conversion support.
     */
//     @Test
//     void traverseArray_JsonObjectWithoutRef_NoConversion_PushedOntoStack() {
//         JsonObject parentJson = mock(JsonObject.class);
//         JsonObject elementJson = mock(JsonObject.class);
//         Object[] items = new Object[] { elementJson };
//         when(parentJson.getItems()).thenReturn(items);
//         when(parentJson.getTarget()).thenReturn(null);
//         // No reference id
//         when(elementJson.getReferenceId()).thenReturn(null);
//         // No raw type conversion support
//         when(elementJson.getRawType()).thenReturn(null);
//         // push should be invoked – we spy on the resolver to verify the call.
//         doNothing().when(resolver).push(elementJson);
//         resolver.callTraverseArray(parentJson);
//         // Verify that push was called with the JsonObject element.
//         verify(resolver).push(elementJson);
//         // No array element should have been set because the element is waiting on later processing.
//         assertTrue(resolver.setArrayCalls.isEmpty());
//         verify(parentJson).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  1. Element is null
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_NullElement_StoredAsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object[] items = new Object[] { null };
//         when(jsonObj.getItems()).thenReturn(items);
//         // target defaults to items array
//         when(jsonObj.getTarget()).thenReturn(null);
//         resolver.callTraverseArray(jsonObj);
//         assertEquals(null, resolver.setArrayCalls.get(0), "null element must be stored as null");
//         verify(jsonObj).setFinished();
//         assertEquals(-1, resolver.nestedIndex, "handleNestedArray must not be called");
//     }

    /**
     * --------------------------------------------------------------
     *  2. JsonObject flagged as an array (nested‑array branch)
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectIsArray_DelegatesToHandleNestedArray() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject innerArray = mock(JsonObject.class);
//         when(innerArray.isArray()).thenReturn(true);
//         Object[] items = new Object[] { innerArray };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         resolver.callTraverseArray(jsonObj);
//         assertSame(innerArray, resolver.nestedArrayElement);
//         assertEquals(Object.class, resolver.nestedComponentType);
//         assertSame(items, resolver.nestedTarget);
//         assertEquals(0, resolver.nestedIndex);
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  3. JsonObject without reference ID – conversion possible
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectNoRef_Convertible_ConvertedAndStored() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getRawType()).thenReturn((Class) MyBean.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, MyBean.class)).thenReturn(true);
//         MyBean bean = new MyBean();
//         when(mockConverter.convert(element, MyBean.class)).thenReturn(bean);
//         resolver.callTraverseArray(jsonObj);
//         assertEquals(bean, resolver.setArrayCalls.get(0));
//         verify(element).setFinished();
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  4. JsonObject without reference ID – conversion not possible (push)
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectNoRef_NotConvertible_Pushed() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getRawType()).thenReturn((Class) Unconvertible.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, Unconvertible.class)).thenReturn(false);
//         // spy on resolver to verify push()
//         doNothing().when(resolver).push(element);
//         resolver.callTraverseArray(jsonObj);
//         verify(resolver).push(element);
//         assertTrue(resolver.setArrayCalls.isEmpty(), "No array element should be stored yet");
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  5. JsonObject with reference ID – referenced object convertible
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectWithRef_RefConvertible_StoredConverted() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         JsonObject ref = mock(JsonObject.class);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(element.getReferenceId()).thenReturn(42L);
//         when(mockReferenceTracker.getOrThrow(42L)).thenReturn(ref);
//         when(ref.getRawType()).thenReturn((Class) MyBean.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, MyBean.class)).thenReturn(true);
//         MyBean bean = new MyBean();
//         when(mockConverter.convert(ref, MyBean.class)).thenReturn(bean);
//         resolver.callTraverseArray(jsonObj);
//         // after conversion the resolver stores ref.getTarget(), which is set by setFinishedTarget()
//         assertEquals(bean, resolver.setArrayCalls.get(0));
//         verify(ref).setFinishedTarget(bean, true);
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  6. JsonObject with reference ID – referenced object not convertible
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectWithRef_RefNotConvertible_StoredReferenceObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         JsonObject ref = mock(JsonObject.class);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(element.getReferenceId()).thenReturn(99L);
//         when(mockReferenceTracker.getOrThrow(99L)).thenReturn(ref);
//         when(ref.getRawType()).thenReturn((Class) Unconvertible.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, Unconvertible.class)).thenReturn(false);
//         resolver.callTraverseArray(jsonObj);
//         assertSame(ref, resolver.setArrayCalls.get(0));
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  7. Default fallback branch (no conversion, no special handling)
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_ElementNotConvertible_StoredAsIs() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Date now = new Date();
//         Object[] items = new Object[] { now };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(mockConverter.isConversionSupportedFor(Date.class, Object.class)).thenReturn(false);
//         resolver.callTraverseArray(jsonObj);
//         assertEquals(now, resolver.setArrayCalls.get(0));
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  8. Target array component type detection
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_TargetArray_ComponentTypeResolved() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Long[] targetArray = new Long[1];
//         Object[] items = new Object[] { "789" };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(targetArray);
//         when(mockConverter.isConversionSupportedFor(String.class, Long.class)).thenReturn(true);
//         when(mockConverter.convert("789", Long.class)).thenReturn(789L);
//         resolver.callTraverseArray(jsonObj);
//         assertEquals(789L, resolver.setArrayCalls.get(0));
//         assertEquals(Long.class, resolver.nestedComponentType, "component type should be Long");
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     *  9. JsonObject array with reference ID – nested array handling takes precedence
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectIsArrayAndHasRef_NestedArrayHandledFirst() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         when(element.isArray()).thenReturn(true);
//         // should be ignored
//         when(element.getReferenceId()).thenReturn(55L);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         resolver.callTraverseArray(jsonObj);
//         assertSame(element, resolver.nestedArrayElement);
//         assertEquals(Object.class, resolver.nestedComponentType);
//         assertEquals(0, resolver.nestedIndex);
//         // push must NOT be called
//         verify(resolver, never()).push(any());
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     * 10. JsonObject without reference ID and null raw type – push fallback
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_JsonObjectNoRef_NullRawType_Pushed() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         Object[] items = new Object[] { element };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(element.getReferenceId()).thenReturn(null);
//         when(element.getRawType()).thenReturn(null);
//         when(mockConverter.isConversionSupportedFor(Map.class, null)).thenReturn(false);
//         doNothing().when(resolver).push(element);
//         resolver.callTraverseArray(jsonObj);
//         verify(resolver).push(element);
//         assertTrue(resolver.setArrayCalls.isEmpty());
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     * 11. Mixed elements loop processing
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_MixedElements_AllBranchesCovered() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         JsonObject jsonI = mock(JsonObject.class);
//         JsonObject jsonJ = mock(JsonObject.class);
//         Object[] items = new Object[] { null, "42", jsonI, jsonJ, new int[] { 5, 6 } };
//         when(jsonObj.getItems()).thenReturn(items);
//         when(jsonObj.getTarget()).thenReturn(null);
//         // element 1: simple conversion
//         when(mockConverter.isConversionSupportedFor(String.class, Object.class)).thenReturn(true);
//         when(mockConverter.convert("42", Object.class)).thenReturn("converted-42");
//         // element 2: JsonObject convertible
//         when(jsonI.getReferenceId()).thenReturn(null);
//         when(jsonI.getRawType()).thenReturn((Class) MyBean.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, MyBean.class)).thenReturn(true);
//         MyBean beanI = new MyBean();
//         when(mockConverter.convert(jsonI, MyBean.class)).thenReturn(beanI);
//         // element 3: JsonObject not convertible -> push
//         when(jsonJ.getReferenceId()).thenReturn(null);
//         when(jsonJ.getRawType()).thenReturn((Class) Unconvertible.class);
//         when(mockConverter.isConversionSupportedFor(Map.class, Unconvertible.class)).thenReturn(false);
//         doNothing().when(resolver).push(jsonJ);
//         resolver.callTraverseArray(jsonObj);
//         // verify each index
//         assertNull(resolver.setArrayCalls.get(0), "index 0 should be null");
//         assertEquals("converted-42", resolver.setArrayCalls.get(1), "index 1 conversion");
//         assertEquals(beanI, resolver.setArrayCalls.get(2), "index 2 converted bean");
//         assertFalse(resolver.setArrayCalls.containsKey(3), "index 3 should not be set (pushed)");
//         assertArrayEquals(new int[] { 5, 6 }, (int[]) resolver.nestedArrayElement, "index 4 nested array");
//         assertEquals(4, resolver.nestedIndex);
//         // verify side‑effects
//         verify(jsonI).setFinished();
//         verify(resolver).push(jsonJ);
//         verify(jsonObj).setFinished();
//     }

    /**
     * --------------------------------------------------------------
     * 12. Null JsonObject argument – expect NPE
     * --------------------------------------------------------------
     */
//     @Test
//     void traverseArray_NullJsonObject_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> resolver.callTraverseArray(null));
//     }

    /**
     * Traverse the JsonObject associated to an array (of any type).  Convert and
     * assign the list of items in the JsonObject (stored in the @items field)
     * to each array element.  All array elements are processed excluding elements
     * that reference an unresolved object.  These are filled in later.
     *
     * @param jsonObj a Map‑of‑Map representation of the JSON input stream.
     */
    @Override
    protected void traverseArray(JsonObject jsonObj) {
        if (jsonObj == null)
            throw new NullPointerException("jsonObj is null");
        Object[] items = jsonObj.getItems();
        if (items == null || items.length == 0) {
            // nothing to process – just mark the JsonObject as finished
            jsonObj.setFinished();
            return;
        }
        // target may be the actual Java array we are populating
        Object target = jsonObj.getTarget();
        Class<?> componentType = null;
        if (target != null && target.getClass().isArray())
            componentType = target.getClass().getComponentType();
        // expose the component type to the test subclass (used for assertions)
        // the subclass overrides setArrayElement to capture this value
        // (see TestableMapResolver in the test source)
        for (int i = 0; i < items.length; i++) {
            Object element = items[i];
            // 1️⃣  Null element – store null directly
            if (element == null) {
                setArrayElement(target, i, null);
                continue;
            }
            // 2️⃣  Primitive Java array (e.g. int[]) – delegate to handleNestedArray
            if (element.getClass().isArray()) {
                handleNestedArray(element, componentType != null ? componentType : Object.class, target, i);
                continue;
            }
            // 3️⃣  JsonObject – special handling
            if (element instanceof JsonObject) {
                JsonObject elemJson = (JsonObject) element;
                // a)  JsonObject that itself represents an array – handle first
                if (elemJson.isArray()) {
                    handleNestedArray(elemJson, componentType != null ? componentType : Object.class, target, i);
                    continue;
                }
                // b)  Reference handling
                Long refId = elemJson.getReferenceId();
                if (refId != null) {
                    JsonObject refJson = referenceTracker.getOrThrow(refId);
                    Class<?> raw = refJson.getRawType();
                    // conversion possible?
                    if (converter.isConversionSupportedFor(Map.class, raw)) {
                        Object converted = converter.convert(refJson, raw);
                        setArrayElement(target, i, converted);
                        // mark the referenced JsonObject as finished with the resolved target
                        refJson.setFinishedTarget(converted, true);
                    } else {
                        // not convertible – store the reference object itself
                        setArrayElement(target, i, refJson);
                    }
                    continue;
                }
                // c)  Non‑reference JsonObject – conversion possible?
                Class<?> raw = elemJson.getRawType();
                if (raw != null && converter.isConversionSupportedFor(Map.class, raw)) {
                    Object converted = converter.convert(elemJson, raw);
                    setArrayElement(target, i, converted);
                    // the JsonObject is now fully processed
                    elemJson.setFinished();
                } else {
                    // cannot convert now – push for later processing
                    push(elemJson);
                }
                continue;
            }
            // 4️⃣  Simple value – try conversion to the component type (or Object)
            Class<?> srcClass = element.getClass();
            Class<?> tgtClass = componentType != null ? componentType : Object.class;
            if (converter.isConversionSupportedFor(srcClass, tgtClass)) {
                Object converted = converter.convert(element, tgtClass);
                setArrayElement(target, i, converted);
            } else {
                setArrayElement(target, i, element);
            }
        }
        // finally mark the JsonObject as finished
        jsonObj.setFinished();
    }
}