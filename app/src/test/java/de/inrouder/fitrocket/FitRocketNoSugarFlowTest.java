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
public class FitRocketNoSugarFlowTest {
    private ActivityController<MainActivity> controller;private MainActivity activity;private SharedPreferences prefs;
    @Before public void setup(){prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,LocalDate.now());state=FitRocketChallenges.start(state,"lowcarb",7,1500,LocalDate.now());prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true).putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true).putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false).putString("meals","[]").putString("activities","[]").putString("pet","{}").putString("challenges",state.toString()).commit();}
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private Object invoke(String name,Class<?>[] types,Object...args)throws Exception{Method method=MainActivity.class.getDeclaredMethod(name,types);method.setAccessible(true);Object result=method.invoke(activity,args);idle();return result;}
    private void invoke(String name)throws Exception{invoke(name,new Class<?>[]{});}
    private View find(View view,String text){if(view instanceof TextView&&(text.equals(((TextView)view).getText().toString())||(text+"  ›").equals(((TextView)view).getText().toString())))return view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){View result=find(((ViewGroup)view).getChildAt(i),text);if(result!=null)return result;}return null;}
    private EditText input(View view,String hint){if(view instanceof EditText&&hint.contentEquals(((EditText)view).getHint()))return (EditText)view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){EditText found=input(((ViewGroup)view).getChildAt(i),hint);if(found!=null)return found;}return null;}
    private AlertDialog dialog(){AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(d);assertTrue(d.isShowing());return d;}
    private void click(String text){View v=find(dialog().getWindow().getDecorView(),text);assertNotNull(text,v);assertTrue(v.performClick());idle();}
    private void quick(String name)throws Exception{invoke("quickMealDialog");AlertDialog form=dialog();View root=form.getWindow().getDecorView();input(root,"z. B. Lasagne vom Restaurant").setText(name);input(root,"z. B. 5,5").setText("2,8");form.getButton(-1).performClick();idle();}
    private JSONObject state()throws Exception{return new JSONObject(prefs.getString("challenges",""));}
    private JSONObject last()throws Exception{JSONArray meals=new JSONArray(prefs.getString("meals","[]"));return meals.getJSONObject(meals.length()-1);}
    private String status()throws Exception{return last().getJSONObject(FitRocketNoSugarGuard.KEY).getString("status");}
    @SuppressWarnings("unchecked") private List<JSONObject> items(String key)throws Exception{Field field=MainActivity.class.getDeclaredField(key);field.setAccessible(true);return (List<JSONObject>)field.get(activity);}
    @Test public void RealQuickBookingCanOverrideFalsePositiveWithoutChangingPointsOrRun()throws Exception {
        start();String before=state().toString();quick("Vegan Cookies Dark chocolate and caramel");assertNotNull(find(dialog().getWindow().getDecorView(),"Nee, stimmt gar nicht"));assertEquals("pending",status());
        click("Nee, stimmt gar nicht");assertEquals("allowed",status());assertEquals(before,state().toString());assertEquals(2.8,last().getDouble("points"),0);
        invoke("history");invoke("showPendingNoSugarReview");assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());
        quick("Kuchen");assertEquals("pending",status());assertTrue(dialog().isShowing());
    }
    @Test public void ConfirmationEndsOnlyNoSugarAndKeepsBookedFoodAndEarnedMedals()throws Exception {
        JSONObject state=state();state.getJSONObject("unlocked").put("nosugar_7",new JSONObject().put("earnedOn",LocalDate.now().minusDays(2)).put("seen",false));prefs.edit().putString("challenges",state.toString()).commit();
        start();quick("Kuchen mit Zucker");click("Ja, Challenge beenden");assertFalse(state().getJSONObject("runs").has("nosugar"));assertTrue(state().getJSONObject("runs").has("lowcarb"));assertTrue(state().getJSONObject("unlocked").has("nosugar_7"));assertEquals("confirmed",status());assertEquals(2.8,last().getDouble("points"),0);
    }
    @Test public void AllowedFruitAndPureFructoseDoNotPromptAndOldMealsAreNotRescanned()throws Exception {
        prefs.edit().putString("meals",new JSONArray().put(new JSONObject().put("name","Kuchen").put("date",LocalDate.now()).put("points",3)).toString()).commit();
        start();assertNull(ShadowAlertDialog.getLatestAlertDialog());quick("Banane");assertFalse(last().has(FitRocketNoSugarGuard.KEY));assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());quick("Fruchtzucker");assertFalse(last().has(FitRocketNoSugarGuard.KEY));assertTrue(state().getJSONObject("runs").has("nosugar"));
    }
    @Test public void PendingWarningSurvivesRecreationAndCancelIsAnOverride()throws Exception {
        start();quick("Kuchen");String id=last().getJSONObject(FitRocketNoSugarGuard.KEY).getString("id");controller.recreate();activity=controller.get();idle();assertEquals("pending",status());assertEquals(id,last().getJSONObject(FitRocketNoSugarGuard.KEY).getString("id"));
        dialog().cancel();idle();assertEquals("allowed",status());assertTrue(state().getJSONObject("runs").has("nosugar"));controller.recreate();activity=controller.get();idle();assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());
    }
    @Test public void AnOldDialogCannotEndASameDayRestartedRun()throws Exception {
        start();quick("Kuchen");JSONObject restarted=FitRocketChallenges.start(state(),"nosugar",7,1500,LocalDate.now());prefs.edit().putString("challenges",restarted.toString()).commit();click("Ja, Challenge beenden");assertEquals(restarted.toString(),state().toString());assertEquals("stale",status());
    }
    @Test public void ProductCompositionAndFavoriteBookingsUseTheSameGuard()throws Exception {
        JSONObject food=new FitRocketProductLookup.Product("12345678","Naturprodukt","","",100.0,0.0,10.0,3.0,0.0,"Milch, Zucker").toFood();prefs.edit().putString("scannedProducts",new JSONArray().put(food).toString()).commit();start();
        invoke("foodDialog",new Class<?>[]{JSONObject.class},items("foods").stream().filter(f->"SCAN12345678".equals(f.optString("id"))).findFirst().get());
        View button=find(activity.getWindow().getDecorView(),"Eintragen");assertNotNull(button);button.performClick();idle();assertEquals("pending",status());click("Nee, stimmt gar nicht");
        JSONObject favorite=new JSONObject().put("name","Naturprodukt").put("foodId","SCAN12345678").put("points",2.8).put("referenceQuantity",100).put("quantityUnit","g");
        invoke("bookFavorite",new Class<?>[]{JSONObject.class,String.class,double.class,double.class},favorite,"Snack",100.0,100.0);assertEquals("pending",status());assertTrue(dialog().isShowing());
    }
    @Test public void CompletingMissingBarcodeNutritionPreservesIngredientsForTheWarning()throws Exception {
        start();FitRocketProductLookup.Product product=new FitRocketProductLookup.Product("87654321","Naturprodukt","","",100.0,null,10.0,3.0,null,"Milch, Zucker");
        invoke("editBarcodeProduct",new Class<?>[]{FitRocketProductLookup.Product.class},product);AlertDialog form=dialog();input(form.getWindow().getDecorView(),"Gesättigte Fettsäuren (g)").setText("1");form.getButton(-1).performClick();idle();
        assertEquals("Milch, Zucker",new JSONArray(prefs.getString("scannedProducts","[]")).getJSONObject(0).getString("ingredientsText"));
        View book=find(activity.getWindow().getDecorView(),"Eintragen");assertNotNull(book);book.performClick();idle();assertEquals("pending",status());click("Nee, stimmt gar nicht");
    }
    @Test public void ReviewedAiIngredientsAreCheckedAfterTheyAreSaved()throws Exception {
        start();JSONObject ingredient=new JSONObject().put("name","Zucker").put("food_id","").put("grams",10).put("kcal_100g",400).put("saturated_fat_100g",0).put("sugar_100g",100).put("protein_100g",0).put("confidence","hoch").put("note","");
        JSONObject output=new JSONObject().put("title","Nachspeise").put("minutes",0).put("servings",1).put("group","Snack").put("instructions","").put("uncertainty","").put("confidence","hoch").put("ingredients",new JSONArray().put(ingredient));
        invoke("aiReview",new Class<?>[]{String.class,JSONObject.class},"meal",output);View book=find(activity.getWindow().getDecorView(),"Als Mahlzeit eintragen");assertNotNull(book);book.performClick();idle();
        assertEquals("Nachspeise",last().getString("name"));assertEquals("pending",status());assertTrue(last().has("aiIngredients"));assertTrue(last().getJSONObject(FitRocketNoSugarGuard.KEY).getString("reason").contains("zucker"));click("Nee, stimmt gar nicht");
    }
    @Test public void RecipeBookingUsesItsActualManualIngredients()throws Exception {
        start();JSONObject recipe=new JSONObject().put("id","OWNTESTSUGAR").put("name","Nachspeise").put("group","Snack").put("servings",1).put("minutes",5).put("manualPoints",2.8).put("manualIngredients","10 g Zucker, 100 g Quark").put("ingredients",new JSONArray()).put("instructions","Vermischen");
        items("recipes").add(recipe);invoke("recipeDialog",new Class<?>[]{JSONObject.class},recipe);View book=find(activity.getWindow().getDecorView(),"Zum Tagebuch");assertNotNull(book);book.performClick();idle();assertEquals("pending",status());assertEquals("FitRocket-Rezept",last().getString("quality"));click("Nee, stimmt gar nicht");
    }
    @Test public void MalformedReviewImportDoesNotReplaceAnyExistingData()throws Exception {
        start();quick("Kuchen");click("Nee, stimmt gar nicht");String meals=prefs.getString("meals",""),challenges=prefs.getString("challenges","");
        JSONObject bad=last();bad.getJSONObject(FitRocketNoSugarGuard.KEY).put("status","broken");
        JSONObject backup=new JSONObject().put("schemaVersion",8).put("challenges",state()).put("meals",new JSONArray().put(bad)).put("weights",new JSONArray());
        File output=new File(activity.getCacheDir(),"invalid-sugar-backup.json");java.nio.file.Files.write(output.toPath(),backup.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Field imported=MainActivity.class.getDeclaredField("IMPORT_REQUEST");imported.setAccessible(true);activity.onActivityResult(imported.getInt(null),Activity.RESULT_OK,new Intent().setData(android.net.Uri.fromFile(output)));idle();
        assertEquals(meals,prefs.getString("meals",""));assertEquals(challenges,prefs.getString("challenges",""));assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());
    }
    private void invalidate(View v){v.invalidate();if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)invalidate(((ViewGroup)v).getChildAt(i));}
    private ScrollView scrollParent(View v){while(v!=null){if(v instanceof ScrollView)return (ScrollView)v;v=v.getParent() instanceof View?(View)v.getParent():null;}return null;}
    private void capture(String name)throws Exception {
        View view=dialog().getWindow().getDecorView();int width=Math.round(activity.getResources().getConfiguration().screenWidthDp*2f)-80,height=1450;
        for(int i=0;i<2;i++){idle();view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.AT_MOST));view.layout(0,0,width,view.getMeasuredHeight());}
        View keep=find(view,"Nee, stimmt gar nicht"),end=find(view,"Ja, Challenge beenden");assertNotNull(keep);assertNotNull(end);assertTrue(keep.getBottom()<=end.getTop());assertTrue(keep.getWidth()>200);assertTrue(keep.getHeight()>=FitRocketGalaxy.dp(activity,48));
        for(View button:new View[]{keep,end}){TextView text=(TextView)button;assertNotNull(text.getLayout());assertEquals(0,text.getLayout().getEllipsisCount(text.getLineCount()-1));assertTrue(text.getLayout().getHeight()+text.getCompoundPaddingTop()+text.getCompoundPaddingBottom()<=text.getHeight());}
        invalidate(view);Bitmap b=Bitmap.createBitmap(width,view.getHeight(),Bitmap.Config.ARGB_8888);view.draw(new Canvas(b));File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){b.compress(Bitmap.CompressFormat.PNG,100,out);}
        if(name.contains("large-font")){
            ScrollView scroll=scrollParent(keep);assertNotNull(scroll);scroll.setSmoothScrollingEnabled(false);scroll.fullScroll(View.FOCUS_DOWN);idle();
            for(View button:new View[]{keep,end}){Rect visible=new Rect();assertTrue(button.getLocalVisibleRect(visible));assertEquals(button.getHeight(),visible.height());}
            invalidate(view);view.draw(new Canvas(b));try(FileOutputStream out=new FileOutputStream(new File(dir,name.replace(".png","-actions.png")))){b.compress(Bitmap.CompressFormat.PNG,100,out);}
        }
    }
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void LargeFontsUseScrollableWarningWithReadableVerticalActions()throws Exception {start();quick("Vegan Cookies Dark chocolate and caramel");capture("no-sugar-warning-large-font.png");click("Nee, stimmt gar nicht");assertEquals("allowed",status());}
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void ClassicThemeOnMinimumAndroidKeepsBothActions()throws Exception {prefs.edit().putString("appearance","light").commit();start();quick("Kuchen");capture("no-sugar-warning-classic.png");click("Nee, stimmt gar nicht");assertEquals("allowed",status());}
    @Test public void GalacticWarningIsNativeAndBothActionsFit()throws Exception {start();quick("Vegan Cookies Dark chocolate and caramel");capture("no-sugar-warning.png");click("Nee, stimmt gar nicht");}
}
