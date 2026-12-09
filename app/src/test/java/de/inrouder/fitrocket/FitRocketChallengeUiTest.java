package de.inrouder.fitrocket;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.*;
import java.io.*;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,qualifiers="w411dp-h891dp-xhdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FitRocketChallengeUiTest {
    private ActivityController<MainActivity> controller;private MainActivity activity;private SharedPreferences prefs;
    @Before public void setup(){prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true).putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true).putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false).putString("meals","[]").putString("activities","[]").putString("pet","{}").commit();}
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private View root(){return activity.getWindow().getDecorView();}
    private void invoke(String name)throws Exception{Method method=MainActivity.class.getDeclaredMethod(name);method.setAccessible(true);method.invoke(activity);idle();}
    private View find(View view,String text){if(view instanceof TextView&&(text.equals(((TextView)view).getText().toString())||(text+"  ›").equals(((TextView)view).getText().toString())))return view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){View result=find(((ViewGroup)view).getChildAt(i),text);if(result!=null)return result;}return null;}
    private void click(View within,String text){View view=find(within,text);assertNotNull(text,view);while(!view.hasOnClickListeners()&&view.getParent() instanceof View)view=(View)view.getParent();assertTrue(view.performClick());idle();}
    private void click(String text){click(root(),text);}
    private void positive(){ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();idle();}
    private void join(String type,int durationIndex){click(root().findViewWithTag("challenge-card:"+type),"Challenge starten");AlertDialog list=ShadowAlertDialog.getLatestAlertDialog();list.getListView().performItemClick(null,durationIndex,durationIndex);idle();positive();}
    private void invalidate(View v){v.invalidate();if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)invalidate(((ViewGroup)v).getChildAt(i));}
    private void bounds(View v){if(v instanceof FitRocketGalaxy.Row&&v.getHeight()>0){ViewGroup row=(ViewGroup)v;for(int i=0;i<row.getChildCount();i++){View child=row.getChildAt(i);if(child instanceof Button){assertTrue(((Button)child).getText()+" too short",child.getHeight()>=FitRocketGalaxy.dp(activity,52));assertTrue(((Button)child).getText()+" clipped above",child.getTop()>=0);assertTrue(((Button)child).getText()+" clipped below",child.getBottom()<=row.getHeight());}}}if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)bounds(((ViewGroup)v).getChildAt(i));}
    private Bitmap capture(String name)throws Exception{View content=activity.findViewById(android.R.id.content);int width=activity.getResources().getConfiguration().screenWidthDp*2,height=1782;for(int i=0;i<2;i++){idle();content.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));content.layout(0,0,width,height);}bounds(content);invalidate(content);Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);content.draw(new Canvas(b));File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){b.compress(Bitmap.CompressFormat.PNG,100,out);}return b;}
    private int tags(View v,String prefix){int n=v.getTag() instanceof String&&((String)v.getTag()).startsWith(prefix)?1:0;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)n+=tags(((ViewGroup)v).getChildAt(i),prefix);return n;}
    @Test public void manualChallengeStartConfirmationUndoAndRotationKeepRealPointsUntouched()throws Exception {
        start();invoke("progressPage");click("Challenges öffnen");assertEquals(3,tags(root(),"challenge-card:"));capture("challenges-home.png");
        String oldMeals=prefs.getString("meals",""),oldPet=prefs.getString("pet","");join("lowcarb",1);click("Heutiges Ziel bestätigen");positive();
        JSONObject state=new JSONObject(prefs.getString("challenges",""));assertEquals(14,state.getJSONObject("runs").getJSONObject("lowcarb").getInt("days"));assertTrue(state.getJSONObject("runs").getJSONObject("lowcarb").getJSONObject("checks").getBoolean(LocalDate.now().toString()));
        controller.recreate();activity=controller.get();idle();assertNotNull(find(root(),"Heutige Bestätigung bearbeiten"));capture("challenges-active.png");
        click("Heutige Bestätigung bearbeiten");positive();assertFalse(new JSONObject(prefs.getString("challenges","")).getJSONObject("runs").getJSONObject("lowcarb").getJSONObject("checks").getBoolean(LocalDate.now().toString()));
        assertEquals(oldMeals,prefs.getString("meals",""));assertEquals(oldPet,prefs.getString("pet",""));assertEquals(3,FitRocketNavigation.selectedTab("Challenges"));activity.onBackPressed();idle();assertNotNull(find(root(),"Fortschritt"));
    }
    @Test public void canceledJoinWritesNoActiveRun()throws Exception {start();invoke("challengesScreen");click(root().findViewWithTag("challenge-card:nosugar"),"Challenge starten");ShadowAlertDialog.getLatestAlertDialog().getListView().performItemClick(null,0,0);idle();ShadowAlertDialog.getLatestAlertDialog().getButton(-2).performClick();idle();assertEquals(0,new JSONObject(prefs.getString("challenges","")).getJSONObject("runs").length());}
    @Test public void waterMedalArchiveFiltersAndNewStatusUseActualEntries()throws Exception {
        LocalDate today=LocalDate.now();JSONObject water=new JSONObject();for(int i=0;i<7;i++)water.put(today.minusDays(i).toString(),1500);
        prefs.edit().putString("waterDays",water.toString()).putInt("waterGoal",1500).putString("challenges",FitRocketChallenges.start(FitRocketChallenges.empty(),"water",7,1500,today.minusDays(6)).toString()).commit();
        start();invoke("medalArchiveScreen");assertEquals(27,tags(root(),"medal:"));assertEquals(3,new JSONObject(prefs.getString("challenges","")).getJSONObject("unlocked").length());capture("medals-archive.png");assertEquals(root().findViewWithTag("medal:lowcarb_7").getHeight(),root().findViewWithTag("medal:pet_5").getHeight());click("Verdient");assertEquals(3,tags(root(),"medal:"));
        root().findViewWithTag("medal:water_7").performClick();idle();AlertDialog medal=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(find(medal.getWindow().getDecorView(),"Trink Wasser · Bronze"));assertTrue(new JSONObject(prefs.getString("challenges","")).getJSONObject("unlocked").getJSONObject("water_7").getBoolean("seen"));positive();
        controller.recreate();activity=controller.get();idle();assertEquals(3,tags(root(),"medal:"));click("Offen");assertEquals(24,tags(root(),"medal:"));activity.onBackPressed();idle();assertNotNull(find(root(),"Challenges"));
    }
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void classicThemeAndMinimumAndroidKeepChallengeNavigation()throws Exception {prefs.edit().putString("appearance","light").commit();start();invoke("progressPage");click("Challenges öffnen");capture("challenges-classic.png");invoke("medalArchiveScreen");assertEquals(27,tags(root(),"medal:"));activity.onBackPressed();idle();assertNotNull(find(root(),"Challenges"));}
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void largeFontChallengeAndArchiveControlsStayReadable()throws Exception {
        start();invoke("challengesScreen");join("nosugar",2);capture("challenges-large-font.png");assertEquals(30,tags(root(),"challenge-day:nosugar:"));invoke("medalArchiveScreen");capture("medals-large-font.png");assertEquals(27,tags(root(),"medal:"));
        View item=root().findViewWithTag("medal:pet_5");assertEquals(1,((ViewGroup)item.getParent()).getChildCount());
    }
    @Test public void allTwentySevenRasterMedalsAreVisibleAndSourceBoundsAreComplete()throws Exception {
        start();Bitmap board=Bitmap.createBitmap(1080,1800,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(board);canvas.drawColor(FitRocketGalaxy.NIGHT);
        for(int i=0;i<27;i++){FitRocketMedalView medal=new FitRocketMedalView(activity,i,true);medal.measure(View.MeasureSpec.makeMeasureSpec(180,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(180,View.MeasureSpec.EXACTLY));medal.layout(0,0,180,180);canvas.save();canvas.translate((i%6)*180,(i/6)*360);medal.draw(canvas);canvas.translate(0,180);FitRocketMedalView locked=new FitRocketMedalView(activity,i,false);locked.layout(0,0,180,180);locked.draw(canvas);canvas.restore();}
        File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,"medals-all-27.png"))){board.compress(Bitmap.CompressFormat.PNG,100,out);}
        JSONObject metadata;try(InputStream input=activity.getAssets().open("medal_frames.json")){metadata=new JSONObject(new String(input.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8));}
        for(String name:new String[]{"challenges","habits","adventures"}){JSONArray boxes=metadata.getJSONArray(name);assertEquals(9,boxes.length());Bitmap sheet=BitmapFactory.decodeFile("src/main/res/drawable-nodpi/fitrocket_medals_"+name+".png");assertNotNull(sheet);assertTrue(sheet.hasAlpha());for(int i=0;i<9;i++){JSONArray b=boxes.getJSONArray(i);assertEquals(sheet.getWidth(),b.getInt(4));assertEquals(sheet.getHeight(),b.getInt(5));assertTrue(b.getInt(2)>b.getInt(0)+200);assertTrue(b.getInt(3)>b.getInt(1)+200);assertTrue(b.getInt(0)>=0&&b.getInt(1)>=0&&b.getInt(2)<=sheet.getWidth()&&b.getInt(3)<=sheet.getHeight());int visible=0;for(int y=b.getInt(1);y<b.getInt(3);y+=4)for(int x=b.getInt(0);x<b.getInt(2);x+=4)if((sheet.getPixel(x,y)>>>24)>180)visible++;assertTrue(visible>3000);}sheet.recycle();}
    }
}
