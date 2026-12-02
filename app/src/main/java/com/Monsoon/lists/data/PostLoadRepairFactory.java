package com.Monsoon.lists.data;

import com.Monsoon.lists.util.Tags;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Fixes up every app data object after it is read, so data saved by an older version (where a
 * field didn't exist yet) loads without null crashes:
 *  - null list fields become empty ArrayLists, and nulls inside lists are dropped;
 *  - null Tags fields become empty Tags;
 *  - then {@link Repairable#afterLoad()} runs for classes that need their own defaults.
 *
 * Gson only uses a class's constructor when it has a no-arg one, so without this a field that is
 * missing from the JSON would be null even if the constructor normally sets it.
 */
final class PostLoadRepairFactory implements TypeAdapterFactory {
    private static final String APP_PACKAGE = "com.Monsoon.lists.";

    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        Class<? super T> raw = type.getRawType();
        if (raw.getName() == null || !raw.getName().startsWith(APP_PACKAGE) || raw.isEnum()) return null;
        final TypeAdapter<T> delegate = gson.getDelegateAdapter(this, type);

        return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter out, T value) throws IOException {
                delegate.write(out, value);
            }

            @Override
            public T read(JsonReader in) throws IOException {
                T value = delegate.read(in);
                if (value != null) repair(value);
                return value;
            }
        };
    }

    static void repair(Object value) {
        for (Class<?> c = value.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                int mods = f.getModifiers();
                if (Modifier.isStatic(mods) || Modifier.isTransient(mods) || Modifier.isFinal(mods)) continue;
                try {
                    f.setAccessible(true);
                    Object current = f.get(value);
                    Class<?> t = f.getType();
                    if (current == null) {
                        if (t != Object.class && t.isAssignableFrom(ArrayList.class)) {
                            f.set(value, new ArrayList<>());
                        } else if (t == Tags.class) {
                            f.set(value, new Tags());
                        }
                    } else if (current instanceof List) {
                        removeNulls((List<?>) current);
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Best effort: a field we can't touch is left as it is.
                }
            }
        }
        if (value instanceof Repairable) ((Repairable) value).afterLoad();
    }

    private static void removeNulls(Collection<?> list) {
        for (Iterator<?> it = list.iterator(); it.hasNext(); ) {
            if (it.next() == null) it.remove();
        }
    }
}
