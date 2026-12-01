package de.inrouder.fitrocket;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/** A read-only shortcut to the real weekly wallet; its animation follows the screen lifecycle. */
public final class FitRocketWeekBubble extends LinearLayout {
    private ObjectAnimator drift;
    private boolean foreground=true;
    public FitRocketWeekBubble(Context context,double points){
        super(context);setOrientation(VERTICAL);setGravity(Gravity.CENTER);
        setPadding(dp(12),dp(10),dp(12),dp(10));setTag("galaxy-week-bubble");
        setBackground(FitRocketGalaxy.fill(context,new int[]{0xf230365d,0xf21a2444},25,0xff86d8e9));
        FitRocketGalaxy.depth(this,true);setFocusable(true);setClickable(true);
        String amount=String.format(Locale.GERMAN,"%.1f",points);
        TextView value=new TextView(context);value.setText(amount+" P");value.setTextSize(20);
        value.setTextColor(FitRocketGalaxy.INK);value.setTypeface(FitRocketTheme.font(context),Typeface.BOLD);
        value.setGravity(Gravity.CENTER);value.setIncludeFontPadding(false);addView(value,new LayoutParams(-1,-2));
        TextView caption=new TextView(context);caption.setText("Wochenpunkte");caption.setTextSize(11);
        caption.setMaxLines(1);caption.setAutoSizeTextTypeUniformWithConfiguration(9,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        caption.setTextColor(FitRocketGalaxy.CYAN);caption.setTypeface(FitRocketTheme.font(context));
        caption.setGravity(Gravity.CENTER);addView(caption,new LayoutParams(-1,-2));
        setContentDescription(amount+" Wochenpunkte übrig. Wochenkonto öffnen.");
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        value.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        caption.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    private int dp(float value){return FitRocketGalaxy.dp(getContext(),value);}
    public void setRunning(boolean running){foreground=running;sync();}
    boolean isFloating(){return drift!=null&&drift.isStarted();}
    private void sync(){
        boolean animate=foreground&&isAttachedToWindow()&&getWindowVisibility()==VISIBLE&&FitRocketGalaxy.motion(getContext());
        if(!animate){if(drift!=null){drift.cancel();drift=null;}setTranslationY(0);return;}
        if(drift==null){drift=ObjectAnimator.ofFloat(this,"translationY",0,-dp(4),0,dp(2),0);
            drift.setDuration(4800);drift.setRepeatCount(ValueAnimator.INFINITE);drift.start();}
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();sync();}
    @Override protected void onDetachedFromWindow(){if(drift!=null){drift.cancel();drift=null;}setTranslationY(0);super.onDetachedFromWindow();}
    @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);sync();}
}
