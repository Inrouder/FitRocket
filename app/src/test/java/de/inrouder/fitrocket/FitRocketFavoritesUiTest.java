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
public class FitRocketFavoritesUiTest {
    private ActivityController<MainActivity> controller;private MainActivity activity;private SharedPreferences prefs;
    @Before public void setup(){prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true).putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true).putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false).putString("meals","[]").putString("activities","[]").putString("favoriteMeals","[]").putString("pet","{}").commit();}
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private JSONObject favorite(int i)throws Exception{return new JSONObject().put("favoriteId","FAV-"+i).put("name",String.format(Locale.ROOT,"Lieblingsgericht %03d",i)).put("foodId","").put("points",2.8).put("referenceQuantity",100).put("quantityUnit","g").put("group","Snack").put("note",i==79?"Letzter Favorit – auch suchen können":"");}
    private JSONArray stored(int count)throws Exception{JSONArray items=new JSONArray();for(int i=0;i<count;i++)items.put(favorite(i));return items;}
    private void save(JSONArray list){prefs.edit().putString("favoriteMeals",list.toString()).commit();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private View root(){return activity.getWindow().getDecorView();}
    private void invoke(String name)throws Exception{Method method=MainActivity.class.getDeclaredMethod(name);method.setAccessible(true);method.invoke(activity);idle();}
    private View find(View view,String text){if(view instanceof TextView&&(text.equals(((TextView)view).getText().toString())||(text+"  ›").equals(((TextView)view).getText().toString())))return view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){View v=find(((ViewGroup)view).getChildAt(i),text);if(v!=null)return v;}return null;}
    private EditText input(View view,String hint){if(view instanceof EditText&&hint.contentEquals(((EditText)view).getHint()))return (EditText)view;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){EditText found=input(((ViewGroup)view).getChildAt(i),hint);if(found!=null)return found;}return null;}
    private void click(View within,String text){View view=find(within,text);assertNotNull(text,view);while(!view.hasOnClickListeners()&&view.getParent() instanceof View)view=(View)view.getParent();assertTrue(view.performClick());idle();}
    private void click(String text){click(root(),text);}
    private void open()throws Exception{invoke("searchScreen");click("Favoriten");}
    private List<View> tagged(View view,String prefix){List<View> result=new ArrayList<>();if(view.getTag() instanceof String&&((String)view.getTag()).startsWith(prefix))result.add(view);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)result.addAll(tagged(((ViewGroup)view).getChildAt(i),prefix));return result;}
    private ScrollView scroll(View v){while(v!=null){if(v instanceof ScrollView)return (ScrollView)v;v=v.getParent() instanceof View?(View)v.getParent():null;}return null;}
    private void invalidate(View v){v.invalidate();if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)invalidate(((ViewGroup)v).getChildAt(i));}
    private void capture(String name)throws Exception{View content=activity.findViewById(android.R.id.content);int width=activity.getResources().getConfiguration().screenWidthDp*2,height=1782;for(int i=0;i<2;i++){idle();content.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));content.layout(0,0,width,height);}invalidate(content);Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);content.draw(new Canvas(b));File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){b.compress(Bitmap.CompressFormat.PNG,100,out);}}
    @Test public void searchFavoritesShowsEveryStoredMealWithoutEightOrSeventyResultLimit()throws Exception {
        save(stored(80));String before=prefs.getString("favoriteMeals","");start();open();assertNotNull("A manually saved favorite must be visible",find(root(),"★ Lieblingsgericht 000"));assertNotNull(find(root(),"★ Lieblingsgericht 079"));assertEquals(80,tagged(root(),"favorite-result:").size());assertEquals(before,prefs.getString("favoriteMeals",""));
        input(root(),"Lebensmittel suchen …").setText("Lieblingsgericht");assertEquals(80,tagged(root(),"favorite-result:").size());
    }
    @Test public void catalogAiRecipeManualAndDeletedFoodFavoritesRemainSeparateAndBookable()throws Exception {
        JSONArray list=new JSONArray().put(favorite(0).put("name","Meine Tomatenportion").put("foodId","FRZERO001").put("referenceQuantity",150).put("points",0))
          .put(favorite(1).put("name","Meine Tomatenportion").put("foodId","FRZERO001").put("referenceQuantity",250).put("points",0))
          .put(favorite(2).put("name","KI-Bowl").put("foodId","AI_MEAL").put("aiIngredients",new JSONArray().put(new JSONObject().put("food_id","ZP007").put("name","Banane").put("grams",100))))
          .put(favorite(3).put("name","Mein Omelett").put("foodId","R001").put("quality","FitRocket-Rezept"))
          .put(favorite(4).put("name","Alter Favorit").put("foodId","DELETED"))
          .put(favorite(5).put("name","Abendbrot"));save(list);String before=prefs.getString("favoriteMeals","");start();open();assertEquals(6,tagged(root(),"favorite-result:").size());
        for(int i=0;i<list.length();i++){View row=root().findViewWithTag("favorite-result:"+i);assertNotNull(find(row,"★ "+list.getJSONObject(i).getString("name")));row.performClick();idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());assertNotNull(find(d.getWindow().getDecorView(),list.getJSONObject(i).getString("name")));assertEquals(i==0?"150,0":i==1?"250,0":"100,0",input(d.getWindow().getDecorView(),"Menge g").getText().toString());d.getButton(-2).performClick();idle();}
        assertEquals(before,prefs.getString("favoriteMeals",""));
    }
    @Test public void lastFavoriteIsReachableAboveNavigationAndBooksTheSelectedAmountAndDate()throws Exception {
        save(stored(80));start();Field field=MainActivity.class.getDeclaredField("diaryDate");field.setAccessible(true);LocalDate date=LocalDate.now().minusDays(1);field.set(activity,date);open();capture("favorites-galactic-top.png");View last=root().findViewWithTag("favorite-result:79");assertNotNull(last);ScrollView scrolling=scroll(last);assertTrue(scrolling.isVerticalScrollBarEnabled());assertFalse(scrolling.isScrollbarFadingEnabled());scrolling.setSmoothScrollingEnabled(false);scrolling.fullScroll(View.FOCUS_DOWN);idle();capture("favorites-galactic-bottom.png");assertTrue(scrolling.getScrollY()>0);Rect visible=new Rect();assertTrue(last.getLocalVisibleRect(visible));assertEquals(last.getHeight(),visible.height());
        last.performClick();idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();input(d.getWindow().getDecorView(),"Menge g").setText("200");d.getButton(-1).performClick();idle();JSONObject meal=new JSONArray(prefs.getString("meals","[]")).getJSONObject(0);assertTrue(meal.getString("name").startsWith("Lieblingsgericht 079"));assertEquals(5.6,meal.getDouble("points"),0);assertEquals(date.toString(),meal.getString("date"));assertEquals("Snack",meal.getString("group"));assertEquals(80,new JSONArray(prefs.getString("favoriteMeals","[]")).length());
    }
    @Test public void noteAndSingleCharacterSearchSurviveRotationAndClearingShowsAllFavorites()throws Exception {
        save(stored(80));String before=prefs.getString("favoriteMeals","");start();open();EditText query=input(root(),"Lebensmittel suchen …");query.setText("LETZTER");assertEquals(1,tagged(root(),"favorite-result:").size());query.setText("z");assertEquals(1,tagged(root(),"favorite-result:").size());controller.recreate();activity=controller.get();idle();assertEquals("z",input(root(),"Lebensmittel suchen …").getText().toString());assertEquals(1,tagged(root(),"favorite-result:").size());input(root(),"Lebensmittel suchen …").setText("");assertEquals(80,tagged(root(),"favorite-result:").size());assertEquals(before,prefs.getString("favoriteMeals",""));
        input(root(),"Lebensmittel suchen …").setText("unauffindbar");assertEquals(0,tagged(root(),"favorite-result:").size());assertNotNull(find(root(),"Keine Favoriten für diese Suche. Leere das Suchfeld, um alle anzuzeigen."));
    }
    @Test public void managementEditsAndRemovesTheCorrectDuplicateWithoutChangingDiaryData()throws Exception {
        save(new JSONArray().put(favorite(0).put("name","Gleicher Titel")).put(favorite(1).put("name","Gleicher Titel").put("note","Zweite Notiz").put("futureField","keep")));start();invoke("favoritesScreen");assertEquals(2,tagged(root(),"favorite-card:").size());assertTrue(scroll(root().findViewWithTag("favorite-card:0")).isVerticalScrollBarEnabled());
        click(root().findViewWithTag("favorite-card:0"),"Notiz hinzufügen");AlertDialog edit=ShadowAlertDialog.getLatestAlertDialog();input(edit.getWindow().getDecorView(),"Persönliche Notiz eingeben …").setText("Erste Notiz");edit.getButton(-1).performClick();idle();JSONArray items=new JSONArray(prefs.getString("favoriteMeals",""));assertEquals("Erste Notiz",items.getJSONObject(0).getString("note"));assertEquals("Zweite Notiz",items.getJSONObject(1).getString("note"));
        click(root().findViewWithTag("favorite-card:0"),"Aus Favoriten entfernen");ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();idle();items=new JSONArray(prefs.getString("favoriteMeals",""));assertEquals(1,items.length());assertEquals("FAV-1",items.getJSONObject(0).getString("favoriteId"));assertEquals("keep",items.getJSONObject(0).getString("futureField"));assertEquals("[]",prefs.getString("meals",""));
    }
    @Test public void allThreeHundredFavoritesAndAnInvalidLegacyReferenceRemainVisible()throws Exception {
        JSONArray list=stored(300);list.getJSONObject(0).put("name","Altgericht (100000 g)").put("referenceQuantity",100000);save(list);start();open();assertEquals(300,tagged(root(),"favorite-result:").size());assertNotNull(root().findViewWithTag("favorite-result:299"));invoke("favoritesScreen");assertEquals(300,tagged(root(),"favorite-card:").size());click(root().findViewWithTag("favorite-card:0"),"Menge wählen und eintragen");AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();input(d.getWindow().getDecorView(),"Referenzmenge g").setText("100");input(d.getWindow().getDecorView(),"Menge g").setText("200");d.getButton(-1).performClick();idle();assertEquals(5.6,new JSONArray(prefs.getString("meals","[]")).getJSONObject(0).getDouble("points"),0);assertEquals(100,new JSONArray(prefs.getString("favoriteMeals","[]")).getJSONObject(0).getDouble("referenceQuantity"),0);
    }
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void classicManagementKeepsEveryFavoriteAndCanScrollToTheLastOne()throws Exception {
        prefs.edit().putString("appearance","light").commit();save(stored(80));start();invoke("favoritesScreen");assertEquals(80,tagged(root(),"favorite-card:").size());capture("favorites-classic.png");View last=root().findViewWithTag("favorite-card:79");ScrollView scrolling=scroll(last);assertTrue(scrolling.isVerticalScrollBarEnabled());scrolling.setSmoothScrollingEnabled(false);scrolling.fullScroll(View.FOCUS_DOWN);idle();assertTrue(scrolling.getScrollY()>0);controller.recreate();activity=controller.get();idle();assertEquals(80,tagged(root(),"favorite-card:").size());
    }
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void largeFontFavoritesAndManagementActionsStayScrollableAndUsable()throws Exception {
        save(stored(12));start();open();assertEquals(12,tagged(root(),"favorite-result:").size());capture("favorites-large-font.png");View last=root().findViewWithTag("favorite-result:11");View title=find(last,"★ Lieblingsgericht 011");assertTrue(title.requestRectangleOnScreen(new Rect(0,0,title.getWidth(),title.getHeight()),true));idle();Rect visible=new Rect();assertTrue(title.getLocalVisibleRect(visible));assertEquals(title.getHeight(),visible.height());
        invoke("favoritesScreen");capture("favorites-management-large-font.png");View action=find(root().findViewWithTag("favorite-card:11"),"Menge wählen und eintragen");assertNotNull(action);action.requestRectangleOnScreen(new Rect(0,0,action.getWidth(),action.getHeight()),true);idle();assertTrue(action.getLocalVisibleRect(visible));assertEquals(action.getHeight(),visible.height());action.performClick();idle();assertTrue(ShadowAlertDialog.getLatestAlertDialog().isShowing());
    }

}
