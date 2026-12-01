package de.inrouder.fitrocket;

import org.junit.Test;
import java.io.File;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import org.json.*;
import java.nio.charset.StandardCharsets;

/** Verify actual raster assets contain every required growth/mood frame, rather than empty placeholders. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FitRocketPetArtTest {
    private Bitmap image(String file)throws Exception {
        File path=new File("src/main/res/drawable-nodpi/"+file);
        if(!path.exists())path=new File("app/"+path);
        assertTrue(path.isFile());Bitmap image=BitmapFactory.decodeFile(path.getAbsolutePath());assertNotNull(image);return image;
    }
    private void atlas(Bitmap image,int columns,int rows){
        assertTrue(image.hasAlpha());
        int[] pixels=new int[image.getWidth()*image.getHeight()];image.getPixels(pixels,0,image.getWidth(),0,0,image.getWidth(),image.getHeight());
        for(int row=0;row<rows;row++)for(int col=0;col<columns;col++){
            int left=Math.round(col*image.getWidth()/(float)columns),right=Math.round((col+1)*image.getWidth()/(float)columns);
            int top=Math.round(row*image.getHeight()/(float)rows),bottom=Math.round((row+1)*image.getHeight()/(float)rows);
            int visible=0,transparent=0;
            for(int y=top;y<bottom;y++)for(int x=left;x<right;x++){
                int alpha=pixels[y*image.getWidth()+x]>>>24;if(alpha>180)visible++;if(alpha<10)transparent++;
            }
            assertTrue("Missing sprite at "+col+","+row,visible>500);
            assertTrue("No transparent padding at "+col+","+row,transparent>500);
        }
    }
    @Test public void everyGrowthStageHasAllFiveMoodSprites()throws Exception {atlas(image("fitrocket_pet_atlas.png"),5,5);}
    @Test public void allAccessoriesToysAndHeartAreRasterSprites()throws Exception {atlas(image("fitrocket_pet_items.png"),3,2);}
    @Test public void everyStageHasFourWalkFrames()throws Exception {atlas(image("fitrocket_pet_walk.png"),5,4);}
    @Test public void eatingPlayingAndPettingHaveSeparatePixelPoses()throws Exception {atlas(image("fitrocket_pet_actions.png"),5,6);}
    @Test public void bowlsHandAndFoodAreRasterSprites()throws Exception {atlas(image("fitrocket_pet_props.png"),3,2);}
    @Test public void eachAccessoryHasSeventyFiveCompleteDressedRasterFrames()throws Exception {
        android.content.Context context=org.robolectric.RuntimeEnvironment.getApplication();JSONObject metadata;
        try(java.io.InputStream input=context.getAssets().open("pet_outfits.json")){metadata=new JSONObject(new String(input.readAllBytes(),StandardCharsets.UTF_8));}
        String[] poses={"idle","walk","actions"};int[] counts={25,20,30};
        java.util.Set<Integer> artwork=new java.util.HashSet<>();
        for(String gear:new String[]{"dog_ears","rocket_cap","star_crown"})for(int pose=0;pose<3;pose++){
            String name=gear+"_"+poses[pose];Bitmap sheet=image("fitrocket_pet_"+name+".png");JSONArray frames=metadata.getJSONArray(name);assertEquals(name,counts[pose],frames.length());
            assertTrue(sheet.hasAlpha());int hash=1;
            for(int i=0;i<frames.length();i++){
                JSONArray box=frames.getJSONArray(i);assertEquals(sheet.getWidth(),box.getInt(4));assertEquals(sheet.getHeight(),box.getInt(5));
                int left=box.getInt(0),top=box.getInt(1),right=box.getInt(2),bottom=box.getInt(3);
                assertTrue(name+" "+i,left>=0&&top>=0&&right<=sheet.getWidth()&&bottom<=sheet.getHeight());assertTrue(right-left>70&&bottom-top>70);
                int visible=0;for(int y=top;y<bottom;y++)for(int x=left;x<right;x++){int pixel=sheet.getPixel(x,y);if((pixel>>>24)>180)visible++;hash=31*hash+pixel;}
                assertTrue("Empty dressed frame: "+name+" "+i,visible>3000);
            }
            assertTrue("An outfit reuses another outfit’s artwork",artwork.add(hash));sheet.recycle();
        }
    }
    @Test public void gardenIsAnActualLandscapeBitmap()throws Exception {
        Bitmap garden=image("fitrocket_pet_garden.png");assertTrue(garden.getWidth()>garden.getHeight());assertTrue(garden.getHeight()>=512);
        assertNotEquals(garden.getPixel(100,100),garden.getPixel(garden.getWidth()/2,garden.getHeight()/2));
    }
}
