package net.minecraft.a.a;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Fake 0325 World (a.a.g): public no-arg ctor + declared Random (seed leg,
// real jar field e) + List (entity list, real jar fields i/j/k/a/t) =
// GuiHijack [L-5x] carrier-fallback hasWorldShape() target. The real jar
// ctor also wires provider u = a.a.e.b(new a.a.a.b(this)) — not modeled
// headless (no rendering here).
public class g {
    public final Random e = new Random(1L);
    public final List<Object> i = new ArrayList<Object>();
}
