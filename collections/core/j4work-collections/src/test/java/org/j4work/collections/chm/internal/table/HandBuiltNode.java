package org.j4work.collections.chm.internal.table;

import org.jspecify.annotations.Nullable;

/**
 * A minimal keyed node for tests that build a table by hand: the key is an int and its own hash, so the bucket of a
 * node in a table of a power-of-two length is the key's low bits.
 */
final class HandBuiltNode extends KeyedNode<Integer> {

    HandBuiltNode(int key) {
        super(key, key);
    }

    @Override
    public KeyedNode<Integer> copyWithNext(@Nullable ElementNode following) {
        return new HandBuiltNode(key);
    }

    @Override
    public TreeNode<Integer> copyAsTreeNode() {
        throw new UnsupportedOperationException("a hand-built node is never put in a tree bin");
    }
}
