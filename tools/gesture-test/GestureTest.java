import android.content.Context;
import android.view.*;
import com.limelight.preferences.TwoFingerDragMode;
import com.limelight.ui.StreamPanZoomHandler;
import static android.view.MotionEvent.*;
import static com.limelight.ui.StreamPanZoomHandler.*;
public class GestureTest {
    static int assertions=0;
    static long t=10000;
    static class Fixture {
        final View view = new View(1000,600,new View(1000,600,null));
        final StreamPanZoomHandler h;
        Fixture(TwoFingerDragMode mode, float scale){h=new StreamPanZoomHandler(new Context(),view,mode); h.applyViewState(scale,.5f,.5f);}
        int event(int action,float...xy){return h.filterImplicitGesture(new MotionEvent(action,t+=20,xy));}
        void start(){eq(event(ACTION_DOWN,200,200),IMPLICIT_PASS,"down");eq(event(ACTION_POINTER_DOWN,200,200,400,200),IMPLICIT_PASS,"second pointer");}
        void stop(){eq(event(ACTION_POINTER_UP,220,200,420,200),IMPLICIT_CONSUMED,"claimed pointer-up");eq(event(ACTION_UP,220,200),IMPLICIT_CONSUMED,"claimed final up");}
    }
    static void eq(float got,float exp,String desc){assertions++;if(Math.abs(got-exp)>.001f)throw new AssertionError(desc+" got="+got+" expected="+exp);}
    static void ok(boolean b,String desc){assertions++;if(!b)throw new AssertionError(desc);}
    public static void main(String[] args){
        Fixture f=new Fixture(TwoFingerDragMode.AUTOMATIC,2);
        f.start(); float x=f.view.getX(); float y=f.view.getY();
        eq(f.event(ACTION_MOVE,205,200,405,200),IMPLICIT_CONSUMED,"tiny movement withheld");
        eq(f.view.getX(),x,"tiny movement stationary");
        eq(f.event(ACTION_MOVE,218,210,418,210),IMPLICIT_CLAIM_STARTED,"pan without pinch");
        eq(f.view.getX(),x+18,"claim motion applied");eq(f.view.getY(),y+10,"claim vertical motion applied");
        eq(f.event(ACTION_MOVE,240,220,443,220),IMPLICIT_CONSUMED,"pan continues");
        eq(f.h.getScaleFactor(),2,"span jitter does not zoom"); eq(f.view.getX(),x+41.5f,"pan continues");
        eq(f.event(ACTION_MOVE,210,220,475,220),IMPLICIT_CONSUMED,"pinch after pan");
        ok(f.h.getScaleFactor()>2,"intentional pinch zooms");
        f.stop();eq(f.event(ACTION_DOWN,30,30),IMPLICIT_PASS,"single touch restored");
        Fixture autoFit=new Fixture(TwoFingerDragMode.AUTOMATIC,1);autoFit.start();
        eq(autoFit.event(ACTION_MOVE,250,200,450,200),IMPLICIT_PASS,"automatic fit scroll");
        Fixture scroll=new Fixture(TwoFingerDragMode.SCROLL,2);scroll.start();
        eq(scroll.event(ACTION_MOVE,250,200,450,200),IMPLICIT_PASS,"default zoomed scroll");
        eq(scroll.view.getX(),-500,"scroll not local");
        Fixture panFit=new Fixture(TwoFingerDragMode.PAN,1);panFit.start();
        eq(panFit.event(ACTION_MOVE,220,200,420,200),IMPLICIT_CLAIM_STARTED,"always pan fit");
        eq(panFit.view.getX(),0,"fit remains clamped");panFit.stop();
        for(TwoFingerDragMode mode:TwoFingerDragMode.values()){
            Fixture pinch=new Fixture(mode,1);pinch.start();
            eq(pinch.event(ACTION_MOVE,170,200,430,200),IMPLICIT_CLAIM_STARTED,"pinch claim "+mode);
            eq(pinch.event(ACTION_MOVE,145,200,455,200),IMPLICIT_CONSUMED,"pinch next "+mode);
            ok(pinch.h.getScaleFactor()>1,"pinch scale "+mode);pinch.stop();
        }
        Fixture bounds=new Fixture(TwoFingerDragMode.AUTOMATIC,2);bounds.start();
        eq(bounds.event(ACTION_MOVE,900,200,1100,200),IMPLICIT_CLAIM_STARTED,"pan to edge");
        eq(bounds.view.getX(),0,"right-hand bound clamp");
        eq(bounds.event(ACTION_MOVE,-1000,200,-800,200),IMPLICIT_CONSUMED,"reverse across viewport");
        eq(bounds.view.getX(),-1000,"left-hand bound clamp");
        bounds.stop();
        Fixture taps=new Fixture(TwoFingerDragMode.AUTOMATIC,1);taps.start();
        eq(taps.event(ACTION_POINTER_UP,200,200,400,200),IMPLICIT_PASS,"first tap passes");
        eq(taps.event(ACTION_UP,200,200),IMPLICIT_PASS,"first tap final up");
        taps.start();eq(taps.event(ACTION_POINTER_UP,200,200,400,200),IMPLICIT_SMART_ZOOM,"double-tap zoom");
        eq(taps.h.getScaleFactor(),2.5f,"smart zoom exact");
        Fixture three=new Fixture(TwoFingerDragMode.AUTOMATIC,2);three.start();
        eq(three.event(ACTION_POINTER_DOWN,200,200,400,200,600,200),IMPLICIT_PASS,"three-finger down passes");
        eq(three.event(ACTION_MOVE,220,200,420,200,620,200),IMPLICIT_PASS,"three-finger move passes");
        Fixture changed=new Fixture(TwoFingerDragMode.AUTOMATIC,2);changed.start();
        changed.event(ACTION_MOVE,220,200,420,200);
        float px=changed.view.getX();
        eq(changed.event(ACTION_POINTER_DOWN,220,200,420,200,800,200),IMPLICIT_CONSUMED,"third pointer during claimed pan");
        eq(changed.event(ACTION_MOVE,220,200,420,200,800,200),IMPLICIT_CONSUMED,"three fingers consumed");
        changed.event(ACTION_POINTER_UP,220,200,420,200,800,200);
        changed.event(ACTION_MOVE,420,200,800,200);
        eq(changed.view.getX(),px,"pointer replacement no jump");
        eq(changed.h.getScaleFactor(),2,"pointer replacement no zoom");
        eq(changed.event(ACTION_MOVE,440,200,820,200),IMPLICIT_CONSUMED,"pan after replacement");
        eq(changed.view.getX(),px+20,"resumed motion");
        eq(changed.event(ACTION_CANCEL,440,200,820,200),IMPLICIT_CONSUMED,"cancel owned");
        eq(changed.event(ACTION_DOWN,200,200),IMPLICIT_PASS,"clean after cancel");
        ok(TwoFingerDragMode.fromPreference("unknown")==TwoFingerDragMode.SCROLL,"unknown preference defaults");
        ok(TwoFingerDragMode.fromPreference("automatic")==TwoFingerDragMode.AUTOMATIC,"preference auto");
        System.out.println("PASS: "+assertions+" assertions across gesture sequences");
    }
}
