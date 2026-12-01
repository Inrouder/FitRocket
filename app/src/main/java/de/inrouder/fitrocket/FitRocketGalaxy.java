package de.inrouder.fitrocket;

import android.animation.ValueAnimator;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import org.json.JSONObject;
import java.util.*;

/** Native Galaktik Dark primitives. Presentation only: no point, meal, recipe or pet mutations. */
public final class FitRocketGalaxy {
    public static final int NIGHT=Color.rgb(9,14,33),PANEL=Color.rgb(24,32,58),INK=Color.rgb(240,237,248),
        DIM=Color.rgb(186,190,218),VIOLET=Color.rgb(151,82,248),CYAN=Color.rgb(51,214,209),
        GOLD=Color.rgb(255,218,122),LINE=Color.rgb(77,83,123);
    private static final Map<String,Bitmap> bitmaps=new HashMap<>();
    private FitRocketGalaxy(){}
    /** Spacing is part of the layout, not decorative padding inside neighbouring buttons. */
    public static class Column extends LinearLayout {
        private final int gap;
        public Column(Context c,int gapDp){super(c);gap=dp(c,gapDp);setOrientation(VERTICAL);setClipChildren(true);setClipToPadding(false);}
        @Override public void onViewAdded(View child){
            super.onViewAdded(child);space(child);int next=indexOfChild(child)+1;if(next<getChildCount())space(getChildAt(next));
        }
        private void space(View child){
            ViewGroup.LayoutParams raw=child.getLayoutParams();
            if(!(raw instanceof LinearLayout.LayoutParams))return;
            LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)raw;
            int index=indexOfChild(child);View previous=index>0?getChildAt(index-1):null;
            LinearLayout.LayoutParams before=previous!=null&&previous.getLayoutParams() instanceof LinearLayout.LayoutParams?(LinearLayout.LayoutParams)previous.getLayoutParams():null;
            if(getOrientation()==VERTICAL){if(before!=null)p.topMargin=Math.max(p.topMargin,Math.max(0,gap-before.bottomMargin));}
            else if(before!=null)p.leftMargin=Math.max(p.leftMargin,Math.max(0,gap-before.rightMargin));
            if(child instanceof Button||child instanceof EditText||child instanceof Spinner){
                int minimum=Math.max(dp(getContext(),52),p.height>0?p.height:0);child.setMinimumHeight(minimum);
                if(child instanceof TextView)((TextView)child).setMinHeight(minimum);
                // Asymmetric vertical margins can move centered children above a horizontal row.
                if(getOrientation()==HORIZONTAL){p.topMargin=0;p.bottomMargin=0;}
                p.height=getOrientation()==VERTICAL?LayoutParams.WRAP_CONTENT:LayoutParams.MATCH_PARENT;
            }
            child.setLayoutParams(p);
        }
    }
    public static final class Row extends Column {
        public Row(Context c){super(c,10);setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);}
    }
    public static void depth(View view,boolean glow){
        view.setElevation(dp(view.getContext(),glow?5:3));
        if(android.os.Build.VERSION.SDK_INT>=28){view.setOutlineAmbientShadowColor(glow?0x70705bd5:0x66000000);view.setOutlineSpotShadowColor(glow?0x805a8fbb:0x90000000);}
    }
    public static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
    public static boolean active(Context c){return FitRocketTheme.isGalactic(c);}
    public static boolean motion(Context c){return !active(c)||(ValueAnimator.areAnimatorsEnabled()
        &&c.getSharedPreferences("fitrocket",Context.MODE_PRIVATE).getBoolean("galaxyMotion",true));}
    public static Bitmap bitmap(Context c,String name){
        Bitmap b=bitmaps.get(name);if(b!=null)return b;
        int id=c.getResources().getIdentifier(name,"drawable",c.getPackageName());if(id==0)return null;
        BitmapFactory.Options options=new BitmapFactory.Options();options.inScaled=false;
        b=BitmapFactory.decodeResource(c.getResources(),id,options);if(b!=null)bitmaps.put(name,b);return b;
    }
    public static Drawable icon(Context c,String name,int color,int size){
        int id=c.getResources().getIdentifier("galaxy_ic_"+name,"drawable",c.getPackageName());
        if(id==0)id=R.drawable.galaxy_ic_star;
        Drawable d=c.getDrawable(id).mutate();d.setTint(color);d.setBounds(0,0,dp(c,size),dp(c,size));return d;
    }
    public static void icon(TextView text,String name,int color,int size){
        text.setCompoundDrawablesRelative(icon(text.getContext(),name,color,size),null,null,null);
        text.setCompoundDrawablePadding(dp(text.getContext(),8));
    }
    public static GradientDrawable surface(Context c,int radius){return fill(c,new int[]{Color.rgb(37,44,75),Color.rgb(20,26,47)},radius,Color.rgb(83,96,132));}
    public static GradientDrawable fill(Context c,int[] colors,int radius,int border){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(dp(c,radius));if(border!=Color.TRANSPARENT)d.setStroke(dp(c,1),border);return d;
    }
    public static Drawable primary(Context c,int radius){
        GradientDrawable d=fill(c,new int[]{Color.rgb(53,150,191),Color.rgb(164,63,235),Color.rgb(102,44,216)},radius,Color.rgb(172,159,224));
        return new RippleDrawable(ColorStateList.valueOf(0x35ffffff),d,null);
    }
    public static Drawable selected(Context c,int radius){return fill(c,new int[]{Color.rgb(33,88,114),Color.rgb(88,45,139)},radius,Color.rgb(154,178,231));}
    public static void type(TextView t,int weight){t.setTypeface(Typeface.create(FitRocketTheme.font(t.getContext()),weight));}
    public static void styleButton(Button b,boolean primary){
        Context c=b.getContext();if(!active(c))return;
        b.setTextColor(INK);b.setBackground(primary?primary(c,17):surface(c,16));
        b.setAllCaps(false);b.setMinHeight(dp(c,46));b.setMinimumHeight(dp(c,46));
        b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));
        b.setStateListAnimator(null);depth(b,primary);type(b,Typeface.BOLD);spring(b);
    }
    public static void spring(View v){
        if(!active(v.getContext()))return;
        v.setOnTouchListener((view,e)->{
            if(motion(view.getContext())){
                if(e.getActionMasked()==MotionEvent.ACTION_DOWN)view.animate().scaleX(.97f).scaleY(.97f).setDuration(90).start();
                else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL)
                    view.animate().scaleX(1).scaleY(1).setInterpolator(new OvershootInterpolator(.9f)).setDuration(210).start();
            }return false;
        });
    }
    public static TextView text(Context c,String value,int size,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextColor(INK);t.setTextSize(size);type(t,bold?Typeface.BOLD:Typeface.NORMAL);return t;
    }
    public static void photo(LinearLayout parent,String name,int height){
        int tile=photoTile(name);if(tile<0)return;
        Photo image=new Photo(parent.getContext(),tile);image.setContentDescription("Illustration: "+name);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(parent.getContext(),height));lp.setMargins(0,0,0,dp(parent.getContext(),10));parent.addView(image,lp);
    }
    public static int photoTile(String value){
        String s=value.toLowerCase(Locale.ROOT);
        if(s.contains("thunfisch")&&s.contains("bohnen"))return 6;
        if(s.contains("couscous"))return 7;
        if(s.contains("gemüseomelett"))return 8;
        if(s.contains("hähnchen")&&s.contains("reis"))return 9;
        if(s.contains("vollkornpasta"))return 10;
        if(s.contains("lachs")&&s.contains("quinoa"))return 11;
        if(s.contains("tomat")&&!s.contains("knäcke")&&!s.contains("pasta"))return 0;
        if(s.contains("apfel")||s.contains("äpfel"))return 1;
        if(s.contains("hüttenkäse")||s.contains("frischkäse")||s.contains("cottage"))return 2;
        if(s.contains("hähnchen")&&s.contains("salat"))return 3;
        if(s.contains("pancake")||s.contains("pfannkuchen"))return 4;
        if(s.contains("beeren-quark")||s.contains("quark mit hafer"))return 5;
        return -1;
    }
    public static void crop(Canvas canvas,Bitmap bitmap,Rect source,RectF target,Paint paint){
        if(bitmap==null)return;
        Rect src=source==null?new Rect(0,0,bitmap.getWidth(),bitmap.getHeight()):new Rect(source);
        float ratio=target.width()/target.height(),sr=src.width()/(float)src.height();
        if(sr>ratio){int w=Math.round(src.height()*ratio),cx=src.centerX();src.left=cx-w/2;src.right=src.left+w;}
        else {int h=Math.round(src.width()/ratio),cy=src.centerY();src.top=cy-h/2;src.bottom=src.top+h;}
        canvas.drawBitmap(bitmap,src,target,paint);
    }
    public static final class Backdrop extends Drawable {
        private final Bitmap sky;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        public Backdrop(Context c){sky=bitmap(c,"fitrocket_galaxy_background");}
        @Override public void draw(Canvas c){c.drawColor(NIGHT);if(sky!=null)crop(c,sky,null,new RectF(getBounds()),paint);}
        public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    public static final class Art extends View {
        private final Bitmap image;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        public Art(Context context,String asset){super(context);image=bitmap(context,asset);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas canvas){if(image==null)return;Path path=new Path();RectF target=new RectF(0,0,getWidth(),getHeight());path.addRoundRect(target,dp(getContext(),18),dp(getContext(),18),Path.Direction.CW);canvas.save();canvas.clipPath(path);crop(canvas,image,null,target,paint);canvas.restore();}
    }
    public static final class Photo extends View {
        private final int tile;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);private final Bitmap atlas;
        public Photo(Context c,int tile){super(c);this.tile=tile%6;atlas=bitmap(c,tile>=6?"fitrocket_galaxy_recipe_foods":"fitrocket_galaxy_foods");}
        @Override protected void onDraw(Canvas c){
            if(atlas==null)return;Path clip=new Path();RectF target=new RectF(0,0,getWidth(),getHeight());clip.addRoundRect(target,dp(getContext(),15),dp(getContext(),15),Path.Direction.CW);
            c.save();c.clipPath(clip);int w=atlas.getWidth()/2,h=atlas.getHeight()/3;
            crop(c,atlas,new Rect((tile%2)*w,(tile/2)*h,(tile%2+1)*w,(tile/2+1)*h),target,paint);c.restore();
        }
    }
    /** A real, accessible layout layered on a scalable vector orbit. */
    public static final class Orbit extends FrameLayout {
        public final TextView value,caption,detail;private final Ring ring;
        public Orbit(Context c,String main,String label,String sub,boolean elliptical){
            super(c);ring=new Ring(c,elliptical);setBackground(ring);
            LinearLayout lines=new LinearLayout(c);lines.setOrientation(LinearLayout.VERTICAL);lines.setGravity(Gravity.CENTER);
            value=text(c,main,elliptical?29:34,true);value.setGravity(Gravity.CENTER);value.setSingleLine(true);
            value.setAutoSizeTextTypeUniformWithConfiguration(18,elliptical?29:34,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            caption=text(c,label,12,true);caption.setGravity(Gravity.CENTER);detail=text(c,sub,11,false);detail.setTextColor(DIM);detail.setGravity(Gravity.CENTER);
            if(elliptical){caption.setSingleLine(true);caption.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);}
            float scale=Math.max(1,c.getResources().getConfiguration().fontScale*.85f);
            if(!elliptical){lines.addView(caption);lines.addView(value,new LinearLayout.LayoutParams(-1,dp(c,45*scale)));lines.addView(detail);}
            else {lines.addView(value,new LinearLayout.LayoutParams(-1,dp(c,37*scale)));lines.addView(caption);if(!sub.isEmpty())lines.addView(detail);}
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);p.setMargins(dp(c,23),dp(c,14),dp(c,23),dp(c,14));addView(lines,p);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);setContentDescription(label+" "+main+" "+sub);
        }
        public void progress(double p){ring.progress=(float)Math.max(0,Math.min(1,p));ring.invalidateSelf();}
    }
    private static final class Ring extends Drawable {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final boolean ellipse;private final Context context;float progress;
        Ring(Context c,boolean ellipse){context=c;this.ellipse=ellipse;}
        public void draw(Canvas c){
            Rect b=getBounds();float inset=dp(context,ellipse?8:13);RectF r=new RectF(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);
            p.setStyle(Paint.Style.FILL);p.setColor(0xe91a1b37);c.drawOval(r,p);
            p.setStyle(Paint.Style.STROKE);p.setShader(null);
            for(int width:new int[]{14,10,7}){p.setStrokeWidth(dp(context,width));p.setColor(width==14?0x077a7bff:width==10?0x0c9d77ff:0x1477bbef);c.drawOval(r,p);}
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(dp(context,ellipse?4:6));p.setShader(null);p.setColor(0xff3d3f66);c.drawOval(r,p);
            Shader gradient=new SweepGradient(r.centerX(),r.centerY(),new int[]{CYAN,VIOLET,Color.rgb(200,143,255),CYAN},null);
            Matrix rotate=new Matrix();rotate.setRotate(-90,r.centerX(),r.centerY());gradient.setLocalMatrix(rotate);p.setShader(gradient);
            if(ellipse)c.drawOval(r,p);else c.drawArc(r,-90,360*progress,false,p);
            p.setShader(null);p.setStyle(Paint.Style.FILL);double a=Math.toRadians(-90+360*progress);
            float x=r.centerX()+(float)Math.cos(a)*r.width()/2,y=r.centerY()+(float)Math.sin(a)*r.height()/2;
            p.setColor(0x35ffdc7a);c.drawCircle(x,y,dp(context,9),p);p.setColor(GOLD);c.drawCircle(x,y,dp(context,3),p);
            if(ellipse){for(int i=0;i<5;i++){float sx=r.left+r.width()*(.1f+i*.21f),sy=i%2==0?r.top+dp(context,2):r.bottom-dp(context,2);p.setColor(i%2==0?GOLD:CYAN);c.drawCircle(sx,sy,dp(context,1.3f),p);}}
        }
        public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    public static final class WaterDrops extends LinearLayout {
        public WaterDrops(Context c,int value,int goal,java.util.function.IntConsumer select){
            super(c);setOrientation(HORIZONTAL);int count=Math.min(8,Math.max(1,goal/250));
            for(int i=0;i<count;i++){
                final int target=Math.round((i+1)*goal/(float)count/250)*250,previous=Math.round(i*goal/(float)count/250)*250;
                TextView drop=text(c,"",12,false);drop.setGravity(Gravity.CENTER);
                Drawable d=icon(c,"water",target<=value?CYAN:LINE,21);drop.setCompoundDrawables(null,d,null,null);
                drop.setMinHeight(dp(c,36));drop.setContentDescription(target+" Milliliter Wasser");
                drop.setOnClickListener(v->select.accept(target<=value?previous:target));
                addView(drop,new LinearLayout.LayoutParams(0,-2,1));
                if(motion(c)){drop.setAlpha(.25f);drop.animate().alpha(1).setStartDelay(i*30L).setDuration(220).start();}
            }
        }
    }
    public static String plain(String value){String result=value.replaceAll("^[^\\p{L}\\p{N}]+","").trim();return result.isEmpty()?value:result;}
    public static String actionIcon(String label){
        String s=label.toLowerCase(Locale.GERMAN);
        if(s.contains("backup")||s.contains("sicher"))return s.contains("import")?"download":"upload";
        if(s.contains("barcode")||s.contains("nummer"))return "scan";
        if(s.contains("rezept")||s.contains("kochen"))return "cookbook";
        if(s.contains("fasten"))return "moon";
        if(s.contains("wasser")||s.contains("trink"))return "water";
        if(s.contains("gewicht"))return "weight";
        if(s.contains("schritt")||s.contains("training")||s.contains("aktiv")||s.contains("beweg"))return "steps";
        if(s.contains("favorit"))return "heart";
        if(s.contains("profil")||s.contains("körper"))return "profile";
        if(s.contains("pet"))return "pet";
        if(s.contains("ki")||s.contains("assistent"))return "sparkles";
        if(s.contains("foto")||s.contains("bild"))return "image";
        if(s.contains("erinner"))return "bell";
        if(s.contains("eintrag")||s.contains("hinzufüg"))return "plus";
        return "settings";
    }
}
