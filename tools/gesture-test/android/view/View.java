package android.view;
public class View {
    private final int width, height; private final View parent;
    private float x, y, sx=1, sy=1;
    public View(int w,int h,View p) { width=w;height=h;parent=p; }
    public View getParent(){return parent;}
    public int getWidth(){return width;} public int getHeight(){return height;}
    public int getPaddingLeft(){return 0;} public int getPaddingRight(){return 0;} public int getPaddingTop(){return 0;} public int getPaddingBottom(){return 0;}
    public void setPivotX(float x){} public void setPivotY(float y){}
    public float getX(){return x;} public float getY(){return y;} public void setX(float v){x=v;} public void setY(float v){y=v;}
    public void setScaleX(float v){sx=v;} public void setScaleY(float v){sy=v;}
    public float getScaleX(){return sx;} public float getScaleY(){return sy;}
    public interface OnLayoutChangeListener { void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob); }
    public void addOnLayoutChangeListener(OnLayoutChangeListener l){}
}
