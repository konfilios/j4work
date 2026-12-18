package org.j4work.collections.verification.jcstress.chm;

import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.L_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * Two concurrent {@code putIfAbsent} calls on the same key: exactly one wins, and the value that
 * remains is the winner's, never a lost write and never both.
 */
@JCStressTest
@Outcome(id = "a", expect = ACCEPTABLE, desc = "The first actor won.")
@Outcome(id = "b", expect = ACCEPTABLE, desc = "The second actor won.")
@Outcome(expect = FORBIDDEN, desc = "Lost or corrupted value.")
@State
public class J4workChmPutIfAbsentStressTest {

    private final ViewlessConcurrentHashMap<String, String> map = new ViewlessConcurrentHashMap<>();

    @Actor
    public void actor1() {
        map.putIfAbsent("k", "a");
    }

    @Actor
    public void actor2() {
        map.putIfAbsent("k", "b");
    }

    @Arbiter
    public void arbiter(L_Result r) {
        r.r1 = map.get("k");
    }
}
