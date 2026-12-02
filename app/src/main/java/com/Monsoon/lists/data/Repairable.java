package com.Monsoon.lists.data;

/**
 * Implemented by data classes that need to fix themselves up after being loaded from JSON,
 * for example to give a newly added field a sensible default when it's missing from old data.
 * Called after the object's own fields (and everything inside them) have been read.
 */
public interface Repairable {
    void afterLoad();
}
