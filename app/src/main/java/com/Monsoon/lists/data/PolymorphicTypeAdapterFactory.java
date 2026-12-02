package com.Monsoon.lists.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Writes a "_type" tag next to the fields of every object in a class hierarchy and uses it to
 * pick the right subclass when reading. Unknown tags read as {@code fallback} so an unexpected
 * entry doesn't stop the rest of the backup loading.
 */
public final class PolymorphicTypeAdapterFactory<B> implements TypeAdapterFactory {
    static final String TYPE_FIELD = "_type";

    private final Class<B> baseType;
    private final Class<? extends B> fallback;
    private final Map<String, Class<? extends B>> tagToClass = new LinkedHashMap<>();
    private final Map<Class<?>, String> classToTag = new LinkedHashMap<>();

    public PolymorphicTypeAdapterFactory(Class<B> baseType, Class<? extends B> fallback) {
        this.baseType = baseType;
        this.fallback = fallback;
    }

    public PolymorphicTypeAdapterFactory<B> register(String tag, Class<? extends B> type) {
        if (tagToClass.containsKey(tag) || classToTag.containsKey(type)) {
            throw new IllegalArgumentException("Duplicate backup type: " + tag + " / " + type);
        }
        tagToClass.put(tag, type);
        classToTag.put(type, tag);
        return this;
    }

    /** The tag a class is written with, or null when it (and its parents) aren't registered. */
    public String tagFor(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            String tag = classToTag.get(c);
            if (tag != null) return tag;
        }
        return null;
    }

    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> requested) {
        final Class<? super T> requestedRaw = requested.getRawType();
        if (!baseType.isAssignableFrom(requestedRaw)) return null;
        final TypeAdapterFactory self = this;
        final TypeAdapter<JsonElement> jsonElements = gson.getAdapter(JsonElement.class);

        TypeAdapter<T> adapter = new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter out, T value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                Class<?> runtime = value.getClass();
                @SuppressWarnings("unchecked")
                TypeAdapter<Object> delegate =
                        (TypeAdapter<Object>) gson.getDelegateAdapter(self, TypeToken.get(runtime));
                JsonElement tree = delegate.toJsonTree(value);
                String tag = tagFor(runtime);
                if (tag != null && tree.isJsonObject()) {
                    // Put the tag first so the file is easy to read by eye.
                    JsonObject tagged = new JsonObject();
                    tagged.add(TYPE_FIELD, new JsonPrimitive(tag));
                    for (Map.Entry<String, JsonElement> e : tree.getAsJsonObject().entrySet()) {
                        if (!e.getKey().equals(TYPE_FIELD)) tagged.add(e.getKey(), e.getValue());
                    }
                    tree = tagged;
                }
                jsonElements.write(out, tree);
            }

            @Override
            public T read(JsonReader in) throws IOException {
                JsonElement tree = jsonElements.read(in);
                if (tree.isJsonNull()) return null;
                if (!tree.isJsonObject()) return null; // Not an object: drop it rather than fail the whole load.

                Class<?> target = chooseClass(tree.getAsJsonObject(), requestedRaw);
                if (target == null) return null;
                TypeAdapter<?> delegate = gson.getDelegateAdapter(self, TypeToken.get(target));
                @SuppressWarnings("unchecked")
                T result = (T) delegate.fromJsonTree(tree);
                return result;
            }
        };
        return adapter.nullSafe();
    }

    private Class<?> chooseClass(JsonObject obj, Class<?> requestedRaw) {
        JsonElement tagElement = obj.get(TYPE_FIELD);
        Class<?> byTag = null;
        if (tagElement != null && tagElement.isJsonPrimitive()) {
            byTag = tagToClass.get(tagElement.getAsString());
        }
        if (byTag != null && requestedRaw.isAssignableFrom(byTag)) return byTag;
        // Unknown tag, missing tag or a tag that doesn't fit the field: use the field's own type
        // when it can be created, else the hierarchy's fallback if that fits.
        if (!java.lang.reflect.Modifier.isAbstract(requestedRaw.getModifiers())) return requestedRaw;
        if (requestedRaw.isAssignableFrom(fallback)) return fallback;
        return null;
    }
}
