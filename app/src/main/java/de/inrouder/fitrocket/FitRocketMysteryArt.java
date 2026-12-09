package de.inrouder.fitrocket;

import android.content.Context;
import android.graphics.*;

/** One opaque placeholder for every secret: no real artwork or silhouette underneath. */
public final class FitRocketMysteryArt {
    private FitRocketMysteryArt(){}
    public static void draw(Canvas canvas,Context context,float width,float height){
        float size=Math.min(width,height);if(size<=0)return;
        int saved=canvas.save();canvas.translate((width-size)/2,(height-size)/2);canvas.scale(size/100,size/100);
        boolean dark=FitRocketTheme.isDark(context);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(15,10,85,90,dark?Color.rgb(41,49,82):Color.rgb(229,247,252),dark?Color.rgb(67,39,103):Color.rgb(236,219,252),Shader.TileMode.CLAMP));
        canvas.drawCircle(50,50,40,paint);paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);
        paint.setColor(dark?Color.rgb(168,155,232):Color.rgb(144,112,193));canvas.drawCircle(50,50,40,paint);
        paint.setStyle(Paint.Style.FILL);paint.setColor(FitRocketTheme.text(context));paint.setTypeface(FitRocketTheme.font(context));paint.setFakeBoldText(true);paint.setTextSize(46);paint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics metrics=paint.getFontMetrics();canvas.drawText("?",50,50-(metrics.ascent+metrics.descent)/2,paint);
        paint.setColor(dark?Color.rgb(112,222,239):Color.rgb(54,150,178));canvas.drawCircle(19,22,2,paint);canvas.drawCircle(80,76,2,paint);
        canvas.restoreToCount(saved);
    }
}
