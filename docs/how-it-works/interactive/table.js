// The simulated map of the interactive player: a port of the single-threaded bin rules of j4work-collections to JavaScript.
// Integer keys only. The page draws the state this file computes with the same drawing code as the recorded traces.
// The port follows the Java statement by statement where it decides state (ConcurrentHashTable, SizeControl,
// ResizeTransfer, Traverser, the chm.internal.bin classes {NodeHash, ListBin, TreeBin, RedBlackBalancing, KeyOrdering, TreeNodeChain},
// TreeNode, map/{MapListBin, MapTreeBinOps}) and leaves out only what cannot happen on one thread: locks, CAS retries,
// forwarding and reservation nodes, counter cells and the helpers of a concurrent transfer. Its only proof of
// faithfulness is test/table.test.js, which replays every recorded trace of traces.js and demands every step equal.
// The functions are exported for the tests and attached as window.J4WORK_TABLE for the page.
(function () {
  "use strict";

  const KIND = Object.freeze({
    list: "LIST_NODE",
    red: "TREE_NODE_RED",
    black: "TREE_NODE_BLACK",
    treeBin: "TREE_BIN_HEAD",
    empty: "EMPTY_SLOT"
  });

  const OP = Object.freeze({newMap: "NEW", put: "PUT", remove: "REMOVE", get: "GET", iterate: "ITERATE"});

  const HASH_BITS = 0x7fffffff;
  const MAXIMUM_CAPACITY = 1 << 30;
  const LOAD_FACTOR = 0.75;
  const DEFAULT_INITIAL_CAPACITY = 16;
  const TREEIFY_THRESHOLD = 8;
  const UNTREEIFY_THRESHOLD = 6;
  const MIN_TREEIFY_CAPACITY = 64;
  /** What a put into a tree bin reports as the number of nodes it walked (BinUpdate.TREE_BIN_LENGTH). */
  const TREE_BIN_LENGTH = 2;
  /** What an insertion into an empty bin reports (ConcurrentHashTable.EMPTY_BIN_LENGTH). */
  const EMPTY_BIN_LENGTH = 0;
  /** What a removal passes to addCount so that no resize check follows (ConcurrentHashTable.NO_RESIZE_CHECK). */
  const NO_RESIZE_CHECK = -1;

  /** The largest capacity request the page accepts: its table has at most 256 slots, which the page can draw. */
  const MAX_CAPACITY_REQUEST = 100;
  const KEY_MIN = -2147483648;
  const KEY_MAX = 2147483647;

  // ---------------------------------------------------------------- hashing and sizing (NodeHash, SizeControl)

  function spreadHash(key) {
    return (key ^ (key >>> 16)) & HASH_BITS;
  }

  function tableIndex(hash, tableLength) {
    return (tableLength - 1) & hash;
  }

  function isInLowHalf(hash, oldLength) {
    return (hash & oldLength) === 0;
  }

  function resizeThreshold(tableLength) {
    return tableLength - Math.floor(tableLength / 4);
  }

  /** SizeControl.roundUpToPowerOfTwo: the smallest power of two at least the request, 1 for a request of 0 or 1. */
  function roundUpToPowerOfTwo(requestedCapacity, maximum) {
    // Java shifts by the count modulo 32, so a count of 32 (the request 1) leaves the mask all ones
    const mask = (-1 >>> (Math.clz32(requestedCapacity - 1) & 31)) | 0;
    if (mask < 0) {
      return 1;
    }
    return mask >= maximum ? maximum : mask + 1;
  }

  function tableSizeFor(requestedCapacity) {
    return roundUpToPowerOfTwo(requestedCapacity, MAXIMUM_CAPACITY);
  }

  /** The sizeControl of a new map: 0 for the default map, else the table length the constructor works out. */
  function initialSizeControl(capacityRequest) {
    if (capacityRequest === null) {
      return 0;
    }
    if (!Number.isInteger(capacityRequest) || capacityRequest < 0) {
      throw new RangeError("the capacity request must be a non-negative integer, but was " + capacityRequest);
    }
    const capacityForThreads = Math.max(capacityRequest, 1);
    // (long) (1.0 + (long) capacityForThreads / loadFactor): the division is in float, the sum in double
    const requestedSize = Math.trunc(1.0 + Math.fround(capacityForThreads / LOAD_FACTOR));
    return requestedSize >= MAXIMUM_CAPACITY ? MAXIMUM_CAPACITY : tableSizeFor(requestedSize);
  }

  // ---------------------------------------------------------------- nodes

  function listNode(hash, key, value, next) {
    return {hash: hash, key: key, value: value, next: next};
  }

  function treeNode(hash, key, value) {
    return {hash: hash, key: key, value: value, next: null, prev: null, parent: null, left: null, right: null,
      red: false};
  }

  function isTreeBin(bin) {
    return bin !== null && bin.isTreeBin === true;
  }

  /** KeyOrdering for Integer keys: they are Comparable, so compareTo orders them and a tie cannot happen. */
  function compareKeys(key, other) {
    return key < other ? -1 : (key > other ? 1 : 0);
  }

  function tieBreakOrder() {
    // two distinct Integer keys always differ under compareTo, so the real code never reaches its tie-break for them
    throw new Error("a tie-break between two Integer keys is unreachable");
  }

  // ---------------------------------------------------------------- list bins (ListBin, TreeNodeChain)

  /** ListBin.untreeify: copies the nodes, in order, into a chain of plain nodes. */
  function untreeify(first) {
    let head = null;
    let tail = null;
    for (let node = first; node !== null; node = node.next) {
      const copy = listNode(node.hash, node.key, node.value, null);
      if (tail === null) {
        head = copy;
      } else {
        tail.next = copy;
      }
      tail = copy;
    }
    return head;
  }

  function newChain() {
    return {head: null, tail: null, length: 0};
  }

  /** TreeNodeChain.add */
  function chainAdd(chain, node) {
    node.prev = chain.tail;
    if (chain.tail === null) {
      chain.head = node;
    } else {
      chain.tail.next = node;
    }
    chain.tail = node;
    chain.length += 1;
  }

  // ---------------------------------------------------------------- red-black balancing (RedBlackBalancing)

  /**
   * RedBlackBalancing: one instance per call, holding the root it started from and following it through rotations.
   * A missing child or parent is null, a missing node counts as black.
   */
  function balancer(initialRoot) {
    let root = initialRoot;

    function isBlack(node) {
      return node === null || !node.red;
    }

    function paintBlack(node) {
      if (node !== null) {
        node.red = false;
      }
    }

    function rotateLeft(node) {
      if (node === null) {
        return;
      }
      const pivot = node.right;
      if (pivot === null) {
        return;
      }
      const innerGrandchild = pivot.left;
      node.right = innerGrandchild;
      if (innerGrandchild !== null) {
        innerGrandchild.parent = node;
      }
      const parent = node.parent;
      pivot.parent = parent;
      if (parent === null) {
        pivot.red = false;
        root = pivot;
      } else if (node === parent.left) {
        parent.left = pivot;
      } else {
        parent.right = pivot;
      }
      pivot.left = node;
      node.parent = pivot;
    }

    function rotateRight(node) {
      if (node === null) {
        return;
      }
      const pivot = node.left;
      if (pivot === null) {
        return;
      }
      const innerGrandchild = pivot.right;
      node.left = innerGrandchild;
      if (innerGrandchild !== null) {
        innerGrandchild.parent = node;
      }
      const parent = node.parent;
      pivot.parent = parent;
      if (parent === null) {
        pivot.red = false;
        root = pivot;
      } else if (node === parent.right) {
        parent.right = pivot;
      } else {
        parent.left = pivot;
      }
      pivot.right = node;
      node.parent = pivot;
    }

    function fixInsertionUnderLeftParent(node, parent, grandparent) {
      const uncle = grandparent.right;
      if (uncle !== null && uncle.red) { // case 1: red uncle, recolour and move up
        uncle.red = false;
        parent.red = false;
        grandparent.red = true;
        return grandparent;
      }
      let current = node;
      let currentParent = parent;
      let currentGrandparent = grandparent;
      if (node === parent.right) { // case 2: inner child, rotate it to the outside
        current = parent;
        rotateLeft(current);
        currentParent = current.parent;
        currentGrandparent = currentParent === null ? null : currentParent.parent;
      }
      if (currentParent !== null) { // case 3: recolour and rotate the grandparent down
        currentParent.red = false;
        if (currentGrandparent !== null) {
          currentGrandparent.red = true;
          rotateRight(currentGrandparent);
        }
      }
      return current;
    }

    function fixInsertionUnderRightParent(node, parent, grandparent) {
      const uncle = grandparent.left;
      if (uncle !== null && uncle.red) {
        uncle.red = false;
        parent.red = false;
        grandparent.red = true;
        return grandparent;
      }
      let current = node;
      let currentParent = parent;
      let currentGrandparent = grandparent;
      if (node === parent.left) {
        current = parent;
        rotateRight(current);
        currentParent = current.parent;
        currentGrandparent = currentParent === null ? null : currentParent.parent;
      }
      if (currentParent !== null) {
        currentParent.red = false;
        if (currentGrandparent !== null) {
          currentGrandparent.red = true;
          rotateLeft(currentGrandparent);
        }
      }
      return current;
    }

    function fixAfterInsertion(inserted) {
      let node = inserted;
      node.red = true;
      while (true) {
        const parent = node.parent;
        if (parent === null) {
          node.red = false; // the root is black
          return node;
        }
        if (!parent.red) {
          return root;
        }
        const grandparent = parent.parent;
        if (grandparent === null) {
          return root;
        }
        if (parent === grandparent.left) {
          node = fixInsertionUnderLeftParent(node, parent, grandparent);
        } else {
          node = fixInsertionUnderRightParent(node, parent, grandparent);
        }
      }
    }

    function rightSiblingOf(node) {
      const parent = node.parent;
      return parent === null ? null : parent.right;
    }

    function leftSiblingOf(node) {
      const parent = node.parent;
      return parent === null ? null : parent.left;
    }

    function finishLeftDeletion(sibling, parent) {
      if (sibling !== null) {
        sibling.red = parent !== null && parent.red;
        paintBlack(sibling.right);
      }
      if (parent !== null) {
        parent.red = false;
        rotateLeft(parent);
      }
    }

    function finishRightDeletion(sibling, parent) {
      if (sibling !== null) {
        sibling.red = parent !== null && parent.red;
        paintBlack(sibling.left);
      }
      if (parent !== null) {
        parent.red = false;
        rotateRight(parent);
      }
    }

    function fixDeletionOfLeftChild(node, initialParent) {
      let parent = initialParent;
      let sibling = parent.right;
      if (sibling !== null && sibling.red) { // case 1: red sibling, rotate to get a black one
        sibling.red = false;
        parent.red = true;
        rotateLeft(parent);
        parent = node.parent;
        sibling = rightSiblingOf(node);
      }
      if (sibling === null) {
        return parent;
      }
      if (isBlack(sibling.right) && isBlack(sibling.left)) { // case 2: black sibling, black children
        sibling.red = true;
        return parent;
      }
      if (isBlack(sibling.right)) { // case 3: near nephew red, far nephew black
        paintBlack(sibling.left);
        sibling.red = true;
        rotateRight(sibling);
        parent = node.parent;
        sibling = rightSiblingOf(node);
      }
      finishLeftDeletion(sibling, parent);
      return root;
    }

    function fixDeletionOfRightChild(node, initialParent) {
      let parent = initialParent;
      let sibling = parent.left;
      if (sibling !== null && sibling.red) {
        sibling.red = false;
        parent.red = true;
        rotateRight(parent);
        parent = node.parent;
        sibling = leftSiblingOf(node);
      }
      if (sibling === null) {
        return parent;
      }
      if (isBlack(sibling.left) && isBlack(sibling.right)) {
        sibling.red = true;
        return parent;
      }
      if (isBlack(sibling.left)) {
        paintBlack(sibling.right);
        sibling.red = true;
        rotateLeft(sibling);
        parent = node.parent;
        sibling = leftSiblingOf(node);
      }
      finishRightDeletion(sibling, parent);
      return root;
    }

    function fixAfterDeletion(replacement) {
      let node = replacement;
      while (true) {
        if (node === null || node === root) {
          return root;
        }
        const parent = node.parent;
        if (parent === null) {
          node.red = false;
          return node;
        }
        if (node.red) {
          node.red = false; // a red node absorbs the extra black
          return root;
        }
        if (node === parent.left) {
          node = fixDeletionOfLeftChild(node, parent);
        } else {
          node = fixDeletionOfRightChild(node, parent);
        }
      }
    }

    return {insertion: fixAfterInsertion, deletion: fixAfterDeletion};
  }

  // ---------------------------------------------------------------- tree bins (TreeBin, TreeNode)

  /** TreeBin.attachBelow: links a node under the root by hash, then by compareTo, as a plain binary tree insert. */
  function attachBelow(treeRoot, node) {
    let parent = treeRoot;
    while (true) {
      let direction = Math.sign(node.hash - parent.hash);
      if (direction === 0) {
        direction = compareKeys(node.key, parent.key);
        if (direction === 0) {
          direction = tieBreakOrder();
        }
      }
      const child = direction <= 0 ? parent.left : parent.right;
      if (child === null) {
        node.parent = parent;
        if (direction <= 0) {
          parent.left = node;
        } else {
          parent.right = node;
        }
        return;
      }
      parent = child;
    }
  }

  /** The TreeBin constructor: builds the tree from the nodes of a list, in list order; the list stays as it is. */
  function newTreeBin(firstNode) {
    const bin = {isTreeBin: true, root: null, first: firstNode};
    let treeRoot = null;
    let node = firstNode;
    while (node !== null) {
      const following = node.next;
      node.left = null;
      node.right = null;
      if (treeRoot === null) {
        node.parent = null;
        node.red = false;
        treeRoot = node;
      } else {
        attachBelow(treeRoot, node);
        treeRoot = balancer(treeRoot).insertion(node);
      }
      node = following;
    }
    bin.root = treeRoot;
    return bin;
  }

  /** TreeBin.treeifying: a tree bin of copies of the nodes of the chain, in chain order. */
  function treeifying(first) {
    const chain = newChain();
    for (let node = first; node !== null; node = node.next) {
      chainAdd(chain, treeNode(node.hash, node.key, node.value));
    }
    return newTreeBin(nonEmptyHead(chain));
  }

  function nonEmptyHead(chain) {
    if (chain.head === null) {
      throw new Error("a chain that becomes a tree bin has at least one node, but this one is empty");
    }
    return chain.head;
  }

  /**
   * TreeNode.findTreeNode: the node of the key under `start`, walking towards the hash and, on equal hashes, by
   * compareTo. The key of every node visited is pushed to `path`.
   */
  function findTreeNode(start, lookupHash, lookupKey, path) {
    let node = start;
    while (node !== null) {
      path.push(String(node.key));
      let towardsHash = node;
      if (node.hash > lookupHash) {
        towardsHash = node.left;
      } else if (node.hash < lookupHash) {
        towardsHash = node.right;
      }
      if (node !== towardsHash) {
        node = towardsHash;
        continue;
      }
      if (node.key === lookupKey) {
        return node;
      }
      if (node.left === null || node.right === null) {
        node = node.left === null ? node.right : node.left;
        continue;
      }
      const order = compareKeys(lookupKey, node.key);
      if (order === 0) {
        // two distinct Integer keys always differ under compareTo, so the real code never searches both subtrees here
        throw new Error("a search of both subtrees is unreachable for Integer keys");
      }
      node = order < 0 ? node.left : node.right;
    }
    return null;
  }

  /** TreeBin.linkNewNode: the new node becomes the first of the list and a child of the parent, then is balanced. */
  function linkNewNode(bin, treeRoot, parent, direction, created) {
    const oldFirst = bin.first;
    created.next = oldFirst;
    created.parent = parent;
    bin.first = created;
    if (oldFirst !== null) {
      oldFirst.prev = created;
    }
    if (direction <= 0) {
      parent.left = created;
    } else {
      parent.right = created;
    }
    if (!parent.red) {
      created.red = true; // a red leaf under a black parent needs no rebalancing
      return;
    }
    bin.root = balancer(treeRoot).insertion(created);
  }

  /** TreeBin.findOrLinkNode: returns the node that already has the key, or links the candidate and returns null. */
  function findOrLinkNode(bin, candidate, treeRoot) {
    const putHash = candidate.hash;
    const putKey = candidate.key;
    let parent = treeRoot;
    while (true) {
      let direction = Math.sign(putHash - parent.hash);
      if (direction === 0) {
        if (parent.key === putKey) {
          return parent;
        }
        direction = compareKeys(putKey, parent.key);
      }
      if (direction === 0) {
        // equal hashes and no usable order cannot happen for two distinct Integer keys
        throw new Error("a tie-break between two Integer keys is unreachable");
      }
      const child = direction <= 0 ? parent.left : parent.right;
      if (child === null) {
        linkNewNode(bin, treeRoot, parent, direction, candidate);
        return null;
      }
      parent = child;
    }
  }

  /** TreeBin.putTreeVal */
  function putTreeVal(bin, candidate) {
    const treeRoot = bin.root;
    if (treeRoot === null) {
      bin.root = candidate;
      bin.first = candidate;
    } else {
      const existing = findOrLinkNode(bin, candidate, treeRoot);
      if (existing !== null) {
        return existing;
      }
    }
    return null;
  }

  /** MapTreeBinOps.put with onlyIfAbsent false. */
  function putInTree(bin, hash, key, value) {
    const existing = putTreeVal(bin, treeNode(hash, key, value));
    if (existing === null) {
      return {result: null, sizeDelta: 1, binLength: TREE_BIN_LENGTH};
    }
    const previous = existing.value;
    existing.value = value;
    return {result: previous, sizeDelta: 0, binLength: TREE_BIN_LENGTH};
  }

  function unlinkFromList(bin, node) {
    const following = node.next;
    const preceding = node.prev;
    if (preceding === null) {
      bin.first = following;
    } else {
      preceding.next = following;
    }
    if (following !== null) {
      following.prev = preceding;
    }
  }

  /** TreeBin.isTooSmallForTree: a rule about the shape of the tree, not about a count. */
  function isTooSmallForTree(bin) {
    const treeRoot = bin.root;
    if (treeRoot === null || treeRoot.right === null) {
      return true;
    }
    const rootLeft = treeRoot.left;
    return rootLeft === null || rootLeft.left === null;
  }

  function relinkChild(bin, parent, oldChild, newChild) {
    if (parent === null) {
      bin.root = newChild;
    } else if (oldChild === parent.left) {
      parent.left = newChild;
    } else {
      parent.right = newChild;
    }
  }

  function detachLeaf(leaf) {
    const parent = leaf.parent;
    if (parent === null) {
      return;
    }
    if (leaf === parent.left) {
      parent.left = null;
    } else if (leaf === parent.right) {
      parent.right = null;
    }
    leaf.parent = null;
  }

  /** TreeBin.swapWithSuccessor: node and its in-order successor swap places and colours; returns the replacement. */
  function swapWithSuccessor(bin, node, left, right) {
    let successor = right;
    while (successor.left !== null) {
      successor = successor.left;
    }
    const successorWasRed = successor.red;
    successor.red = node.red;
    node.red = successorWasRed;
    const successorRight = successor.right;
    const parent = node.parent;
    if (successor === right) { // the node was the successor's direct parent
      node.parent = successor;
      successor.right = node;
    } else {
      const successorParent = successor.parent;
      node.parent = successorParent;
      if (successorParent !== null) {
        relinkChild(bin, successorParent, successor, node);
      }
      successor.right = right;
      right.parent = successor;
    }
    node.left = null;
    node.right = successorRight;
    if (successorRight !== null) {
      successorRight.parent = node;
    }
    successor.left = left;
    left.parent = successor;
    successor.parent = parent;
    relinkChild(bin, parent, node, successor);
    return successorRight !== null ? successorRight : node;
  }

  function pickReplacement(bin, node) {
    const left = node.left;
    const right = node.right;
    if (left !== null && right !== null) {
      return swapWithSuccessor(bin, node, left, right);
    }
    if (left !== null) {
      return left;
    }
    return right !== null ? right : node;
  }

  function rootOfNonEmptyTree(bin) {
    if (bin.root === null) {
      throw new Error("a tree bin that is not too small for a tree has a root, but this one has none");
    }
    return bin.root;
  }

  /** TreeBin.removeFromTree */
  function removeFromTree(bin, node) {
    const replacement = pickReplacement(bin, node);
    if (node !== replacement) {
      const parent = node.parent;
      replacement.parent = parent;
      relinkChild(bin, parent, node, replacement);
      node.left = null;
      node.right = null;
      node.parent = null;
    }
    bin.root = node.red ? bin.root : balancer(rootOfNonEmptyTree(bin)).deletion(replacement);
    if (node === replacement) {
      detachLeaf(node);
    }
  }

  /** TreeBin.removeTreeNode: returns true when the bin has become too small and must be turned into a chain. */
  function removeTreeNode(bin, node) {
    unlinkFromList(bin, node);
    if (bin.first === null) {
      bin.root = null;
      return true;
    }
    if (isTooSmallForTree(bin)) {
      return true;
    }
    removeFromTree(bin, node);
    return false;
  }

  /** MapTreeBinOps.replaceOrRemove with no replacement value, and TreeBin.removeAndUntreeifyIfSmall. */
  function removeFromTreeBin(table, index, bin, hash, key) {
    const found = bin.root === null ? null : findTreeNode(bin.root, hash, key, []);
    if (found === null) {
      return {result: null, sizeDelta: 0, binLength: 0};
    }
    const current = found.value;
    if (removeTreeNode(bin, found)) {
      table[index] = untreeify(bin.first);
    }
    return {result: current, sizeDelta: -1, binLength: 0};
  }

  /**
   * ResizeTransfer.halfOf: the bin for one half of a split tree bin: a chain if it is small, a new tree bin if it is
   * large and the other half is not empty, and the old bin itself, tree and all, if every node stayed together.
   */
  function halfOf(half, otherHalf, treeBin) {
    if (half.length <= UNTREEIFY_THRESHOLD) {
      return untreeify(half.head);
    }
    return otherHalf.length !== 0 ? newTreeBin(nonEmptyHead(half)) : treeBin;
  }

  /** ResizeTransfer.splitTreeBin: the nodes are copied in list order into a low and a high chain. */
  function splitTreeBin(treeBin, tableLength) {
    const lowChain = newChain();
    const highChain = newChain();
    for (let node = treeBin.first; node !== null; node = node.next) {
      const copy = treeNode(node.hash, node.key, node.value);
      if (isInLowHalf(node.hash, tableLength)) {
        chainAdd(lowChain, copy);
      } else {
        chainAdd(highChain, copy);
      }
    }
    const low = halfOf(lowChain, highChain, treeBin);
    const high = halfOf(highChain, lowChain, treeBin);
    return {low: low, high: high};
  }

  // ---------------------------------------------------------------- the table

  /**
   * The parsed form of a key typed on the page: {key} for a decimal 32-bit integer (an optional minus and digits),
   * else {error} with the message the page shows.
   */
  function parseKey(text) {
    const trimmed = String(text).trim();
    if (!/^-?[0-9]+$/.test(trimmed)) {
      return {error: "A key is a whole number written in decimal digits, with an optional minus sign."};
    }
    const number = Number(trimmed);
    if (number < KEY_MIN || number > KEY_MAX) {
      return {error: "A key must be a 32-bit integer, from " + KEY_MIN + " to " + KEY_MAX + "."};
    }
    return {key: number + 0};
  }

  /** The parsed form of the capacity field: {capacity: null} when empty (the default map), {capacity}, or {error}. */
  function parseCapacity(text) {
    const trimmed = String(text).trim();
    if (trimmed === "") {
      return {capacity: null};
    }
    if (!/^[0-9]+$/.test(trimmed)) {
      return {error: "The number of mappings is a whole number of digits, or empty for the default map."};
    }
    const number = Number(trimmed);
    if (number > MAX_CAPACITY_REQUEST) {
      return {error: "A map built for more than " + MAX_CAPACITY_REQUEST + " mappings is too large to draw here."};
    }
    return {capacity: number};
  }

  function createTable(capacityRequest) {
    const request = capacityRequest === undefined ? null : capacityRequest;
    let table = null;
    let sizeControl = initialSizeControl(request);
    let baseCount = 0;
    let current = readState(null);
    const log = [];

    // -------------------------------------------------------------- allocation, counting, resizing

    /** ConcurrentHashTable.initTable / allocateInitialTable: the first put allocates the table. */
    function initTable() {
      const length = sizeControl > 0 ? sizeControl : DEFAULT_INITIAL_CAPACITY;
      table = new Array(length).fill(null);
      sizeControl = resizeThreshold(length);
    }

    /** ConcurrentHashTable.addCount: one thread, so the count is always the new base count. */
    function addCount(delta, binLength) {
      baseCount += delta;
      if (binLength >= 0) {
        resizeIfNeeded(baseCount);
      }
    }

    function resizeIfNeeded(initialCount) {
      let count = initialCount;
      let control = sizeControl;
      while (count >= control) {
        if (table === null || table.length >= MAXIMUM_CAPACITY) {
          return;
        }
        transfer();
        count = baseCount;
        control = sizeControl;
      }
    }

    /** ConcurrentHashTable.tryPresize, called by treeifyBin for a table shorter than MIN_TREEIFY_CAPACITY. */
    function tryPresize(size) {
      const targetCapacity = size >= MAXIMUM_CAPACITY / 2 ? MAXIMUM_CAPACITY
        : tableSizeFor(size + Math.floor(size / 2) + 1);
      let control = sizeControl;
      while (control >= 0 && presizeStep(control, targetCapacity)) {
        control = sizeControl;
      }
    }

    function presizeStep(control, targetCapacity) {
      if (table === null || table.length === 0) {
        throw new Error("a presize of a table that is not allocated cannot happen in this port");
      }
      if (targetCapacity <= control || table.length >= MAXIMUM_CAPACITY) {
        return false;
      }
      transfer();
      return true;
    }

    /**
     * ResizeTransfer for one thread: every bin of the old table, from the last to the first, is moved to the next
     * table, then the next table is published and sizeControl becomes its threshold.
     */
    function transfer() {
      const oldTable = table;
      const tableLength = oldTable.length;
      const nextTable = new Array(tableLength * 2).fill(null);
      for (let index = tableLength - 1; index >= 0; index -= 1) {
        const first = oldTable[index];
        if (first === null) {
          continue;
        }
        const halves = isTreeBin(first) ? splitTreeBin(first, tableLength) : splitListBin(first, tableLength);
        nextTable[index] = halves.low;
        nextTable[index + tableLength] = halves.high;
      }
      table = nextTable;
      sizeControl = resizeThreshold(tableLength * 2);
    }

    /** Returns the first node of the maximal run at the end of the chain whose nodes all go to the same half. */
    function findLastRun(first, tableLength) {
      let runIsLow = isInLowHalf(first.hash, tableLength);
      let lastRun = first;
      for (let node = first.next; node !== null; node = node.next) {
        const nodeIsLow = isInLowHalf(node.hash, tableLength);
        if (nodeIsLow !== runIsLow) {
          runIsLow = nodeIsLow;
          lastRun = node;
        }
      }
      return lastRun;
    }

    /** ResizeTransfer.splitListBin: the last run is reused, the nodes before it are copied, which reverses them. */
    function splitListBin(first, tableLength) {
      const lastRun = findLastRun(first, tableLength);
      const lastRunIsLow = isInLowHalf(lastRun.hash, tableLength);
      let low = lastRunIsLow ? lastRun : null;
      let high = lastRunIsLow ? null : lastRun;
      let node = first;
      while (node !== null && node !== lastRun) {
        if (isInLowHalf(node.hash, tableLength)) {
          low = listNode(node.hash, node.key, node.value, low);
        } else {
          high = listNode(node.hash, node.key, node.value, high);
        }
        node = node.next;
      }
      return {low: low, high: high};
    }

    // -------------------------------------------------------------- treeify

    /** ConcurrentHashTable.treeifyBin */
    function treeifyBin(index) {
      const tableLength = table.length;
      if (tableLength < MIN_TREEIFY_CAPACITY) {
        tryPresize(tableLength * 2);
        return;
      }
      const first = table[index];
      if (first === null || isTreeBin(first)) {
        return;
      }
      table[index] = treeifying(first);
    }

    // -------------------------------------------------------------- put

    /** MapListBin.put: replaces in place or appends at the end; binLength is the number of nodes walked. */
    function putInList(first, hash, key, value) {
      let node = first;
      let visited = 1;
      while (true) {
        if (node.hash === hash && node.key === key) {
          const previous = node.value;
          node.value = value;
          return {result: previous, sizeDelta: 0, binLength: visited};
        }
        const following = node.next;
        if (following === null) {
          node.next = listNode(hash, key, value, null);
          return {result: null, sizeDelta: 1, binLength: visited};
        }
        node = following;
        visited += 1;
      }
    }

    /** ObjectObjectConcurrentHashMap.put with onlyIfAbsent false; returns the previous value or null. */
    function putValue(key, value) {
      const hash = spreadHash(key);
      if (table === null || table.length === 0) {
        initTable();
      }
      const index = tableIndex(hash, table.length);
      const first = table[index];
      if (first === null) {
        table[index] = listNode(hash, key, value, null);
        addCount(1, EMPTY_BIN_LENGTH);
        return null;
      }
      const update = isTreeBin(first) ? putInTree(first, hash, key, value) : putInList(first, hash, key, value);
      if (update.binLength >= TREEIFY_THRESHOLD) {
        treeifyBin(index);
      }
      if (update.sizeDelta !== 0) {
        addCount(update.sizeDelta, update.binLength);
      }
      return update.result;
    }

    // -------------------------------------------------------------- remove

    function removeFromList(index, first, hash, key) {
      let predecessor = null;
      let node = first;
      while (node !== null) {
        if (node.hash === hash && node.key === key) {
          const current = node.value;
          // ListBin.unlink
          if (predecessor !== null) {
            predecessor.next = node.next;
          } else {
            table[index] = node.next;
          }
          return {result: current, sizeDelta: -1, binLength: 0};
        }
        predecessor = node;
        node = node.next;
      }
      return {result: null, sizeDelta: 0, binLength: 0};
    }

    /** ObjectObjectConcurrentHashMap.replaceNode with no replacement value: removes the key, returns its value or null. */
    function removeValue(key) {
      const hash = spreadHash(key);
      if (table === null || table.length === 0) {
        return null;
      }
      const index = tableIndex(hash, table.length);
      const first = table[index];
      if (first === null) {
        return null;
      }
      const update = isTreeBin(first) ? removeFromTreeBin(table, index, first, hash, key)
        : removeFromList(index, first, hash, key);
      if (update.sizeDelta !== 0) {
        addCount(update.sizeDelta, NO_RESIZE_CHECK);
      }
      return update.result;
    }

    // -------------------------------------------------------------- get

    /** The value of the key and the keys of the nodes the lookup visits, in order. */
    function lookup(key) {
      const hash = spreadHash(key);
      const path = [];
      if (table === null || table.length === 0) {
        return {value: null, path: path};
      }
      const first = table[tableIndex(hash, table.length)];
      if (first === null) {
        return {value: null, path: path};
      }
      if (isTreeBin(first)) {
        const found = first.root === null ? null : findTreeNode(first.root, hash, key, path);
        return {value: found === null ? null : found.value, path: path};
      }
      for (let node = first; node !== null; node = node.next) {
        path.push(String(node.key));
        if (node.hash === hash && node.key === key) {
          return {value: node.value, path: path};
        }
      }
      return {value: null, path: path};
    }

    // -------------------------------------------------------------- recording

    function record(op, key, value, result, touchedSlots, resized, path) {
      const state = readState(table);
      log.push({
        index: log.length, op: op, key: key, value: value, result: result, touchedSlots: touchedSlots,
        resized: resized, path: path, state: state
      });
      current = state;
      return log[log.length - 1];
    }

    function touchedBy(before, after, resized) {
      const touched = [];
      after.slots.forEach(function (slot) {
        const changed = resized ? slot.kind !== KIND.empty
          : JSON.stringify(slot) !== JSON.stringify(before.slots[slot.index]);
        if (changed) {
          touched.push(slot.index);
        }
      });
      return touched;
    }

    function recordUpdate(op, key, value, previous) {
      const before = current;
      const after = readState(table);
      const resized = after.length !== before.length;
      return record(op, String(key), value, String(previous), touchedBy(before, after, resized), resized, []);
    }

    record(OP.newMap, null, null, null, [], false, []);

    return {
      /** Puts the key with the value "v" + key. */
      put: function (key) {
        const value = "v" + key;
        return recordUpdate(OP.put, key, value, putValue(key, value));
      },
      remove: function (key) {
        return recordUpdate(OP.remove, key, null, removeValue(key));
      },
      get: function (key) {
        const found = lookup(key);
        const slot = table === null ? [] : [tableIndex(spreadHash(key), table.length)];
        return record(OP.get, String(key), null, String(found.value), slot, false, found.path);
      },
      iterate: function () {
        const order = [];
        if (table !== null) {
          table.forEach(function (first) {
            for (let node = isTreeBin(first) ? first.first : first; node !== null; node = node.next) {
              order.push(String(node.key));
            }
          });
        }
        return record(OP.iterate, null, null, null, [], false, order);
      },
      steps: function () { return log.slice(); },
      state: function () { return current; }
    };
  }

  // ---------------------------------------------------------------- reading the table (TableReader)

  function nodeKind(node) {
    if (node.red === undefined) {
      return KIND.list;
    }
    return node.red ? KIND.red : KIND.black;
  }

  function chainView(head) {
    const chain = [];
    for (let node = head; node !== null; node = node.next) {
      chain.push({kind: nodeKind(node), hash: node.hash, key: String(node.key), value: node.value});
    }
    return chain;
  }

  function treeView(node) {
    if (node === null) {
      return null;
    }
    return {kind: nodeKind(node), hash: node.hash, key: String(node.key), value: node.value,
      left: treeView(node.left), right: treeView(node.right)};
  }

  function slotView(index, bin) {
    if (bin === null) {
      return {index: index, kind: KIND.empty, chain: [], tree: null, forwardedLength: 0};
    }
    if (isTreeBin(bin)) {
      return {index: index, kind: KIND.treeBin, chain: chainView(bin.first), tree: treeView(bin.root),
        forwardedLength: 0};
    }
    return {index: index, kind: KIND.list, chain: chainView(bin), tree: null, forwardedLength: 0};
  }

  function readState(table) {
    if (table === null) {
      return {length: 0, mappings: 0, slots: []};
    }
    let mappings = 0;
    const slots = table.map(function (bin, index) {
      const slot = slotView(index, bin);
      mappings += slot.chain.length;
      return slot;
    });
    return {length: table.length, mappings: mappings, slots: slots};
  }

  const api = {createTable: createTable, parseKey: parseKey, parseCapacity: parseCapacity,
    MAX_CAPACITY_REQUEST: MAX_CAPACITY_REQUEST, KIND: KIND};
  if (typeof module !== "undefined" && module.exports) {
    module.exports = api;
  }
  if (typeof window !== "undefined") {
    window.J4WORK_TABLE = api;
  }
})();
