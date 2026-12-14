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

/** Real native Galaktik views and their existing data paths, not HTML or image-only mockups. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,qualifiers="w411dp-h891dp-xhdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FitRocketGalacticUiTest {
    private ActivityController<MainActivity> controller;
    private MainActivity activity;
    private SharedPreferences prefs;
    @Before public void setup()throws Exception {
        prefs=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket",Context.MODE_PRIVATE);
        LocalDate day=LocalDate.now();
        JSONArray meals=new JSONArray().put(new JSONObject().put("name","Porridge mit Beeren").put("date",day.toString()).put("group","Frühstück").put("points",6))
            .put(new JSONObject().put("name","Gemüsesalat").put("date",day.toString()).put("group","Mittagessen").put("points",3));
        JSONArray weights=new JSONArray();for(int i=0;i<6;i++)weights.put(new JSONObject().put("date",day.minusDays(35-i*7).toString()).put("kg",78-i*.7));
        JSONObject pet=FitRocketPet.adopt(new JSONObject(),day.minusDays(3),"Momo").put("foodTenths",200).put("fedTenths",240).put("stars",500)
            .put("lastFedOn",day.toString()).put("lastHarvestDate",day.minusDays(1).toString());
        pet=FitRocketPet.equip(pet,"star_crown");
        prefs.edit().clear().putBoolean("updateChecks",false).putBoolean("weekly28MigrationDone",true)
            .putBoolean("immediateActivityCreditMigrationDone",true).putBoolean("galacticDesignV1Applied",true)
            .putString("appearance",FitRocketTheme.GALACTIC).putBoolean("galaxyMotion",false)
            .putInt("budget",23).putInt("weekly",28).putInt("profile_age",35).putInt("profile_height",170)
            .putString("profile_weight","75").putInt("profile_sex",2).putString("profile_name","Momo-Fan")
            .putString("meals",meals.toString()).putString("weights",weights.toString()).putString("activities","[]")
            .putString("waterDays",new JSONObject().put(day.toString(),1500).toString()).putInt("waterGoal",2000)
            .putString("pet",pet.toString()).putString("fasting",FitRocketFasting.start(FitRocketFasting.empty(),System.currentTimeMillis()-13*FitRocketFasting.HOUR).toString())
            .putString("aiProvider",FitRocketAiSecrets.GROQ).commit();
    }
    @After public void cleanup(){if(controller!=null)controller.pause().stop().destroy();}
    private void start(){controller=Robolectric.buildActivity(MainActivity.class).setup();activity=controller.get();idle();}
    private void idle(){Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private View root(){return activity.getWindow().getDecorView();}
    private void invoke(String method)throws Exception {Method m=MainActivity.class.getDeclaredMethod(method);m.setAccessible(true);m.invoke(activity);idle();}
    private void invoke(String method,JSONObject value)throws Exception {Method m=MainActivity.class.getDeclaredMethod(method,JSONObject.class);m.setAccessible(true);m.invoke(activity,value);idle();}
    @SuppressWarnings("unchecked") private List<JSONObject> list(String name)throws Exception {Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return (List<JSONObject>)f.get(activity);}
    private JSONObject item(String list,String id)throws Exception {for(JSONObject f:list(list))if(id.equals(f.optString("id")))return f;throw new AssertionError(id);}
    private View find(View view,String text){
        if(view instanceof TextView){String actual=((TextView)view).getText().toString();if(text.equals(actual)||(text+"  ›").equals(actual))return view;}
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){View v=find(((ViewGroup)view).getChildAt(i),text);if(v!=null)return v;}return null;
    }
    private EditText input(View view,String hint){
        if(view instanceof EditText&&hint.contentEquals(((EditText)view).getHint()))return (EditText)view;
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){EditText found=input(((ViewGroup)view).getChildAt(i),hint);if(found!=null)return found;}return null;
    }
    private boolean clickIn(View view,String text){
        if(view instanceof TextView&&(text.equals(((TextView)view).getText().toString())||(text+"  ›").equals(((TextView)view).getText().toString()))){
            View target=view;while(target!=null){if(target.isClickable()&&target.hasOnClickListeners()){target.performClick();return true;}target=target.getParent() instanceof View?(View)target.getParent():null;}
        }
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)if(clickIn(((ViewGroup)view).getChildAt(i),text))return true;return false;
    }
    private void click(String text){assertTrue("Clickable control missing: "+text,clickIn(root(),text));idle();}
    private Bitmap capture(String name)throws Exception {
        View view=activity.findViewById(android.R.id.content);int width=Math.round(activity.getResources().getConfiguration().screenWidthDp*2f);
        int height=1782;
        // Autosizing text requests another traversal. Settle it, then draw the requested viewport.
        for(int pass=0;pass<2;pass++){idle();view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));view.layout(0,0,width,height);}
        assertControlBounds(view);Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);invalidateTree(view);Canvas canvas=new Canvas(bitmap);int saves=canvas.getSaveCount();Rect clip=canvas.getClipBounds();view.draw(canvas);assertEquals(saves,canvas.getSaveCount());assertEquals(clip,canvas.getClipBounds());
        File directory=new File("build/outputs/pet-previews");assertTrue(directory.isDirectory()||directory.mkdirs());
        try(FileOutputStream out=new FileOutputStream(new File(directory,name))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
        if(name.contains("large-font")){StringBuilder tree=new StringBuilder();layoutTree(view,tree,0);java.nio.file.Files.write(new File(directory,name+"-layout.txt").toPath(),tree.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}return bitmap;
    }
    private void assertControlBounds(View view){
        if(view.getVisibility()==View.GONE)return;
        if(view instanceof FitRocketGalaxy.Row&&view.getHeight()>0){ViewGroup row=(ViewGroup)view;
            for(int i=0;i<row.getChildCount();i++){View control=row.getChildAt(i);if(control.getVisibility()!=View.GONE&&(control instanceof Button||control instanceof EditText)){
                assertTrue("Control top clipped: "+((TextView)control).getText(),control.getTop()>=row.getPaddingTop());
                assertTrue("Control bottom clipped: "+((TextView)control).getText(),control.getBottom()<=row.getHeight()-row.getPaddingBottom());
            }}
        }
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)assertControlBounds(((ViewGroup)view).getChildAt(i));
    }
    private void invalidateTree(View view){view.invalidate();if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)invalidateTree(((ViewGroup)view).getChildAt(i));}
    private void layoutTree(View view,StringBuilder text,int depth){
        int[] location=new int[2];view.getLocationOnScreen(location);for(int i=0;i<depth;i++)text.append(' ');text.append(view.getClass().getSimpleName()).append(" ").append(location[0]).append(",").append(location[1]).append(" ").append(view.getWidth()).append("x").append(view.getHeight()).append(" alpha ").append(view.getAlpha()).append(" visibility ").append(view.getVisibility());if(view instanceof TextView)text.append(" ").append(((TextView)view).getText());text.append("\n");
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)layoutTree(((ViewGroup)view).getChildAt(i),text,depth+1);
    }
    @Test public void allTwelveScreensRenderWithRealDataAndKeepDomainState()throws Exception {
        String oldMeals=prefs.getString("meals","");String oldWeights=prefs.getString("weights","");
        start();ArrayList<Bitmap> screens=new ArrayList<>();String[] labels={"Tagebuch","Suche & Barcode","Lebensmittel","Kochbuch","Rezeptdetails","KI-Assistent","Fortschritt","Bewegung","Intervallfasten","Pet","Profil & Optionen","Daten & Sicherung"};
        screens.add(capture("galactic-01-diary.png"));invoke("searchScreen");screens.add(capture("galactic-02-search.png"));
        invoke("foodDialog",item("foods","FRZERO001"));screens.add(capture("galactic-03-food.png"));invoke("recipeScreen");screens.add(capture("galactic-04-cookbook.png"));
        invoke("recipeDialog",item("recipes","R002"));screens.add(capture("galactic-05-recipe.png"));invoke("aiHub");screens.add(capture("galactic-06-ai.png"));
        invoke("progressPage");screens.add(capture("galactic-07-progress.png"));invoke("activityPage");screens.add(capture("galactic-08-activity.png"));
        invoke("fastingScreen");screens.add(capture("galactic-09-fasting.png"));invoke("petScreen");screens.add(capture("galactic-10-pet.png"));
        invoke("profilePage");screens.add(capture("galactic-11-profile.png"));invoke("galaxyDataPage");screens.add(capture("galactic-12-backup.png"));
        Bitmap board=Bitmap.createBitmap(4*328,3*744,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(board);canvas.drawColor(FitRocketGalaxy.NIGHT);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(FitRocketGalaxy.INK);p.setTextSize(18);
        for(int i=0;i<screens.size();i++){int x=(i%4)*328,y=(i/4)*744;canvas.drawBitmap(screens.get(i),null,new Rect(x+5,y+5,x+323,y+703),null);canvas.drawText((i+1)+". "+labels[i],x+9,y+730,p);}
        try(FileOutputStream out=new FileOutputStream("build/outputs/pet-previews/galactic-overview.png")){board.compress(Bitmap.CompressFormat.PNG,100,out);}
        assertEquals(oldMeals,prefs.getString("meals",""));assertEquals(oldWeights,prefs.getString("weights",""));
        assertTrue(FitRocketTheme.isGalactic(activity));assertEquals(FitRocketTheme.GALACTIC,FitRocketTheme.normalized("galactic"));
    }
    @Test public void appearanceUpgradeIsOneTimeAndDoesNotMutateDiaryOrCredentials()throws Exception {
        prefs.edit().remove("galacticDesignV1Applied").putString("appearance","dark").commit();String meals=prefs.getString("meals","");
        SharedPreferences secret=RuntimeEnvironment.getApplication().getSharedPreferences("fitrocket_ai_private",Context.MODE_PRIVATE);
        secret.edit().putString("gemini_cipher","synthetic-placeholder").putString("gemini_iv","synthetic-iv").commit();start();
        assertTrue(FitRocketTheme.isGalactic(activity));assertEquals("dark",prefs.getString("appearanceBeforeGalactic",""));
        assertEquals(meals,prefs.getString("meals",""));assertEquals("synthetic-placeholder",secret.getString("gemini_cipher",""));
        prefs.edit().putString("appearance","light").commit();FitRocketTheme.installGalactic(activity);assertFalse(FitRocketTheme.isGalactic(activity));
    }
    @Test public void zeroPointFoodCanStillBeBookedAtTenKilograms()throws Exception {
        start();JSONObject food=item("foods","FRZERO001");String before=food.toString();click("Etwas Leckeres eintragen");click("Cocktailtomaten");
        EditText quantity=input(root(),"Menge in g");assertNotNull(quantity);quantity.setText("10000");idle();click("Eintragen");
        JSONArray meals=new JSONArray(prefs.getString("meals","[]"));assertEquals(3,meals.length());JSONObject last=meals.getJSONObject(2);
        assertEquals(0,last.getDouble("points"),0);assertEquals("FRZERO001",last.getString("foodId"));assertEquals(before,food.toString());
    }
    @Test public void recipeBookingStillUsesRealServingMath()throws Exception {
        start();JSONObject recipe=item("recipes","R002");double expected=FitRocketRecipe.pointsPerServingPrecise(recipe,list("foods"))*2;
        invoke("recipeDialog",recipe);EditText quantity=input(root(),"Portionen");assertNotNull(quantity);quantity.setText("2");click("Zum Tagebuch");
        JSONArray meals=new JSONArray(prefs.getString("meals","[]"));assertEquals(3,meals.length());assertEquals(expected,meals.getJSONObject(2).getDouble("points"),.11);
    }
    @Test public void providerAndRolloverControlsRemainFunctional()throws Exception {
        start();invoke("aiHub");click("Gemini");assertEquals(FitRocketAiSecrets.GEMINI,prefs.getString("aiProvider",""));
        click("Groq");assertEquals(FitRocketAiSecrets.GROQ,prefs.getString("aiProvider",""));
        invoke("profilePage");Switch toggle=(Switch)find(root(),"Übrige Tagespunkte übernehmen");assertNotNull(toggle);toggle.setChecked(false);
        assertFalse(prefs.getBoolean(FitRocketPointLedger.ROLLOVER_KEY,true));
    }
    @Test @Config(sdk=28,qualifiers="w360dp-h800dp-xhdpi") public void narrowGalaxyNavigationKeepsAllTabsReachable()throws Exception {
        start();capture("galactic-narrow.png");for(String name:new String[]{"Tagebuch","Suche","Kochbuch","Fortschritt","Pet","Profil"}){assertNotNull(find(root(),name));}
        click("Pet");assertNotNull(find(root(),"Füttern"));click("Spielen");click("Streicheln");
    }
    @Test @Config(sdk=35,qualifiers="w360dp-h800dp-xhdpi",fontScale=2f) public void largeFontGalaxyKeepsAllNavigationNames()throws Exception {
        start();capture("galactic-large-font.png");for(String name:new String[]{"Tagebuch","Suche","Kochbuch","Fortschritt","Pet","Profil"}){
            View label=find(root(),name);assertNotNull(label);assertTrue(label.getHeight()>0);
            ViewGroup content=activity.findViewById(android.R.id.content);Rect bounds=new Rect(0,0,label.getWidth(),label.getHeight());content.offsetDescendantRectToMyCoords(label,bounds);assertTrue(name,bounds.top>=0&&bounds.bottom<=content.getHeight());
        }
        View quickAdd=find(root(),"Etwas Leckeres eintragen");assertNotNull(quickAdd);
        ScrollView scroll=(ScrollView)quickAdd.getParent().getParent();Rect visible=new Rect();assertTrue(quickAdd.getLocalVisibleRect(visible));
        assertEquals(quickAdd.getHeight(),visible.height());assertEquals(0,scroll.getScrollY());
        TextView caption=(TextView)find(root(),"Punkte übrig");assertNotNull(caption);assertEquals(1,caption.getLineCount());assertTrue(caption.getBottom()<=((View)caption.getParent()).getHeight());
    }
    @Test public void foodQuantityAndBookingGroupSurviveRecreation()throws Exception {
        start();invoke("foodDialog",item("foods","FRZERO001"));EditText amount=input(root(),"Menge in g");amount.setText("750");
        controller.recreate();activity=controller.get();idle();assertEquals("750",input(root(),"Menge in g").getText().toString());
        click("Eintragen");JSONArray meals=new JSONArray(prefs.getString("meals","[]"));assertEquals(3,meals.length());assertEquals(0,meals.getJSONObject(2).getDouble("points"),0);
    }
    @Test public void nativeBackupRoundTripPreservesPhotoPetFastingAndAppearanceWithoutCredentials()throws Exception {
        start();JSONObject recipe=new JSONObject(item("recipes","R002").toString()).put("id","OWNGALAXY");
        Bitmap photo=Bitmap.createBitmap(12,12,Bitmap.Config.ARGB_8888);photo.eraseColor(Color.MAGENTA);ByteArrayOutputStream bytes=new ByteArrayOutputStream();photo.compress(Bitmap.CompressFormat.PNG,100,bytes);
        String encoded=android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP);recipe.put("imageData",encoded);
        prefs.edit().putString("savedAiRecipes",new JSONArray().put(recipe).toString()).putString("geminiKey","SYNTHETIC-NOT-A-REAL-KEY").commit();
        FitRocketChallengeStore challenges=new FitRocketChallengeStore(prefs);challenges.start("nosugar",14,LocalDate.now());challenges.check("nosugar",LocalDate.now(),true,LocalDate.now());
        JSONObject reviewedMeal=list("meals").get(0);reviewedMeal.put("ingredientsText","Haferflocken, Zucker, Beeren");
        FitRocketNoSugarGuard.Result review=FitRocketNoSugarGuard.prepare(challenges.read(),reviewedMeal,Collections.emptyList(),Collections.emptyList(),LocalDate.now());assertNotNull(review);
        reviewedMeal.put(FitRocketNoSugarGuard.KEY,review.meal.getJSONObject(FitRocketNoSugarGuard.KEY));
        prefs.edit().putString("challenges",review.state.toString()).putString("meals",new JSONArray(list("meals")).toString()).commit();
        JSONArray favoriteBackup=new JSONArray().put(new JSONObject().put("favoriteId","BACKUP-FAVORITE").put("name","Backup-Favorit").put("foodId","").put("points",2.8).put("referenceQuantity",120).put("quantityUnit","g").put("note","Notiz vollständig erhalten").put("futureField","keep"));
        JSONObject preparationSource=new FitRocketProductLookup.Product("87654321","Bio Vollkorn-Muscheln","","500 g",350.0,.5,3.5,12.0,2.0,"Vollkornmehl, Zucker").toFood();
        JSONObject preparedMeal=new JSONObject().put("name","Vollkornnudeln gekocht").put("foodId","CALC011").put("date",LocalDate.now().toString()).put("points",3).put("quantity",100).put("quantityUnit","g");FitRocketPreparation.record(preparationSource,preparedMeal,true);list("meals").add(preparedMeal);
        favoriteBackup.getJSONObject(0).put("foodId","CALC011").put("points",3);FitRocketPreparation.copy(preparedMeal,favoriteBackup.getJSONObject(0));
        prefs.edit().putString("favoriteMeals",favoriteBackup.toString()).putString("meals",new JSONArray(list("meals")).toString()).commit();
        File output=new File(activity.getCacheDir(),"galactic-test-backup.json");Intent data=new Intent().setData(android.net.Uri.fromFile(output));
        Field export=MainActivity.class.getDeclaredField("EXPORT_REQUEST");export.setAccessible(true);activity.onActivityResult(export.getInt(null),Activity.RESULT_OK,data);
        String json=new String(java.nio.file.Files.readAllBytes(output.toPath()),java.nio.charset.StandardCharsets.UTF_8);JSONObject backup=new JSONObject(json);
        assertEquals(8,backup.getInt("schemaVersion"));String challengeBackup=backup.getJSONObject("challenges").toString();assertTrue(backup.getJSONObject("challenges").getJSONObject("unlocked").length()>0);
        assertEquals("galactic",backup.getString("appearance"));assertFalse(backup.getBoolean("galaxyMotion"));assertFalse(json.contains("SYNTHETIC-NOT-A-REAL-KEY"));
        assertEquals(encoded,backup.getJSONArray("savedAiRecipes").getJSONObject(0).getString("imageData"));
        String meals=prefs.getString("meals",""),pet=prefs.getString("pet",""),fasting=prefs.getString("fasting","");
        prefs.edit().putString("challenges",FitRocketChallenges.empty().toString()).putString("meals","[]").putString("favoriteMeals","[]").putString("pet","{}").putString("fasting",FitRocketFasting.empty().toString()).putBoolean("galaxyMotion",true).commit();
        Field imported=MainActivity.class.getDeclaredField("IMPORT_REQUEST");imported.setAccessible(true);activity.onActivityResult(imported.getInt(null),Activity.RESULT_OK,data);
        AlertDialog confirm=ShadowAlertDialog.getLatestAlertDialog();assertEquals("Importieren",confirm.getButton(-1).getText().toString());confirm.getButton(-1).performClick();idle();
        assertEquals(challengeBackup,prefs.getString("challenges",""));
        assertEquals(favoriteBackup.toString(),prefs.getString("favoriteMeals",""));invoke("favoritesScreen");assertNotNull(root().findViewWithTag("favorite-card:0"));assertNotNull(find(root(),"★ Backup-Favorit"));
        assertEquals(meals,prefs.getString("meals",""));assertEquals(pet,prefs.getString("pet",""));assertEquals(fasting,prefs.getString("fasting",""));assertFalse(prefs.getBoolean("galaxyMotion",true));
        JSONObject restored=new JSONArray(prefs.getString("savedAiRecipes","[]")).getJSONObject(0);assertTrue(restored.has("imageFile"));
        File file=new File(activity.getFilesDir(),"recipe_photos/"+restored.getString("imageFile"));assertTrue("Restored local photo: "+file,file.isFile());assertEquals(12,BitmapFactory.decodeFile(file.getAbsolutePath()).getWidth());
        assertEquals("SYNTHETIC-NOT-A-REAL-KEY",prefs.getString("geminiKey",""));
        invoke("recipeScreen");capture("galactic-restored-user-photo.png");View displayed=root().findViewWithTag("galaxy-recipe-image:OWNGALAXY");assertTrue(displayed instanceof ImageView);
        android.graphics.drawable.Drawable drawable=((ImageView)displayed).getDrawable();assertTrue(drawable instanceof android.graphics.drawable.BitmapDrawable);assertEquals(Color.MAGENTA,((android.graphics.drawable.BitmapDrawable)drawable).getBitmap().getPixel(0,0));
    }
    @Test public void animationBackupPreferenceDefaultsForOldFilesAndRejectsWrongTypes()throws Exception {
        assertTrue(FitRocketBackupCheck.galaxyMotion(new JSONObject()));assertFalse(FitRocketBackupCheck.galaxyMotion(new JSONObject().put("galaxyMotion",false)));
        for(Object bad:new Object[]{"false",0,JSONObject.NULL}){try{FitRocketBackupCheck.galaxyMotion(new JSONObject().put("galaxyMotion",bad));fail();}catch(IllegalArgumentException expected){}}
    }
    @Test public void galacticOutfitsRenderAllStagesAndAnimations()throws Exception {
        FitRocketPetScene scene=new FitRocketPetScene(RuntimeEnvironment.getApplication());
        FitRocketPetMotion.Action[] actions={null,null,FitRocketPetMotion.Action.FEED,FitRocketPetMotion.Action.PLAY,FitRocketPetMotion.Action.PET};long[] time={0,2000,2500,1550,1300};
        for(String gear:new String[]{"dog_ears","rocket_cap","star_crown"}){
            Bitmap sheet=Bitmap.createBitmap(1400,1200,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(sheet);
            for(int row=0;row<5;row++)for(int stage=0;stage<5;stage++){FitRocketPetMotion motion=new FitRocketPetMotion(0);if(actions[row]!=null)motion.act(actions[row],0);canvas.save();canvas.translate(stage*280,row*240);scene.draw(canvas,280,240,stage,0,gear,"ball",motion.frame(time[row]));canvas.restore();}
            File dir=new File("build/outputs/pet-previews");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,"galactic-outfit-"+gear+".png"))){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,out));}
            assertNotEquals(sheet.getPixel(10,10),sheet.getPixel(130,120));
        }
    }

    @Test public void movementSelectionKeepsDurationAndCanonicalConfirmation()throws Exception {
        start();invoke("activityPage");click("Radfahren");input(root(),"Dauer in Minuten").setText("45");click("Aktivität eintragen");
        AlertDialog form=ShadowAlertDialog.getLatestAlertDialog();assertEquals("45",input(form.getWindow().getDecorView(),"Minuten").getText().toString());
        form.getButton(-1).performClick();idle();AlertDialog confirm=ShadowAlertDialog.getLatestAlertDialog();assertEquals("Speichern",confirm.getButton(-1).getText().toString());
        confirm.getButton(-1).performClick();idle();JSONObject workout=new JSONArray(prefs.getString("activities","[]")).getJSONObject(0);
        assertEquals("Radfahren",workout.getString("name"));assertEquals(45,workout.getInt("minutes"));assertEquals(0,workout.getInt("workoutSteps"));assertTrue(workout.has("points"));
    }
    @Test public void waterDropTargetsRespectAllSupportedGoalsAndQuarterLitres(){
        android.content.Context context=RuntimeEnvironment.getApplication();
        for(int goal=250;goal<=6000;goal+=250){final int[] selected={-1};FitRocketGalaxy.WaterDrops drops=new FitRocketGalaxy.WaterDrops(context,0,goal,value->selected[0]=value);
            for(int i=0;i<drops.getChildCount();i++){drops.getChildAt(i).performClick();assertTrue(selected[0]>0);assertEquals(0,selected[0]%250);}assertEquals(goal,selected[0]);
        }
    }
    @Test @Config(sdk=26,qualifiers="w360dp-h800dp-xhdpi") public void minimumAndroidVersionLoadsFontsAndCoreRoutes()throws Exception {
        start();assertTrue(FitRocketTheme.isGalactic(activity));assertFalse(HealthSync.supported(activity));final boolean[] rejected={false};
        HealthSync.readWeek(activity,LocalDate.now(),new HealthSync.Callback(){public void onSuccess(HealthSync.Result result){fail("Health Connect must not run on API 26");}public void onFailure(String reason){rejected[0]=true;}});assertTrue(rejected[0]);click("Suche");click("Kochbuch");click("Fortschritt");click("Pet");click("Profil");click("Tagebuch");assertNotNull(root().findViewWithTag("galaxy-balance"));
    }

    @Test public void fastingRingUsesTheIndividuallyEditedGoalDuration()throws Exception {
        start();JSONObject state=new JSONObject(prefs.getString("fasting",""));JSONObject active=state.getJSONObject("active");active.put("goal",active.getLong("start")+17*FitRocketFasting.HOUR);prefs.edit().putString("fasting",state.toString()).commit();
        invoke("fastingScreen");assertNotNull(find(root(),"von 17:00 h"));assertNotNull(find(root(),"Fasten beenden"));
    }

    private void tagged(View view,String prefix,List<View> into){if(view.getTag() instanceof String&&((String)view.getTag()).startsWith(prefix))into.add(view);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)tagged(((ViewGroup)view).getChildAt(i),prefix,into);}
    @Test public void zeroPointsShowsTheEntireCatalogAndKeepsOnlyTheSmallScanner()throws Exception {
        start();invoke("searchScreen");assertNull(find(root(),"Barcode scannen"));assertNotNull(find(root(),"Nummer eingeben"));
        List<View> scanners=new ArrayList<>();collectDescription(root(),"Barcode scannen",scanners);assertEquals(1,scanners.size());assertTrue(scanners.get(0) instanceof Button);
        click("ZeroPoints");List<View> rows=new ArrayList<>();tagged(root(),"food-result:",rows);
        Set<String> names=new HashSet<>();List<String> ids=new ArrayList<>();
        for(JSONObject food:list("foods")){JSONObject f=FitRocketZeroPoints.apply(food);if("basic".equals(f.optString("status"))&&names.add(FitRocketAiRules.normalize(f.optString("name"))))ids.add(f.optString("id"));}
        assertTrue(ids.size()>70);assertEquals(ids.size(),rows.size());
        for(String id:ids)assertNotNull(id,root().findViewWithTag("food-result:"+id));
        View results=root().findViewWithTag("galaxy-food-results");ScrollView scroll=(ScrollView)results.getParent().getParent();assertTrue(scroll.isVerticalScrollBarEnabled());assertFalse(scroll.isScrollbarFadingEnabled());
        capture("galactic-zero-points.png");scroll.fullScroll(View.FOCUS_DOWN);idle();assertTrue(scroll.getScrollY()>0);
        JSONObject last=item("foods",ids.get(ids.size()-1));root().findViewWithTag("food-result:"+last.getString("id")).performClick();idle();assertNotNull(find(root(),last.getString("name")));
        controller.recreate();activity=controller.get();idle();invoke("searchScreen");rows.clear();tagged(root(),"food-result:",rows);assertEquals(ids.size(),rows.size());
        input(root(),"Lebensmittel suchen …").setText("Tomaten");rows.clear();tagged(root(),"food-result:",rows);assertTrue(rows.size()>0);assertTrue(rows.size()<ids.size());
        int filtered=rows.size();controller.recreate();activity=controller.get();idle();assertEquals("Tomaten",input(root(),"Lebensmittel suchen …").getText().toString());rows.clear();tagged(root(),"food-result:",rows);assertEquals(filtered,rows.size());
        click("Alle");assertFalse(((ScrollView)root().findViewWithTag("galaxy-food-results").getParent().getParent()).isVerticalScrollBarEnabled());
    }
    private void collectDescription(View view,String text,List<View> matches){if(text.contentEquals(view.getContentDescription()==null?"":view.getContentDescription()))matches.add(view);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)collectDescription(((ViewGroup)view).getChildAt(i),text,matches);}
    @Test public void weeklyBubbleUsesTheRealWalletAndDoesNotMutatePetOrFood()throws Exception {
        prefs.edit().putBoolean(FitRocketPointLedger.ROLLOVER_KEY,false).putInt("weekly",37).putInt("activityShare",100).commit();start();
        Method wallet=MainActivity.class.getDeclaredMethod("availableWeek");wallet.setAccessible(true);String amount=String.format(Locale.GERMAN,"%.1f P",(double)wallet.invoke(activity));
        FitRocketWeekBubble bubble=root().findViewWithTag("galaxy-week-bubble");assertNotNull(find(bubble,amount));assertFalse(bubble.isFloating());
        String food=prefs.getString("meals",""),pet=prefs.getString("pet","");capture("galactic-week-bubble.png");
        View hero=root().findViewWithTag("galaxy-diary-hero"),orbit=root().findViewWithTag("galaxy-balance");assertEquals(hero,bubble.getParent());assertTrue(bubble.getBottom()+8<orbit.getTop());
        bubble.performClick();idle();assertNotNull(find(root(),"Dein Aktivitätskonto"));assertFalse(bubble.isFloating());assertEquals(food,prefs.getString("meals",""));assertEquals(pet,prefs.getString("pet",""));
        prefs.edit().putInt("weekly",12).commit();controller.pause().stop().destroy();start();bubble=root().findViewWithTag("galaxy-week-bubble");assertNotNull(find(bubble,String.format(Locale.GERMAN,"%.1f P",(double)wallet.invoke(activity))));
    }
    @Test @Config(qualifiers="w360dp-h800dp-xhdpi") public void weeklyBubbleFitsLargeTextAndStopsWhenLeavingTheDiary()throws Exception {
        android.content.res.Configuration config=new android.content.res.Configuration(RuntimeEnvironment.getApplication().getResources().getConfiguration());config.fontScale=2;
        RuntimeEnvironment.getApplication().getResources().updateConfiguration(config,RuntimeEnvironment.getApplication().getResources().getDisplayMetrics());
        prefs.edit().putBoolean("galaxyMotion",true).commit();start();capture("galactic-week-bubble-large-font.png");
        FitRocketWeekBubble bubble=root().findViewWithTag("galaxy-week-bubble");View hero=root().findViewWithTag("galaxy-diary-hero");assertTrue(bubble.getRight()<=hero.getWidth());
        TextView caption=(TextView)find(bubble,"Wochenpunkte");assertEquals(1,caption.getLineCount());assertEquals(0,caption.getLayout().getEllipsisCount(0));
        assertTrue(bubble.getBottom()+8<root().findViewWithTag("galaxy-balance").getTop());
        controller.pause();assertFalse(bubble.isFloating());assertEquals(0,bubble.getTranslationY(),0);controller.resume();
        if(android.animation.ValueAnimator.areAnimatorsEnabled())assertTrue(bubble.isFloating());
        click("Suche");assertFalse(bubble.isFloating());
    }
    @Test public void recipeCardsKeepIdenticalHeightWithLongNamesAndAnUnreadablePhoto()throws Exception {
        start();JSONObject first=new JSONObject(item("recipes","R002").toString()).put("id","OWNLONG").put("name","Eine sehr lange Hähnchen-Gemüse-Pfanne mit vielen frischen Zutaten").put("imageData","not-an-image");
        prefs.edit().putString("savedAiRecipes",new JSONArray().put(first).toString()).commit();invoke("loadRecipes");invoke("recipeScreen");capture("galactic-refined-recipes.png");
        List<View> cards=new ArrayList<>();tagged(root(),"galaxy-recipe-card:",cards);assertTrue(cards.size()>5);int height=cards.get(0).getHeight();for(View card:cards)assertEquals(String.valueOf(card.getTag()),height,card.getHeight());
        List<View> pictures=new ArrayList<>();tagged(root(),"galaxy-recipe-image:",pictures);assertEquals(cards.size(),pictures.size());assertEquals("Rezeptbild: Eine sehr lange Hähnchen-Gemüse-Pfanne mit vielen frischen Zutaten",pictures.get(0).getContentDescription());assertEquals("not-an-image",new JSONArray(prefs.getString("savedAiRecipes","[]")).getJSONObject(0).getString("imageData"));
    }
    @Test public void adjacentControlsHaveGapsAndDoNotClipTheirText()throws Exception {
        start();invoke("recipeScreen");capture("galactic-refined-controls.png");View create=find(root(),"Eigenes Rezept erstellen"),favorites=find(root(),"Favoriten"),options=find(root(),"Kochbuch-Optionen");
        int[] first=new int[2],second=new int[2];create.getLocationOnScreen(first);favorites.getLocationOnScreen(second);assertTrue(second[1]>=first[1]+create.getHeight()+16);assertTrue(options.getLeft()>=favorites.getRight()+8);assertTrue(favorites.getHeight()>=104);assertEquals(favorites.getHeight(),options.getHeight());
        invoke("petScreen");capture("galactic-refined-pet.png");View feed=find(root(),"Füttern"),play=find(root(),"Spielen"),stroke=find(root(),"Streicheln");assertTrue(play.getLeft()>feed.getRight());assertTrue(stroke.getLeft()>play.getRight());assertEquals(feed.getHeight(),stroke.getHeight());
    }

    @Test public void allFourWalkingFramesKeepEveryOutfitAttachedInBothDirections()throws Exception {
        FitRocketPetScene scene=new FitRocketPetScene(RuntimeEnvironment.getApplication());File directory=new File("build/outputs/pet-previews");assertTrue(directory.isDirectory()||directory.mkdirs());
        for(String gear:new String[]{"dog_ears","rocket_cap","star_crown"}){
            Bitmap sheet=Bitmap.createBitmap(1400,1760,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(sheet);
            for(int direction=0;direction<2;direction++)for(int frame=0;frame<4;frame++)for(int stage=0;stage<5;stage++){
                FitRocketPetMotion.Frame pose=new FitRocketPetMotion.Frame(FitRocketPetMotion.Action.ROAM,FitRocketPetMotion.Pose.WALK,frame,direction==0?1:-1,.5f,0,0,.84f,0,0,0,0);
                canvas.save();canvas.translate(stage*280,(direction*4+frame)*220);scene.draw(canvas,280,220,stage,0,gear,"ball",pose);canvas.restore();
            }
            try(FileOutputStream out=new FileOutputStream(new File(directory,"galactic-refined-walk-"+gear+".png"))){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,out));}
        }
    }

    @Test public void dedicatedOutfitsRenderAllSeventyFiveGrowthMoodAndActionFrames()throws Exception {
        FitRocketPetScene scene=new FitRocketPetScene(RuntimeEnvironment.getApplication());File directory=new File("build/outputs/pet-previews");assertTrue(directory.isDirectory()||directory.mkdirs());
        for(String gear:new String[]{"dog_ears","rocket_cap","star_crown"}){
            Bitmap sheet=Bitmap.createBitmap(1400,3300,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(sheet);
            for(int row=0;row<15;row++)for(int stage=0;stage<5;stage++){
                FitRocketPetMotion.Pose pose=row<5?FitRocketPetMotion.Pose.IDLE:row<9?FitRocketPetMotion.Pose.WALK:row<11?FitRocketPetMotion.Pose.EAT:row<13?FitRocketPetMotion.Pose.POUNCE:FitRocketPetMotion.Pose.PETTED;
                int sprite=row<5?0:row<9?row-5:(row-9)%2;
                FitRocketPetMotion.Action action=row<9?FitRocketPetMotion.Action.ROAM:row<11?FitRocketPetMotion.Action.FEED:row<13?FitRocketPetMotion.Action.PLAY:FitRocketPetMotion.Action.PET;
                FitRocketPetMotion.Frame frame=new FitRocketPetMotion.Frame(action,pose,sprite,1,.6f,0,0,.84f,0,0,.5f,0);
                canvas.save();canvas.translate(stage*280,row*220);scene.draw(canvas,280,220,stage,row<5?row:0,gear,"ball",frame);canvas.restore();
            }
            try(FileOutputStream out=new FileOutputStream(new File(directory,"galactic-dressed-all-frames-"+gear+".png"))){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,out));}sheet.recycle();
        }
    }

}
