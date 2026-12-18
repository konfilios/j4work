package org.j4work.collections.measurement.format;

/**
 * Sentences copied from the JDK 21 class documentation, with the Javadoc markup removed and nothing else changed.
 * They are the sources of the facts that a test cannot prove (dimensions C1, C2, C5, C7, C10): the page cites them.
 * The synchronized-map sentence is from Collections.synchronizedMap.
 */
final class JavadocQuotes {

    static final String HASH_MAP_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access a hash map concurrently, and at least one of the threads modifies the map structurally, it "
            + "must be synchronized externally.";
    static final String LINKED_HASH_MAP_THREADS = "Note that this implementation is not synchronized. If multiple "
            + "threads access a linked hash map concurrently, and at least one of the threads modifies the map "
            + "structurally, it must be synchronized externally.";
    static final String TREE_MAP_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access a map concurrently, and at least one of the threads modifies the map structurally, it must be "
            + "synchronized externally.";
    static final String CONCURRENT_HASH_MAP_THREADS = "However, even though all operations are thread-safe, "
            + "retrieval operations do not entail locking, and there is not any support for locking the entire "
            + "table in a way that prevents all access.";
    static final String CONCURRENT_HASH_MAP_GUARANTEE = "(More formally, an update operation for a given key bears a "
            + "happens-before relation with any (non-null) retrieval for that key reporting the updated value.) For "
            + "aggregate operations such as putAll and clear, concurrent retrievals may reflect insertion or removal "
            + "of only some entries.";
    static final String CONCURRENT_SKIP_LIST_MAP_THREADS = "Insertion, removal, update, and access operations safely "
            + "execute concurrently by multiple threads.";
    static final String CONCURRENT_SKIP_LIST_MAP_GUARANTEE = "For example, an iterator operating concurrently with a "
            + "putAll operation might view only some of the added elements.";
    static final String HASHTABLE_THREADS = "Unlike the new collection implementations, Hashtable is synchronized.";
    static final String IDENTITY_HASH_MAP_THREADS = "Note that this implementation is not synchronized. If multiple "
            + "threads access an identity hash map concurrently, and at least one of the threads modifies the map "
            + "structurally, it must be synchronized externally.";
    static final String WEAK_HASH_MAP_THREADS = "Like most collection classes, this class is not synchronized.";
    static final String ENUM_MAP_THREADS = "Like most collection implementations EnumMap is not synchronized.";
    static final String HASH_SET_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access a hash set concurrently, and at least one of the threads modifies the set, it must be "
            + "synchronized externally.";
    static final String LINKED_HASH_SET_THREADS = "Note that this implementation is not synchronized. If multiple "
            + "threads access a linked hash set concurrently, and at least one of the threads modifies the set, it "
            + "must be synchronized externally.";
    static final String TREE_SET_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access a tree set concurrently, and at least one of the threads modifies the set, it must be "
            + "synchronized externally.";
    static final String CONCURRENT_SKIP_LIST_SET_THREADS = "Insertion, removal, and access operations safely execute "
            + "concurrently by multiple threads.";
    static final String CONCURRENT_SKIP_LIST_SET_GUARANTEE = "Because of the asynchronous nature of these sets, "
            + "determining the current number of elements requires a traversal of the elements, and so may report "
            + "inaccurate results if this collection is modified during traversal.";
    static final String COPY_ON_WRITE_SET_THREADS = "It is thread-safe.";
    static final String COPY_ON_WRITE_SET_GUARANTEE = "Iterators rely on unchanging snapshots of the array at the "
            + "time the iterators were constructed.";
    static final String ENUM_SET_THREADS = "Like most collection implementations, EnumSet is not synchronized.";
    static final String ARRAY_LIST_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access an ArrayList instance concurrently, and at least one of the threads modifies the list "
            + "structurally, it must be synchronized externally.";
    static final String LINKED_LIST_THREADS = "Note that this implementation is not synchronized. If multiple threads "
            + "access a linked list concurrently, and at least one of the threads modifies the list structurally, "
            + "it must be synchronized externally.";
    static final String COPY_ON_WRITE_LIST_THREADS = "A thread-safe variant of java.util.ArrayList in which all "
            + "mutative operations (add, set, and so on) are implemented by making a fresh copy of the underlying "
            + "array.";
    static final String COPY_ON_WRITE_LIST_GUARANTEE = "Memory consistency effects: As with other concurrent "
            + "collections, actions in a thread prior to placing an object into a CopyOnWriteArrayList "
            + "happen-before actions subsequent to the access or removal of that element from the "
            + "CopyOnWriteArrayList in another thread.";
    static final String VECTOR_THREADS = "Unlike the new collection implementations, Vector is synchronized.";
    static final String CONCURRENT_LINKED_QUEUE_THREADS = "An unbounded thread-safe Queue queue based on linked "
            + "nodes.";
    static final String CONCURRENT_LINKED_QUEUE_GUARANTEE = "Beware that, unlike in most collections, the size "
            + "method is NOT a constant-time operation. Because of the asynchronous nature of these queues, "
            + "determining the current number of elements requires a traversal of the elements, and so may report "
            + "inaccurate results if this collection is modified during traversal.";
    static final String CONCURRENT_LINKED_DEQUE_THREADS = "Concurrent insertion, removal, and access operations "
            + "execute safely across multiple threads.";
    static final String CONCURRENT_LINKED_DEQUE_GUARANTEE = "Beware that, unlike in most collections, the size "
            + "method is NOT a constant-time operation. Because of the asynchronous nature of these deques, "
            + "determining the current number of elements requires a traversal of the elements, and so may report "
            + "inaccurate results if this collection is modified during traversal.";
    static final String SYNCHRONIZED_MAP_THREADS = "Returns a synchronized (thread-safe) map backed by the specified "
            + "map. In order to guarantee serial access, it is critical that all access to the backing map is "
            + "accomplished through the returned map.";

    private JavadocQuotes() {
    }
}
