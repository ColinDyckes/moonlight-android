package android.view;
import android.content.Context;
public class GestureDetector {
    public GestureDetector(Context c,SimpleOnGestureListener l){}
    public boolean onTouchEvent(MotionEvent e){return true;}
    public static class SimpleOnGestureListener { public boolean onScroll(MotionEvent e1,MotionEvent e2,float dx,float dy){return false;} }
}
