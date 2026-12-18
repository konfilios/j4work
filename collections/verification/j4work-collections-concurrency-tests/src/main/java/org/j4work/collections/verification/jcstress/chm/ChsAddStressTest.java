package org.j4work.collections.verification.jcstress.chm;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * Two concurrent {@code add} calls of the same element to an {@link ObjectConcurrentHashSet}: exactly one of them
 * reports that it changed the set, never both and never neither.
 */
@JCStressTest
@Outcome(id = "true, false", expect = ACCEPTABLE, desc = "The first actor added it.")
@Outcome(id = "false, true", expect = ACCEPTABLE, desc = "The second actor added it.")
@Outcome(id = "true, true", expect = FORBIDDEN, desc = "Both added it: the element was added twice.")
@Outcome(id = "false, false", expect = FORBIDDEN, desc = "Neither added it: the add was lost.")
@State
public class ChsAddStressTest {

    private final ObjectConcurrentHashSet<String> set = new ObjectConcurrentHashSet<>();

    @Actor
    public void actor1(ZZ_Result r) {
        r.r1 = set.add("k");
    }

    @Actor
    public void actor2(ZZ_Result r) {
        r.r2 = set.add("k");
    }
}
