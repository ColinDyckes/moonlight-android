package android.view;
public class MotionEvent {
    public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5,ACTION_POINTER_UP=6;
    final int action; final long time; final float[] coords;
    public MotionEvent(int a,long t,float...c){action=a;time=t;coords=c;}
    public int getActionMasked(){return action;} public int getPointerCount(){return coords.length/2;}
    public long getEventTime(){return time;} public float getX(int i){return coords[2*i];} public float getY(int i){return coords[2*i+1];}
}
