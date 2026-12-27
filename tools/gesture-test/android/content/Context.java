package android.content;
public class Context {
    public Resources getResources() { return new Resources(); }
    public static class Resources { public Metrics getDisplayMetrics() { return new Metrics(); } }
    public static class Metrics { public float density = 1; }
}
