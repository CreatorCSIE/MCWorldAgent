package net.minecraft.client;

// Fake 0313 LoadingScreenRenderer (client.a): a(String)=displayProgressMessage
// (title), b(String)=displayLoadingString (self-paint line). Shape = exactly two
// void(String) instance methods (GuiHijack discovery criterion).
public final class a {
    public static String title;
    public static String line;

    public final void a(String s) {
        title = s;
    }

    public final void b(String s) {
        line = s;
    }
}
