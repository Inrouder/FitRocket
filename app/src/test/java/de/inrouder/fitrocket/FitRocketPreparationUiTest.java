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
public class FitRocketPreparationUiTest {
    private ActivityController<MainActivity> controller;private MainActivity activity;private SharedPreferences prefs;private JSONObject source;
    @Before public void setup()throws Exception {prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);source=new FitRocketProductLookup.Product("12345678","EDEKA Bio Vollkorn-Muscheln","","500 g",350.0,.5,3.5,12.0,2.0,"Vollkornhartweizengrieß").toFood();prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true).putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true).putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false).putString("meals","[]").putString("activities","[]").putString("favoriteMeals","[]").putString("pet","{}").putString("scannedProducts",new JSONArray().put(source).toString()).commit();}
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private View root(){return activity.getWindow().getDecorView();}
    private Object invoke(String name,Class<?>[] types,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(name,types);m.setAccessible(true);Object out=m.invoke(activity,args);idle();return out;}
    private void invoke(String name)throws Exception{invoke(name,new Class<?>[]{});}
    private void open()throws Exception{invoke("foodDialog",new Class<?>[]{JSONObject.class},source);}
    private View form(){AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();return !FitRocketTheme.isGalactic(activity)&&d!=null&&d.isShowing()?d.getWindow().getDecorView():root();}
    private View find(View v,String text){if(v instanceof TextView&&(text.equals(((TextView)v).getText().toString())||(text+"  ›").equals(((TextView)v).getText().toString())))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=find(((ViewGroup)v).getChildAt(i),text);if(found!=null)return found;}return null;}
    private void click(View within,String text){View v=find(within,text);assertNotNull(text,v);while(!v.hasOnClickListeners()&&v.getParent() instanceof View)v=(View)v.getParent();v.performClick();idle();}
    private EditText amount(View v){if(v instanceof EditText)return (EditText)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){EditText found=amount(((ViewGroup)v).getChildAt(i));if(found!=null)return found;}return null;}
    private List<Spinner> ordinarySpinners(View v){List<Spinner> out=new ArrayList<>();if(v instanceof Spinner&&!FitRocketPreparationUi.isSelector(v))out.add((Spinner)v);if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)out.addAll(ordinarySpinners(((ViewGroup)v).getChildAt(i)));return out;}
    private void basis(int n){Spinner s=form().findViewWithTag("food-preparation-basis");assertNotNull(s);s.setSelection(n);idle();}
    private void grams(String n){ordinarySpinners(form()).get(0).setSelection(1);idle();amount(form()).setText(n);idle();}
    private void book(){if(FitRocketTheme.isGalactic(activity))click(root(),"Eintragen");else {ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();idle();}}
    private JSONObject last()throws Exception {JSONArray a=new JSONArray(prefs.getString("meals","[]"));return a.getJSONObject(a.length()-1);}
    @SuppressWarnings("unchecked") private JSONObject food(String id)throws Exception{Field field=MainActivity.class.getDeclaredField("foods");field.setAccessible(true);for(JSONObject f:(List<JSONObject>)field.get(activity))if(id.equals(f.optString("id")))return f;throw new AssertionError(id);}
    private void invalidate(View v){v.setLayerType(View.LAYER_TYPE_SOFTWARE,null);v.invalidate();if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)invalidate(((ViewGroup)v).getChildAt(i));}
    private void capture(String name,View v)throws Exception{int width=activity.getResources().getConfiguration().screenWidthDp*2,height=1782;for(int i=0;i<2;i++){idle();v.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));v.layout(0,0,width,height);}invalidate(v);Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){b.compress(Bitmap.CompressFormat.PNG,100,out);}}
    @Test public void barcodeNeedsAnExplicitWeighingChoiceBeforeItCanBeBooked()throws Exception {start();open();assertNotNull(find(root(),"Bitte Wiegezustand und passende Referenz auswählen."));book();assertEquals("[]",prefs.getString("meals",""));assertNotNull(root().findViewWithTag("food-preparation-basis"));}
    @Test public void cookedWeighedPortionUsesTheActualCookedCatalogMacrosAndKeepsPackagedData()throws Exception {
        start();Field date=MainActivity.class.getDeclaredField("diaryDate");date.setAccessible(true);LocalDate yesterday=LocalDate.now().minusDays(1);date.set(activity,yesterday);String before=prefs.getString("scannedProducts","");String catalog=food("CALC011").toString();open();basis(2);grams("150");ordinarySpinners(form()).get(1).setSelection(1);idle();capture("preparation-cooked.png",activity.findViewById(android.R.id.content));book();JSONObject meal=last();assertEquals("CALC011",meal.getString("foodId"));assertEquals("Vollkornnudeln gekocht",meal.getString("baseName"));assertEquals(4.4,meal.getDouble("points"),0);assertEquals(150,meal.getDouble("quantity"),0);assertEquals("cooked_catalog",meal.getString("preparationBasis"));assertEquals("SCAN12345678",meal.getString("preparationSourceId"));assertEquals(yesterday.toString(),meal.getString("date"));assertEquals("Mittagessen",meal.getString("group"));assertEquals(before,prefs.getString("scannedProducts",""));assertEquals(catalog,food("CALC011").toString());
    }
    @Test public void packageChoiceStillUsesBrandNutritionAndSwitchingDoesNotConvertWeight()throws Exception {start();open();basis(2);grams("150");assertNotNull(find(root(),"4,4 P für 150 g"));basis(1);assertEquals("150",amount(form()).getText().toString());assertNotNull(find(root(),"13,1 P für 150 g"));capture("preparation-package.png",activity.findViewById(android.R.id.content));book();assertEquals("SCAN12345678",last().getString("foodId"));assertEquals(13.1,last().getDouble("points"),0);assertEquals("package",last().getString("preparationBasis"));}
    @Test public void ambiguousPastaUsesTheReferenceChosenByTheUser()throws Exception {source.put("name","Bio Spaghetti");start();open();basis(2);Spinner reference=root().findViewWithTag("food-preparation-reference");assertEquals(3,reference.getCount());book();assertEquals("[]",prefs.getString("meals",""));reference.setSelection(2);idle();book();assertEquals("CALC011",last().getString("foodId"));assertEquals(3,last().getDouble("points"),0);}
    @Test public void rotationRestoresBasisReferenceAmountAndGroupWithoutShiftingExistingFields()throws Exception {start();open();basis(2);grams("175");ordinarySpinners(form()).get(1).setSelection(2);idle();controller.recreate();activity=controller.get();idle();assertEquals(2,((Spinner)root().findViewWithTag("food-preparation-basis")).getSelectedItemPosition());assertEquals("175",amount(form()).getText().toString());assertEquals(1,ordinarySpinners(form()).get(0).getSelectedItemPosition());assertEquals(2,ordinarySpinners(form()).get(1).getSelectedItemPosition());book();assertEquals(5.2,last().getDouble("points"),0);assertEquals("Abendessen",last().getString("group"));}
    @Test public void olderSavedFormsKeepTheirQuantityAndRequireTheNewChoice()throws Exception {start();open();grams("148");ordinarySpinners(form()).get(1).setSelection(2);idle();Bundle saved=new Bundle();controller.saveInstanceState(saved);saved.remove("fitrocket-food-preparation-basis");saved.remove("fitrocket-food-preparation-reference");controller.pause().stop().destroy();controller=Robolectric.buildActivity(MainActivity.class).setup(saved);activity=controller.get();idle();assertEquals("148",amount(form()).getText().toString());assertEquals(2,ordinarySpinners(form()).get(1).getSelectedItemPosition());book();assertEquals("[]",prefs.getString("meals",""));basis(2);book();assertEquals("CALC011",last().getString("foodId"));assertEquals(148,last().getDouble("quantity"),0);}
    @Test public void originalSugarIngredientsSurviveCookedBookingAndFavoriteReuse()throws Exception {
        source.put("ingredientsText","Vollkornmehl, Zucker");prefs.edit().putString("challenges",FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,LocalDate.now()).toString()).commit();start();open();basis(2);book();AlertDialog warning=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(find(warning.getWindow().getDecorView(),"Nee, stimmt gar nicht"));click(warning.getWindow().getDecorView(),"Nee, stimmt gar nicht");JSONObject original=last();invoke("actuallySaveFavorite",new Class<?>[]{JSONObject.class,double.class,String.class,String.class},original,100.0,"g","Gekocht");JSONObject favorite=new JSONArray(prefs.getString("favoriteMeals","[]")).getJSONObject(0);assertEquals("cooked_catalog",favorite.getString("preparationBasis"));assertEquals("Vollkornmehl, Zucker",favorite.getString("ingredientsText"));invoke("favoritesScreen");click(root().findViewWithTag("favorite-card:0"),"Menge wählen und eintragen");AlertDialog quantity=ShadowAlertDialog.getLatestAlertDialog();quantity.getButton(-1).performClick();idle();warning=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(find(warning.getWindow().getDecorView(),"Nee, stimmt gar nicht"));assertEquals(3,last().getDouble("points"),0);assertEquals("CALC011",last().getString("foodId"));
    }
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void classicFormIsScrollableAndBooksTheSelectedCookedReference()throws Exception {prefs.edit().putString("appearance","light").commit();start();open();basis(2);grams("100");assertNotNull(form().findViewWithTag("food-preparation-basis"));capture("preparation-classic.png",form());book();assertEquals("CALC011",last().getString("foodId"));assertEquals(3,last().getDouble("points"),0);}
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void largeFontSelectorsAndBookingRemainReachable()throws Exception {start();open();basis(2);capture("preparation-large-font.png",activity.findViewById(android.R.id.content));View selector=root().findViewWithTag("food-preparation-basis");selector.requestRectangleOnScreen(new Rect(0,0,selector.getWidth(),selector.getHeight()),true);idle();capture("preparation-large-font-choice.png",activity.findViewById(android.R.id.content));assertTrue(selector.getHeight()>=FitRocketGalaxy.dp(activity,52));View book=find(root(),"Eintragen");assertNotNull(book);book.requestRectangleOnScreen(new Rect(0,0,book.getWidth(),book.getHeight()),true);idle();Rect visible=new Rect();assertTrue(book.getLocalVisibleRect(visible));assertEquals(book.getHeight(),visible.height());book();assertEquals(3,last().getDouble("points"),0);}
}
