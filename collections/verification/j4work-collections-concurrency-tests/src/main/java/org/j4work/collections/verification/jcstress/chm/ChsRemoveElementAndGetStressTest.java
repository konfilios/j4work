package org.j4work.collections.verification.jcstress.chm;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * Two concurrent {@code removeElementAndGet} calls of an element that is present with tag 1, each with an equal
 * element of another tag: exactly one of them gets the stored instance (tag 1, not its own argument), the other gets
 * null.
 */
@JCStressTest
@Outcome(id = "1, 0", expect = ACCEPTABLE, desc = "The first actor removed the stored instance.")
@Outcome(id = "0, 1", expect = ACCEPTABLE, desc = "The second actor removed the stored instance.")
@Outcome(id = "1, 1", expect = FORBIDDEN, desc = "The instance was removed twice.")
@Outcome(expect = FORBIDDEN, desc = "Neither removed it, or an instance other than the stored one was returned.")
@State
public class ChsRemoveElementAndGetStressTest {

    private final StoredInstanceSet set = new StoredInstanceSet();

    public ChsRemoveElementAndGetStressTest() {
        set.add(new TaggedKey(1, 1));
    }

    @Actor
    public void actor1(II_Result r) {
        r.r1 = TaggedKey.tagOf(set.removeElementAndGet(new TaggedKey(1, 2)));
    }

    @Actor
    public void actor2(II_Result r) {
        r.r2 = TaggedKey.tagOf(set.removeElementAndGet(new TaggedKey(1, 3)));
    }
}
