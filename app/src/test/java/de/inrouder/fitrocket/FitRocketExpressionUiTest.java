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
public class FitRocketExpressionUiTest {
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

    private View byHint(View v,String hint){if(v instanceof EditText&&hint.equals(String.valueOf(((EditText)v).getHint())))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=byHint(((ViewGroup)v).getChildAt(i),hint);if(found!=null)return found;}return null;}
    private View described(View v,String description){if(description.equals(String.valueOf(v.getContentDescription())))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=described(((ViewGroup)v).getChildAt(i),description);if(found!=null)return found;}return null;}
    private void openCatalog(String id)throws Exception{invoke("foodDialog",new Class<?>[]{JSONObject.class},food(id));}
    @Test public void cookedCatalogQuantityExpressionBooksFiftyNumericGrams()throws Exception {start();openCatalog("CALC011");grams("200 : 4");assertNotNull(find(root(),"1,5 P für 50 g"));book();assertEquals(50,last().getDouble("quantity"),0);assertEquals(1.5,last().getDouble("points"),0);assertTrue(last().get("quantity") instanceof Number);}
    @Test public void scannedCookedChoiceAlsoAcceptsArithmetic()throws Exception {start();open();basis(2);grams("(300 - 100) : 4");book();assertEquals(50,last().getDouble("quantity"),0);assertEquals("CALC011",last().getString("foodId"));assertEquals("cooked_catalog",last().getString("preparationBasis"));}
    @Test public void invalidExpressionsNeverCreateMealsOrBypassQuantityLimits()throws Exception {start();openCatalog("CALC011");for(String value:new String[]{"200 : 0","200 :","10001","-50","1e308*10"}){grams(value);book();assertEquals(value,"[]",prefs.getString("meals",""));}grams("200:4");book();assertEquals(50,last().getDouble("quantity"),0);}
    @Test public void expressionSurvivesRotationAndStepperCalculatesFromIt()throws Exception {start();openCatalog("CALC011");grams("200 : 4");controller.recreate();activity=controller.get();idle();assertEquals("200 : 4",amount(form()).getText().toString());described(root(),"Menge erhöhen").performClick();idle();assertEquals("51",amount(form()).getText().toString());described(root(),"Menge verringern").performClick();idle();book();assertEquals(50,last().getDouble("quantity"),0);}
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void classicKeyboardAndPasteKeepTheWholeExpression()throws Exception {prefs.edit().putString("appearance","light").commit();start();openCatalog("CALC011");EditText input=amount(form());assertEquals(android.text.InputType.TYPE_CLASS_TEXT,input.getInputType()&android.text.InputType.TYPE_MASK_CLASS);assertFalse(input.getKeyListener() instanceof android.text.method.DigitsKeyListener);ordinarySpinners(form()).get(0).setSelection(1);idle();input.getText().replace(0,input.length(),"200 : 4");idle();assertEquals("200 : 4",input.getText().toString());book();assertEquals(50,last().getDouble("quantity"),0);}
    @Test public void zeroPointsStayZeroForCalculatedTenKilograms()throws Exception {start();openCatalog("ZP214");grams("100 * 100");book();assertEquals(0,last().getDouble("points"),0);}
    @Test public void favoritePortionUsesTheCalculatedQuantity()throws Exception {start();openCatalog("CALC011");grams("100");book();invoke("actuallySaveFavorite",new Class<?>[]{JSONObject.class,double.class,String.class,String.class},last(),100.0,"g","Nudeln");JSONObject favorite=new JSONArray(prefs.getString("favoriteMeals","[]")).getJSONObject(0);invoke("bookFavoriteDialog",new Class<?>[]{JSONObject.class},favorite);AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();amount(dialog.getWindow().getDecorView()).setText("200:4");idle();dialog.getButton(-1).performClick();idle();assertEquals(50,last().getDouble("quantity"),0);assertEquals(1.5,last().getDouble("points"),0);}
    @Test public void wholeProfileFieldsCalculateAndRejectFractionalResults()throws Exception {start();invoke("profileDialog");AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();View form=dialog.getWindow().getDecorView();((EditText)byHint(form,"Alter")).setText("70:3");((EditText)byHint(form,"Körpergröße (cm)")).setText("340:2");((EditText)byHint(form,"Körpergewicht (kg)")).setText("300:4");dialog.getButton(-1).performClick();idle();assertFalse(prefs.contains("profile_age"));assertTrue(dialog.isShowing());((EditText)byHint(form,"Alter")).setText("70:2");dialog.getButton(-1).performClick();idle();assertEquals(35,prefs.getInt("profile_age",0));assertEquals(170,prefs.getInt("profile_height",0));assertEquals("75.0",prefs.getString("profile_weight",""));}
    @Test public void barcodeEntryKeepsItsNumericKeyboard()throws Exception {start();invoke("barcodeManualDialog");AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();EditText input=amount(dialog.getWindow().getDecorView());assertEquals(android.text.InputType.TYPE_CLASS_NUMBER,input.getInputType()&android.text.InputType.TYPE_MASK_CLASS);assertNull(input.getTooltipText());}
    @Test public void quickMealSupportsCalculatedPointsAndFractionalPortions()throws Exception {start();invoke("quickMealDialog");AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();View form=d.getWindow().getDecorView();((EditText)byHint(form,"z. B. Lasagne vom Restaurant")).setText("Testessen");((EditText)byHint(form,"z. B. 5,5")).setText("10:4");((EditText)byHint(form,"Anzahl Portionen")).setText("1:2");idle();d.getButton(-1).performClick();idle();assertEquals(.5,last().getDouble("portions"),0);assertEquals(2.5,last().getDouble("pointsPerPortion"),0);assertEquals(1.3,last().getDouble("points"),0);}
    @Test public void petFoodCalculationKeepsExactTenthsAndRealPointsUnchanged()throws Exception {JSONObject pet=FitRocketPet.adopt(new JSONObject(),LocalDate.now().minusDays(2),"Novi").put("foodTenths",100).put("lastHarvestDate",LocalDate.now().minusDays(1).toString());prefs.edit().putString("pet",pet.toString()).commit();start();String meals=prefs.getString("meals","");invoke("petScreen");click(root(),"Füttern");AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();amount(d.getWindow().getDecorView()).setText("1,2 : 4");d.getButton(-1).performClick();idle();JSONObject fed=new JSONObject(prefs.getString("pet",""));assertEquals(97,fed.getInt("foodTenths"));assertEquals(3,fed.getInt("fedTenths"));assertEquals(meals,prefs.getString("meals",""));}
}
