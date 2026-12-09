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
public class FitRocketSecretsUiTest {
    private ActivityController<MainActivity> controller;private MainActivity activity;private SharedPreferences prefs;
    @Before public void setup(){prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true).putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true).putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false).putString("meals","[]").putString("activities","[]").putString("favoriteMeals","[]").putString("waterDays","{}").putString("pet","{}").putString("challenges",FitRocketChallenges.empty().toString()).commit();}
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private View root(){return activity.getWindow().getDecorView();}
    private void invoke(String name)throws Exception{Method method=MainActivity.class.getDeclaredMethod(name);method.setAccessible(true);method.invoke(activity);idle();}
    private String visible(View v){StringBuilder s=new StringBuilder();if(v.getVisibility()!=View.VISIBLE)return "";if(v instanceof TextView)s.append(((TextView)v).getText()).append('\n');if(v.getContentDescription()!=null)s.append(v.getContentDescription()).append('\n');if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s.append(visible(((ViewGroup)v).getChildAt(i)));return s.toString();}
    private View find(View view,String text){if(view instanceof TextView&&(text.equals(((TextView)view).getText().toString())||(text+"  ›").equals(((TextView)view).getText().toString())))return view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){View result=find(((ViewGroup)view).getChildAt(i),text);if(result!=null)return result;}return null;}
    private void click(String text){View v=find(root(),text);assertNotNull(text,v);while(!v.hasOnClickListeners()&&v.getParent() instanceof View)v=(View)v.getParent();v.performClick();idle();}
    private <T> List<T> views(View view,Class<T> cls){List<T> result=new ArrayList<>();if(cls.isInstance(view))result.add(cls.cast(view));if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)result.addAll(views(((ViewGroup)view).getChildAt(i),cls));return result;}
    private Bitmap render(View v,int size){v.measure(View.MeasureSpec.makeMeasureSpec(size,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(size,View.MeasureSpec.EXACTLY));v.layout(0,0,size,size);Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);v.invalidate();v.draw(new Canvas(b));return b;}
    private int[] pixels(Bitmap b){int[] p=new int[b.getWidth()*b.getHeight()];b.getPixels(p,0,b.getWidth(),0,0,b.getWidth(),b.getHeight());return p;}
    private void invalidate(View v){v.invalidate();if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)invalidate(((ViewGroup)v).getChildAt(i));}
    private void capture(String name)throws Exception {View content=activity.findViewById(android.R.id.content);int width=activity.getResources().getConfiguration().screenWidthDp*2,height=1782;for(int i=0;i<2;i++){idle();content.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));content.layout(0,0,width,height);}invalidate(content);Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);content.draw(new Canvas(b));File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){b.compress(Bitmap.CompressFormat.PNG,100,out);}}
    private void noLockedNames(View root){String text=visible(root);for(FitRocketChallenges.Medal m:FitRocketChallenges.MEDALS){assertFalse(m.title,text.contains(m.title));assertFalse(m.description,text.contains(m.description));}}
    private JSONObject challenges()throws Exception{return new JSONObject(prefs.getString("challenges",""));}
    @Test public void allLockedArtIsPixelIdenticalAndContainsNoRealMotifOrPetSilhouette(){
        start();int[] secret=pixels(render(new FitRocketMedalView(activity,0,false),180));
        for(int i=0;i<27;i++)assertArrayEquals("Medal "+i,secret,pixels(render(new FitRocketMedalView(activity,i,false),180)));
        assertFalse(Arrays.equals(secret,pixels(render(new FitRocketMedalView(activity,0,true),180))));
        for(int i=0;i<5;i++){FitRocketPetView.StageIcon stage=new FitRocketPetView.StageIcon(activity,i,false);assertArrayEquals(secret,pixels(render(stage,180)));assertFalse(stage.getContentDescription().toString().contains(FitRocketPet.STAGE_NAMES[i]));}
        assertFalse(Arrays.equals(secret,pixels(render(new FitRocketPetView.StageIcon(activity,0,true),180))));
    }
    @Test public void archiveAndLockedDetailsKeepNamesDescriptionsAndAccessibilitySecretAcrossRotation()throws Exception {
        start();invoke("medalArchiveScreen");assertEquals(27,views(root(),FitRocketMedalView.class).size());noLockedNames(root());capture("secrets-medals-locked.png");
        root().findViewWithTag("medal:pet_5").performClick();idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(find(d.getWindow().getDecorView(),"Geheime Medaille"));noLockedNames(d.getWindow().getDecorView());assertEquals(0,challenges().getJSONObject("unlocked").length());d.getButton(-1).performClick();idle();
        click("Offen");controller.recreate();activity=controller.get();idle();noLockedNames(root());assertEquals(27,views(root(),FitRocketMedalView.class).size());
    }
    @Test public void actuallyEarningAMedalRevealsItsArtworkNameDetailsAndSeenStatusPermanently()throws Exception {
        LocalDate today=LocalDate.now(),first=today.minusDays(6);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,first);for(int i=0;i<6;i++)state=FitRocketChallenges.check(state,"nosugar",first.plusDays(i),true,today);prefs.edit().putString("challenges",state.toString()).commit();
        start();invoke("medalArchiveScreen");View locked=root().findViewWithTag("medal:nosugar_7");assertTrue(visible(locked).contains("Geheime Medaille"));assertFalse(visible(locked).contains("6 / 7"));
        FitRocketChallengeStore store=new FitRocketChallengeStore(prefs);store.check("nosugar",today,true,today);invoke("medalArchiveScreen");View earned=root().findViewWithTag("medal:nosugar_7");assertTrue(visible(earned).contains("No Sugar · Bronze"));
        int[] actual=pixels(render(views(earned,FitRocketMedalView.class).get(0),180));assertArrayEquals(pixels(render(new FitRocketMedalView(activity,6,true),180)),actual);
        earned.performClick();idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(find(d.getWindow().getDecorView(),FitRocketChallenges.medal("nosugar_7").description));assertTrue(challenges().getJSONObject("unlocked").getJSONObject("nosugar_7").getBoolean("seen"));d.getButton(-1).performClick();idle();controller.recreate();activity=controller.get();idle();assertTrue(visible(root().findViewWithTag("medal:nosugar_7")).contains("No Sugar · Bronze"));
    }
    @Test public void challengeHeaderAndCardsShowOnlyEarnedMedals()throws Exception {
        start();invoke("challengesScreen");List<FitRocketMedalView> medals=views(root(),FitRocketMedalView.class);assertEquals(4,medals.size());int[] secret=pixels(render(new FitRocketMedalView(activity,0,false),180));for(View view:medals)assertArrayEquals(secret,pixels(render(view,180)));
        JSONObject state=challenges();state.getJSONObject("unlocked").put("water_7",new JSONObject().put("earnedOn",LocalDate.now().toString()).put("seen",false));prefs.edit().putString("challenges",state.toString()).commit();invoke("challengesScreen");medals=views(root(),FitRocketMedalView.class);int[] earned=pixels(render(new FitRocketMedalView(activity,3,true),180));assertArrayEquals(earned,pixels(render(medals.get(0),180)));assertArrayEquals(earned,pixels(render(medals.get(2),180)));assertArrayEquals(secret,pixels(render(medals.get(1),180)));assertArrayEquals(secret,pixels(render(medals.get(3),180)));
    }
    @Test public void feedingRevealsOnlyTheNewlyReachedPetStageAndPersistsAcrossRotation()throws Exception {
        JSONObject pet=FitRocketPet.adopt(new JSONObject(),LocalDate.now(),"Novi").put("fedTenths",70).put("foodTenths",10).put("lastHarvestDate",LocalDate.now().minusDays(1).toString());prefs.edit().putString("pet",pet.toString()).commit();start();invoke("petScreen");assertPetStages(0);capture("secrets-pet-before-growth.png");String meals=prefs.getString("meals","");
        click("Füttern");AlertDialog feed=ShadowAlertDialog.getLatestAlertDialog();List<EditText> fields=views(feed.getWindow().getDecorView(),EditText.class);assertEquals(1,fields.size());fields.get(0).setText("1");feed.getButton(-1).performClick();idle();assertEquals(1,FitRocketPet.stage(new JSONObject(prefs.getString("pet",""))));assertPetStages(1);capture("secrets-pet-after-growth.png");assertEquals(meals,prefs.getString("meals",""));controller.recreate();activity=controller.get();idle();assertPetStages(1);
    }
    private void assertPetStages(int reached){for(int i=0;i<5;i++){View icon=root().findViewWithTag("pet-stage:"+i);assertNotNull(icon);assertEquals("Stufe "+(i+1)+": "+(i<=reached?FitRocketPet.STAGE_NAMES[i]:"Noch geheim"),icon.getContentDescription().toString());if(i>reached)assertFalse(visible(root()).contains(FitRocketPet.STAGE_NAMES[i]));}}
    @Test public void aiAssistantUsesDiscoveredPetInsteadOfAFixedFutureStage()throws Exception {
        start();invoke("aiHub");assertEquals("Stufe 1: Sternen-Ei",views(root(),FitRocketPetView.StageIcon.class).get(0).getContentDescription().toString());
        for(int i=0;i<5;i++){JSONObject pet=FitRocketPet.adopt(new JSONObject(),LocalDate.now(),"Novi").put("fedTenths",FitRocketPet.STAGES[i]);prefs.edit().putString("pet",pet.toString()).commit();invoke("aiHub");List<FitRocketPetView.StageIcon> icons=views(root(),FitRocketPetView.StageIcon.class);assertEquals(1,icons.size());assertEquals("Stufe "+(i+1)+": "+FitRocketPet.STAGE_NAMES[i],icons.get(0).getContentDescription().toString());for(int j=i+1;j<5;j++)assertFalse(visible(root()).contains(FitRocketPet.STAGE_NAMES[j]));}
    }
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void classicArchiveKeepsLockedMedalsSecretOnMinimumAndroid()throws Exception {prefs.edit().putString("appearance","light").commit();start();invoke("medalArchiveScreen");noLockedNames(root());root().findViewWithTag("medal:pet_5").performClick();idle();noLockedNames(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView());ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();idle();capture("secrets-medals-classic.png");}
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void largeFontArchiveKeepsAllSecretsAndPetSlotsReadable()throws Exception {start();invoke("medalArchiveScreen");noLockedNames(root());capture("secrets-medals-large-font.png");List<FitRocketMedalView> medals=views(root(),FitRocketMedalView.class);assertEquals(27,medals.size());for(View art:medals){ViewGroup card=(ViewGroup)art.getParent();TextView name=(TextView)card.getChildAt(1);assertEquals("Geheime Medaille",name.getText().toString());for(int i=0;i<name.getLineCount();i++)assertEquals(0,name.getLayout().getEllipsisCount(i));}}
}
