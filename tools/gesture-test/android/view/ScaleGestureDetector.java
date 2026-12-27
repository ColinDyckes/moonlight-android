package android.view;
import android.content.Context;
public class ScaleGestureDetector {
    public ScaleGestureDetector(Context c,SimpleOnScaleGestureListener l){}
    public boolean onTouchEvent(MotionEvent e){return true;}
    public float getScaleFactor(){return 1;} public float getFocusX(){return 0;} public float getFocusY(){return 0;}
    public static class SimpleOnScaleGestureListener { public boolean onScale(ScaleGestureDetector d){return false;} }
}
