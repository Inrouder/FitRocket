package de.inrouder.fitrocket;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** 27 original raster collectible illustrations, with a subdued preview for locked medals. */
public final class FitRocketMedalView extends View {
    private static final Bitmap[] sheets=new Bitmap[3];
    private static final Rect[] frames=new Rect[27];
    private final int index;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    public FitRocketMedalView(Context context,int index,boolean unlocked){
        super(context);if(index<0||index>=27)throw new IllegalArgumentException("Ungültige Medaille.");this.index=index;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if(!unlocked){ColorMatrix matrix=new ColorMatrix();matrix.setSaturation(0);paint.setColorFilter(new ColorMatrixColorFilter(matrix));paint.setAlpha(110);}
        paint.setFilterBitmap(false);
    }
    private Bitmap sheet(){
        int number=index/9;if(sheets[number]!=null)return sheets[number];
        int[] ids={R.drawable.fitrocket_medals_challenges,R.drawable.fitrocket_medals_habits,R.drawable.fitrocket_medals_adventures};String[] names={"challenges","habits","adventures"};
        BitmapFactory.Options options=new BitmapFactory.Options();options.inScaled=false;options.inSampleSize=2;Bitmap sheet=BitmapFactory.decodeResource(getResources(),ids[number],options);
        try(InputStream input=getContext().getAssets().open("medal_frames.json")){
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;while((n=input.read(buffer))!=-1)out.write(buffer,0,n);
            JSONArray boxes=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8)).getJSONArray(names[number]);if(boxes.length()!=9)throw new IllegalStateException("Unvollständige Medaillen-Grafik.");
            for(int i=0;i<9;i++){JSONArray box=boxes.getJSONArray(i);float sx=sheet.getWidth()/(float)box.getInt(4),sy=sheet.getHeight()/(float)box.getInt(5);frames[number*9+i]=new Rect((int)Math.floor(box.getInt(0)*sx),(int)Math.floor(box.getInt(1)*sy),(int)Math.ceil(box.getInt(2)*sx),(int)Math.ceil(box.getInt(3)*sy));}
            sheets[number]=sheet;return sheet;
        }catch(Exception e){throw new IllegalStateException("Medaillen-Grafiken konnten nicht geladen werden.",e);}
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);Bitmap sheet=sheet();if(sheet==null)return;Rect source=frames[index];
        float scale=Math.min(getWidth()/(float)source.width(),getHeight()/(float)source.height()),w=source.width()*scale,h=source.height()*scale;
        RectF target=new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);canvas.drawBitmap(sheet,source,target,paint);
    }
}
