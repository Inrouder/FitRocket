package de.inrouder.fitrocket;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
  private static final int EXPORT_REQUEST=81,IMPORT_REQUEST=82,HEALTH_PERMISSION_REQUEST=83;
  private final ArrayList<JSONObject> foods=new ArrayList<>(), recipes=new ArrayList<>(), meals=new ArrayList<>(), weights=new ArrayList<>(), activities=new ArrayList<>();
  private android.content.SharedPreferences prefs;
  private LinearLayout page, entries;
  private GlassView glass;
  private FitRocketFastingUi fastingUi;
  private FitRocketPetUi petUi;
  private FitRocketPetView galaxyDiaryPet;
  private FitRocketWeekBubble galaxyWeekBubble;
  private int challengeArchiveFilter;
  private JSONObject pendingNoSugarMeal;
  private AlertDialog noSugarDialog;
  private Runnable galaxyBack;
  private JSONObject galaxyDetail;
  private LinearLayout galaxyDetailForm;
  private String galaxyDetailKind="";
  private boolean galaxyAiAdvanced,galaxyActivityAdvanced;
  private String galaxyAiDraft="",galaxyAiMode="recipe";
  private android.window.OnBackInvokedCallback fastingBackCallback;
  private TextView summary;
  private int budget=23, weekly=FitRocketWeeklyWallet.DEFAULT_WEEKLY_POINTS;
  private boolean healthBusy=false;
  private String currentScreen=FitRocketNavigation.START_SCREEN;
  private String lastRenderedDate=null;
  private LocalDate diaryDate=LocalDate.now();
  private String bookingDate=null,bookingGroup=null,bookingReturn=null;
  private String recipeFilter="Alle",lastFoodQuery="";
  private int galaxyFoodFilter=1;
  private final int NAVY=Color.rgb(37,46,76), BLUE=Color.rgb(112,117,225), LIGHT=Color.rgb(255,247,242), PEACH=Color.rgb(255,220,204), MINT=Color.rgb(212,242,216), LAV=Color.rgb(240,231,255);
  private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
  private int galaxyControl(int size){return dp(size*(galactic()?Math.max(1,getResources().getConfiguration().fontScale*.85f):1));}
  private boolean dark(){return FitRocketTheme.isDark(this);}
  private boolean galactic(){return FitRocketTheme.isGalactic(this);}
  private int ink(){return FitRocketTheme.text(this);}
  private int muted(){return FitRocketTheme.secondary(this);}
  private int surface(){return FitRocketTheme.surface(this);}
  private int tint(int color){return FitRocketTheme.map(this,color);}
  private GradientDrawable shape(int color,int radius){
    if(galactic())return FitRocketGalaxy.fill(this,new int[]{tint(color),tint(color)},radius,FitRocketGalaxy.LINE);
    GradientDrawable d=new GradientDrawable();
    d.setColor(tint(color));d.setCornerRadius(dp(radius));return d;
  }
  private GradientDrawable gradient(int a,int b,int radius){
    if(galactic())return FitRocketGalaxy.fill(this,new int[]{Color.rgb(42,51,89),Color.rgb(54,34,91)},radius,FitRocketGalaxy.LINE);
    GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
        new int[]{tint(a),tint(b)});
    d.setCornerRadius(dp(radius));return d;
  }
  private LinearLayout card(int color){
    LinearLayout l=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(galactic()?16:14),dp(galactic()?16:13),dp(galactic()?16:14),dp(galactic()?16:13));
    l.setBackground(galactic()?FitRocketGalaxy.surface(this,20):shape(color,24));if(galactic())FitRocketGalaxy.depth(l,true);else l.setElevation(dp(6));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
    lp.setMargins(0,0,0,dp(11));l.setLayoutParams(lp);return l;
  }
  private void heading(String title){
    TextView t=label(title,18);t.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    t.setPadding(dp(2),dp(13),dp(2),dp(8));page.addView(t);
  }
  private TextView chip(String s,int color){
    TextView t=label(s,12);t.setBackground(shape(color,18));
    t.setPadding(dp(10),dp(7),dp(10),dp(7));return t;
  }
  private void action(LinearLayout parent,String name,Runnable fn){
    TextView item=label((galactic()?FitRocketGalaxy.plain(name):name)+"  ›",14);
    item.setMinHeight(galaxyControl(43));item.setGravity(Gravity.CENTER_VERTICAL);
    item.setPadding(dp(12),dp(12),dp(9),dp(12));
    item.setBackground(shape(dark()?Color.rgb(35,39,51):Color.rgb(248,247,249),12));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
    lp.setMargins(0,dp(3),0,dp(3));parent.addView(item,lp);
    item.setOnClickListener(v->fn.run());
    if(galactic()){FitRocketGalaxy.icon(item,FitRocketGalaxy.actionIcon(name),FitRocketGalaxy.INK,19);FitRocketGalaxy.spring(item);}
  }
  private void settingsRow(LinearLayout parent,String title,String subtitle,Runnable callback){
    LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(3),dp(9),dp(3),dp(9));
    LinearLayout texts=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);texts.setOrientation(LinearLayout.VERTICAL);
    TextView name=label(title,15);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    name.setPadding(dp(4),dp(2),dp(4),dp(2));texts.addView(name);
    if(subtitle!=null && !subtitle.isEmpty()){
      TextView hint=label(subtitle,12);hint.setTextColor(muted());
      hint.setPadding(dp(4),dp(1),dp(4),dp(3));texts.addView(hint);
    }
    row.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
    TextView arrow=label("›",24);arrow.setTextColor(muted());row.addView(arrow);
    if(galactic()){FitRocketGalaxy.icon(name,FitRocketGalaxy.actionIcon(title),FitRocketGalaxy.INK,20);row.setMinimumHeight(dp(53));}
    parent.addView(row);row.setOnClickListener(v->callback.run());
  }

  private String mealBookingDate(){return FitRocketDiary.bookingDate(bookingDate,diaryDate);}
  private String today(){return LocalDate.now().toString();}
  private String pretty(String date){try{return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));}catch(Exception e){return date;}}
  private TextView label(String text,int sp){TextView t=new TextView(this);t.setText(text);t.setTextSize(sp);t.setTextColor(ink());t.setTypeface(FitRocketTheme.font(this));t.setPadding(dp(6),dp(5),dp(6),dp(5));return t;}
  private Button button(String text){
    Button b=new Button(this);b.setText(text);b.setTextSize(13);b.setAllCaps(false);
    b.setTextColor(ink());b.setMinHeight(galaxyControl(46));b.setElevation(0);
    b.setPadding(dp(8),dp(7),dp(8),dp(7));
    b.setBackground(shape(dark()?Color.rgb(71,54,59):Color.rgb(250,230,221),13));
    if(galactic()){
      String plain=FitRocketGalaxy.plain(text);b.setText(text);
      FitRocketGalaxy.styleButton(b,plain.toLowerCase(Locale.GERMAN).matches(".*(eintragen|speichern|beenden|starten|buchen|erstellen|hinzufügen).*"));
    }
    return b;
  }
  private EditText edit(String hint,String value,int input){
    EditText e=new EditText(this);e.setHint(hint);e.setSingleLine(true);e.setInputType(input);
    if((input&android.text.InputType.TYPE_MASK_CLASS)==android.text.InputType.TYPE_CLASS_NUMBER)FitRocketNumberField.enable(e);
    e.setTextColor(ink());e.setHintTextColor(muted());
    e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(FitRocketTheme.accent(this)));
    if(galactic()){e.setTypeface(FitRocketTheme.font(this));e.setBackground(FitRocketGalaxy.surface(this,17));e.setPadding(dp(13),dp(11),dp(13),dp(11));e.setBackgroundTintList(null);e.setMinHeight(dp(52));LinearLayout.LayoutParams fieldSpace=new LinearLayout.LayoutParams(-1,-2);fieldSpace.setMargins(0,dp(5),0,dp(5));e.setLayoutParams(fieldSpace);}
    if(value!=null)e.setText(value);return e;
  }
  private void msg(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
  @Override public void onCreate(Bundle saved){
    super.onCreate(saved);
    prefs=getSharedPreferences("fitrocket",MODE_PRIVATE);
    FitRocketTheme.installGalactic(this);
    fastingUi=new FitRocketFastingUi(this,prefs);
    setTheme(galactic()?R.style.Theme_FitRocket_Galactic:dark()?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
    getWindow().setStatusBarColor(FitRocketTheme.background(this));
    getWindow().setNavigationBarColor(FitRocketTheme.background(this));
    getWindow().getDecorView().setSystemUiVisibility(dark()?0:
        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    budget=prefs.getInt("budget",23);
    if(!prefs.getBoolean("weekly28MigrationDone",false)){
      // One-time move to the new FitRocket weekly start allowance.
      prefs.edit().putInt("weekly",FitRocketWeeklyWallet.DEFAULT_WEEKLY_POINTS)
        .putBoolean("weekly28MigrationDone",true).apply();
    }
    weekly=prefs.getInt("weekly",FitRocketWeeklyWallet.DEFAULT_WEEKLY_POINTS);
    // Existing installs: activate immediate activity credit once. The user can still
    // explicitly select 0% or 50% afterwards in activity settings.
    if(!prefs.getBoolean("immediateActivityCreditMigrationDone",false)){
      prefs.edit().putInt("activityShare",100)
        .putBoolean("immediateActivityCreditMigrationDone",true).apply();
    }
    loadFoods();loadScannedFoods();loadAiFoods();loadRecipes();readArray("meals",meals);readArray("weights",weights);readArray("activities",activities);
    FitRocketWaterReminder.schedule(this);
    FitRocketFastingReminder.schedule(this);
    FitRocketWidget.refresh(this);
    maybeCheckUpdatesOnLaunch();
    if(saved!=null){
      String selectedDate=saved.getString("fitrocketDiaryDate",today());
      try{diaryDate=LocalDate.parse(selectedDate);}
      catch(Exception ignored){diaryDate=LocalDate.now();}
      if(diaryDate.isAfter(LocalDate.now()))diaryDate=LocalDate.now();
    }
    if(saved!=null){
      bookingDate=saved.getString("fitrocketBookingDate");
      bookingGroup=saved.getString("fitrocketBookingGroup");
      pendingRecipeImageId=saved.getString("fitrocketPendingRecipePhoto");
      recipeFilter=saved.getString("fitrocketRecipeFilter","Alle");
      lastFoodQuery=saved.getString("fitrocketFoodQuery","");
      challengeArchiveFilter=Math.max(0,Math.min(2,saved.getInt("challengeArchiveFilter",0)));
      galaxyFoodFilter=Math.max(0,Math.min(2,saved.getInt("fitrocketFoodFilter",1)));
      galaxyAiDraft=saved.getString("galaxyAiDraft","");galaxyAiMode=saved.getString("galaxyAiMode","recipe");
      galaxyAiAdvanced=saved.getBoolean("galaxyAiAdvanced",false);galaxyActivityAdvanced=saved.getBoolean("galaxyActivityAdvanced",false);
      String previous=saved.getString("fitrocketScreen","Tagebuch");
      if(getIntent().getBooleanExtra(FitRocketFastingReminder.OPEN_FASTING,false)){
        getIntent().removeExtra(FitRocketFastingReminder.OPEN_FASTING);fastingScreen();
      }
      else if(galactic()&&saved.containsKey("galaxyDetail")){
        try{JSONObject detail=new JSONObject(saved.getString("galaxyDetail"));
          if("recipe".equals(saved.getString("galaxyDetailKind")))recipeDialog(detail);else foodDialog(detail);
          restoreGalaxyForm(saved);
        }catch(Exception e){searchScreen();}
      }
      else if("KI-Assistent".equals(previous))aiHub();
      else if("Daten & Sicherung".equals(previous))galaxyDataPage();
      else if("Einstellungen".equals(previous))galaxySettingsPage();
      else if("Challenges".equals(previous))challengesScreen();
      else if("Medaillen-Archiv".equals(previous))medalArchiveScreen();
      else if("Pet".equals(previous))petScreen();
      else if("Profil".equals(previous))profilePage();
      else if("Fortschritt".equals(previous))progressPage();
      else if("Kochbuch".equals(previous)||"Rezepte".equals(previous))recipeScreen();
      else if("Lebensmittel".equals(previous))searchScreen();
      else if("Favoriten".equals(previous))favoritesScreen();
      else if("Aktivität".equals(previous))activityPage();
      else if("Intervallfasten".equals(previous))fastingScreen();
      else history();
    }else if(getIntent().getBooleanExtra(FitRocketFastingReminder.OPEN_FASTING,false)){
      getIntent().removeExtra(FitRocketFastingReminder.OPEN_FASTING);fastingScreen();
    }else history();
  }
  @Override protected void onNewIntent(Intent intent){
    super.onNewIntent(intent);setIntent(intent);
    if(intent.getBooleanExtra(FitRocketFastingReminder.OPEN_FASTING,false)){
      intent.removeExtra(FitRocketFastingReminder.OPEN_FASTING);fastingScreen();
    }
  }
  @Override protected void onSaveInstanceState(Bundle out){
    out.putString("fitrocketScreen",currentScreen);
    out.putString("fitrocketDiaryDate",diaryDate.toString());
    out.putString("fitrocketBookingDate",bookingDate);
    out.putString("fitrocketBookingGroup",bookingGroup);
    out.putString("fitrocketPendingRecipePhoto",pendingRecipeImageId);
    out.putString("fitrocketRecipeFilter",recipeFilter);
    out.putString("fitrocketFoodQuery",lastFoodQuery);
    out.putInt("challengeArchiveFilter",challengeArchiveFilter);
    out.putInt("fitrocketFoodFilter",galaxyFoodFilter);
    out.putString("galaxyAiDraft",galaxyAiDraft);out.putString("galaxyAiMode",galaxyAiMode);
    out.putBoolean("galaxyAiAdvanced",galaxyAiAdvanced);out.putBoolean("galaxyActivityAdvanced",galaxyActivityAdvanced);
    if(galaxyDetail!=null&&galaxyDetailForm!=null){
      out.putString("galaxyDetail",galaxyDetail.toString());out.putString("galaxyDetailKind",galaxyDetailKind);
      FitRocketPreparationUi.save(out,galaxyDetailForm);
      ArrayList<View> fields=new ArrayList<>();galaxyFields(galaxyDetailForm,fields);
      for(int i=0;i<fields.size();i++){View v=fields.get(i);if(v instanceof Spinner)out.putInt("galaxyForm"+i,((Spinner)v).getSelectedItemPosition());else out.putString("galaxyForm"+i,((EditText)v).getText().toString());}
    }
    super.onSaveInstanceState(out);
  }
  private void galaxyFields(View view,List<View> into){
    if(FitRocketPreparationUi.isSelector(view))return;
    if(view instanceof EditText||view instanceof Spinner){into.add(view);return;}
    if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)galaxyFields(((ViewGroup)view).getChildAt(i),into);
  }
  private void restoreGalaxyForm(Bundle state){
    if(galaxyDetailForm==null)return;ArrayList<View> fields=new ArrayList<>();galaxyFields(galaxyDetailForm,fields);
    FitRocketPreparationUi.restore(state,galaxyDetailForm);
    for(int i=0;i<fields.size();i++)if(fields.get(i) instanceof Spinner&&state.containsKey("galaxyForm"+i)){((Spinner)fields.get(i)).setTag(state.getInt("galaxyForm"+i));((Spinner)fields.get(i)).setSelection(state.getInt("galaxyForm"+i));}
    galaxyDetailForm.post(()->{for(int i=0;i<fields.size();i++)if(fields.get(i) instanceof EditText&&state.containsKey("galaxyForm"+i))((EditText)fields.get(i)).setText(state.getString("galaxyForm"+i));});
  }
  private void readArray(String key,ArrayList<JSONObject> into){into.clear();try{JSONArray arr=new JSONArray(prefs.getString(key,"[]"));for(int i=0;i<arr.length();i++)into.add(arr.getJSONObject(i));}catch(Exception ignored){}}
  private void persist(String key,ArrayList<JSONObject> items){JSONArray a=new JSONArray();for(JSONObject x:items)a.put(x);prefs.edit().putString(key,a.toString()).apply();if("meals".equals(key))FitRocketWidget.refresh(this);}
  private void loadFoods(){try(InputStream in=getAssets().open("foods.json")){ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)o.write(b,0,n);JSONArray a=new JSONArray(new String(o.toByteArray(),StandardCharsets.UTF_8));for(int i=0;i<a.length();i++)foods.add(a.getJSONObject(i));}catch(Exception e){msg("Lebensmitteldatenbank konnte nicht geladen werden.");}}
  private void loadRecipes(){
    recipes.clear();
    migrateRecipePhotos();
    try(InputStream in=getAssets().open("recipes.json")){
      ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int count;
      while((count=in.read(buffer))!=-1){out.write(buffer,0,count);if(out.size()>250000)throw new IOException("Rezeptliste zu groß");}
      JSONArray list=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));
      JSONArray hidden=new JSONArray(prefs.getString("hiddenStandardRecipes","[]"));
      java.util.HashSet<String> hiddenIds=new java.util.HashSet<>();
      for(int i=0;i<hidden.length();i++)hiddenIds.add(hidden.optString(i));
      for(int i=0;i<list.length();i++){
        JSONObject recipe=list.getJSONObject(i);
        if(!hiddenIds.contains(recipe.optString("id")))recipes.add(recipe);
      }
      try{
        JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]"));
        for(int i=0;i<saved.length();i++){
          JSONObject recipe=saved.optJSONObject(i);
          if(recipe!=null)recipes.add(0,recipe);
        }
      }catch(Exception ignored){}

    }catch(Exception e){msg("Rezeptvorschläge konnten nicht geladen werden.");}
  }
  private void loadAiFoods(){
    try{
      JSONArray arr=new JSONArray(prefs.getString("aiFoods","[]"));
      for(int i=0;i<arr.length();i++){
        JSONObject x=arr.optJSONObject(i);
        if(x!=null)foods.add(0,FitRocketZeroPoints.apply(x));
      }
    }catch(Exception e){msg("Eigene KI-Lebensmittel konnten nicht geladen werden.");}
  }
  private void loadScannedFoods(){
    try{
      JSONArray saved=new JSONArray(prefs.getString("scannedProducts","[]"));
      for(int i=0;i<saved.length();i++){JSONObject f=saved.optJSONObject(i);if(f!=null)foods.add(0,FitRocketZeroPoints.apply(f));}
    }catch(Exception ignored){}
  }
  private void saveScannedFood(JSONObject food){
    try{
      JSONObject existing=FitRocketAiRules.existingByName(food.optString("name"),foods);
      if(existing!=null&&!existing.optString("id").equals(food.optString("id"))){
        msg("Dieses Lebensmittel ist bereits in der Liste vorhanden und wird nicht doppelt gespeichert.");
        return;
      }
      JSONArray original=new JSONArray(prefs.getString("scannedProducts","[]"));
      JSONArray saved=new JSONArray();
      saved.put(food);
      for(int i=0;i<original.length()&&saved.length()<500;i++){
        JSONObject f=original.optJSONObject(i);
        if(f!=null&&!f.optString("id").equals(food.optString("id")))saved.put(f);
      }
      prefs.edit().putString("scannedProducts",saved.toString()).apply();
      foods.removeIf(item->food.optString("id").equals(item.optString("id")));
      foods.add(0,food);
    }catch(Exception e){msg("Gescannter Artikel konnte nicht lokal gespeichert werden.");}
  }
  private void scanBarcode(){
    try{
      com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(this)
        .startScan()
        .addOnSuccessListener(barcode->{
          String code=barcode.getRawValue();
          if(FitRocketProductLookup.validBarcode(code))lookupBarcode(code);
          else msg("Bitte einen Lebensmittelbarcode (EAN/UPC) scannen.");
        })
        .addOnFailureListener(error->
          new AlertDialog.Builder(this).setTitle("Scanner nicht verfügbar")
           .setMessage("Der Kamera-Scanner benötigt Google Play-Dienste. Du kannst die Nummer auf der Verpackung alternativ eingeben.")
           .setPositiveButton("Nummer eingeben",(d,w)->barcodeManualDialog())
           .setNegativeButton("Abbrechen",null).show());
    }catch(Exception e){barcodeManualDialog();}
  }
  private void barcodeManualDialog(){
    EditText field=edit("EAN / UPC (8–14 Ziffern)","",2);
    field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);field.setTooltipText(null);
    LinearLayout holder=new LinearLayout(this);holder.setPadding(dp(20),dp(10),dp(20),dp(10));holder.addView(field);
    new AlertDialog.Builder(this).setTitle("Barcode eingeben").setView(holder)
      .setPositiveButton("Produkt suchen",(d,w)->lookupBarcode(field.getText().toString().trim()))
      .setNegativeButton("Abbrechen",null).show();
  }
  private void lookupBarcode(String code){
    if(!FitRocketProductLookup.validBarcode(code)){msg("Bitte einen Barcode mit 8–14 Ziffern eingeben.");return;}
    for(JSONObject food:foods){
      if(code.equals(food.optString("barcode"))){
        new AlertDialog.Builder(this).setTitle("Gespeicherter Artikel")
          .setMessage(food.optString("name")+"\nMöchtest du ihn direkt auswählen oder online aktualisieren?")
          .setPositiveButton("Auswählen",(d,w)->foodDialog(food))
          .setNeutralButton("Online prüfen",(d,w)->fetchBarcodeOnline(code))
          .setNegativeButton("Abbrechen",null).show();
        return;
      }
    }
    fetchBarcodeOnline(code);
  }
  private void fetchBarcodeOnline(String code){
    AlertDialog loading=new AlertDialog.Builder(this).setTitle("Artikel suchen")
      .setMessage("Lade Nährwerte aus Open Food Facts …").setCancelable(false).create();
    loading.show();
    FitRocketProductLookup.lookup(this,code,new FitRocketProductLookup.Callback(){
      @Override public void onProduct(FitRocketProductLookup.Product product){
        loading.dismiss();
        if(product.complete()){
          try{
            JSONObject food=product.toFood();saveScannedFood(food);
            new AlertDialog.Builder(MainActivity.this).setTitle("Produkt gefunden")
              .setMessage(product.name+(product.brand.isEmpty()?"":" · "+product.brand)
                +"\n"+String.format(Locale.GERMAN,"%.0f kcal / 100 g",product.kcal)
                 +"\nFitRocket nach Packungswerten: "+pt(FitRocketPointLedger.food(food,100))+" P / 100 g"
                +(FitRocketPreparation.cookedChoices(food,foods).isEmpty()?"":"\nFür eine gekocht gewogene Menge wähle bei der Portion eine passende gekochte Bibliotheksreferenz.")
                +"\nBitte Nährwertetikett mit den Angaben vergleichen.")
              .setPositiveButton("Portion auswählen",(d,w)->foodDialog(food))
              .setNeutralButton("Nährwerte korrigieren",(d,w)->editBarcodeProduct(product))
              .setNegativeButton("Schließen",null).show();
          }catch(Exception e){msg("Nährwertangaben ungültig.");}
        }else editBarcodeProduct(product);
      }
      @Override public void onError(String error){
        loading.dismiss();
        new AlertDialog.Builder(MainActivity.this).setTitle("Produkt nicht verfügbar")
          .setMessage(error+"\nDu kannst den Barcode und die Nährwerte selbst hinzufügen.")
          .setPositiveButton("Selbst erfassen",(d,w)->editBarcodeProduct(
              new FitRocketProductLookup.Product(code,"","", "",null,null,null,null)))
          .setNegativeButton("Abbrechen",null).show();
      }
    });
  }
  private void editBarcodeProduct(FitRocketProductLookup.Product data){
    LinearLayout content=new LinearLayout(this);content.setPadding(dp(20),dp(8),dp(20),dp(8));content.setOrientation(LinearLayout.VERTICAL);
    content.addView(label("Produktdaten je 100 g / 100 ml",16));
    EditText name=edit("Produktname",data.name,1);
    content.addView(name);
    EditText[] fields={
      edit("Kilokalorien",data.kcal==null?"":String.valueOf(data.kcal),8194),
      edit("Gesättigte Fettsäuren (g)",data.saturated==null?"":String.valueOf(data.saturated),8194),
      edit("Zucker (g)",data.sugar==null?"":String.valueOf(data.sugar),8194),
      edit("Eiweiß (g)",data.protein==null?"":String.valueOf(data.protein),8194),
      edit("Gesamtfett (g, optional)",data.fat==null?"":String.valueOf(data.fat),8194)
    };
    String[] labels={"kcal","Gesättigte Fettsäuren (g)","Zucker (g)","Eiweiß (g)","Gesamtfett (g, optional)"};
    for(int i=0;i<fields.length;i++){content.addView(label(labels[i],12));content.addView(fields[i]);}
    content.addView(label("Fehlende Nährwerte müssen von der Verpackung ergänzt werden. Sie werden niemals als 0 angenommen.",12));
    ScrollView scrolling=new ScrollView(this);scrolling.addView(content);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Produkt vervollständigen").setView(scrolling)
        .setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        String n=name.getText().toString().trim();
        if(n.length()<2||n.length()>140)throw new IllegalArgumentException();
        double k=num(fields[0].getText().toString()),sat=num(fields[1].getText().toString()),
          su=num(fields[2].getText().toString()),pro=num(fields[3].getText().toString());
        if(!Double.isFinite(k)||!Double.isFinite(sat)||!Double.isFinite(su)||!Double.isFinite(pro)
            ||k<0||k>2000||sat<0||sat>100||su<0||su>100||pro<0||pro>100)throw new IllegalArgumentException();
        FitRocketProductLookup.Product product=new FitRocketProductLookup.Product(
            data.code,n,data.brand,data.quantity,k,sat,su,pro,
            fields[4].getText().toString().trim().isEmpty()?null:FitRocketAiRules.required(num(fields[4].getText().toString()),100),data.ingredients);
        JSONObject food=product.toFood();
        saveScannedFood(food);dialog.dismiss();foodDialog(food);
      }catch(Exception e){msg("Bitte alle vier Nährwerte und den Produktnamen korrekt eingeben.");}
    }));
    dialog.show();
  }
  private void shell(String heading){
    if(galaxyDiaryPet!=null){galaxyDiaryPet.setRunning(false);galaxyDiaryPet=null;}
    if(galaxyWeekBubble!=null){galaxyWeekBubble.setRunning(false);galaxyWeekBubble=null;}
    galaxyBack=null;
    if(galactic()){galaxyShell(heading);return;}
    if(fastingUi!=null)fastingUi.clear();
    if(petUi!=null){petUi.clear();petUi=null;}
    currentScreen=heading;
    if(Build.VERSION.SDK_INT>=33){
      if(fastingBackCallback!=null)getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(fastingBackCallback);
      fastingBackCallback=null;
      if("Intervallfasten".equals(heading)||"Challenges".equals(heading)||"Medaillen-Archiv".equals(heading)){
        fastingBackCallback=()->onBackPressed();
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,fastingBackCallback);
      }
    }
    lastRenderedDate=today();
    LinearLayout frame=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);frame.setOrientation(LinearLayout.VERTICAL);
    GradientDrawable sky=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      dark()?new int[]{Color.rgb(22,31,58),Color.rgb(44,43,70),Color.rgb(55,51,74)}:
             new int[]{Color.rgb(209,226,251),Color.rgb(245,232,230),Color.rgb(227,235,250)});
    android.graphics.drawable.Drawable rocket=getDrawable(R.drawable.fitrocket_background_rocket);
    rocket.setAlpha(dark()?50:42);
    android.graphics.drawable.LayerDrawable backdrop=new android.graphics.drawable.LayerDrawable(
      new android.graphics.drawable.Drawable[]{sky,rocket});
    backdrop.setLayerGravity(1,Gravity.TOP|Gravity.RIGHT);
    backdrop.setLayerWidth(1,dp(190));backdrop.setLayerHeight(1,dp(230));
    backdrop.setLayerInset(1,0,dp(15),dp(9),0);
    frame.setBackground(backdrop);
    // Android 15+ draws content edge-to-edge. Give the header the top inset
    // and the bottom navigation its own bottom inset (never overlap 3-button
    // controls or the gesture handle). Return unconsumed insets to children.
    if(Build.VERSION.SDK_INT>=30){
      frame.setOnApplyWindowInsetsListener((view,insets)->{
        android.graphics.Insets bars=insets.getInsets(
          WindowInsets.Type.statusBars()|WindowInsets.Type.displayCutout());
        view.setPadding(bars.left,bars.top,bars.right,0);
        return insets;
      });
    }
    setContentView(frame);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);
    scroll.setVerticalScrollBarEnabled(false);
    page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
    page.setPadding(dp(17),dp(12),dp(17),dp(26));
    scroll.addView(page);frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

    TextView title=label("Tagebuch".equals(heading)?"":heading,23);
    title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    if(!"Tagebuch".equals(heading)){title.setPadding(dp(3),dp(9),dp(3),dp(13));page.addView(title);}

    LinearLayout nav=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);nav.setOrientation(LinearLayout.VERTICAL);
    nav.setPadding(dp(8),dp(5),dp(8),dp(5));
    if(Build.VERSION.SDK_INT<30)frame.setFitsSystemWindows(true);
    nav.setBackground(shape(surface(),26));nav.setElevation(dp(16));
    int columns=FitRocketNavigation.columns(getResources().getConfiguration().screenWidthDp,
        getResources().getConfiguration().fontScale);
    boolean compact=columns<6;
    int active=FitRocketNavigation.selectedTab(heading);
    String[] names={"Tagebuch","Suche","Kochbuch","Fortschritt","Pet","Profil"};
    String[] symbols={"🚀","🔎","👨‍🍳","📊","🐾","👤"};
    int[] colors={Color.rgb(236,96,55),Color.rgb(56,112,210),Color.rgb(222,121,45),
        Color.rgb(23,155,111),Color.rgb(167,112,35),Color.rgb(120,84,210)};
    LinearLayout navRow=null;
    for(int i=0;i<names.length;i++){
      if(i%columns==0){navRow=new LinearLayout(this);navRow.setOrientation(LinearLayout.HORIZONTAL);nav.addView(navRow,new LinearLayout.LayoutParams(-1,-2));}
      final int index=i;
      LinearLayout tab=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);tab.setOrientation(LinearLayout.VERTICAL);tab.setGravity(Gravity.CENTER);tab.setMinimumHeight(dp(compact?62:92));
      tab.setPadding(dp(1),dp(4),dp(1),dp(4));
      TextView icon=label(symbols[i],compact?22:29);icon.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,compact?22:29);icon.setGravity(Gravity.CENTER);icon.setIncludeFontPadding(false);
      icon.setPadding(0,0,0,0);tab.addView(icon,new LinearLayout.LayoutParams(-1,dp(compact?28:43)));
      TextView name=label(names[i],compact?11:10);name.setGravity(Gravity.CENTER);name.setIncludeFontPadding(false);
      name.setSingleLine(false);name.setMaxLines(2);name.setPadding(dp(1),dp(2),dp(1),dp(2));
      name.setTextColor(dark()?FitRocketTheme.text(this):colors[i]);tab.addView(name,new LinearLayout.LayoutParams(-1,-2));
      if(i==active){name.setTypeface(FitRocketTheme.font(this),android.graphics.Typeface.BOLD);tab.setBackground(shape(dark()?Color.rgb(75,58,85):Color.rgb(255,232,214),18));}
      navRow.addView(tab,new LinearLayout.LayoutParams(0,-2,1));tab.setContentDescription(names[i]);
      tab.setOnClickListener(v->{
        bookingDate=null;bookingGroup=null;bookingReturn=null;
        switch(index){
          case 0:history();break;
          case 1:searchScreen();break;
          case 2:recipeScreen();break;
          case 3:progressPage();break;
          case 4:petScreen();break;
          default:profilePage();
        }
      });
    }
    LinearLayout navDock=new LinearLayout(this);navDock.setClipChildren(false);navDock.setClipToPadding(false);
    navDock.setPadding(dp(10),dp(4),dp(10),dp(10));navDock.addView(nav,new LinearLayout.LayoutParams(-1,-2));
    frame.addView(navDock);
    if(Build.VERSION.SDK_INT>=30){
      navDock.setOnApplyWindowInsetsListener((view,insets)->{
        android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.navigationBars());
        view.setPadding(dp(10)+bars.left,dp(4),dp(10)+bars.right,dp(10)+bars.bottom);return insets;
      });
      frame.requestApplyInsets();navDock.requestApplyInsets();
    }
  }
  private double used(String date){return FitRocketPointLedger.used(meals,date);}

  private void galaxyShell(String heading){
    if(!"KI-Assistent".equals(heading)&&!"KI-Vorschau".equals(heading))galaxyAiAdvanced=false;
    if(!"Aktivität".equals(heading))galaxyActivityAdvanced=false;
    if(fastingUi!=null)fastingUi.clear();
    if(petUi!=null){petUi.clear();petUi=null;}
    galaxyDetail=null;galaxyDetailForm=null;galaxyDetailKind="";
    currentScreen=heading;lastRenderedDate=today();
    if(Build.VERSION.SDK_INT>=33){
      if(fastingBackCallback!=null)getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(fastingBackCallback);
      fastingBackCallback=null;
      if(!"Tagebuch".equals(heading)){
        fastingBackCallback=()->onBackPressed();
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,fastingBackCallback);
      }
    }
    LinearLayout frame=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);frame.setOrientation(LinearLayout.VERTICAL);frame.setBackground(new FitRocketGalaxy.Backdrop(this));
    if(Build.VERSION.SDK_INT>=30)frame.setOnApplyWindowInsetsListener((view,insets)->{
      android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.statusBars()|WindowInsets.Type.displayCutout());
      view.setPadding(bars.left,bars.top,bars.right,0);return insets;
    });else frame.setFitsSystemWindows(true);
    setContentView(frame);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);
    page=new FitRocketGalaxy.Column(this,16);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(dp(18),dp(14),dp(18),dp(28));scroll.addView(page);
    frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(1),0,dp(1),dp(10));
    boolean diary="Tagebuch".equals(heading);
    if(!diary){
      TextView back=label("",16);back.setCompoundDrawables(FitRocketGalaxy.icon(this,"back",ink(),21),null,null,null);
      back.setGravity(Gravity.CENTER);back.setContentDescription("Zurück");header.addView(back,new LinearLayout.LayoutParams(dp(39),galaxyControl(46)));
      galaxyBack=()->{
        if("Intervallfasten".equals(currentScreen)&&fastingUi.handleBack())return;
        if("Gewicht".equals(currentScreen)||"Aktivität".equals(currentScreen)||"Statistiken".equals(currentScreen)||"Trinken".equals(currentScreen))progressPage();
        else if("Daten & Sicherung".equals(currentScreen)||"Einstellungen".equals(currentScreen))profilePage();
        else history();
      };
      back.setOnClickListener(v->galaxyBack.run());
    }
    LinearLayout titles=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);titles.setOrientation(LinearLayout.VERTICAL);
    if(diary){
      TextView date=label(diaryDate.equals(LocalDate.now())?"Heute · "+diaryDate.format(DateTimeFormatter.ofPattern("EEE, d. MMMM",Locale.GERMAN)):
        diaryDate.format(DateTimeFormatter.ofPattern("EEE, d. MMMM yyyy",Locale.GERMAN)),11);
      date.setTextColor(muted());titles.addView(date);
    }
    String title=diary?"Schön, dass du da bist!":"Lebensmittel".equals(heading)?"Suche":"Aktivität".equals(heading)?"Bewegung":
      "Profil".equals(heading)?"Profil & Optionen":heading;
    TextView titleView=label(title,diary?20:22);titleView.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);titles.addView(titleView);
    header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
    if(diary||"Profil".equals(heading)){
      TextView profile=label("",16);profile.setGravity(Gravity.CENTER);profile.setCompoundDrawables(FitRocketGalaxy.icon(this,diary?"heart":"settings",diary?Color.rgb(224,150,246):ink(),21),null,null,null);
      profile.setContentDescription("Profil öffnen");header.addView(profile,new LinearLayout.LayoutParams(dp(39),galaxyControl(45)));profile.setOnClickListener(v->profilePage());
    }
    page.addView(header);
    LinearLayout dock=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);dock.setOrientation(LinearLayout.VERTICAL);dock.setPadding(dp(5),dp(3),dp(5),dp(5));
    LinearLayout nav=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);nav.setOrientation(LinearLayout.VERTICAL);nav.setPadding(dp(3),dp(3),dp(3),dp(3));nav.setBackground(FitRocketGalaxy.surface(this,21));
    dock.addView(nav,new LinearLayout.LayoutParams(-1,-2));
    int cols=FitRocketNavigation.galacticColumns(getResources().getConfiguration().screenWidthDp,getResources().getConfiguration().fontScale);
    int selected=FitRocketNavigation.selectedTab(heading);
    String[] names={"Tagebuch","Suche","Kochbuch","Fortschritt","Pet","Profil"};
    String[] icons={"home","search","cookbook","progress","pet","profile"};
    LinearLayout row=null;
    for(int i=0;i<names.length;i++){
      if(i%cols==0){row=new LinearLayout(this);row.setGravity(Gravity.CENTER);nav.addView(row,new LinearLayout.LayoutParams(-1,-2));}
      final int index=i;
      LinearLayout tab=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);tab.setOrientation(LinearLayout.VERTICAL);tab.setGravity(Gravity.CENTER);tab.setMinimumHeight(dp(cols==6?57:55));tab.setPadding(dp(1),dp(4),dp(1),dp(4));
      TextView symbol=label("",12);symbol.setPadding(0,0,0,0);symbol.setGravity(Gravity.CENTER);symbol.setCompoundDrawables(null,FitRocketGalaxy.icon(this,icons[i],ink(),20),null,null);
      tab.addView(symbol,new LinearLayout.LayoutParams(-2,dp(24)));
      TextView name=label(names[i],11);name.setGravity(Gravity.CENTER);name.setPadding(0,0,0,0);name.setMaxLines(2);name.setIncludeFontPadding(false);
      name.setTextColor(i==selected?ink():muted());tab.addView(name,new LinearLayout.LayoutParams(-1,-2));
      if(i==selected){tab.setBackground(FitRocketGalaxy.selected(this,13));name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);}
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(1),0,dp(1),0);row.addView(tab,lp);
      tab.setContentDescription(names[i]);tab.setFocusable(true);FitRocketGalaxy.spring(tab);
      tab.setOnClickListener(v->{bookingDate=null;bookingGroup=null;bookingReturn=null;
        switch(index){case 0:history();break;case 1:searchScreen();break;case 2:recipeScreen();break;case 3:progressPage();break;case 4:petScreen();break;default:profilePage();}
      });
    }
    LinearLayout.LayoutParams dockSpace=new LinearLayout.LayoutParams(-1,-2);dockSpace.topMargin=dp(8);frame.addView(dock,dockSpace);
    if(Build.VERSION.SDK_INT>=30){dock.setOnApplyWindowInsetsListener((view,insets)->{
      android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.navigationBars());view.setPadding(dp(5)+bars.left,dp(3),dp(5)+bars.right,dp(5)+bars.bottom);return insets;
    });frame.requestApplyInsets();dock.requestApplyInsets();}
  }
  private String pt(double points){return FitRocketPointLedger.display(points);}
  private double pts(JSONObject meal){return FitRocketPointLedger.value(meal);}
  private boolean showHints(){return prefs.getBoolean("showHints",false);}
  private void hint(LinearLayout parent,String value){
    if(showHints()){TextView h=label(value,12);h.setTextColor(muted());parent.addView(h);}
  }
  private int count(String date){int n=0;for(JSONObject x:meals)if(date.equals(x.optString("date")))n++;return n;}
  private String kind(JSONObject f){return f.isNull("points")?"Punkte eingeben":f.optInt("points")+" P";}
  private JSONObject waterDays(){
    try{return new JSONObject(prefs.getString("waterDays","{}"));}
    catch(Exception e){return new JSONObject();}
  }
  private int waterMl(String day){return waterDays().optInt(day,0);}
  private void setWaterMl(String day,int ml){
    try{
      if(ml<0||ml>10000)throw new IllegalArgumentException();
      JSONObject map=waterDays();map.put(day,ml);
      prefs.edit().putString("waterDays",map.toString()).apply();
      FitRocketWidget.refresh(this);
    }catch(Exception e){msg("Trinkmenge konnte nicht gespeichert werden.");}
  }
  private int waterGoal(){return prefs.getInt("waterGoal",1500);}
  private void waterGoalDialog(LinearLayout target,String day){
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(10),dp(20),dp(8));
    content.addView(label("Dein frei wählbares Trinkziel pro Tag (ml)",14));
    EditText amount=edit("Tagesziel (ml)",String.valueOf(waterGoal()),2);content.addView(amount);
    new AlertDialog.Builder(this).setTitle("Trinkziel einstellen").setView(content)
      .setPositiveButton("Speichern",(dialog,w)->{
        try{
          int goal=FitRocketExpression.integer(amount.getText().toString());
          if(goal<250||goal>6000||goal%250!=0)throw new Exception();
          prefs.edit().putInt("waterGoal",goal).apply();
          FitRocketWidget.refresh(this);
          paintWaterCard(target,day);
        }catch(Exception e){msg("Bitte 250 bis 6000 ml in 250-ml-Schritten eingeben.");}
      }).setNegativeButton("Abbrechen",null).show();
  }
  private LinearLayout waterCard(String day){
    LinearLayout block=card(Color.WHITE);
    paintWaterCard(block,day);
    return block;
  }
  private void paintWaterCard(LinearLayout target,String day){
    if(galactic()){paintGalaxyWater(target,day);return;}
    target.removeAllViews();
    int current=waterMl(day),goal=waterGoal();
    LinearLayout titleRow=new LinearLayout(this);titleRow.setOrientation(LinearLayout.HORIZONTAL);titleRow.setGravity(Gravity.CENTER_VERTICAL);
    TextView title=label("💧 Wasser-Challenge",18);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    titleRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
    TextView amount=chip(String.format(Locale.GERMAN,"%.2f / %.2f L",current/1000.0,goal/1000.0),Color.rgb(220,242,255));
    titleRow.addView(amount);target.addView(titleRow);
    hint(target,"Jedes Glas entspricht 250 ml. Antippen zum Ändern.");
    int glasses=Math.max(6,Math.max(goal,current)/250);
    glasses=Math.min(24,glasses);
    android.widget.GridLayout grid=new android.widget.GridLayout(this);grid.setColumnCount(6);
    for(int i=0;i<glasses;i++){
      final int index=i;
      FitRocketWaterGlass cup=new FitRocketWaterGlass(this,(index+1)*250<=current);
      android.widget.GridLayout.LayoutParams p=new android.widget.GridLayout.LayoutParams();
      p.width=galaxyControl(43);p.height=dp(80);p.setMargins(dp(1),dp(1),dp(1),dp(1));
      grid.addView(cup,p);
      cup.setOnClickListener(v->{
        int currentValue=waterMl(day);
        int next=(index+1)*250<=currentValue?index*250:(index+1)*250;
        setWaterMl(day,next);paintWaterCard(target,day);
      });
    }
    target.addView(grid);
    LinearLayout controls=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);
    Button less=button("− 250 ml"),more=button("＋ 250 ml");
    controls.addView(less,new LinearLayout.LayoutParams(0,galaxyControl(46),1));
    controls.addView(more,new LinearLayout.LayoutParams(0,galaxyControl(46),1));
    less.setOnClickListener(v->{setWaterMl(day,Math.max(0,waterMl(day)-250));paintWaterCard(target,day);});
    more.setOnClickListener(v->{setWaterMl(day,Math.min(10000,waterMl(day)+250));paintWaterCard(target,day);});
    target.addView(controls);
    TextView configure=label("⚙ Trinkziel anpassen",13);
    configure.setTextColor(FitRocketTheme.accent(this));target.addView(configure);
    configure.setOnClickListener(v->waterGoalDialog(target,day));
  }
  private void beginGroupBooking(String group,String date){
    bookingDate=date;bookingGroup=group;
    searchScreen();
  }
  private void afterMealAdded(){
    JSONObject booked=pendingNoSugarMeal;pendingNoSugarMeal=null;
    if(bookingDate!=null){
      try{diaryDate=LocalDate.parse(bookingDate);}catch(Exception ignored){}
    }
    bookingDate=null;bookingGroup=null;bookingReturn=null;
    history();
    prepareNoSugarReview(booked);
    showPendingNoSugarReview();
  }
  private void refreshMealContext(){
    history();
  }
  private void commitNoSugarReview(int index,FitRocketNoSugarGuard.Result result)throws Exception{
    JSONArray saved=new JSONArray();for(int i=0;i<meals.size();i++)saved.put(i==index?result.meal:meals.get(i));
    if(!prefs.edit().putString("meals",saved.toString()).putString(FitRocketChallenges.KEY,result.state.toString()).commit())
      throw new IllegalStateException("Zucker-Hinweis konnte nicht gespeichert werden.");
    // Keep the object identity held by existing diary editing/favorite listeners.
    meals.get(index).put(FitRocketNoSugarGuard.KEY,result.meal.getJSONObject(FitRocketNoSugarGuard.KEY));
  }
  private void prepareNoSugarReview(JSONObject booked){
    if(booked==null)return;
    try{int index=meals.indexOf(booked);if(index<0)return;
      FitRocketNoSugarGuard.Result result=FitRocketNoSugarGuard.prepare(new FitRocketChallengeStore(prefs).read(),booked,foods,recipes,LocalDate.now());
      if(result!=null)commitNoSugarReview(index,result);
    }catch(Exception e){msg("Essen gespeichert. Der Zucker-Hinweis konnte gerade nicht geprüft werden.");}
  }
  private void decideNoSugarReview(String id,boolean refined){
    try{
      int index=-1;for(int i=0;i<meals.size();i++){JSONObject review=meals.get(i).optJSONObject(FitRocketNoSugarGuard.KEY);if(review!=null&&id.equals(review.optString("id"))){index=i;break;}}
      if(index<0){if(noSugarDialog!=null)noSugarDialog.dismiss();return;}
      FitRocketChallengeStore store=new FitRocketChallengeStore(prefs);
      FitRocketNoSugarGuard.Result result=FitRocketNoSugarGuard.decide(store.read(),meals.get(index),refined,LocalDate.now(),store.snapshot());
      commitNoSugarReview(index,result);
      if(noSugarDialog!=null)noSugarDialog.dismiss();
      if(refined)msg(result.ended?"No-Sugar-Challenge beendet. Deine verdienten Medaillen bleiben erhalten.":"Die Challenge oder der Eintrag wurde inzwischen geändert. Es wurde kein neuer Durchlauf beendet.");
      else msg("Alles klar – deine Challenge läuft unverändert weiter.");
      if("Tagebuch".equals(currentScreen))history();else if("Challenges".equals(currentScreen))challengesScreen();else if("Medaillen-Archiv".equals(currentScreen))medalArchiveScreen();
    }catch(Exception e){msg("Die Entscheidung konnte nicht gespeichert werden. Bitte erneut versuchen.");}
  }
  private void showPendingNoSugarReview(){
    if(prefs==null||isFinishing()||isDestroyed()||(noSugarDialog!=null&&noSugarDialog.isShowing()))return;
    try{
      JSONObject state=new FitRocketChallengeStore(prefs).read();JSONObject meal=null;
      for(int i=meals.size()-1;i>=0;i--)if(FitRocketNoSugarGuard.pending(state,meals.get(i),LocalDate.now())){meal=meals.get(i);break;}
      if(meal==null)return;JSONObject review=meal.getJSONObject(FitRocketNoSugarGuard.KEY);String id=review.getString("id");
      LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,12):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(12),dp(20),dp(16));
      content.addView(label(meal.optString("name"),18));content.addView(label("Eintrag für "+pretty(meal.optString("date")),12));
      content.addView(label("Hier könnte raffinierter Zucker enthalten sein. "+review.getString("reason"),15));
      content.addView(label("Falls das stimmt, wäre deine laufende No-Sugar-Challenge vorbei. Fruchtzucker und natürlicher Milchzucker sind erlaubt; der Nährwert „davon Zucker“ allein zählt nicht als Verstoß. Du entscheidest – die Erkennung kann sich irren.",14));
      Button keep=button("Nee, stimmt gar nicht"),end=button("Ja, Challenge beenden");
      if(galactic()){FitRocketGalaxy.styleButton(keep,true);FitRocketGalaxy.styleButton(end,false);}
      content.addView(keep,new LinearLayout.LayoutParams(-1,-2));content.addView(end,new LinearLayout.LayoutParams(-1,-2));
      ScrollView scroll=new ScrollView(this);scroll.addView(content);
      AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Zucker-Hinweis · No Sugar").setView(scroll).create();noSugarDialog=dialog;
      keep.setOnClickListener(v->decideNoSugarReview(id,false));end.setOnClickListener(v->decideNoSugarReview(id,true));
      dialog.setOnCancelListener(d->decideNoSugarReview(id,false));dialog.setOnDismissListener(d->{if(noSugarDialog==dialog)noSugarDialog=null;});dialog.show();
    }catch(Exception e){msg("Der Zucker-Hinweis konnte gerade nicht geöffnet werden.");}
  }
  private String mealGroup(JSONObject meal){
    String raw=meal.optString("group","Snack");
    if(raw==null||raw.isEmpty()||"Mahlzeit".equals(raw)||"Snacks".equals(raw))return "Snack";
    return raw;
  }
  private void dayMealGroups(LinearLayout target,String date){
    final String[] names={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    final String[] icons={"☀️","🥗","🌙","🍓","🥤"};
    for(int i=0;i<names.length;i++){
      final String group=names[i];
      LinearLayout section=card(Color.WHITE);
      if(galactic()){section.setBackground(null);section.setElevation(0);section.setPadding(0,dp(8),0,dp(8));section.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));}
      LinearLayout header=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);header.setOrientation(LinearLayout.HORIZONTAL);header.setGravity(Gravity.CENTER_VERTICAL);
      int count=0;double points=0;
      for(JSONObject m:meals){
        if(date.equals(m.optString("date"))&&group.equals(mealGroup(m))){
          count++;points+=pts(m);
        }
      }
      TextView name=label(galactic()?group:icons[i]+" "+group,galactic()?14:17);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
      if(galactic())FitRocketGalaxy.icon(name,new String[]{"sun","food","moon","food","water"}[i],FitRocketGalaxy.GOLD,20);
      header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
      header.addView(chip(pt(points)+" P",count==0?Color.rgb(244,245,250):MINT));
      TextView plus=chip("＋",Color.rgb(255,232,217));plus.setTextSize(18);
      LinearLayout.LayoutParams addP=new LinearLayout.LayoutParams(-2,-2);addP.setMargins(dp(10),0,0,0);
      header.addView(plus,addP);
      plus.setOnClickListener(v->beginGroupBooking(group,date));
      section.addView(header);
      if(count==0){if(!galactic())section.addView(label("Noch nichts eingetragen · Tippe auf ＋",13));}
      else{
        for(JSONObject m:meals){
          if(date.equals(m.optString("date"))&&group.equals(mealGroup(m)))
            mealRow(m,section);
        }
      }
      target.addView(section);
    }
  }
  private void mealRow(JSONObject m,LinearLayout target){
    LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.HORIZONTAL);item.setGravity(Gravity.CENTER_VERTICAL);
    item.setPadding(dp(9),dp(8),dp(5),dp(8));item.setBackground(shape(Color.rgb(250,250,254),13));
    LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.setMargins(0,dp(5),0,0);
    TextView name=label(m.optString("name"),14);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
    item.addView(name,new LinearLayout.LayoutParams(0,-2,1));
    item.addView(chip(pt(pts(m))+" P",pts(m)==0?MINT:Color.rgb(255,232,219)));
    target.addView(item,ip);
    item.setOnClickListener(v->{
      boolean hasComposition=m.optJSONArray("aiIngredients")!=null;
      String[] choices=hasComposition?
          new String[]{"Zutaten & Berechnung ansehen","★ Als Favorit speichern","Punkte ändern","Datum und Tageszeit ändern","Eintrag löschen"}:
          new String[]{"★ Als Favorit speichern","Punkte ändern","Datum und Tageszeit ändern","Eintrag löschen"};
      new AlertDialog.Builder(this).setTitle(m.optString("name"))
        .setItems(choices,(d,which)->{
          if(hasComposition && which==0){showAiMealDetails(m);return;}
          int actionIndex=hasComposition?which-1:which;
          if(actionIndex==0){saveFavorite(m);return;}
          if(actionIndex==1)editMeal(m);
          else if(actionIndex==2)moveMealDialog(m);
          else new AlertDialog.Builder(this).setMessage("Eintrag wirklich löschen?")
            .setPositiveButton("Löschen",(dd,w)->{
              meals.remove(m);persist("meals",meals);refreshMealContext();
            }).setNegativeButton("Abbrechen",null).show();
        }).show();
    });
    // Swipe left to delete one mistaken diary entry. A tap still opens options.
    attachSwipeDelete(item,()->confirmDeleteMeal(m));
  }

  /** Move the existing object rather than creating a second diary booking. */
  private void moveMealDialog(JSONObject meal){
    final String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    final LocalDate[] destination={LocalDate.parse(meal.optString("date"))};
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);
    form.setPadding(dp(18),dp(8),dp(18),dp(8));
    form.addView(label("Zieldatum",14));
    Button date=button(pretty(destination[0].toString()));form.addView(date);
    date.setOnClickListener(v->{
      LocalDate selected=destination[0];
      android.app.DatePickerDialog picker=new android.app.DatePickerDialog(this,(view,y,m,d)->{
        destination[0]=LocalDate.of(y,m+1,d);
        date.setText(pretty(destination[0].toString()));
      },selected.getYear(),selected.getMonthValue()-1,selected.getDayOfMonth());
      picker.getDatePicker().setMaxDate(System.currentTimeMillis());picker.show();
    });
    form.addView(label("Tageszeit",14));
    Spinner group=groupSpinner();
    for(int i=0;i<groups.length;i++)if(groups[i].equals(mealGroup(meal)))group.setSelection(i);
    form.addView(group);
    form.addView(label("Punkte, Menge und Zutaten bleiben erhalten.",13));
    AlertDialog dialog=new AlertDialog.Builder(this)
      .setTitle("Datum und Tageszeit ändern")
      .setView(form).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Verschieben",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        FitRocketDiary.move(meal,destination[0],group.getSelectedItem().toString(),LocalDate.now());
        persist("meals",meals);
        diaryDate=destination[0];dialog.dismiss();refreshMealContext();
        msg("Eintrag nach "+pretty(destination[0].toString())+" · "+mealGroup(meal)+" verschoben.");
      }catch(Exception e){msg("Bitte ein gültiges Datum bis heute und eine Tageszeit wählen.");}
    }));
    dialog.show();
  }

  private void confirmDeleteMeal(JSONObject meal){
    new AlertDialog.Builder(this).setTitle("Eintrag löschen?")
      .setMessage("„"+meal.optString("name")+"“ ("+pt(pts(meal))+
        " Punkte) aus dem Tagebuch löschen? Favoriten und die "+
        "Lebensmitteldatenbank bleiben unverändert.")
      .setPositiveButton("Löschen",(d,w)->{
        if(meals.remove(meal)){
          persist("meals",meals);
          refreshMealContext();
          msg("Eintrag gelöscht – Tages- und Wochenpunkte sind aktualisiert.");
        }
      }).setNegativeButton("Abbrechen",null).show();
  }

  private void attachSwipeDelete(View item,Runnable delete){
    final float[] touch=new float[2];
    final float threshold=dp(85);
    item.setOnTouchListener((view,event)->{
      switch(event.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
          touch[0]=event.getRawX();touch[1]=event.getRawY();
          return true;
        case MotionEvent.ACTION_MOVE:
          float dx=event.getRawX()-touch[0];
          if(Math.abs(dx)>dp(18) && Math.abs(dx)>
             Math.abs(event.getRawY()-touch[1])*1.5f){
            view.getParent().requestDisallowInterceptTouchEvent(true);
            view.setTranslationX(Math.max(-dp(110),Math.min(0,dx)));
          }
          return true;
        case MotionEvent.ACTION_UP:
          float distance=event.getRawX()-touch[0];
          view.animate().translationX(0).setDuration(140).start();
          if(distance < -threshold && Math.abs(distance)>
             Math.abs(event.getRawY()-touch[1])*1.5f)delete.run();
          else if(Math.abs(distance)<dp(18)&&
             Math.abs(event.getRawY()-touch[1])<dp(18))view.performClick();
          return true;
        case MotionEvent.ACTION_CANCEL:
          view.animate().translationX(0).setDuration(140).start();
          return true;
      }
      return false;
    });
  }

  private void showAiMealDetails(JSONObject meal){
    JSONArray parts=meal.optJSONArray("aiIngredients");
    if(parts==null){msg("Keine Zutatenliste für diesen Eintrag.");return;}
    LinearLayout box=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(dp(20),dp(8),dp(20),dp(8));
    box.addView(label(meal.optString("name")+" · "+pt(pts(meal))+" P",18));
    box.addView(label("KI-Schätzung · Zutaten und Nährwerte können ungenau sein.",13));
    for(int i=0;i<parts.length();i++){
      JSONObject ingredient=parts.optJSONObject(i);
      if(ingredient==null)continue;
      int ingredientPoints=0;
      try{
        JSONObject existing=FitRocketAiRules.matchCatalog(
          ingredient.optString("food_id"),ingredient.optString("name"),foods);
        if(existing==null||!"basic".equals(existing.optString("status"))){
          JSONObject macros=existing!=null?existing.optJSONObject("nutrition"):null;
          ingredientPoints=FitRocketAiRules.points(ingredient.optDouble("grams"),
            macros!=null?macros.optDouble("kcal"):ingredient.optDouble("kcal_100g"),
            macros!=null?macros.optDouble("saturatedFat_g"):ingredient.optDouble("saturated_fat_100g"),
            macros!=null?macros.optDouble("sugar_g"):ingredient.optDouble("sugar_100g"),
            macros!=null?macros.optDouble("protein_g"):ingredient.optDouble("protein_100g"));
        }
      }catch(Exception ignored){}
      box.addView(label("• "+ingredient.optString("name")+" · "+
        String.format(Locale.GERMAN,"%.0f g",ingredient.optDouble("grams"))+
        " · "+ingredientPoints+" P",14));
    }
    String uncertainty=meal.optString("aiUncertainty","");
    if(!uncertainty.isEmpty())box.addView(label("Unsicherheiten: "+uncertainty,12));
    ScrollView scroll=new ScrollView(this);scroll.addView(box);
    new AlertDialog.Builder(this).setTitle("Zutaten des Gerichts")
      .setView(scroll).setPositiveButton("Schließen",null).show();
  }

  private void editMeal(JSONObject m){
    JSONObject food=findFoodById(m.optString("foodId"));
    if(food!=null && "basic".equals(food.optString("status"))){
      if(pts(m)>0){
        try{FitRocketDiary.editPoints(m,food,0);persist("meals",meals);refreshMealContext();}
        catch(Exception e){msg("Punkte konnten nicht korrigiert werden.");}
      }else msg("ZeroPoints-Lebensmittel bleiben bei 0 Punkten. Zusätze bitte separat erfassen.");return;
    }
    EditText input=edit("Gesamtpunkte",pt(pts(m)),8194);
    AlertDialog dialog=new AlertDialog.Builder(this)
      .setTitle("Punkte ändern · "+pretty(m.optString("date")))
      .setView(input).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Speichern",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        FitRocketDiary.editPoints(m,food,num(input.getText().toString()));
        persist("meals",meals);dialog.dismiss();refreshMealContext();
      }catch(Exception e){msg("Bitte gültige Punkte zwischen 0 und 2000 eingeben.");}
    }));
    dialog.show();
  }
  /** Search home: separate text lookup, barcode actions and AI tools into readable cards. */
  private void searchScreen(){
    if(galactic()){galaxySearchScreen();return;}
    shell("Lebensmittel");
    page.addView(label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",13));
    LinearLayout searchCard=card(Color.WHITE);
    TextView title=label("🔎 Lebensmittel finden",19);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    searchCard.addView(title);
    searchCard.addView(label("Suche nach Namen, Kategorien oder bekannten Zutaten.",13));
    EditText search=edit("Lebensmittel suchen …",lastFoodQuery,1);
    search.setSingleLine(true);
    search.setPadding(dp(17),dp(15),dp(17),dp(15));
    GradientDrawable searchField=new GradientDrawable();
    searchField.setColor(Color.WHITE);
    searchField.setCornerRadius(dp(24));
    searchField.setStroke(dp(1),Color.rgb(213,218,228));
    search.setBackground(searchField);search.setBackgroundTintList(null);
    search.setTextColor(Color.rgb(28,34,47));
    search.setHintTextColor(Color.rgb(103,112,129));
    search.setHighlightColor(Color.rgb(211,219,234));
    LinearLayout.LayoutParams searchLp=new LinearLayout.LayoutParams(-1,-2);
    searchLp.setMargins(0,dp(10),0,dp(10));searchCard.addView(search,searchLp);
    action(searchCard,"✏️ Spontanes Lebensmittel · eigene Punkte",()->quickMealDialog());
    page.addView(searchCard);

    LinearLayout barcodeCard=card(dark()?Color.rgb(32,38,54):Color.rgb(242,248,255));
    TextView barcodeTitle=label("▥ Barcode & Produktnummer",17);barcodeTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    barcodeCard.addView(barcodeTitle);
    barcodeCard.addView(label("Verpackung scannen oder den Barcode von Hand eingeben.",12));
    LinearLayout barcodeActions=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);barcodeActions.setOrientation(LinearLayout.VERTICAL);
    Button scanner=button("▥  Barcode scannen");
    Button manualCode=button("123  Nummer eingeben");
    scanner.setBackground(shape(dark()?Color.rgb(70,58,72):Color.rgb(255,230,214),20));
    manualCode.setBackground(shape(dark()?Color.rgb(48,66,90):Color.rgb(221,236,252),20));
    LinearLayout.LayoutParams scannerLp=new LinearLayout.LayoutParams(-1,dp(53));
    scannerLp.setMargins(0,dp(9),0,dp(7));
    barcodeActions.addView(scanner,scannerLp);
    barcodeActions.addView(manualCode,new LinearLayout.LayoutParams(-1,dp(53)));
    scanner.setOnClickListener(v->scanBarcode());
    manualCode.setOnClickListener(v->barcodeManualDialog());
    barcodeCard.addView(barcodeActions);page.addView(barcodeCard);

    LinearLayout aiCard=card(dark()?Color.rgb(38,34,58):Color.rgb(248,241,255));
    TextView aiTitle=label("✨ KI-Küchenhelfer",17);aiTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    aiCard.addView(aiTitle);
    aiCard.addView(label("Beschreibe ein ganzes Gericht oder ergänze ein einzelnes Lebensmittel.",12));
    if(bookingGroup!=null){
      aiCard.addView(label("🍽 Für "+bookingGroup+" · "+pretty(mealBookingDate()),13));
    }
    action(aiCard,"🍲 Ganzes Gericht berechnen",()->aiCompose("meal"));
    action(aiCard,"🍎 Lebensmittel mit KI hinzufügen",()->aiCompose("food"));
    page.addView(aiCard);

    LinearLayout resultsHeading=card(dark()?Color.rgb(32,38,54):Color.rgb(246,249,255));
    TextView resultTitle=label("🥗 Deine Lebensmittelauswahl",18);resultTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    resultsHeading.addView(resultTitle);
    resultsHeading.addView(label("Passende Lebensmittel erscheinen hier während der Suche.",12));
    page.addView(resultsHeading);
    LinearLayout results=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);results.setOrientation(LinearLayout.VERTICAL);page.addView(results);
    Runnable filter=()->{results.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT).trim();
      if(q.length()<2){LinearLayout hint=card(Color.WHITE);hint.addView(label("Tippe oben mindestens zwei Buchstaben ein, um Lebensmittel zu finden.",15));results.addView(hint);return;}
      int count=0;
      HashSet<String> displayedNames=new HashSet<>();
      for(JSONObject f:foods){String value=(f.optString("name")+" "+f.optString("alias")+" "+f.optString("category")).toLowerCase(Locale.ROOT);
        if(!value.contains(q))continue;
        // Hide historic duplicate rows without changing their IDs (used by old recipes).
        if(!displayedNames.add(FitRocketAiRules.normalize(f.optString("name"))))continue;
        count++;
        LinearLayout item=card(Color.WHITE);
        LinearLayout top=new LinearLayout(this);top.setOrientation(LinearLayout.HORIZONTAL);top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name=label(f.optString("name"),16);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);top.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        String text=FitRocketFoodDisplay.pointsLabel(f);
        top.addView(chip(text, f.optInt("points")==0&&!f.isNull("points")?MINT:Color.rgb(255,227,208)));
        item.addView(top);item.addView(label(f.optString("category")+" · "+FitRocketFoodDisplay.referencePortion(f),12));
        results.addView(item);
        item.setOnClickListener(v->foodDialog(f));
        if(isPersonalFood(f)){
          // Only personally created foods are removable. Bundled basic foods are protected.
          attachSwipeDelete(item,()->confirmDeletePersonalFood(f));
          item.setContentDescription(f.optString("name")+
            ". Antippen zum Erfassen. Nach links wischen zum Löschen.");
        }
        if(count>=70)break;
      }
      if(count==0){LinearLayout empty=card(Color.WHITE);empty.addView(label("Keine Treffer – du kannst eine Mahlzeit manuell erfassen.",15));results.addView(empty);}
    };
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){lastFoodQuery=s.toString();filter.run();}public void afterTextChanged(Editable s){}});
    filter.run();
  }

  private void galaxySearchScreen(){
    shell("Lebensmittel");
    LinearLayout field=new FitRocketGalaxy.Row(this);field.setGravity(Gravity.CENTER_VERTICAL);
    EditText query=edit("Lebensmittel suchen …",lastFoodQuery,1);query.setTextSize(15);FitRocketGalaxy.icon(query,"search",muted(),19);
    field.addView(query,new LinearLayout.LayoutParams(0,galaxyControl(48),1));Button scan=button("▥");scan.setCompoundDrawables(FitRocketGalaxy.icon(this,"scan",ink(),21),null,null,null);scan.setText("");scan.setContentDescription("Barcode scannen");field.addView(scan,new LinearLayout.LayoutParams(galaxyControl(47),galaxyControl(48)));scan.setOnClickListener(v->scanBarcode());page.addView(field);
    LinearLayout filters=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);filters.setGravity(Gravity.CENTER);filters.setPadding(0,dp(8),0,dp(8));
    String[] choices={"ZeroPoints","Alle","Favoriten"};Button[] choicesView=new Button[3];int[] selected={galaxyFoodFilter};
    LinearLayout results=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);results.setOrientation(LinearLayout.VERTICAL);
    final Runnable[] refresh=new Runnable[1];
    for(int i=0;i<choices.length;i++){
      final int index=i;Button filter=button(choices[i]);filter.setTextSize(12);filter.setBackground(i==selected[0]?FitRocketGalaxy.selected(this,17):FitRocketGalaxy.surface(this,17));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(44),1);p.setMargins(dp(2),0,dp(2),0);filters.addView(filter,p);choicesView[i]=filter;
      filter.setOnClickListener(v->{selected[0]=index;galaxyFoodFilter=index;for(int j=0;j<3;j++)choicesView[j].setBackground(j==index?FitRocketGalaxy.selected(this,17):FitRocketGalaxy.surface(this,17));refresh[0].run();});
    }page.addView(filters);
    LinearLayout controls=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);Button manualCode=button("Nummer eingeben"),extra=button("Weitere Erfassung");manualCode.setTextSize(12);extra.setTextSize(12);
    controls.addView(manualCode,new LinearLayout.LayoutParams(0,dp(44),1));controls.addView(extra,new LinearLayout.LayoutParams(0,dp(44),1));
    manualCode.setOnClickListener(v->barcodeManualDialog());extra.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Lebensmittel erfassen")
      .setItems(new String[]{"Spontanes Lebensmittel · eigene Punkte","Ganzes Gericht mit KI berechnen","Lebensmittel mit KI hinzufügen","Lebensmittel aus Nährwerten","Offline-Texterfassung"},(d,w)->{
        switch(w){case 0:quickMealDialog();break;case 1:aiCompose("meal");break;case 2:aiCompose("food");break;case 3:aiManualFood();break;default:textHelper();}
      }).setNegativeButton("Abbrechen",null).show());page.addView(controls);
    TextView resultHeading=label("Suchergebnisse",18);resultHeading.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);page.addView(resultHeading);
    results.setTag("galaxy-food-results");page.addView(results);
    refresh[0]=()->{
      results.removeAllViews();String q=query.getText().toString().toLowerCase(Locale.GERMAN).trim();
      boolean zero=selected[0]==0,favoriteMode=selected[0]==2;resultHeading.setText(zero?"Alle ZeroPoints-Produkte":"Suchergebnisse");
      if(page.getParent() instanceof ScrollView){ScrollView scrolling=(ScrollView)page.getParent();scrolling.setVerticalScrollBarEnabled(zero||favoriteMode);scrolling.setScrollbarFadingEnabled(!(zero||favoriteMode));}
      if(favoriteMode){
        JSONArray favorites=favoriteItems();int shown=0,total=0;
        for(int i=0;i<favorites.length();i++){
          JSONObject favorite=favorites.optJSONObject(i);if(favorite==null)continue;total++;
          String haystack=(favorite.optString("name")+" "+favorite.optString("note")+" "+favorite.optString("group")).toLowerCase(Locale.GERMAN);
          if(!q.isEmpty()&&!haystack.contains(q))continue;
          LinearLayout row=favoriteCard(favorite,false);row.setTag("favorite-result:"+i);results.addView(row);shown++;
        }
        resultHeading.setText("Favoriten · "+shown+" / "+total);
        if(shown==0)results.addView(label(total==0?"Noch keine Favoriten gespeichert. Speichere eine gebuchte Mahlzeit als Favorit.":"Keine Favoriten für diese Suche. Leere das Suchfeld, um alle anzuzeigen.",14));
        results.addView(label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",11));return;
      }
      if(q.length()==1){results.addView(label("Mindestens zwei Buchstaben eingeben.",13));return;}
      ArrayList<JSONObject> source=new ArrayList<>(foods);String[] featured={"FRZERO001","ZP007","FRZERO002"};
      source.sort((a,b)->{int ai=9,bi=9;for(int k=0;k<featured.length;k++){if(featured[k].equals(a.optString("id")))ai=k;if(featured[k].equals(b.optString("id")))bi=k;}return Integer.compare(ai,bi);});
      int shown=0;Set<String> names=new HashSet<>();
      for(JSONObject food:source){
        JSONObject f=FitRocketZeroPoints.apply(food);
        if(selected[0]==0&&!"basic".equals(f.optString("status")))continue;
        String haystack=(f.optString("name")+" "+f.optString("alias")+" "+f.optString("category")).toLowerCase(Locale.GERMAN);
        if(!q.isEmpty()&&!haystack.contains(q))continue;
        if(!names.add(FitRocketAiRules.normalize(f.optString("name"))))continue;
        LinearLayout row=card(Color.WHITE);row.setPadding(dp(9),dp(7),dp(9),dp(7));row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
        int tile=FitRocketGalaxy.photoTile(f.optString("name"));
        if(tile>=0){FitRocketGalaxy.Photo photo=new FitRocketGalaxy.Photo(this,tile);photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);row.addView(photo,new LinearLayout.LayoutParams(galaxyControl(48),galaxyControl(48)));}
        else {TextView icon=label("",14);FitRocketGalaxy.icon(icon,"food",FitRocketGalaxy.GOLD,25);row.addView(icon,new LinearLayout.LayoutParams(dp(42),galaxyControl(45)));}
        LinearLayout copy=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);copy.setOrientation(LinearLayout.VERTICAL);TextView name=label(f.optString("name"),14);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);copy.addView(name);
        TextView meta=label("basic".equals(f.optString("status"))?"ZeroPoints":FitRocketFoodDisplay.referencePortion(f),11);meta.setTextColor("basic".equals(f.optString("status"))?FitRocketGalaxy.CYAN:muted());copy.addView(meta);
        row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));TextView badge=chip(FitRocketFoodDisplay.pointsLabel(f),"basic".equals(f.optString("status"))?MINT:LAV);badge.setTextSize(11);row.addView(badge);
        row.setOnClickListener(v->foodDialog(food));results.addView(row);
        if(isPersonalFood(food)){attachSwipeDelete(row,()->confirmDeletePersonalFood(food));row.setContentDescription(f.optString("name")+". Antippen zum Erfassen. Nach links wischen zum Löschen.");}
        row.setTag("food-result:"+f.optString("id"));
        shown++;if(!zero&&shown>=(q.isEmpty()?8:70))break;
      }
      if(zero)resultHeading.setText("ZeroPoints · "+shown+" Produkte");
      if(shown==0){results.addView(label("Keine Treffer. Du kannst dein Lebensmittel selbst ergänzen.",14));}
      TextView date=label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",11);date.setTextColor(muted());results.addView(date);
    };
    query.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){lastFoodQuery=s.toString();refresh[0].run();}public void afterTextChanged(Editable s){}});
    refresh[0].run();
  }
  private double num(String s) { return FitRocketExpression.number(s); }
  // FitRocket-only nutritional scoring, independent of any third-party brand.
  private int fitRocketFoodScore(double kcal,double saturated,double sugar,double protein){
    return FitRocketMath.foodPoints(kcal,saturated,sugar,protein);
  }
  private int calcForGrams(JSONObject f,double grams){
    JSONObject n=f.optJSONObject("nutrition");
    if(n==null||grams<=0||grams>10000)throw new IllegalArgumentException();
    double factor=grams/100.0;
    return fitRocketFoodScore(n.optDouble("kcal")*factor,n.optDouble("saturatedFat_g")*factor,n.optDouble("sugar_g")*factor,n.optDouble("protein_g")*factor);
  }
  private boolean isPersonalFood(JSONObject food){
    String id=food.optString("id","");
    if(!(id.startsWith("AI")||id.startsWith("OWN")||id.startsWith("SCAN")))
      return false;
    String key=id.startsWith("SCAN")?"scannedProducts":"aiFoods";
    JSONArray stored=safeArray(key);
    for(int i=0;i<stored.length();i++){
      JSONObject x=stored.optJSONObject(i);
      if(x!=null&&id.equals(x.optString("id")))return true;
    }
    return false;
  }

  private boolean recipeUsesFood(String foodId){
    for(JSONObject recipe:recipes){
      JSONArray lines=recipe.optJSONArray("ingredients");
      for(int i=0;lines!=null&&i<lines.length();i++){
        JSONObject part=lines.optJSONObject(i);
        if(part!=null&&foodId.equals(part.optString("id")))return true;
      }
    }
    return false;
  }
  private void confirmDeletePersonalFood(JSONObject food){
    if(recipeUsesFood(food.optString("id"))){
      msg("Dieses Lebensmittel wird in einem Rezept verwendet und kann nicht gelöscht werden.");
      return;
    }
    new AlertDialog.Builder(this).setTitle("Eigenes Lebensmittel löschen?")
      .setMessage("„"+food.optString("name")+"“ aus deiner Lebensmittelliste löschen? "
       +"Bereits gebuchte Tagebucheinträge bleiben erhalten. Lebensmittel aus aktiven Rezepten sind vor dem Löschen geschützt.")
      .setPositiveButton("Löschen",(dialog,which)->{
        String id=food.optString("id","");
        String key=id.startsWith("SCAN")?"scannedProducts":"aiFoods";
        JSONArray old=safeArray(key),next=new JSONArray();
        for(int i=0;i<old.length();i++){
          JSONObject entry=old.optJSONObject(i);
          if(entry!=null&&!id.equals(entry.optString("id")))next.put(entry);
        }
        if(prefs.edit().putString(key,next.toString()).commit()){
          foods.removeIf(item->id.equals(item.optString("id")));
          searchScreen();
          msg("Eigenes Lebensmittel gelöscht.");
        }else msg("Lebensmittel konnte nicht gelöscht werden.");
      }).setNegativeButton("Abbrechen",null).show();
  }

  private TextWatcher valueWatcher(Runnable onChanged){
    return new TextWatcher(){
      public void beforeTextChanged(CharSequence s,int start,int count,int after){}
      public void onTextChanged(CharSequence s,int start,int before,int count){onChanged.run();}
      public void afterTextChanged(Editable s){}
    };
  }

  /**
   * One dialog for foods with nutrient values (100 g/100 ml reference).
   * Both quick portions and an exact amount use the SAME decimal calculation.
   */
  private void nutritionDialog(JSONObject f) {
    String unit=FitRocketFoodDisplay.unit(f);
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(20),dp(8),dp(20),dp(8));
    content.addView(label(f.optString("name"),18));
    hint(content,"Berechnung anhand der hinterlegten Nährwerte je 100 "+unit+".");
    FitRocketPreparationUi preparation=new FitRocketPreparationUi(this,content,f,foods);
    Spinner mode=new Spinner(this);
    mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
        new String[]{"Portionen (je 100 "+unit+")","Menge in "+unit+" (genau)"}));
    content.addView(label("Eingabeart",13));content.addView(mode);
    EditText qty=edit("Menge","1",8194);
    content.addView(qty);
    hint(content,"Du kannst rechnen: 200 : 4 = 50. Auch +, −, × und Klammern sind möglich.");
    TextView preview=label("Punkte",19);preview.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    content.addView(preview);
    Spinner group=groupSpinner();content.addView(group);
    Runnable refresh=()->{
      boolean inGrams=mode.getSelectedItemPosition()==1;
      qty.setHint(inGrams?"Menge in "+unit:"Anzahl Portionen");
      if(!preparation.ready()){preview.setText("Bitte Wiegezustand und passende Referenz auswählen.");return;}
      try{
        JSONObject selectedFood=preparation.effective();
        double amount=FitRocketFavoriteMath.positive(num(qty.getText().toString()));
        double grams=inGrams?amount:amount*100;
        preview.setText(pt(FitRocketPointLedger.food(selectedFood,grams))+" P für "+
          FitRocketFoodDisplay.quantityLabel(selectedFood,grams));
      }catch(Exception ignored){preview.setText("Bitte eine Menge eingeben.");}
    };
    mode.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
      public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){
        Object previous=mode.getTag();mode.setTag(position);if(previous!=null&&!previous.equals(position))qty.setText(position==1?"100":"1");refresh.run();
      }
      public void onNothingSelected(android.widget.AdapterView<?> p){}
    });
    qty.addTextChangedListener(valueWatcher(refresh));preparation.onChange(refresh);
    refresh.run();
    ScrollView formScroll=new ScrollView(this);formScroll.addView(content);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Lebensmittel eintragen")
      .setView(formScroll).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Eintragen",null).create();
    View.OnClickListener bookNutrition=btn->{
      if(!preparation.ready()){msg("Bitte Wiegezustand und passende Referenz auswählen.");return;}
      try{
        JSONObject selectedFood=preparation.effective();
        double amount=FitRocketFavoriteMath.positive(num(qty.getText().toString()));
        double grams=mode.getSelectedItemPosition()==1?amount:amount*100;
        double score=FitRocketPointLedger.food(selectedFood,grams);
        addMeal(selectedFood.optString("name")+" ("+FitRocketFoodDisplay.quantityLabel(selectedFood,grams)+")",
          score,selectedFood.optString("id"),(preparation.cooked()?"Bibliotheksreferenz · gekocht":"Nährwertschätzung"),group.getSelectedItem().toString());
        if(!meals.isEmpty()){
          JSONObject saved=meals.get(meals.size()-1);
          saved.put("baseName",selectedFood.optString("name"));
          saved.put("quantity",grams);
          saved.put("quantityUnit",unit);
          saved.put("referenceQuantity",100);
          saved.put("referencePoints",FitRocketPointLedger.food(selectedFood,100));
          preparation.record(saved);
          persist("meals",meals);
        }
        dialog.dismiss();afterMealAdded();
      }catch(Exception e){msg("Bitte gültige Mengen eingeben.");}
    };
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(bookNutrition));
    if(galactic()){
      galaxyFoodForm(f,content,bookNutrition);
      mode.setSelection(1);qty.setText("100");
      galaxyAmounts(content,mode,qty,refresh,unit);
      if(preparation.active()&&page.getParent() instanceof ScrollView){ScrollView scroll=(ScrollView)page.getParent();scroll.setVerticalScrollBarEnabled(true);scroll.setScrollbarFadingEnabled(false);}
    }else dialog.show();
  }

  /**
   * Catalog foods with defined points/portion (e.g. 1 handful = 25 g).
   * Use the reference portion for quick entry or enter any grams/ml precisely.
   * For an old product without reference weight, do not invent a conversion.
   */
  private void foodDialog(JSONObject original){
    JSONObject f=FitRocketZeroPoints.apply(original);
    if("nutrition".equals(f.optString("status"))){nutritionDialog(f);return;}
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(20),dp(8),dp(20),dp(8));
    content.addView(label(f.optString("name"),18));
    final String unit=FitRocketFoodDisplay.unit(f);
    final double reference=FitRocketFoodDisplay.portionAmount(f);
    final int fixed=f.optInt("points",0);
    final boolean isBaseZero="basic".equals(f.optString("status"))&&fixed==0;
    final boolean needsManual=f.isNull("points");
    String portion=f.optString("portion","");
    content.addView(label("Referenz: "+portion,14));
    Spinner mode=new Spinner(this);
    mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
        new String[]{"Portionen (schnell)","Menge in "+unit+" (genau)"}));
    content.addView(label("Eingabeart",13));content.addView(mode);
    EditText amount=edit("Portionen","1",8194);content.addView(amount);
    hint(content,"Du kannst rechnen, z. B. 200 : 4 = 50.");
    EditText per=edit("Punkte pro Referenzportion",
       needsManual?"":String.valueOf(fixed),8194);
    if(needsManual){
      content.addView(label("Punkte je Referenzportion eingeben",13));
      content.addView(per);
    }
    EditText portionWeight=edit("Gewicht einer Portion",
        Double.isFinite(reference)?pt(reference):"",8194);
    LinearLayout missingWeight=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);missingWeight.setOrientation(LinearLayout.VERTICAL);
    missingWeight.addView(label("Wie viel "+unit+" wiegt eine Referenzportion?",13));
    missingWeight.addView(portionWeight);
    content.addView(missingWeight);
    TextView preview=label("Punkte",19);preview.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    content.addView(preview);
    Spinner group=groupSpinner();content.addView(group);
    Runnable refresh=()->{
      boolean exact=mode.getSelectedItemPosition()==1;
      missingWeight.setVisibility(exact&&!Double.isFinite(reference)&&!isBaseZero?View.VISIBLE:View.GONE);
      amount.setHint(exact?"Menge in "+unit:"Anzahl Portionen");
      try{
        double quantity=FitRocketFavoriteMath.positive(num(amount.getText().toString()));
        double value=needsManual?FitRocketPointLedger.validPoints(num(per.getText().toString())):fixed;
        double weight=Double.isFinite(reference)?reference:
           (exact&&!isBaseZero?FitRocketFavoriteMath.positive(num(portionWeight.getText().toString())):Double.NaN);
        double points=isBaseZero?0:(exact?FitRocketPointLedger.scaled(value,weight,quantity):
          FitRocketPointLedger.validPoints(value*quantity));
        String desc=exact?FitRocketFoodDisplay.quantityLabel(f,quantity):
          (pt(quantity)+" Portion(en)");
        preview.setText(pt(points)+" P · "+desc);
      }catch(Exception e){preview.setText("Menge oder Referenz prüfen.");}
    };
    mode.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
      public void onItemSelected(android.widget.AdapterView<?> parent,View v,int position,long id){
        Object previous=mode.getTag();mode.setTag(position);if(previous!=null&&!previous.equals(position))amount.setText(position==1&&Double.isFinite(reference)?pt(reference):"1");
        refresh.run();
      }
      public void onNothingSelected(android.widget.AdapterView<?> p){}
    });
    amount.addTextChangedListener(valueWatcher(refresh));
    per.addTextChangedListener(valueWatcher(refresh));
    portionWeight.addTextChangedListener(valueWatcher(refresh));
    refresh.run();
    ScrollView scroll=new ScrollView(this);scroll.addView(content);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Portion wählen")
      .setView(scroll).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Buchen",null).create();
    View.OnClickListener bookFood=btn->{
      try{
        boolean exact=mode.getSelectedItemPosition()==1;
        double quantity=FitRocketFavoriteMath.positive(num(amount.getText().toString()));
        double value=needsManual?FitRocketPointLedger.validPoints(num(per.getText().toString())):fixed;
        double weight=Double.isFinite(reference)?reference:
          (exact&&!isBaseZero?FitRocketFavoriteMath.positive(num(portionWeight.getText().toString())):Double.NaN);
        double points=isBaseZero?0:(exact?FitRocketPointLedger.scaled(value,weight,quantity):
          FitRocketPointLedger.validPoints(value*quantity));
        double effectiveWeight=exact?quantity:(Double.isFinite(reference)?reference*quantity:Double.NaN);
        String title=f.optString("name")+(Double.isFinite(effectiveWeight)?
          " ("+FitRocketFoodDisplay.quantityLabel(f,effectiveWeight)+")":
          " ("+pt(quantity)+" Portion(en))");
        addMeal(title,points,f.optString("id"),kind(f),group.getSelectedItem().toString());
        if(!meals.isEmpty()){
          JSONObject saved=meals.get(meals.size()-1);
          saved.put("baseName",f.optString("name"));
          saved.put("referencePoints",value);
          if(Double.isFinite(effectiveWeight)){
            saved.put("quantity",effectiveWeight);
            saved.put("referenceQuantity",weight);
            saved.put("quantityUnit",unit);
          }else{
            saved.put("portionCount",quantity);
          }
          persist("meals",meals);
        }
        dialog.dismiss();afterMealAdded();
      }catch(Exception ex){msg("Bitte Portion, Referenzmenge und Punkte prüfen.");}
    };
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(bookFood));
    if(galactic()){
      galaxyFoodForm(f,content,bookFood);
      mode.setSelection(1);amount.setText("100");
      galaxyAmounts(content,mode,amount,refresh,unit);
    }else dialog.show();
  }
  private Spinner groupSpinner(){
    Spinner s=new Spinner(this);
    String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,groups);
    s.setAdapter(a);
    if(bookingGroup!=null){
      for(int i=0;i<groups.length;i++)if(groups[i].equals(bookingGroup))s.setSelection(i);
    }
    return s;
  }
  private void galaxyFoodForm(JSONObject food,LinearLayout content,View.OnClickListener save){
    if(content.getParent() instanceof ViewGroup)((ViewGroup)content.getParent()).removeView(content);
    shell("Lebensmittel-Details");galaxyBack=()->searchScreen();galaxyDetail=food;galaxyDetailForm=content;galaxyDetailKind="food";
    content.setPadding(0,0,0,dp(9));
    if(content.getChildCount()>0&&content.getChildAt(0) instanceof TextView)((TextView)content.getChildAt(0)).setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    int tile=FitRocketGalaxy.photoTile(food.optString("name"));
    if(tile>=0){FitRocketGalaxy.Photo photo=new FitRocketGalaxy.Photo(this,tile);photo.setContentDescription("Illustration: "+food.optString("name"));content.addView(photo,0,new LinearLayout.LayoutParams(-1,dp(187)));}
    if("basic".equals(food.optString("status"))){TextView zero=chip("ZeroPoints · 0 Punkte",MINT);FitRocketGalaxy.icon(zero,"check",FitRocketGalaxy.CYAN,18);content.addView(zero,Math.min(tile>=0?2:1,content.getChildCount()));}
    page.addView(content);
    Button confirm=button("Eintragen");FitRocketGalaxy.styleButton(confirm,true);FitRocketGalaxy.icon(confirm,"check",ink(),20);page.addView(confirm,new LinearLayout.LayoutParams(-1,galaxyControl(49)));confirm.setOnClickListener(save);
    action(page,"Zurück zur Suche",()->searchScreen());
  }
  private LinearLayout galaxyStepper(EditText amount,double min,double max,double increment){
    if(amount.getParent() instanceof ViewGroup)((ViewGroup)amount.getParent()).removeView(amount);
    LinearLayout row=new FitRocketGalaxy.Row(this);row.setGravity(Gravity.CENTER_VERTICAL);Button minus=button("−"),plus=button("+");
    minus.setContentDescription("Menge verringern");plus.setContentDescription("Menge erhöhen");
    row.addView(minus,new LinearLayout.LayoutParams(galaxyControl(48),galaxyControl(48)));amount.setGravity(Gravity.CENTER);row.addView(amount,new LinearLayout.LayoutParams(0,-2,1));row.addView(plus,new LinearLayout.LayoutParams(galaxyControl(48),galaxyControl(48)));
    for(int i=0;i<2;i++){final int sign=i==0?-1:1;(i==0?minus:plus).setOnClickListener(v->{try{double value=num(amount.getText().toString());value=Math.max(min,Math.min(max,value+sign*increment));amount.setText(value==Math.rint(value)?String.valueOf((int)value):String.valueOf(value));}catch(Exception e){msg("Bitte zuerst eine gültige Menge eingeben.");}});}
    return row;
  }
  private void galaxyAmounts(LinearLayout content,Spinner mode,EditText amount,Runnable refresh,String unit){
    LinearLayout presets=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);presets.setGravity(Gravity.CENTER);presets.setPadding(0,dp(6),0,dp(6));
    for(int value:new int[]{50,100,150,250}){
      Button preset=button(value+" "+unit);preset.setTextSize(12);preset.setPadding(dp(3),dp(5),dp(3),dp(5));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,galaxyControl(43),1);p.setMargins(dp(2),0,dp(2),0);presets.addView(preset,p);
      preset.setOnClickListener(v->{mode.setSelection(1);amount.post(()->{amount.setText(String.valueOf(value));refresh.run();});});
    }
    content.addView(presets,content.indexOfChild(amount)+1);
    int index=content.indexOfChild(amount);LinearLayout stepper=galaxyStepper(amount,.1,100000,1);content.addView(stepper,index);
  }
  private void addMeal(String name,double points,String foodId,String quality,String group){try{JSONObject x=new JSONObject();x.put("name",name);x.put("points",FitRocketDiary.points(findFoodById(foodId),points));x.put("foodId",foodId);x.put("quality",quality);x.put("group",group);x.put("date",mealBookingDate());meals.add(x);persist("meals",meals);pendingNoSugarMeal=x;}catch(Exception e){msg("Speichern fehlgeschlagen.");}}
  /** Fast one-off diary entry: no catalog write, no changes to actual ZeroPoints foods. */
  private void quickMealDialog(){
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);
    form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(18),dp(8),dp(18),dp(8));
    form.addView(label("Eintragen für "+pretty(mealBookingDate()),14));
    form.addView(label("Gericht oder Lebensmittel",14));
    EditText name=edit("z. B. Lasagne vom Restaurant","",1);
    form.addView(name);
    form.addView(label("Punkte je Portion",14));
    EditText per=edit("z. B. 5,5","",8194);
    form.addView(per);
    form.addView(label("Wie viele Portionen hast du gegessen?",14));
    EditText portions=edit("Anzahl Portionen","1",8194);
    form.addView(portions);
    form.addView(label("Tageszeit",14));
    Spinner group=groupSpinner();
    if(bookingGroup!=null){
      String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
      for(int i=0;i<groups.length;i++)
        if(groups[i].equals(bookingGroup))group.setSelection(i);
    }
    form.addView(group);
    TextView preview=label("Gesamtpunkte werden automatisch berechnet.",16);
    form.addView(preview);
    Runnable refresh=()->{
      try{
        double each=FitRocketPointLedger.validPoints(num(per.getText().toString()));
        double quantity=num(portions.getText().toString());
        if(!Double.isFinite(quantity)||quantity<=0||quantity>100)throw new IllegalArgumentException();
        double total=FitRocketPointLedger.validPoints(each*quantity);
        preview.setText(pt(each)+" P × "+pt(quantity)+" Portion(en) = "+pt(total)+" P gesamt");
      }catch(Exception e){preview.setText("Bitte Punkte und Portionen eingeben.");}
    };
    per.addTextChangedListener(valueWatcher(refresh));
    portions.addTextChangedListener(valueWatcher(refresh));
    refresh.run();
    form.addView(label("Dieser Eintrag wird nur im Tagebuch gespeichert; die Lebensmittelliste und ZeroPoints bleiben unverändert.",12));
    ScrollView scroll=new ScrollView(this);scroll.addView(form);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Spontanes Lebensmittel")
      .setView(scroll).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Eintragen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        String day=mealBookingDate();
        JSONObject meal=FitRocketQuickMeal.create(name.getText().toString(),
          num(per.getText().toString()),num(portions.getText().toString()),
          day,group.getSelectedItem().toString());
        meals.add(meal);
        persist("meals",meals);pendingNoSugarMeal=meal;
        dialog.dismiss();
        afterMealAdded();
      }catch(Exception e){msg("Bitte Eingaben prüfen: "+e.getMessage());}
    }));
    dialog.show();
  }

  private void manual(){LinearLayout l=new LinearLayout(this);l.setPadding(22,4,22,4);l.setOrientation(LinearLayout.VERTICAL);EditText name=edit("Lebensmittel / Gericht","",1),points=edit("Punkte (manuell, z. B. 0,5)",null,8194);l.addView(name);l.addView(points);Spinner g=groupSpinner();l.addView(g);AlertDialog d=new AlertDialog.Builder(this).setTitle("Manuell erfassen").setView(l).setNegativeButton("Abbrechen",null).setPositiveButton("Eintragen",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(btn->{try{String n=name.getText().toString().trim();double p=FitRocketPointLedger.validPoints(num(points.getText().toString()));if(n.length()<2)throw new Exception();addMeal(n,p,"","Manuell",g.getSelectedItem().toString());d.dismiss();afterMealAdded();}catch(Exception ex){msg("Bitte Name und gültige Punkte angeben.");}}));d.show();}
  private void textHelper(){EditText input=new EditText(this);input.setMinLines(3);input.setHint("Beispiel: Ich hatte eine Banane und einen Apfel");new AlertDialog.Builder(this).setTitle("Offline-Texterfassung (keine KI)").setMessage("Erkennt eindeutige Lebensmittelnamen aus deiner Datenbank. Mengen und Zutaten müssen vor dem Eintragen geprüft werden.").setView(input).setPositiveButton("Analysieren",(d,w)->interpret(input.getText().toString())).setNegativeButton("Abbrechen",null).show();}
  private void interpret(String source){String q=source.toLowerCase(Locale.ROOT);ArrayList<JSONObject> matches=new ArrayList<>();for(JSONObject f:foods){String name=f.optString("name").toLowerCase(Locale.ROOT);if(name.length()>=5&&q.contains(name))matches.add(f);}if(matches.size()!=1){new AlertDialog.Builder(this).setTitle("Bitte Lebensmittel auswählen").setMessage(matches.isEmpty()?"Keine eindeutige Übereinstimmung gefunden. Bitte suche das Lebensmittel manuell.":"Mehrere Lebensmittel erkannt. Bitte erfasse die Zutaten einzeln über die Suche.").setPositiveButton("Zur Suche",(d,w)->searchScreen()).show();return;}foodDialog(matches.get(0));}
  private void history(){
    if(galactic()){galaxyHistory();return;}
    bookingDate=null;bookingGroup=null;bookingReturn=null;
    shell("Tagebuch");
    final String date=diaryDate.toString();

    // The diary is the single home screen. Its day selector and points card
    // replace the now-removed separate "Heute" page.
    LinearLayout dayPicker=card(Color.WHITE);
    LinearLayout dayBar=new LinearLayout(this);
    dayBar.setOrientation(LinearLayout.HORIZONTAL);
    dayBar.setGravity(Gravity.CENTER_VERTICAL);
    Button prev=button("‹"),next=button("›");
    TextView center=label(diaryDate.equals(LocalDate.now())
      ?"Heute · "+pretty(date):pretty(date),17);
    center.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);center.setGravity(Gravity.CENTER);
    dayBar.addView(prev,new LinearLayout.LayoutParams(galaxyControl(48),galaxyControl(47)));
    dayBar.addView(center,new LinearLayout.LayoutParams(0,galaxyControl(47),1));
    dayBar.addView(next,new LinearLayout.LayoutParams(galaxyControl(48),galaxyControl(47)));
    prev.setOnClickListener(v->{diaryDate=diaryDate.minusDays(1);history();});
    next.setEnabled(diaryDate.isBefore(LocalDate.now()));
    next.setOnClickListener(v->{
      if(diaryDate.isBefore(LocalDate.now())){diaryDate=diaryDate.plusDays(1);history();}
    });
    center.setOnClickListener(v->{
      android.app.DatePickerDialog picker=new android.app.DatePickerDialog(this,(view,y,m,d)->{
        diaryDate=LocalDate.of(y,m+1,d);history();
      },diaryDate.getYear(),diaryDate.getMonthValue()-1,diaryDate.getDayOfMonth());
      picker.getDatePicker().setMaxDate(System.currentTimeMillis());
      picker.show();
    });
    dayPicker.addView(dayBar);
    if(!diaryDate.equals(LocalDate.now())){
      TextView todayLink=label("Zurück zu heute ›",13);
      todayLink.setTextColor(FitRocketTheme.accent(this));
      todayLink.setGravity(Gravity.CENTER);
      dayPicker.addView(todayLink);
      todayLink.setOnClickListener(v->{diaryDate=LocalDate.now();history();});
    }
    page.addView(dayPicker);

    LinearLayout balance=card(Color.WHITE);
    TextView balanceTitle=label("Deine Punkte",17);
    balanceTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);balance.addView(balanceTitle);
    glass=new GlassView(date);
    balance.addView(glass,new LinearLayout.LayoutParams(-1,dp(156)));

    double consumed=used(date);
    double remaining=Math.max(0,budget-consumed);
    boolean isToday=diaryDate.equals(LocalDate.now());
    String[] labels={
      pt(consumed)+" P genutzt",
      pt(remaining)+" P übrig",
      isToday?pt(availableWeek())+" P Woche":budget+" P Ziel"
    };
    int[] colors={Color.rgb(255,241,229),MINT,LAV};
    LinearLayout chips=new LinearLayout(this);chips.setOrientation(LinearLayout.HORIZONTAL);
    for(int i=0;i<labels.length;i++){
      TextView value=chip(labels[i],colors[i]);
      value.setGravity(Gravity.CENTER);
      value.setTextSize(11);
      value.setMaxLines(2);
      LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,dp(42),1);
      params.setMargins(dp(2),0,dp(2),0);
      chips.addView(value,params);
    }
    balance.addView(chips);
    if(consumed>budget){
      TextView excess=label("Tagesbudget um "+pt(consumed-budget)+" P überschritten",12);
      excess.setTextColor(muted());balance.addView(excess);
    }
    page.addView(balance);
    if(isToday)page.addView(fastingUi.compact(()->fastingScreen()));

    LinearLayout shortcuts=card(Color.WHITE);
    TextView quick=label("Schnell hinzufügen",15);quick.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    shortcuts.addView(quick);
    LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
    Button food=button("⌕ Lebensmittel"),saved=button("★ Favoriten");
    row.addView(food,new LinearLayout.LayoutParams(0,galaxyControl(46),1));
    row.addView(saved,new LinearLayout.LayoutParams(0,galaxyControl(46),1));
    food.setOnClickListener(v->searchScreen());
    saved.setOnClickListener(v->favoritesScreen());
    shortcuts.addView(row);
    action(shortcuts,"✏️ Spontanes Lebensmittel · Punkte selbst eingeben",()->quickMealDialog());
    page.addView(shortcuts);

    heading("Mahlzeiten");
    dayMealGroups(page,date);
    page.addView(waterCard(date));
  }

  private void galaxyHistory(){
    bookingDate=null;bookingGroup=null;bookingReturn=null;shell("Tagebuch");glass=null;
    String date=diaryDate.toString();boolean today=diaryDate.equals(LocalDate.now());double consumed=used(date);
    Button add=button("Etwas Leckeres eintragen");FitRocketGalaxy.icon(add,"plus",ink(),18);FitRocketGalaxy.styleButton(add,true);page.addView(add,new LinearLayout.LayoutParams(-1,galaxyControl(47)));add.setOnClickListener(v->searchScreen());
    FrameLayout hero=new FrameLayout(this);hero.setTag("galaxy-diary-hero");
    JSONObject state;try{state=new JSONObject(prefs.getString(FitRocketPet.KEY,"{}"));}catch(Exception e){state=new JSONObject();}
    int stage=0,mood=0;String head="none",toy="ball";
    if(state.length()>0){try{stage=FitRocketPet.stage(state);mood=FitRocketPet.mood(state,LocalDate.now());head=state.optString("equippedHead","none");toy=state.optString("equippedToy","ball");}catch(Exception ignored){}}
    galaxyDiaryPet=new FitRocketPetView(this);galaxyDiaryPet.show(stage,mood,head,toy);
    galaxyDiaryPet.setBackground(FitRocketGalaxy.surface(this,20));galaxyDiaryPet.setClipToOutline(true);
    galaxyDiaryPet.setContentDescription("Dein Pixel-Pet öffnen");galaxyDiaryPet.setOnClickListener(v->petScreen());
    int gardenHeight=Math.max(dp(155),galaxyControl(128));
    hero.addView(galaxyDiaryPet,new FrameLayout.LayoutParams(-1,gardenHeight));
    galaxyWeekBubble=new FitRocketWeekBubble(this,availableWeek());galaxyWeekBubble.setOnClickListener(v->{galaxyActivityAdvanced=true;activityPage();});
    int bubbleWidth=dp(Math.min((getResources().getConfiguration().screenWidthDp-56)*.55f,124*Math.max(1,getResources().getConfiguration().fontScale)));
    FrameLayout.LayoutParams wp=new FrameLayout.LayoutParams(bubbleWidth,-2,Gravity.TOP|Gravity.START);wp.setMargins(dp(10),dp(12),dp(10),0);hero.addView(galaxyWeekBubble,wp);
    FitRocketGalaxy.Orbit orbit=new FitRocketGalaxy.Orbit(this,String.format(Locale.GERMAN,"%.1f",Math.max(0,budget-consumed)),"Punkte übrig","",true);
    orbit.setTag("galaxy-balance");orbit.progress(budget==0?0:consumed/budget);orbit.setOnClickListener(v->activityPage());
    FrameLayout.LayoutParams op=new FrameLayout.LayoutParams(dp(Math.min(getResources().getConfiguration().screenWidthDp-40,190*Math.max(1,getResources().getConfiguration().fontScale*.85f))),galaxyControl(82),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);hero.addView(orbit,op);
    LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,gardenHeight+dp(12)+galaxyControl(82));hp.setMargins(0,0,0,dp(7));page.addView(hero,hp);
    LinearLayout dateRow=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);dateRow.setGravity(Gravity.CENTER_VERTICAL);
    Button prev=button("‹"),next=button("›");prev.setContentDescription("Vorheriger Tag");next.setContentDescription("Nächster Tag");
    prev.setOnClickListener(v->{diaryDate=diaryDate.minusDays(1);history();});next.setEnabled(diaryDate.isBefore(LocalDate.now()));
    next.setOnClickListener(v->{if(diaryDate.isBefore(LocalDate.now())){diaryDate=diaryDate.plusDays(1);history();}});
    TextView selected=label((today?"Heute":pretty(date))+" · "+pt(consumed)+" / "+budget+" P",11);selected.setGravity(Gravity.CENTER);
    selected.setTextColor(muted());selected.setOnClickListener(v->{android.app.DatePickerDialog picker=new android.app.DatePickerDialog(this,(view,y,m,d)->{diaryDate=LocalDate.of(y,m+1,d);history();},diaryDate.getYear(),diaryDate.getMonthValue()-1,diaryDate.getDayOfMonth());picker.getDatePicker().setMaxDate(System.currentTimeMillis());picker.show();});
    dateRow.addView(prev,new LinearLayout.LayoutParams(dp(48),dp(42)));dateRow.addView(selected,new LinearLayout.LayoutParams(0,-2,1));dateRow.addView(next,new LinearLayout.LayoutParams(dp(48),dp(42)));
    page.addView(dateRow);if(!today){TextView back=label("Zurück zu heute ›",12);page.addView(back);back.setOnClickListener(v->{diaryDate=LocalDate.now();history();});}
    page.addView(waterCard(date));if(today)page.addView(fastingUi.compact(()->fastingScreen()));
    TextView heading=label("Mahlzeiten heute",16);heading.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);page.addView(heading);
    LinearLayout mealCard=card(Color.WHITE);dayMealGroups(mealCard,date);page.addView(mealCard);
    LinearLayout shortcuts=card(Color.WHITE);action(shortcuts,"★ Favoriten",()->favoritesScreen());action(shortcuts,"✏️ Spontanes Lebensmittel · Punkte selbst eingeben",()->quickMealDialog());
    action(shortcuts,"Challenges & Medaillen",()->challengesScreen());
    action(shortcuts,"Wochenkonto · "+pt(availableWeek())+" P",()->activityPage());page.addView(shortcuts);
  }

  private void paintGalaxyWater(LinearLayout target,String day){
    target.removeAllViews();target.setPadding(dp(9),dp(5),dp(9),dp(5));
    int amount=waterMl(day),goal=waterGoal();LinearLayout row=new FitRocketGalaxy.Row(this);row.setGravity(Gravity.CENTER_VERTICAL);
    TextView value=label("Wasser\n"+String.format(Locale.GERMAN,"%.2f / %.2f l",amount/1000.0,goal/1000.0),12);
    FitRocketGalaxy.icon(value,"water",FitRocketGalaxy.CYAN,22);value.setContentDescription("Trinkziel anpassen");value.setOnClickListener(v->waterGoalDialog(target,day));row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
    Button less=button("−"),more=button("+");less.setContentDescription("250 Milliliter Wasser entfernen");more.setContentDescription("250 Milliliter Wasser hinzufügen");
    row.addView(less,new LinearLayout.LayoutParams(dp(48),galaxyControl(43)));row.addView(more,new LinearLayout.LayoutParams(dp(48),galaxyControl(43)));
    less.setOnClickListener(v->{setWaterMl(day,Math.max(0,waterMl(day)-250));paintWaterCard(target,day);});
    more.setOnClickListener(v->{setWaterMl(day,Math.min(10000,waterMl(day)+250));paintWaterCard(target,day);});target.addView(row);
    target.addView(new FitRocketGalaxy.WaterDrops(this,amount,goal,next->{setWaterMl(day,next);paintWaterCard(target,day);}),new LinearLayout.LayoutParams(-1,dp(33)));
  }
  private void challengesScreen(){
    shell("Challenges");galaxyBack=()->progressPage();
    LinearLayout content=new FitRocketGalaxy.Column(this,16);page.addView(content);
    new FitRocketChallengeUi(this,prefs,content,()->medalArchiveScreen(),()->waterScreen(),challengeArchiveFilter,value->challengeArchiveFilter=value).challenges();
  }
  private void medalArchiveScreen(){
    shell("Medaillen-Archiv");galaxyBack=()->challengesScreen();
    LinearLayout content=new FitRocketGalaxy.Column(this,16);page.addView(content);
    new FitRocketChallengeUi(this,prefs,content,()->medalArchiveScreen(),()->waterScreen(),challengeArchiveFilter,value->challengeArchiveFilter=value).cabinet();
  }
  private LinearLayout challengeEntry(){
    LinearLayout entry=card(Color.WHITE);entry.addView(label("Challenges & Medaillen",18));
    entry.addView(label("Low Carb, Wasser, No Sugar und 27 süße Erfolge zum Sammeln.",13));
    action(entry,"Challenges öffnen",()->challengesScreen());action(entry,"Medaillen-Archiv",()->medalArchiveScreen());return entry;
  }

  private void petScreen(){
    shell("Pet");LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);page.addView(content);
    petUi=new FitRocketPetUi(this,prefs,content,budget,meals);petUi.render();
  }

  private void fastingScreen(){
    shell("Intervallfasten");
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);page.addView(content);
    fastingUi.detail(content,()->history());
  }

  private String selectedAiProvider(){
    String p=prefs.getString("aiProvider",FitRocketAiSecrets.GEMINI);
    return FitRocketAiSecrets.GROQ.equals(p)?FitRocketAiSecrets.GROQ:
        FitRocketAiSecrets.OPENAI.equals(p)?FitRocketAiSecrets.OPENAI:FitRocketAiSecrets.GEMINI;
  }

  private String selectedAiProviderName(){
    return FitRocketAiSecrets.name(selectedAiProvider());
  }

  private void selectAiProvider(){
    String[] options={"Google Gemini (kostenloses Kontingent)","Groq (kostenloser Free Plan)","OpenAI (kostenpflichtig)"};
    String[] providers={FitRocketAiSecrets.GEMINI,FitRocketAiSecrets.GROQ,FitRocketAiSecrets.OPENAI};
    int current=FitRocketAiSecrets.GEMINI.equals(selectedAiProvider())?0:FitRocketAiSecrets.GROQ.equals(selectedAiProvider())?1:2;
    new AlertDialog.Builder(this).setTitle("KI-Anbieter auswählen")
      .setSingleChoiceItems(options,current,(d,index)->{
        prefs.edit().putString("aiProvider",providers[index]).apply();
        d.dismiss();aiHub();
      }).setNegativeButton("Abbrechen",null).show();
  }

  private void selectGeminiModel(){
    String[] choices={"Gemini 3.5 Flash-Lite · sparsam, Standard",
        "Gemini 3.8 Flash · anspruchsvollere Rezepte"};
    int current=FitRocketGeminiApi.MODEL_FLASH.equals(
        FitRocketGeminiApi.safeModel(
          prefs.getString("geminiModel",FitRocketGeminiApi.DEFAULT_MODEL)))?1:0;
    new AlertDialog.Builder(this).setTitle("Gemini-Modell")
      .setSingleChoiceItems(choices,current,(d,which)->{
        prefs.edit().putString("geminiModel",
          which==1?FitRocketGeminiApi.MODEL_FLASH:FitRocketGeminiApi.MODEL_LITE).apply();
        d.dismiss();aiHub();
      }).setNegativeButton("Abbrechen",null).show();
  }

  private void aiHub(){
    if(galactic()&&!galaxyAiAdvanced){galaxyAiHub();return;}
    shell("KI-Assistent");
    LinearLayout intro=card(Color.rgb(247,241,255));
    TextView title=label("✨ Dein FitRocket-Küchenassistent",21);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);intro.addView(title);
    intro.addView(label("Du beschreibst, was du möchtest oder gegessen hast. "
        +"Die KI schätzt Zutaten und Mengen – FitRocket berechnet danach die Punkte selbst.",14));
    intro.addView(label("Vor dem Speichern kannst du alle Zutaten und Nährwerte überprüfen.",13));
    page.addView(intro);

    LinearLayout tasks=card(Color.WHITE);tasks.addView(label("Was möchtest du machen?",17));
    action(tasks,"🍲 Rezept nach meinen Vorlieben",()->aiCompose("recipe"));
    action(tasks,"🍽 Gegessene Mahlzeit einschätzen",()->aiCompose("meal"));
    action(tasks,"🍎 Einzelnes Produkt einschätzen",()->aiCompose("food"));
    page.addView(tasks);

    LinearLayout taste=card(MINT);
    taste.addView(label("🌿 Deine Geschmacksvorlieben",17));
    String prefsText=prefs.getString("aiPreferences","");
    taste.addView(label(prefsText.isEmpty()
        ?"Beispiele: vegetarisch, eiweißreich, ohne Pilze, maximal 20 Minuten, kein Fisch."
        :prefsText,14));
    action(taste,"Vorlieben bearbeiten",()->aiPreferencesDialog());page.addView(taste);

    LinearLayout connection=card(Color.WHITE);
    connection.addView(label("🔐 Verbindung & Datenschutz",17));
    String provider=selectedAiProvider();
    connection.addView(label("Aktiver Anbieter: "+selectedAiProviderName(),16));
    action(connection,"KI-Anbieter wechseln",()->selectAiProvider());
    if(FitRocketAiSecrets.GEMINI.equals(provider)){
      boolean flash=FitRocketGeminiApi.MODEL_FLASH.equals(
        FitRocketGeminiApi.safeModel(
          prefs.getString("geminiModel",FitRocketGeminiApi.DEFAULT_MODEL)));
      connection.addView(label("Modell: "+(flash?"Gemini 3.8 Flash":"Gemini 3.5 Flash-Lite")
        +" · kostenlose Nutzung nur innerhalb der verfügbaren API-Limits",13));
      action(connection,"Gemini-Modell auswählen",()->selectGeminiModel());
      connection.addView(label("Hinweis: Google kann Eingaben der kostenlosen "
        +"API-Stufe zur Verbesserung seiner Produkte verwenden. "
        +"Bitte keine vertraulichen Gesundheitsinformationen eingeben.",12));
      connection.addView(label("Groq als Reserve: Wenn Gemini nach seinen Wiederholungen einen Serverfehler meldet, "
          +"kann dieselbe Beschreibung mit Vorlieben und Kataloghinweisen an Groq gesendet werden. "
          +"Nur nach Aktivierung; kein Wechsel bei Schlüssel-/Kontingentfehlern oder Netzwerkabbrüchen.",13));
      CheckBox fallback=new CheckBox(this);
      fallback.setText("Bei Gemini-Ausfall automatisch Groq verwenden");fallback.setTextColor(ink());
      fallback.setChecked(prefs.getBoolean(FitRocketAiFallback.KEY,false));
      fallback.setOnCheckedChangeListener((button,checked)->{
        if(checked&&!FitRocketAiSecrets.configured(this,FitRocketAiSecrets.GROQ)){
          button.setChecked(false);msg("Bitte zuerst den Groq-Schlüssel über „Groq-Reserve einrichten“ speichern.");return;
        }
        prefs.edit().putBoolean(FitRocketAiFallback.KEY,checked).apply();
      });connection.addView(fallback);
      action(connection,"Groq-Reserve einrichten",()->aiKeyDialog(FitRocketAiSecrets.GROQ));
      connection.addView(label("Reserve-Modell: "+FitRocketGroqApi.safeModel(prefs.getString("groqModel",FitRocketGroqApi.DEFAULT_MODEL))
          +". Groq-Free-Plan-Limits gelten auch für die Reserve. Im bezahlten Groq-Tarif können Kosten entstehen.",12));
    }else if(FitRocketAiSecrets.GROQ.equals(provider)){
      connection.addView(label("Groq führt offene KI-Modelle aus und ist ein eigener Anbieter, unabhängig von Gemini. "
          +"Du kannst damit Rezepte, Mahlzeiten und Produkte wie gewohnt einschätzen lassen.",14));
      connection.addView(label("Modell: "+FitRocketGroqApi.safeModel(prefs.getString("groqModel",FitRocketGroqApi.DEFAULT_MODEL)),13));
      action(connection,"Groq-Modell auswählen",()->selectGroqModel());
      connection.addView(label("Kostenlos innerhalb der aktuellen Free-Plan-Limits. Keine unbegrenzte Nutzung oder garantierte Verfügbarkeit. "
          +"Ein aktivierter bezahlter Groq-Tarif kann Kosten verursachen; FitRocket steuert deinen Tarif nicht.",12));
      connection.addView(label("Anfragen werden von Groq verarbeitet. Bitte keine vertraulichen Gesundheitsdetails eingeben. "
          +"Aufbewahrung lässt sich unter Groq Console → Data Controls einstellen.",12));
    }
    connection.addView(label(FitRocketAiSecrets.configured(this,provider)
        ?"Ein persönlicher "+selectedAiProviderName()+"-API-Schlüssel ist verschlüsselt gespeichert."
        :"Du benötigst noch einen eigenen "+selectedAiProviderName()+"-API-Schlüssel.",13));
    connection.addView(label("Übertragen werden nur die aktuelle Essensbeschreibung, "
        +"freiwillige Vorlieben und öffentliche Katalogeinträge; "
        +"keine Gewichte, Health-Connect-Daten oder Tagebuchhistorie.",12));
    action(connection,selectedAiProviderName()+"-Schlüssel einrichten / entfernen",()->aiKeyDialog());
    action(connection,"Ohne KI: Lebensmittel aus Nährwerten",()->aiManualFood());
    page.addView(connection);
    if(galactic())galaxyBack=()->{galaxyAiAdvanced=false;aiHub();};
  }

  private void galaxyAiHub(){
    shell("KI-Assistent");
    int discoveredStage=0;try{JSONObject pet=FitRocketPet.validated(new JSONObject(prefs.getString(FitRocketPet.KEY,"{}")));if(pet.length()>0)discoveredStage=FitRocketPet.stage(pet);}catch(Exception ignored){}
    LinearLayout welcome=card(LAV);TextView title=label("Was darf ich für dich zaubern? ♡",19);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);FitRocketGalaxy.icon(title,"sparkles",FitRocketGalaxy.GOLD,24);LinearLayout greeting=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);greeting.setGravity(Gravity.CENTER_VERTICAL);greeting.addView(title,new LinearLayout.LayoutParams(0,-2,1));greeting.addView(new FitRocketPetView.StageIcon(this,discoveredStage,true),new LinearLayout.LayoutParams(dp(76),dp(76)));welcome.addView(greeting);
    welcome.addView(label("Du beschreibst dein Essen. FitRocket berechnet die Punkte.",12));page.addView(welcome);
    EditText prompt=new EditText(this);prompt.setText(galaxyAiDraft);prompt.setHint("Beschreibe deine Wunsch-Mahlzeit …\nz. B. ein schnelles Mittagessen mit Gemüse.");prompt.setMinLines(4);prompt.setMaxLines(7);
    prompt.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    prompt.setTypeface(FitRocketTheme.font(this));prompt.setTextSize(15);prompt.setTextColor(ink());prompt.setHintTextColor(muted());prompt.setBackground(FitRocketGalaxy.surface(this,18));prompt.setPadding(dp(13),dp(13),dp(13),dp(13));
    prompt.addTextChangedListener(valueWatcher(()->galaxyAiDraft=prompt.getText().toString()));page.addView(prompt,new LinearLayout.LayoutParams(-1,-2));
    heading("Aufgabe wählen");LinearLayout tasks=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);String[] modes={"recipe","meal","food"};String[] labels={"Rezept\nvorschlagen","Mahlzeit\neinschätzen","Lebensmittel\neinschätzen"};String[] icons={"cookbook","food","food"};Button[] taskButtons=new Button[3];
    for(int i=0;i<3;i++){final int index=i;Button b=button(labels[i]);b.setTextSize(12);b.setPadding(dp(2),dp(5),dp(2),dp(5));b.setCompoundDrawables(null,FitRocketGalaxy.icon(this,icons[i],ink(),24),null,null);b.setCompoundDrawablePadding(dp(4));
      b.setBackground(galaxyAiMode.equals(modes[i])?FitRocketGalaxy.selected(this,17):FitRocketGalaxy.surface(this,17));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,galaxyControl(82),1);p.setMargins(dp(2),0,dp(2),0);tasks.addView(b,p);taskButtons[i]=b;
      b.setOnClickListener(v->{galaxyAiMode=modes[index];for(int j=0;j<3;j++)taskButtons[j].setBackground(galaxyAiMode.equals(modes[j])?FitRocketGalaxy.selected(this,17):FitRocketGalaxy.surface(this,17));});
    }page.addView(tasks);
    heading("KI-Anbieter");LinearLayout providers=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);String[] ids={FitRocketAiSecrets.GROQ,FitRocketAiSecrets.GEMINI,FitRocketAiSecrets.OPENAI};String[] names={"Groq","Gemini","OpenAI"};
    for(int i=0;i<3;i++){final String id=ids[i];Button b=button(names[i]);b.setTextSize(13);b.setBackground(id.equals(selectedAiProvider())?FitRocketGalaxy.selected(this,18):FitRocketGalaxy.surface(this,18));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,galaxyControl(46),1);p.setMargins(dp(2),0,dp(2),0);providers.addView(b,p);b.setOnClickListener(v->{prefs.edit().putString("aiProvider",id).apply();aiHub();});
    }page.addView(providers);
    TextView key=label(FitRocketAiSecrets.configured(this,selectedAiProvider())?"API-Schlüssel    ••••••••••••":"API-Schlüssel einrichten",14);key.setBackground(FitRocketGalaxy.surface(this,16));key.setPadding(dp(13),dp(13),dp(13),dp(13));
    key.setContentDescription(selectedAiProviderName()+"-Schlüssel einrichten / entfernen");key.setCompoundDrawables(null,null,FitRocketGalaxy.icon(this,"edit",muted(),19),null);key.setOnClickListener(v->aiKeyDialog());
    LinearLayout.LayoutParams keyp=new LinearLayout.LayoutParams(-1,-2);keyp.setMargins(0,dp(10),0,dp(7));page.addView(key,keyp);
    TextView cost=label(FitRocketAiSecrets.OPENAI.equals(selectedAiProvider())?"OpenAI-API-Nutzung ist kostenpflichtig.":"Kostenlos nur innerhalb der verfügbaren API-Limits. Bezahlte Kontotarife können Kosten verursachen.",11);cost.setTextColor(muted());page.addView(cost);
    if(FitRocketAiSecrets.GEMINI.equals(selectedAiProvider())&&prefs.getBoolean(FitRocketAiFallback.KEY,false))page.addView(label("Groq-Reserve aktiviert: Bei Gemini-Serverfehlern wird dieselbe Anfrage an Groq gesendet.",12));
    Button submit=button("Antwort erstellen");FitRocketGalaxy.styleButton(submit,true);FitRocketGalaxy.icon(submit,"sparkles",ink(),20);page.addView(submit,new LinearLayout.LayoutParams(-1,galaxyControl(50)));submit.setOnClickListener(v->aiSubmit(galaxyAiMode,prompt.getText().toString()));
    page.addView(label("Du prüfst alle Zutaten, Mengen und Nährwerte vor dem Speichern.",12));
    action(page,"Einrichtung, Modelle & weitere KI-Optionen",()->{galaxyAiAdvanced=true;aiHub();});
    action(page,"Vorlieben bearbeiten",()->aiPreferencesDialog());action(page,"Lebensmittel ohne KI aus Nährwerten erstellen",()->aiManualFood());
  }

  private void aiPreferencesDialog(){
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(18),dp(10),dp(18),dp(10));
    content.addView(label("Was magst du, was nicht, und wie soll FitRocket Rezepte planen?",14));
    EditText e=new EditText(this);
    e.setHint("z. B. proteinreich, vegetarisch, ohne Zwiebeln, 20 Minuten");
    e.setMinLines(3);e.setMaxLines(7);
    e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|
        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|
        android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    e.setText(prefs.getString("aiPreferences",""));content.addView(e);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Geschmacksvorlieben")
      .setView(content).setPositiveButton("Speichern",null).setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      String text=e.getText().toString().trim();
      if(text.length()>500){msg("Bitte maximal 500 Zeichen verwenden.");return;}
      prefs.edit().putString("aiPreferences",text).apply();dialog.dismiss();aiHub();
    }));dialog.show();
  }

  private void aiKeyDialog(){
    aiKeyDialog(selectedAiProvider());
  }

  private void selectGroqModel(){
    String[] models={FitRocketGroqApi.MODEL_SMALL,FitRocketGroqApi.MODEL_LARGE};
    int selected=FitRocketGroqApi.MODEL_LARGE.equals(FitRocketGroqApi.safeModel(prefs.getString("groqModel",FitRocketGroqApi.DEFAULT_MODEL)))?1:0;
    new AlertDialog.Builder(this).setTitle("Groq-Modell")
      .setSingleChoiceItems(new String[]{"GPT-OSS 20B · Standard","GPT-OSS 120B · größeres Modell"},selected,(d,index)->{
        prefs.edit().putString("groqModel",models[index]).apply();d.dismiss();aiHub();
      }).setNegativeButton("Abbrechen",null).show();
  }

  private void aiKeyDialog(String provider){
    String providerName=FitRocketAiSecrets.name(provider);
    boolean gemini=FitRocketAiSecrets.GEMINI.equals(provider);
    boolean groq=FitRocketAiSecrets.GROQ.equals(provider);
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(18),dp(10),dp(18),dp(10));
    content.addView(label("Dein "+providerName+"-API-Schlüssel",17));
    if(gemini){
      content.addView(label("Einen Gemini-Schlüssel kostenlos in Google AI Studio erzeugen: "
          +"aistudio.google.com/apikey. Kostenlose API-Limits sind begrenzt "
          +"und können sich ändern.",13));
      Button link=button("🌐 Google AI Studio öffnen");
      link.setOnClickListener(v->{
        try{startActivity(new Intent(Intent.ACTION_VIEW,
           Uri.parse("https://aistudio.google.com/apikey")));}
        catch(Exception e){msg("Bitte https://aistudio.google.com/apikey im Browser öffnen.");}
      });content.addView(link);
      content.addView(label("Auf der kostenlosen API-Stufe können Inhalte von Google "
          +"zur Verbesserung seiner Produkte verwendet werden.",12));
    }else if(groq){
      content.addView(label("1. In der Groq Console anmelden oder ein Konto erstellen.\n"
          +"2. Unter API Keys einen neuen Schlüssel erzeugen und kopieren.\n"
          +"3. Hier einfügen und speichern. Für kostenlose Nutzung im Free Plan bleiben; Limits stehen unter Limits. "
          +"Bezahlte Tarife können Kosten verursachen.",13));
      Button link=button("🌐 Groq Console öffnen");
      link.setOnClickListener(v->{
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://console.groq.com/keys")));}
        catch(Exception error){msg("Bitte https://console.groq.com/keys im Browser öffnen.");}
      });content.addView(link);
      content.addView(label("Groq verarbeitet deine Anfrage. Datenschutz und Aufbewahrung kannst du in der Console unter Data Controls prüfen. "
          +"Der Schlüssel ist unabhängig von Gemini und OpenAI.",12));
    }else{
      content.addView(label("OpenAI-Schlüssel unter platform.openai.com/api-keys. "
         +"OpenAI-API-Nutzung wird unabhängig von ChatGPT abgerechnet.",13));
    }
    content.addView(label("Der Schlüssel wird im Android Keystore verschlüsselt und "
       +"nie in GitHub oder in Backups gespeichert. "
       +"Für öffentlich verteilte Apps wäre ein abgesicherter Server besser.",12));
    EditText e=edit(gemini?"Gemini API-Key (auch neue Auth-Schlüssel)":groq?"Groq API-Key (gsk_…)":"sk-…", "",
        android.text.InputType.TYPE_CLASS_TEXT |
        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
    e.setSingleLine(true);
    // The generic edit helper / single-line mode may reset Android's password
    // transformation. Enforce it last to prevent readable keys in screenshots.
    e.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
    e.setSelectAllOnFocus(false);
    e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    content.addView(e);
    content.addView(label(FitRocketAiSecrets.configured(this,provider)
      ?"Ein Schlüssel für diesen Anbieter ist vorhanden. Du kannst ihn ersetzen."
      :"Noch kein Schlüssel für diesen Anbieter gespeichert.",13));
    ScrollView keyScroll=new ScrollView(this);keyScroll.addView(content);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle(providerName+" einrichten")
        .setView(keyScroll).setPositiveButton("Speichern",null)
        .setNeutralButton("Schlüssel löschen",null).setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->{
      dialog.getButton(-1).setOnClickListener(btn->{
        try{
          FitRocketAiSecrets.set(this,provider,e.getText().toString().trim());
          e.setText("");dialog.dismiss();msg(providerName+"-Schlüssel gespeichert.");
          aiHub();
        }catch(Exception error){msg("Speichern fehlgeschlagen: "+error.getMessage());}
      });
      dialog.getButton(-3).setOnClickListener(btn->
        new AlertDialog.Builder(this).setTitle("Schlüssel entfernen?")
          .setMessage("Nur der "+providerName+"-Schlüssel wird gelöscht. "
             +"Rezepte, Vorlieben und Lebensmittel bleiben erhalten.")
          .setPositiveButton("Entfernen",(d,w)->{
            FitRocketAiSecrets.clear(this,provider);
            if(groq)prefs.edit().putBoolean(FitRocketAiFallback.KEY,false).apply();
            e.setText("");dialog.dismiss();aiHub();
          }).setNegativeButton("Abbrechen",null).show());
    });
    dialog.show();
  }

  private void aiCompose(String mode){
    if(galactic()){galaxyAiMode=mode;galaxyAiAdvanced=false;galaxyAiHub();return;}
    String title="recipe".equals(mode)?"Rezeptidee erstellen":
      "meal".equals(mode)?"Ganzes Gericht beschreiben":"Lebensmittel einschätzen";
    shell("KI-Assistent");
    LinearLayout card=card(Color.WHITE);card.addView(label("✨ "+title,20));
    String example="recipe".equals(mode)
       ?"Was möchtest du essen? Zum Beispiel: proteinreich, vegetarisch, wenig Aufwand, mit Paprika und Reis."
       :"meal".equals(mode)
          ?"Beispiel: Zwei Eierpfannkuchen mit Mehl, Milch, etwas Butter und Marmelade. Schätze alle Zutaten zusammen."
          :"Beispiel: Ein Schoko-Protein-Pudding, etwa 200 g, ungesüßt.";
    card.addView(label(example,14));
    EditText input=new EditText(this);
    input.setHint("Beschreibe dein Essen oder deine Wünsche …");
    input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|
       android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|
       android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    input.setMinLines(4);input.setMaxLines(9);
    input.setPadding(dp(14),dp(12),dp(14),dp(12));
    input.setBackground(shape(Color.rgb(248,243,253),16));
    card.addView(input);
    if("recipe".equals(mode)){
      card.addView(label("Deine Vorlieben: "+
         (prefs.getString("aiPreferences","").isEmpty()?"noch nicht hinterlegt"
           :prefs.getString("aiPreferences","")),12));
      action(card,"Vorlieben bearbeiten",()->aiPreferencesDialog());
    }
    card.addView(label("KI: "+selectedAiProviderName()
      +" · Vorschläge und Nährwerte sind Schätzungen.",13));
    if(FitRocketAiSecrets.GEMINI.equals(selectedAiProvider())&&prefs.getBoolean(FitRocketAiFallback.KEY,false))
      card.addView(label("Groq-Reserve aktiviert: Bei Gemini-Serverfehlern wird dieselbe Anfrage auch an Groq gesendet.",12));
    card.addView(label("Du prüfst alle geschätzten Mengen und Nährwerte, bevor etwas "
      +"in deinem Tagebuch oder Lebensmittelkatalog gespeichert wird.",12));
    action(card,"✨ Vorschlag mit KI erstellen",()->aiSubmit(mode,input.getText().toString()));
    page.addView(card);
    if(!FitRocketAiSecrets.configured(this,selectedAiProvider())){
      LinearLayout key=card(LAV);key.addView(label("🔐 KI noch nicht verbunden",17));
      key.addView(label("Für eine Anfrage benötigst du einen eigenen "
           +selectedAiProviderName()+"-API-Schlüssel.",13));
      action(key,"API-Schlüssel einrichten",()->aiKeyDialog());page.addView(key);
    }
    if("food".equals(mode)){
      LinearLayout manual=card(MINT);
      action(manual,"Lebensmittel ohne KI aus Nährwerten erstellen",()->aiManualFood());
      page.addView(manual);
    }
  }

  private void aiSubmit(String mode,String prompt){
    if(!FitRocketAiSecrets.configured(this,selectedAiProvider())){
      new AlertDialog.Builder(this).setTitle("KI-Schlüssel fehlt")
        .setMessage("Für "+selectedAiProviderName()+" benötigst du einen eigenen API-Schlüssel. "
          +"Für Lebensmittel kannst du Nährwerte auch komplett offline eingeben.")
        .setPositiveButton("Einrichten",(d,w)->aiKeyDialog())
        .setNegativeButton("Abbrechen",null).show();return;
    }
    String preferences=prefs.getString("aiPreferences","");
    if(prompt.trim().length()<5||prompt.length()>1400){
      msg("Bitte eine Beschreibung mit 5–1400 Zeichen eingeben.");return;
    }
    AlertDialog loading=new AlertDialog.Builder(this).setTitle("✨ "+selectedAiProviderName()+" erstellt Vorschlag")
       .setMessage("Rezept oder Lebensmittel werden vorgeschlagen. "
          +"Im nächsten Schritt prüfst du die Schätzung.")
       .setNegativeButton("Abbrechen",(d,w)->{})
       .create();
    final java.util.concurrent.atomic.AtomicBoolean active=new java.util.concurrent.atomic.AtomicBoolean(true);
    final String[] runningProvider={selectedAiProviderName()};
    loading.setOnDismissListener(d->active.set(false));
    loading.show();
    FitRocketAiService.request(this,mode,prompt,preferences,foods,
      new FitRocketAiService.Callback(){
        @Override public boolean isCancelled(){return !active.get()||isFinishing()||isDestroyed();}
        @Override public void onRetry(int attempt,int maximum,long waitMillis){
          if(!isCancelled())loading.setMessage("Vorübergehender Fehler bei "+runningProvider[0]+". Die Anfrage wird nach kurzer Pause erneut versucht (Versuch "+attempt+" von "+maximum+"). Du kannst die Anfrage abbrechen.");
        }
        @Override public void onProviderFallback(){
          if(isCancelled())return;
          runningProvider[0]="Groq";loading.setTitle("✨ Groq erstellt Vorschlag");
          loading.setMessage("Gemini ist derzeit nicht verfügbar. Die aktivierte Groq-Reserve bearbeitet dieselbe Anfrage. Du kannst abbrechen.");
        }
        @Override public void onSuccess(JSONObject result){
          boolean current=active.get();loading.dismiss();
          if(current){if("Groq".equals(runningProvider[0]))msg("Vorschlag von Groq – bitte Zutaten und Nährwerte prüfen.");aiReview(mode,result);}
        }
        @Override public void onFailure(String message){
          boolean current=active.get();loading.dismiss();
          if(current)new AlertDialog.Builder(MainActivity.this).setTitle("KI-Anfrage fehlgeschlagen")
            .setMessage(message).setPositiveButton("OK",null).show();
        }
      });
  }


  private class AiIngredientEditor {
    final JSONObject original;
    final EditText name,grams,kcal,saturated,sugar,protein;
    final CheckBox useCatalog;
    final JSONObject matched;
    final LinearLayout container;

    AiIngredientEditor(JSONObject source,boolean forcedManual,LinearLayout target){
      original=source;
      JSONObject match=forcedManual?null:FitRocketAiRules.matchCatalog(
          source.optString("food_id"),source.optString("name"),foods);
      if(match==null&&!forcedManual)match=FitRocketAiRules.existingByName(source.optString("name"),foods);
      matched=match;
      container=card(Color.WHITE);
      name=edit("Zutat",source.optString("name"),1);container.addView(name);
      grams=edit("Gramm",String.format(Locale.GERMAN,"%.0f",source.optDouble("grams",100)),8194);
      container.addView(label("Menge (g / ml)",12));container.addView(grams);
      if(forcedManual){grams.setText("100");grams.setEnabled(false);}

      if(matched!=null){
        useCatalog=new CheckBox(MainActivity.this);
        useCatalog.setText("FitRocket-Katalog verwenden: "+
            ("basic".equals(matched.optString("status"))?"0 Punkte":"bekannte Nährwerte"));
        useCatalog.setChecked(true);
        container.addView(useCatalog);
        container.addView(label("Bei abweichender Verarbeitung (z. B. Öl, Panade, Zucker) "
            +"Häkchen entfernen und Nährwerte selbst prüfen.",12));
      }else useCatalog=null;
      container.addView(label("Schätzungssicherheit: "+source.optString("confidence","niedrig")+
          " · "+source.optString("note",""),12));
      LinearLayout nutrition=galactic()?new FitRocketGalaxy.Column(MainActivity.this,8):new LinearLayout(MainActivity.this);nutrition.setOrientation(LinearLayout.VERTICAL);
      nutrition.addView(label("Angaben pro 100 g / 100 ml (bitte prüfen)",14));
      kcal=edit("Kalorien",source.optDouble("kcal_100g",0)<0?"":String.format(Locale.GERMAN,"%.1f",source.optDouble("kcal_100g",0)),8194);
      saturated=edit("Gesättigte Fette",source.optDouble("saturated_fat_100g",0)<0?"":String.format(Locale.GERMAN,"%.1f",source.optDouble("saturated_fat_100g",0)),8194);
      sugar=edit("Zucker",source.optDouble("sugar_100g",0)<0?"":String.format(Locale.GERMAN,"%.1f",source.optDouble("sugar_100g",0)),8194);
      protein=edit("Eiweiß",source.optDouble("protein_100g",0)<0?"":String.format(Locale.GERMAN,"%.1f",source.optDouble("protein_100g",0)),8194);
      String[] keys={"Kilokalorien","Gesättigte Fettsäuren (g)","Zucker (g)","Eiweiß (g)"};
      EditText[] fields={kcal,saturated,sugar,protein};
      for(int i=0;i<fields.length;i++){
        nutrition.addView(label(keys[i],12));nutrition.addView(fields[i]);
      }
      nutrition.setVisibility(forcedManual?View.VISIBLE:View.GONE);
      Button expand=button("Nährwerte prüfen / bearbeiten");
      expand.setOnClickListener(v->{
        boolean open=nutrition.getVisibility()==View.VISIBLE;
        nutrition.setVisibility(open?View.GONE:View.VISIBLE);
        expand.setText(open?"Nährwerte prüfen / bearbeiten":"Nährwerte ausblenden");
      });
      container.addView(expand);container.addView(nutrition);
      target.addView(container);
    }

    JSONObject toJson(boolean forceNewName,String targetName) throws JSONException{
      String newName=forceNewName?targetName:name.getText().toString().trim();
      JSONObject x=new JSONObject();
      x.put("name",newName);
      x.put("catalogOptOut",useCatalog!=null&&!useCatalog.isChecked());
      x.put("food_id",useCatalog!=null&&useCatalog.isChecked()?original.optString("food_id"):"");
      x.put("grams",forceNewName?100:num(grams.getText().toString()));
      x.put("kcal_100g",num(kcal.getText().toString()));
      x.put("saturated_fat_100g",num(saturated.getText().toString()));
      x.put("sugar_100g",num(sugar.getText().toString()));
      x.put("protein_100g",num(protein.getText().toString()));
      x.put("confidence",original.optString("confidence","niedrig"));
      x.put("note",original.optString("note",""));
      return x;
    }
  }

  private JSONObject buildAiReview(String mode,JSONObject original,EditText title,
          EditText servings,Spinner group,List<AiIngredientEditor> editors) throws JSONException {
    JSONObject draft=new JSONObject();
    draft.put("title",title.getText().toString().trim());
    draft.put("summary",original.optString("summary"));
    draft.put("instructions",original.optString("instructions"));
    draft.put("minutes",original.optInt("minutes",20));
    draft.put("group",group.getSelectedItem().toString());
    draft.put("servings",("recipe".equals(mode)
        ?FitRocketExpression.integer(servings.getText().toString()):1));
    draft.put("confidence",original.optString("confidence","niedrig"));
    draft.put("uncertainty",original.optString("uncertainty",""));
    JSONArray items=new JSONArray();
    for(AiIngredientEditor editor:editors){
      items.put(editor.toJson("food".equals(mode),draft.optString("title")));
    }
    draft.put("ingredients",items);
    return FitRocketAiRules.validateResponse(draft,mode);
  }

  private void aiReview(String mode,JSONObject output){
    shell("KI-Vorschau");
    LinearLayout hero=card(LAV);
    hero.addView(label("✨ KI-Vorschlag – überprüfe alles",20));
    hero.addView(label("FitRocket berechnet die Punkte selbst. Die Schätzung kann von "
       +"tatsächlichen Mengen und Verpackungswerten deutlich abweichen.",13));
    hero.addView(label("Sicherheit der KI-Einschätzung: "+output.optString("confidence","niedrig"),14));
    if(!output.optString("uncertainty").isEmpty())
      hero.addView(label("Unsicherheiten: "+output.optString("uncertainty"),13));
    page.addView(hero);

    LinearLayout setup=card(Color.WHITE);
    setup.addView(label("Titel",14));
    EditText title=edit("Titel",output.optString("title"),1);setup.addView(title);
    setup.addView(label("Mahlzeitengruppe",14));
    Spinner group=groupSpinner();String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    for(int i=0;i<groups.length;i++)if(groups[i].equals(output.optString("group")))group.setSelection(i);
    setup.addView(group);
    EditText servings=edit("Portionen",String.valueOf(output.optInt("servings",1)),2);
    if("recipe".equals(mode)){
      setup.addView(label("Wie viele Portionen ergeben alle Zutaten zusammen?",13));
      setup.addView(servings);
    }
    page.addView(setup);
    if(bookingGroup!=null && "meal".equals(mode)){
      for(int i=0;i<groups.length;i++)if(groups[i].equals(bookingGroup))group.setSelection(i);
      setup.addView(label("Eintrag für "+bookingGroup+" am "+pretty(
          mealBookingDate()),13));
    }
    JSONArray list=output.optJSONArray("ingredients");
    ArrayList<AiIngredientEditor> editors=new ArrayList<>();
    heading("Zutaten und geschätzte Nährwerte");
    for(int i=0;list!=null&&i<list.length();i++){
      JSONObject item=list.optJSONObject(i);if(item==null)continue;
      editors.add(new AiIngredientEditor(item,"food".equals(mode),page));
    }
    if("recipe".equals(mode) && !output.optString("instructions").isEmpty()){
      LinearLayout prep=card(Color.WHITE);
      prep.addView(label("👩‍🍳 Zubereitung · ca. "+output.optInt("minutes",20)+" Min.",17));
      prep.addView(label(output.optString("instructions"),14));page.addView(prep);
    }
    final TextView points=label("FitRocket berechnet deine Punkte …",19);
    points.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    LinearLayout checkout=card(MINT);checkout.addView(points);
    Runnable update=()->{
      try{
        JSONObject draft=buildAiReview(mode,output,title,servings,group,editors);
        double pp=FitRocketAiRules.pointsPerServingPrecise(draft,foods);
        points.setText(("recipe".equals(mode)?"Pro Portion: ca. ":"Geschätzt: ca. ")+pt(pp)+" FitRocket-Punkte");
      }catch(Exception error){points.setText("Angaben prüfen – Punkte aktuell nicht berechenbar.");}
    };
    TextWatcher watcher=new TextWatcher(){
      public void beforeTextChanged(CharSequence x,int a,int c,int f){}
      public void onTextChanged(CharSequence x,int a,int b,int c){update.run();}
      public void afterTextChanged(Editable x){}
    };
    title.addTextChangedListener(watcher);servings.addTextChangedListener(watcher);
    group.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
      public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){update.run();}
      public void onNothingSelected(android.widget.AdapterView<?> p){}
    });
    for(AiIngredientEditor field:editors){
      for(EditText input:new EditText[]{field.name,field.grams,field.kcal,
          field.saturated,field.sugar,field.protein})input.addTextChangedListener(watcher);
      if(field.useCatalog!=null)field.useCatalog.setOnCheckedChangeListener((x,isChecked)->update.run());
      if(!"food".equals(mode)){
        action(field.container,"− Diese Zutat entfernen",()->{
          editors.remove(field);
          page.removeView(field.container);
          update.run();
        });
      }
    }
    if(!"food".equals(mode)){
      Button addIngredient=button("＋ Fehlende Zutat ergänzen");
      addIngredient.setOnClickListener(v->{
        if(editors.size()>=12){msg("Es sind höchstens 12 Zutaten pro Vorschlag möglich.");return;}
        try{
          JSONObject fresh=new JSONObject();
          fresh.put("name","Neue Zutat");fresh.put("grams",100);fresh.put("food_id","");
          fresh.put("kcal_100g",-1);fresh.put("saturated_fat_100g",-1);
          fresh.put("sugar_100g",-1);fresh.put("protein_100g",-1);
          fresh.put("confidence","niedrig");fresh.put("note","Manuell ergänzt; Nährwerte eingeben");
          AiIngredientEditor field=new AiIngredientEditor(fresh,true,page);
          editors.add(field);
          page.removeView(field.container);
          page.addView(field.container,page.indexOfChild(checkout));
          for(EditText input:new EditText[]{field.name,field.grams,field.kcal,
              field.saturated,field.sugar,field.protein})input.addTextChangedListener(watcher);
          action(field.container,"− Diese Zutat entfernen",()->{
            editors.remove(field);page.removeView(field.container);update.run();
          });
          update.run();
        }catch(Exception e){msg("Zutat konnte nicht hinzugefügt werden.");}
      });
      page.addView(addIngredient);
    }
    update.run();
    checkout.addView(label("Alle Zutaten sind editierbar. Gespeichert wird erst nach deiner Bestätigung.",12));
    if("meal".equals(mode)||"recipe".equals(mode)){
      action(checkout,"🍽 Als Mahlzeit eintragen",()->{
        try{
          JSONObject draft=buildAiReview(mode,output,title,servings,group,editors);
          double score=FitRocketAiRules.pointsPerServingPrecise(draft,foods);
          addMeal(draft.optString("title")+( "recipe".equals(mode)?" (1 Portion)":""),score,
              "AI_MEAL","KI-Schätzung · überprüft",draft.optString("group"));
          // Preserve the reviewed composition for later inspection in the diary.
          if(!meals.isEmpty()){
            JSONObject saved=meals.get(meals.size()-1);
            saved.put("aiIngredients",draft.getJSONArray("ingredients"));
            saved.put("aiUncertainty",draft.optString("uncertainty",""));
            saved.put("aiEstimated",true);
            persist("meals",meals);
          }
          msg("Gericht mit "+score+" geschätzten Punkten eingetragen.");
          afterMealAdded();
        }catch(Exception e){msg("Bitte Zutaten und Nährwerte prüfen: "+e.getMessage());}
      });
    }
    if("recipe".equals(mode)){
      action(checkout,"💾 Rezept dauerhaft speichern",()->{
        try{
          JSONObject draft=buildAiReview(mode,output,title,servings,group,editors);
          int newCount=0;
          JSONArray arr=draft.getJSONArray("ingredients");
          for(int i=0;i<arr.length();i++){
            JSONObject x=arr.getJSONObject(i);
            if(FitRocketAiRules.matchCatalog(x.optString("food_id"),x.optString("name"),foods)==null)newCount++;
          }
          final int count=newCount;
          new AlertDialog.Builder(this).setTitle("Rezept speichern?")
            .setMessage("Das Rezept und "+count+" neue Zutaten werden in deiner lokalen FitRocket-Datenbank gespeichert. "
              +"Schätzwerte können später von echten Produktdaten abweichen.")
            .setPositiveButton("Speichern",(d,w)->{
              try{saveAiRecipe(draft);recipeScreen();msg("Rezept gespeichert.");}
              catch(Exception error){msg("Rezept konnte nicht gespeichert werden: "+error.getMessage());}
            }).setNegativeButton("Abbrechen",null).show();
        }catch(Exception e){msg("Bitte die Zutaten zuerst prüfen: "+e.getMessage());}
      });
    }
    if("food".equals(mode)){
      action(checkout,"💾 Als neues Lebensmittel speichern",()->{
        try{
          JSONObject draft=buildAiReview(mode,output,title,servings,group,editors);
          JSONObject ingredient=draft.getJSONArray("ingredients").getJSONObject(0);
          new AlertDialog.Builder(this).setTitle("Lebensmittel übernehmen?")
            .setMessage("Die Nährwerte dieses Produkts sind KI-Schätzungen. "
              +"Bei abgepackten Lebensmitteln ist das tatsächliche Etikett maßgeblich. "
              +"Möchtest du es nach Prüfung in deine persönliche Lebensmittelliste aufnehmen?")
            .setPositiveButton("Speichern",(d,w)->{
              try{JSONObject food=FitRocketAiRules.newFood(ingredient,"AI");
                JSONObject savedFood=saveAiFood(food);msg("Lebensmittel verfügbar.");foodDialog(savedFood);
              }catch(Exception err){msg("Lebensmittel konnte nicht gespeichert werden.");}
            }).setNegativeButton("Abbrechen",null).show();
        }catch(Exception e){msg("Bitte die Nährwerte prüfen: "+e.getMessage());}
      });
    }
    page.addView(checkout);
  }

  private JSONObject saveAiFood(JSONObject food) throws JSONException{
    JSONObject existing=FitRocketAiRules.existingByName(food.optString("name"),foods);
    if(existing!=null){msg("Bereits vorhanden: "+existing.optString("name"));return existing;}
    JSONArray old=new JSONArray(prefs.getString("aiFoods","[]"));
    if(old.length()>=250)throw new IllegalStateException("Maximal 250 eigene KI-Lebensmittel");
    JSONArray newer=new JSONArray();newer.put(food);
    for(int i=0;i<old.length();i++)newer.put(old.getJSONObject(i));
    if(!prefs.edit().putString("aiFoods",newer.toString()).commit())
      throw new IllegalStateException("Speicherfehler");
    foods.add(0,food);
    return food;
  }

  private void saveAiRecipe(JSONObject edited) throws JSONException{
    JSONArray ingredients=edited.getJSONArray("ingredients");
    JSONArray priorFoods=new JSONArray(prefs.getString("aiFoods","[]"));
    JSONArray priorRecipes=new JSONArray(prefs.getString("savedAiRecipes","[]"));
    if(priorRecipes.length()>=80)throw new IllegalStateException("Maximal 80 eigene Rezepte");
    JSONArray additions=new JSONArray(),links=new JSONArray();
    ArrayList<JSONObject> available=new ArrayList<>(foods);
    for(int i=0;i<ingredients.length();i++){
      JSONObject component=ingredients.getJSONObject(i);
      // The catalog is authoritative. Prefer a verified ID and then exact
      // normalized food name, including foods created earlier in this recipe.
      JSONObject existing=FitRocketAiRules.matchCatalog(
          component.optString("food_id"),component.optString("name"),available);
      if(existing==null)existing=FitRocketAiRules.existingByName(
          component.optString("name"),available);
      boolean override=component.optBoolean("catalogOptOut",false);
      JSONObject linked=existing==null?FitRocketAiRules.newFood(component,"AI"):existing;
      if(existing==null){additions.put(linked);available.add(linked);}
      JSONObject line=new JSONObject();
      line.put("id",linked.getString("id"));
      line.put("grams",component.getDouble("grams"));
      if(override){
        JSONObject n=new JSONObject();
        n.put("kcal",component.getDouble("kcal_100g"));
        n.put("saturatedFat_g",component.getDouble("saturated_fat_100g"));
        n.put("sugar_g",component.getDouble("sugar_100g"));
        n.put("protein_g",component.getDouble("protein_100g"));
        line.put("nutritionOverride",n);
      }
      links.put(line);
    }
    if(priorFoods.length()+additions.length()>250)
      throw new IllegalStateException("Zu viele eigene Lebensmittel");
    JSONObject recipe=new JSONObject();
    recipe.put("id","AIRECIPE"+UUID.randomUUID().toString().replace("-",""));
    recipe.put("name",edited.optString("title"));
    recipe.put("group",edited.optString("group"));
    recipe.put("emoji","✨");
    recipe.put("minutes",Math.max(1,edited.optInt("minutes",20)));
    recipe.put("servings",edited.optInt("servings",1));
    recipe.put("instructions",edited.optString("instructions"));
    recipe.put("ingredients",links);
    recipe.put("notes","Mit KI vorgeschlagen; Nährwerte vor dem Kochen prüfen.");

    JSONArray newFoods=new JSONArray();
    for(int i=0;i<additions.length();i++)newFoods.put(additions.getJSONObject(i));
    for(int i=0;i<priorFoods.length();i++)newFoods.put(priorFoods.getJSONObject(i));
    JSONArray newRecipes=new JSONArray();newRecipes.put(recipe);
    for(int i=0;i<priorRecipes.length();i++)newRecipes.put(priorRecipes.getJSONObject(i));
    if(!prefs.edit().putString("aiFoods",newFoods.toString())
      .putString("savedAiRecipes",newRecipes.toString()).commit())
        throw new IllegalStateException("Rezept konnte nicht gespeichert werden.");
    for(int i=0;i<additions.length();i++)foods.add(0,additions.getJSONObject(i));
    recipes.add(0,recipe);
  }

  private void aiManualFood(){
    shell("Eigenes Lebensmittel");
    LinearLayout content=card(Color.WHITE);
    content.addView(label("🍎 Lebensmittel nach Nährwertetikett erstellen",19));
    content.addView(label("Dafür brauchst du weder Internet noch einen KI-Schlüssel. "
        +"Gib die vier Angaben pro 100 g oder 100 ml vom Produkt ein.",13));
    EditText name=edit("Produktname","",1);content.addView(name);
    EditText kcal=edit("kcal je 100 g / ml","",8194);
    EditText saturated=edit("gesättigte Fette g je 100 g / ml","",8194);
    EditText sugar=edit("Zucker g je 100 g / ml","",8194);
    EditText protein=edit("Eiweiß g je 100 g / ml","",8194);
    for(EditText e:new EditText[]{kcal,saturated,sugar,protein})content.addView(e);
    TextView points=label("Punkte pro 100 g: –",17);content.addView(points);
    Runnable update=()->{
      try{points.setText("FitRocket: "+FitRocketAiRules.points(100,
        num(kcal.getText().toString()),num(saturated.getText().toString()),
        num(sugar.getText().toString()),num(protein.getText().toString()))+" P pro 100 g");}
      catch(Exception e){points.setText("Punkte pro 100 g: Bitte alle Werte eingeben.");}
    };
    TextWatcher watcher=new TextWatcher(){
      public void beforeTextChanged(CharSequence x,int a,int b,int c){}
      public void onTextChanged(CharSequence x,int a,int b,int c){update.run();}
      public void afterTextChanged(Editable x){}
    };
    for(EditText e:new EditText[]{kcal,saturated,sugar,protein})e.addTextChangedListener(watcher);
    action(content,"💾 Lebensmittel speichern",()->{
      try{
        JSONObject item=new JSONObject();
        item.put("name",name.getText().toString().trim());
        item.put("grams",100);item.put("food_id","");
        item.put("kcal_100g",num(kcal.getText().toString()));
        item.put("saturated_fat_100g",num(saturated.getText().toString()));
        item.put("sugar_100g",num(sugar.getText().toString()));
        item.put("protein_100g",num(protein.getText().toString()));
        JSONObject food=FitRocketAiRules.newFood(item,"OWN");
        food.put("source","Deine Nährwertangaben");
        food.put("notes","Selbst eingetragene Nährwerte. Herstellerangaben prüfen.");
        JSONObject savedFood=saveAiFood(food);
        msg("Lebensmittel verfügbar.");
        foodDialog(savedFood);
      }catch(Exception error){msg("Bitte den Namen und alle vier Nährwerte korrekt eingeben.");}
    });
    page.addView(content);
  }


  /** Private per-recipe images, never user-supplied filesystem paths. */
  private File recipePhotoFile(String name){
    if(name==null||!name.matches("[A-Za-z0-9_-]{1,100}\\.jpg"))
      throw new IllegalArgumentException("Ungültiger Bildname");
    File dir=new File(getFilesDir(),"recipe_photos");
    if(!dir.exists()&&!dir.mkdirs())throw new IllegalStateException("Bildordner fehlt");
    return new File(dir,name);
  }
  private String storeRecipePhoto(JSONObject recipe,String encoded) throws IOException{
    byte[] bytes=android.util.Base64.decode(encoded,android.util.Base64.DEFAULT);
    if(bytes.length<20||bytes.length>900000)throw new IOException("Ungültige Bildgröße");
    String filename="r"+UUID.randomUUID().toString().replace("-","")+".jpg";
    try(FileOutputStream out=new FileOutputStream(recipePhotoFile(filename))){
      out.write(bytes);out.getFD().sync();
    }
    return filename;
  }
  private void pruneRecipePhotos(){
    try{
      HashSet<String> keep=new HashSet<>();
      JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]"));
      for(int i=0;i<saved.length();i++){
        JSONObject recipe=saved.optJSONObject(i);
        if(recipe!=null&&recipe.has("imageFile"))keep.add(recipe.optString("imageFile"));
      }
      File[] all=new File(getFilesDir(),"recipe_photos").listFiles();
      if(all!=null)for(File image:all)
        if(image.isFile()&&!keep.contains(image.getName()))image.delete();
    }catch(Exception ignored){}
  }
  private void migrateRecipePhotos(){
    try{
      JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]"));boolean changed=false;
      for(int i=0;i<saved.length();i++){
        JSONObject recipe=saved.optJSONObject(i);
        if(recipe!=null&&recipe.has("imageData")){
          try{
            recipe.put("imageFile",storeRecipePhoto(recipe,recipe.optString("imageData")));
            recipe.remove("imageData");changed=true;
          }catch(Exception ignored){}
        }
      }
      if(changed)prefs.edit().putString("savedAiRecipes",saved.toString()).commit();
    }catch(Exception ignored){}
  }
  private String pendingRecipeImageId=null;
  private void showRecipeImage(LinearLayout parent,String uri){tryShowRecipeImage(parent,uri);}
  private boolean tryShowRecipeImage(LinearLayout parent,String uri){
    if(uri==null||uri.isEmpty())return false;
    try{
      ImageView picture=new ImageView(this);
      if(uri.length()>24*1024*1024)return false;
      try(InputStream source=uri.startsWith("local:")?new FileInputStream(recipePhotoFile(uri.substring(6))):uri.startsWith("content:")?getContentResolver().openInputStream(Uri.parse(uri)):new ByteArrayInputStream(android.util.Base64.decode(uri,android.util.Base64.DEFAULT))){
        if(source==null)return false;ByteArrayOutputStream data=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int count;
        while((count=source.read(buffer))!=-1){data.write(buffer,0,count);if(data.size()>16*1024*1024)return false;}
        byte[] image=data.toByteArray();if(image.length<20)return false;
        BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(image,0,image.length,options);
        if(options.outWidth<1||options.outHeight<1)return false;options.inJustDecodeBounds=false;
        while(Math.max(options.outWidth,options.outHeight)/Math.max(1,options.inSampleSize)>1400)options.inSampleSize=Math.max(1,options.inSampleSize)*2;
        picture.setImageBitmap(BitmapFactory.decodeByteArray(image,0,image.length,options));
      }
      if(picture.getDrawable()==null)return false;
      picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
      if(galactic()){picture.setBackground(FitRocketGalaxy.surface(this,18));picture.setClipToOutline(true);}
      parent.addView(picture,new LinearLayout.LayoutParams(-1,dp(150)));return true;
    }catch(Exception ignored){return false;}
  }
  private void galaxyRecipePicture(LinearLayout parent,JSONObject recipe,int height){
    boolean added=false;
    if(recipe.has("imageFile"))added=tryShowRecipeImage(parent,"local:"+recipe.optString("imageFile"));
    if(!added&&recipe.has("imageData"))added=tryShowRecipeImage(parent,recipe.optString("imageData"));
    if(!added&&recipe.has("imageUri"))added=tryShowRecipeImage(parent,recipe.optString("imageUri"));
    if(!added){int tile=FitRocketGalaxy.photoTile(recipe.optString("name"));
      if(tile>=0){FitRocketGalaxy.Photo photo=new FitRocketGalaxy.Photo(this,tile);photo.setContentDescription("Serviervorschlag: "+recipe.optString("name"));parent.addView(photo,new LinearLayout.LayoutParams(-1,dp(height)));}
      else {ImageView placeholder=new ImageView(this);placeholder.setImageDrawable(FitRocketGalaxy.icon(this,"cookbook",FitRocketGalaxy.GOLD,46));placeholder.setScaleType(ImageView.ScaleType.CENTER);placeholder.setBackground(FitRocketGalaxy.selected(this,18));placeholder.setContentDescription("Rezeptbild: "+recipe.optString("name"));parent.addView(placeholder,new LinearLayout.LayoutParams(-1,dp(height)));}
    }
    View image=parent.getChildAt(parent.getChildCount()-1);image.getLayoutParams().height=dp(height);image.setTag("galaxy-recipe-image:"+recipe.optString("id"));
  }
  private void saveOwnRecipe(JSONObject recipe){
    try{
      JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]")),next=new JSONArray();
      next.put(recipe);
      for(int i=0;i<saved.length();i++){
        JSONObject item=saved.optJSONObject(i);
        if(item!=null&&!item.optString("id").equals(recipe.optString("id")))next.put(item);
      }
      prefs.edit().putString("savedAiRecipes",next.toString()).apply();
      loadRecipes();recipeScreen();
    }catch(Exception e){msg("Rezept konnte nicht gespeichert werden.");}
  }
  private void editOwnRecipe(JSONObject existing){
    final JSONObject source=existing==null?new JSONObject():existing;
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(17),dp(9),dp(17),dp(9));
    EditText name=edit("Rezeptname",source.optString("name"),1);form.addView(name);
    EditText ingredients=edit("Zutaten mit Mengenangaben (eine pro Zeile)",source.optString("manualIngredients"),1);
    ingredients.setSingleLine(false);ingredients.setMinLines(5);form.addView(ingredients);
    EditText steps=edit("Zubereitung",source.optString("instructions"),1);
    steps.setSingleLine(false);steps.setMinLines(5);form.addView(steps);
    EditText minutes=edit("Zubereitungszeit in Minuten",String.valueOf(source.optInt("minutes",25)),2);form.addView(minutes);
    EditText servings=edit("Portionen",String.valueOf(source.optInt("servings",2)),2);form.addView(servings);
    EditText points=edit("Punkte je Portion (nur falls Zutat unbekannt)",
      source.has("manualPoints")?String.valueOf(source.optDouble("manualPoints")):"",8194);form.addView(points);
    Spinner category=groupSpinner();form.addView(category);
    String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    for(int i=0;i<groups.length;i++)if(groups[i].equals(source.optString("group")))category.setSelection(i);
    EditText cookbookFolder=edit("Kochbuch-Kategorie",
      source.optString("cookbookCategory",source.optString("group","Sonstiges")),1);
    form.addView(label("Kochbuch-Kategorie, z. B. Vegetarisch oder Lieblingsrezepte",13));
    form.addView(cookbookFolder);
    form.addView(label("Schreibe z. B. 250 g Tomaten. Katalog-Zutaten werden automatisch pro Portion berechnet; echte ZeroPoints bleiben 0.",12));
    ScrollView scroll=new ScrollView(this);scroll.addView(form);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle(existing==null?"Eigenes Rezept erstellen":"Rezept bearbeiten")
       .setView(scroll).setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(button->{
      try{
        String title=name.getText().toString().trim(),items=ingredients.getText().toString().trim(),
            instructions=steps.getText().toString().trim();
        int time=FitRocketExpression.integer(minutes.getText().toString()),portion=FitRocketExpression.integer(servings.getText().toString());
        if(title.isEmpty()||items.isEmpty()||instructions.isEmpty()||time<1||time>1440||portion<1||portion>20)
          throw new IllegalArgumentException();
        JSONObject recipe=new JSONObject(source.toString());
        recipe.put("id",source.optString("id","").isEmpty()?"OWN"+UUID.randomUUID().toString().replace("-",""):source.optString("id"));
        recipe.put("name",title);recipe.put("manualIngredients",items);
        recipe.put("instructions",instructions);recipe.put("minutes",time);recipe.put("servings",portion);
        String folder=cookbookFolder.getText().toString().trim();
        if(folder.length()<1||folder.length()>40)throw new IllegalArgumentException();
        recipe.put("cookbookCategory",folder);
        recipe.put("group",groups[category.getSelectedItemPosition()]);
        recipe.put("emoji","🍽");
        try{
          JSONArray linked=FitRocketRecipe.linkManualIngredients(items,foods);
          recipe.put("ingredients",linked);
          recipe.remove("manualPoints");
          FitRocketRecipe.pointsPerServingPrecise(recipe,foods);
        }catch(IllegalArgumentException missing){
          if(points.getText().toString().trim().isEmpty()){
            msg(missing.getMessage()+". Ergänze die Zutat im Katalog oder gib geprüfte Punkte pro Portion ein.");
            return;
          }
          double score=FitRocketPointLedger.validPoints(num(points.getText().toString().trim()));
          // If the user changed ONLY the number of portions, preserve total
          // dish points and recompute the new per-portion value automatically.
          if(source.has("manualPoints")&&source.optInt("servings",portion)!=portion
             &&Math.abs(score-source.optDouble("manualPoints"))<0.00001){
            score=FitRocketRecipe.rescaleManualPoints(score,source.optInt("servings",portion),portion);
          }
          if(score==0)throw new IllegalArgumentException("Unbekannte Zutaten dürfen nicht pauschal als ZeroPoints bewertet werden.");
          recipe.put("manualPoints",score);
          recipe.put("ingredients",new JSONArray());
          recipe.put("notes","Manuelle Punkte: "+missing.getMessage());
        }
        dialog.dismiss();saveOwnRecipe(recipe);
        new AlertDialog.Builder(this).setTitle("Gerichtfoto").setMessage("Möchtest du ein Foto für dieses Rezept auswählen?")
          .setPositiveButton("Foto auswählen",(d,w)->selectRecipePhoto(recipe.optString("id")))
          .setNegativeButton("Später",null).show();
      }catch(Exception e){msg("Bitte Name, Zutaten, Zubereitung, Zeit, Portionen und Punkte gültig eingeben.");}
    }));
    dialog.show();
  }
  private void selectRecipePhoto(String id){
    pendingRecipeImageId=id;
    new AlertDialog.Builder(this).setTitle("Rezeptfoto hinzufügen")
      .setItems(new String[]{"📷 Foto mit Kamera aufnehmen","🖼 Bild aus Galerie wählen"},(dialog,choice)->{
        if(choice==0){
          Intent camera=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
          try{startActivityForResult(camera,85);}catch(Exception e){msg("Keine Kamera-App gefunden.");}
        }else{
          Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);
          pick.setType("image/*");pick.addCategory(Intent.CATEGORY_OPENABLE);
          startActivityForResult(pick,84);
        }
      }).show();
  }
  private String encodedRecipePhoto(InputStream stream) throws IOException {
    // Cap encoded input before decoding to prevent out-of-memory on large camera photos.
    ByteArrayOutputStream raw=new ByteArrayOutputStream();
    byte[] block=new byte[8192];int read;
    while((read=stream.read(block))!=-1){
      raw.write(block,0,read);
      if(raw.size()>16*1024*1024)throw new IOException("Bild zu groß (max. 16 MB)");
    }
    byte[] source=raw.toByteArray();
    android.graphics.BitmapFactory.Options options=new android.graphics.BitmapFactory.Options();
    options.inJustDecodeBounds=true;
    android.graphics.BitmapFactory.decodeByteArray(source,0,source.length,options);
    if(options.outWidth<1||options.outHeight<1)throw new IOException("Ungültiges Bild");
    options.inJustDecodeBounds=false;
    options.inSampleSize=1;
    while(Math.max(options.outWidth,options.outHeight)/options.inSampleSize>1400)
      options.inSampleSize*=2;
    android.graphics.Bitmap bitmap=android.graphics.BitmapFactory.decodeByteArray(source,0,source.length,options);
    if(bitmap==null)throw new IOException("Bild konnte nicht geöffnet werden");
    float scale=Math.min(1f,960f/Math.max(bitmap.getWidth(),bitmap.getHeight()));
    if(scale<1f){
      android.graphics.Bitmap reduced=android.graphics.Bitmap.createScaledBitmap(bitmap,
          Math.max(1,Math.round(bitmap.getWidth()*scale)),
          Math.max(1,Math.round(bitmap.getHeight()*scale)),true);
      if(reduced!=bitmap)bitmap.recycle();
      bitmap=reduced;
    }
    ByteArrayOutputStream encoded=new ByteArrayOutputStream();
    int quality=75;
    do{
      encoded.reset();
      if(!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG,quality,encoded))
        throw new IOException("Bild konnte nicht komprimiert werden");
      quality-=10;
    }while(encoded.size()>850000&&quality>=35);
    bitmap.recycle();
    if(encoded.size()>850000)throw new IOException("Bild zu groß");
    return android.util.Base64.encodeToString(encoded.toByteArray(),android.util.Base64.NO_WRAP);
  }
  private void applyRecipePhoto(String encoded){
    try{
      JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]"));
      boolean found=false;
      for(int i=0;i<saved.length();i++){
        JSONObject item=saved.optJSONObject(i);
        if(item!=null&&item.optString("id").equals(pendingRecipeImageId)){
          item.put("imageFile",storeRecipePhoto(item,encoded));
          item.remove("imageData");item.remove("imageUri");found=true;
        }
      }
      if(!found)throw new IllegalArgumentException("Rezept nicht gefunden");
      if(!prefs.edit().putString("savedAiRecipes",saved.toString()).commit())throw new IOException("Speichern fehlgeschlagen");
      pendingRecipeImageId=null;pruneRecipePhotos();loadRecipes();recipeScreen();
    }catch(Exception e){msg("Rezeptfoto konnte nicht gespeichert werden.");}
  }
  private java.net.URL validatedRecipeUrl(String raw) throws Exception{
    java.net.URL url=new java.net.URL(raw);
    if(!"https".equalsIgnoreCase(url.getProtocol())||url.getUserInfo()!=null||
       (url.getPort()!=-1&&url.getPort()!=443))
      throw new IllegalArgumentException("Nur öffentliche HTTPS-Adressen erlaubt");
    String host=url.getHost().toLowerCase(Locale.ROOT);
    if(host.isEmpty()||host.equals("localhost")||host.endsWith(".local")||host.endsWith(".internal"))
      throw new IllegalArgumentException("Lokale Adressen werden nicht importiert");
    for(java.net.InetAddress address:java.net.InetAddress.getAllByName(host)){
      if(address.isAnyLocalAddress()||address.isLoopbackAddress()||address.isLinkLocalAddress()||
         address.isSiteLocalAddress()||address.isMulticastAddress())
        throw new IllegalArgumentException("Private Netzwerkadresse nicht zulässig");
    }
    return url;
  }
  private void importRecipeLink(){
    EditText link=edit("https://...","",1);
    new AlertDialog.Builder(this).setTitle("Rezept über URL importieren")
      .setMessage("Unterstützt Rezeptseiten mit Recipe-JSON-LD. Angaben vor dem Speichern überprüfen.")
      .setView(link).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Abrufen",(d,w)->{
        String url=link.getText().toString().trim();
        if(!url.startsWith("https://")){msg("Bitte eine HTTPS-Rezeptadresse eingeben.");return;}
        new Thread(()->{
          try{
            java.net.HttpURLConnection conn=(java.net.HttpURLConnection)validatedRecipeUrl(url).openConnection();
            conn.setConnectTimeout(8000);conn.setReadTimeout(8000);conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent","FitRocket/0.15.9 (Recipe Import)");
            if(conn.getResponseCode()!=200)throw new IOException("HTTP "+conn.getResponseCode());
            String html;
            try(InputStream stream=conn.getInputStream()){
              byte[] buffer=new byte[4096];ByteArrayOutputStream out=new ByteArrayOutputStream();int len;
              while((len=stream.read(buffer))!=-1){out.write(buffer,0,len);if(out.size()>750000)throw new IOException("Seite zu groß");}
              html=new String(out.toByteArray(),StandardCharsets.UTF_8);
            }finally{conn.disconnect();}
            java.util.regex.Matcher matches=java.util.regex.Pattern.compile(
              "<script[^>]*type=[\\\"']application/ld\\+json[\\\"'][^>]*>([\\s\\S]*?)</script>",
              java.util.regex.Pattern.CASE_INSENSITIVE).matcher(html);
            JSONObject found=null;
            while(matches.find()&&found==null){
              try{
                String raw=matches.group(1).trim();
                Object obj=raw.startsWith("[")?new JSONArray(raw):new JSONObject(raw);
                found=findLinkedRecipe(obj);
              }catch(Exception ignored){}
            }
            if(found==null)throw new IOException("Keine strukturierten Rezeptdaten gefunden");
            JSONObject recipe=found;
            runOnUiThread(()->{
              try{
                JSONArray raw=recipe.optJSONArray("recipeIngredient");
                StringBuilder ingredientText=new StringBuilder();
                if(raw!=null)for(int i=0;i<raw.length();i++)ingredientText.append(raw.optString(i)).append("\n");
                Object directions=recipe.opt("recipeInstructions");
                String directionsText=directions instanceof String?(String)directions:"";
                if(directions instanceof JSONArray){JSONArray arr=(JSONArray)directions;StringBuilder b=new StringBuilder();
                  for(int i=0;i<arr.length();i++){JSONObject step=arr.optJSONObject(i);
                    b.append(step!=null?step.optString("text"):arr.optString(i)).append("\n");}directionsText=b.toString();}
                JSONObject draft=new JSONObject();
                draft.put("name",recipe.optString("name"));draft.put("manualIngredients",ingredientText.toString());
                draft.put("instructions",directionsText);
                draft.put("minutes",recipeMinutes(recipe));
                draft.put("servings",recipeServings(recipe));
                draft.put("sourceUrl",url);
                if(FitRocketAiSecrets.configured(this,selectedAiProvider())){
                  String details="Analysiere dieses extern importierte Rezept und schätze die Nährwerte pro 100 g jeder Zutat. " +
                    "Übernimm die Zutatenmengen, erfinde keine zusätzlichen Zutaten. " +
                    "Rezept: "+draft.optString("name")+"; Zutaten: "+draft.optString("manualIngredients")+
                    "; Zubereitung: "+draft.optString("instructions");
                  if(details.length()>1400){
                    msg("Für die KI ist dieses Rezept zu lang. Der vollständige Import bleibt in der Bearbeitungsmaske erhalten.");
                    editOwnRecipe(draft);
                  }else aiSubmit("recipe",details);
                }else{
                  msg("Keine KI eingerichtet: Rezept wird zur manuellen Prüfung geöffnet.");
                  editOwnRecipe(draft);
                }
              }catch(Exception e){msg("Rezeptdaten konnten nicht übernommen werden.");}
            });
          }catch(Exception error){runOnUiThread(()->msg("Import nicht möglich: "+error.getMessage()));}
        }).start();
      }).show();
  }
  /** Read schema.org quantities without inventing 2 portions / 25 minutes. */
  private int recipeServings(JSONObject recipe){
    String text=recipe.optString("recipeYield","1");
    JSONArray array=recipe.optJSONArray("recipeYield");
    if(array!=null&&array.length()>0)text=array.optString(0,"1");
    java.util.regex.Matcher match=java.util.regex.Pattern.compile("\\d+").matcher(text);
    if(match.find())try{return Math.max(1,Math.min(20,Integer.parseInt(match.group())));}
    catch(Exception ignored){}
    return 1;
  }
  private int recipeMinutes(JSONObject recipe){
    String value=recipe.optString("totalTime","");
    if(value.isEmpty())value=recipe.optString("cookTime",recipe.optString("prepTime",""));
    try{
      long minutes=java.time.Duration.parse(value).toMinutes();
      if(minutes>0&&minutes<=1440)return (int)minutes;
    }catch(Exception ignored){}
    return 25; // fallback only when source has no parseable duration
  }
  private JSONObject findLinkedRecipe(Object node){
    if(node instanceof JSONArray){
      JSONArray arr=(JSONArray)node;
      for(int i=0;i<arr.length();i++){JSONObject r=findLinkedRecipe(arr.opt(i));if(r!=null)return r;}
    }else if(node instanceof JSONObject){
      JSONObject obj=(JSONObject)node;Object type=obj.opt("@type");
      if("Recipe".equalsIgnoreCase(String.valueOf(type))||(type instanceof JSONArray&&((JSONArray)type).toString().contains("Recipe")))return obj;
      JSONObject r=findLinkedRecipe(obj.opt("@graph"));if(r!=null)return r;
    }
    return null;
  }

  private JSONObject recipeCategoryOverrides(){
    try{return new JSONObject(prefs.getString("recipeCategoryOverrides","{}"));}
    catch(Exception e){return new JSONObject();}
  }
  private String cookbookCategory(JSONObject recipe){
    String id=recipe.optString("id");
    if(recipe.has("cookbookCategory"))return recipe.optString("cookbookCategory","Sonstiges");
    return recipeCategoryOverrides().optString(id,recipe.optString("group","Sonstiges"));
  }
  private void assignRecipeCategory(JSONObject recipe){
    EditText input=edit("Kategorie, z. B. Low Carb",cookbookCategory(recipe),1);
    new AlertDialog.Builder(this).setTitle("Rezeptkategorie festlegen").setView(input)
      .setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",(d,w)->{
        String category=input.getText().toString().trim();
        if(category.isEmpty()||category.length()>40){msg("Kategorie muss 1 bis 40 Zeichen haben.");return;}
        try{
          String id=recipe.optString("id");
          if(id.startsWith("OWN")||id.startsWith("AIRECIPE")){
            JSONObject edited=new JSONObject(recipe.toString());
            edited.put("cookbookCategory",category);
            saveOwnRecipe(edited);
          }else{
            JSONObject mapping=recipeCategoryOverrides();
            mapping.put(id,category);
            prefs.edit().putString("recipeCategoryOverrides",mapping.toString()).apply();
            recipeScreen();
          }
        }catch(Exception e){msg("Kategorie konnte nicht gespeichert werden.");}
      }).show();
  }
  private void hideStandardRecipe(JSONObject recipe){
    new AlertDialog.Builder(this).setTitle("Standardrezept entfernen?")
      .setMessage("Dieses Rezept wird aus deinem Kochbuch ausgeblendet. Du kannst alle Standardrezepte später wiederherstellen.")
      .setNegativeButton("Abbrechen",null)
      .setPositiveButton("Ausblenden",(d,w)->{
        try{
          JSONArray hidden=new JSONArray(prefs.getString("hiddenStandardRecipes","[]"));
          String id=recipe.optString("id");
          boolean exists=false;
          for(int i=0;i<hidden.length();i++)if(id.equals(hidden.optString(i)))exists=true;
          if(!exists)hidden.put(id);
          prefs.edit().putString("hiddenStandardRecipes",hidden.toString()).apply();
          loadRecipes();recipeScreen();
        }catch(Exception e){msg("Rezept konnte nicht ausgeblendet werden.");}
      }).show();
  }
  private void chooseCookbookCategory(){
    java.util.TreeSet<String> categories=new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for(JSONObject recipe:recipes)categories.add(cookbookCategory(recipe));
    java.util.ArrayList<String> choices=new java.util.ArrayList<>();
    choices.add("Alle");
    choices.addAll(categories);
    new AlertDialog.Builder(this).setTitle("Kochbuch filtern")
      .setSingleChoiceItems(choices.toArray(new String[0]),choices.indexOf(recipeFilter),(d,which)->{
        recipeFilter=choices.get(which);d.dismiss();recipeScreen();
      }).setNegativeButton("Abbrechen",null).show();
  }
  /** Delete only user-owned recipes. Bundled recipe assets are never changed. */
  private void confirmDeleteOwnRecipe(JSONObject recipe){
    final String id=recipe.optString("id","");
    if(!(id.startsWith("OWN")||id.startsWith("AIRECIPE")))return;
    new AlertDialog.Builder(this).setTitle("Eigenes Rezept löschen?")
      .setMessage("„"+recipe.optString("name")+"“ dauerhaft aus deinem Kochbuch entfernen? "+
        "Bereits gebuchte Tagebucheinträge bleiben erhalten.")
      .setNegativeButton("Abbrechen",null)
      .setPositiveButton("Löschen",(dialog,which)->{
        try{
          JSONArray saved=new JSONArray(prefs.getString("savedAiRecipes","[]"));
          JSONArray remaining=new JSONArray();boolean found=false;
          for(int i=0;i<saved.length();i++){
            JSONObject entry=saved.optJSONObject(i);
            if(entry==null)continue;
            if(id.equals(entry.optString("id"))){found=true;continue;}
            remaining.put(entry);
          }
          if(!found){msg("Rezept wurde nicht gefunden.");return;}
          if(!prefs.edit().putString("savedAiRecipes",remaining.toString()).commit()){
            msg("Rezept konnte nicht gelöscht werden.");return;
          }
          pruneRecipePhotos();loadRecipes();recipeScreen();msg("Rezept gelöscht.");
        }catch(Exception error){msg("Rezept konnte nicht gelöscht werden.");}
      }).show();
  }

  /** Refuse silently imported legacy 0-point recipes with unverified ingredients. */
  private double recipePoints(JSONObject recipe){
    if(recipe.has("manualPoints")){
      double score=FitRocketPointLedger.validPoints(recipe.optDouble("manualPoints",Double.NaN));
      JSONArray lines=recipe.optJSONArray("ingredients");
      if(score==0&&(lines==null||lines.length()==0))
        throw new IllegalArgumentException("Alt-Rezept mit ungeprüften 0 Punkten – bitte bearbeiten");
      return score;
    }
    return FitRocketRecipe.pointsPerServingPrecise(recipe,foods);
  }
  private void recipeScreen(){
    if(galactic()){galaxyRecipeScreen();return;}
    shell("Kochbuch");
    page.addView(label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",13));
    LinearLayout intro=card(Color.rgb(255,249,239));
    intro.addView(label("🍲 Heute etwas Leckeres kochen?",19));
    intro.addView(label("FitRocket-Rezepte und deine selbst gespeicherten KI-Rezepte – mit Zutaten und geschätzten Punkten.",13));
    action(intro,"✨ Neues Rezept mit KI erstellen",()->aiCompose("recipe"));
    action(intro,"📝 Eigenes Rezept anlegen",()->editOwnRecipe(null));
    action(intro,"🔗 Rezept aus einem Link importieren",()->importRecipeLink());
    page.addView(intro);
    LinearLayout filters=card(dark()?Color.rgb(35,42,59):Color.rgb(240,246,255));
    action(filters,"🗂 Kategorie: "+recipeFilter+" · Filter auswählen",()->chooseCookbookCategory());
    action(filters,"↩ Standardrezepte wiederherstellen",()->new AlertDialog.Builder(this)
      .setTitle("Alle Standardrezepte wiederherstellen?")
      .setPositiveButton("Wiederherstellen",(d,w)->{
        prefs.edit().remove("hiddenStandardRecipes").apply();loadRecipes();recipeScreen();
      }).setNegativeButton("Abbrechen",null).show());
    page.addView(filters);
    int count=0;
    for(JSONObject recipe:recipes){
      String category=cookbookCategory(recipe);
      if(!"Alle".equals(recipeFilter)&&!recipeFilter.equalsIgnoreCase(category))continue;
      double points=Double.NaN;
      String recipeError="";
      try{points=recipePoints(recipe);}
      catch(Exception e){recipeError=e.getMessage()==null?"Zutaten prüfen":e.getMessage();}
      LinearLayout row=card(Color.WHITE);
      if(recipe.has("imageFile"))showRecipeImage(row,"local:"+recipe.optString("imageFile"));
      else if(recipe.has("imageData"))showRecipeImage(row,recipe.optString("imageData"));
      else if(recipe.has("imageUri"))showRecipeImage(row,recipe.optString("imageUri"));
      LinearLayout nameRow=new LinearLayout(this);nameRow.setOrientation(LinearLayout.HORIZONTAL);nameRow.setGravity(Gravity.CENTER_VERTICAL);
      TextView name=label(recipe.optString("emoji","🍽")+"  "+recipe.optString("name"),17);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
      nameRow.addView(name,new LinearLayout.LayoutParams(0,-2,1));
      nameRow.addView(chip(Double.isFinite(points)?"ca. "+pt(points)+" P":"Prüfen",points==0?MINT:PEACH));
      row.addView(nameRow);
      row.addView(label(category+" · "+recipe.optInt("minutes")+" Min. · "+
          recipe.optInt("servings")+" Portion(en)",13));
      if(!recipeError.isEmpty())row.addView(label("⚠ Nicht berechenbar: "+recipeError,12));
      action(row,"Rezept & Zutaten ansehen ›",()->recipeDialog(recipe));
      action(row,"🗂 Kategorie ändern",()->assignRecipeCategory(recipe));
      if(!recipe.optString("id").startsWith("OWN")&&!recipe.optString("id").startsWith("AIRECIPE"))
        action(row,"🗑 Standardrezept ausblenden",()->hideStandardRecipe(recipe));
      if(recipe.optString("id").startsWith("OWN"))action(row,"✏️ Bearbeiten",()->editOwnRecipe(recipe));
      if(recipe.optString("id").startsWith("OWN")||recipe.optString("id").startsWith("AIRECIPE"))
        action(row,"🗑 Eigenes Rezept löschen",()->confirmDeleteOwnRecipe(recipe));
      if(recipe.optString("id").startsWith("OWN")||recipe.optString("id").startsWith("AIRECIPE"))
        action(row,"📷 Rezeptfoto wählen / ändern",()->selectRecipePhoto(recipe.optString("id")));
      if(recipe.optString("id").startsWith("OWN")||recipe.optString("id").startsWith("AIRECIPE")){
        row.setContentDescription(recipe.optString("name")+
          ". Nach links wischen zum Löschen, anschließend bestätigen.");
        attachSwipeDelete(row,()->confirmDeleteOwnRecipe(recipe));
      }
      page.addView(row);count++;
    }
    if(count==0)page.addView(label("Für diese Kategorie sind noch keine Rezeptideen vorhanden.",14));
  }
  private void recipeDialog(JSONObject recipe){
    double points;
    try{points=recipePoints(recipe);}
    catch(Exception e){msg("Für dieses Rezept fehlen Nährwerte.");return;}
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(8),dp(20),dp(8));
    content.addView(label(recipe.optString("emoji","🍽")+" "+
        recipe.optString("name")+" · ca. "+pt(points)+" P pro Portion",18));
    content.addView(label("Zutaten für "+recipe.optInt("servings")+" Portion(en):",15));
    content.addView(label(recipe.has("manualIngredients")?recipe.optString("manualIngredients"):FitRocketRecipe.ingredients(recipe,foods),14));
    content.addView(label("Zubereitung",16));
    content.addView(label(recipe.optString("instructions"),14));
    content.addView(label("Wie viele Portionen möchtest du eintragen?",13));
    EditText amount=edit("Portionen","1",2);content.addView(amount);
    Spinner meal=groupSpinner();String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    for(int i=0;i<groups.length;i++)if(groups[i].equals(recipe.optString("group")))meal.setSelection(i);
    content.addView(label("Mahlzeit",13));content.addView(meal);
    content.addView(label("Die Zutaten und Portionen sind Vorschläge. Ergänzungen wie weitere Soßen, Butter oder Öl separat eintragen.",12));
    ScrollView scroll=new ScrollView(this);scroll.addView(content);
    final double pts=points;
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Rezeptvorschlag").setView(scroll)
      .setPositiveButton("Zum Tagebuch",null).setNegativeButton("Schließen",null).create();
    View.OnClickListener bookRecipe=btn->{
      try{
        int count=FitRocketExpression.integer(amount.getText().toString());
        if(count<1||count>10||pts*count>2000)throw new IllegalArgumentException();
        addMeal(recipe.optString("name")+" × "+count+" Portion(en)",pts*count,
            recipe.optString("id"),"FitRocket-Rezept",meal.getSelectedItem().toString());
        d.dismiss();afterMealAdded();
      }catch(Exception e){msg("Bitte eine gültige Anzahl Portionen eingeben.");}
    };
    d.setOnShowListener(v->d.getButton(-1).setOnClickListener(bookRecipe));
    if(galactic()){
      scroll.removeView(content);shell("Rezeptdetails");galaxyBack=()->recipeScreen();content.setPadding(0,0,0,dp(9));
      galaxyDetail=recipe;galaxyDetailForm=content;galaxyDetailKind="recipe";
      content.removeAllViews();TextView name=label(recipe.optString("name"),20);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);content.addView(name);
      content.addView(chip(pt(points)+" Punkte / Portion",LAV));
      content.addView(label("Portionen",14));content.addView(galaxyStepper(amount,1,10,1));
      LinearLayout tabs=new FitRocketGalaxy.Row(this);Button ingredients=button("Zutaten"),preparation=button("Zubereitung");
      tabs.addView(ingredients,new LinearLayout.LayoutParams(0,galaxyControl(43),1));tabs.addView(preparation,new LinearLayout.LayoutParams(0,galaxyControl(43),1));content.addView(tabs);
      TextView details=label("Zutaten für "+recipe.optInt("servings")+" Portion(en):\n"+(recipe.has("manualIngredients")?recipe.optString("manualIngredients"):FitRocketRecipe.ingredients(recipe,foods)),14);content.addView(details);
      ingredients.setBackground(FitRocketGalaxy.selected(this,16));
      ingredients.setOnClickListener(v->{details.setText("Zutaten für "+recipe.optInt("servings")+" Portion(en):\n"+(recipe.has("manualIngredients")?recipe.optString("manualIngredients"):FitRocketRecipe.ingredients(recipe,foods)));ingredients.setBackground(FitRocketGalaxy.selected(this,16));preparation.setBackground(FitRocketGalaxy.surface(this,16));});
      preparation.setOnClickListener(v->{details.setText(recipe.optString("instructions"));preparation.setBackground(FitRocketGalaxy.selected(this,16));ingredients.setBackground(FitRocketGalaxy.surface(this,16));});
      content.addView(label("Mahlzeit",13));content.addView(meal);content.addView(label("Ergänzungen wie Soßen oder Öl separat eintragen.",12));
      galaxyRecipePicture(page,recipe,190);
      page.addView(content);Button book=button("Zum Tagebuch");FitRocketGalaxy.styleButton(book,true);page.addView(book,new LinearLayout.LayoutParams(-1,galaxyControl(49)));book.setOnClickListener(bookRecipe);
      action(page,"Rezeptoptionen",()->galaxyRecipeOptions(recipe));
    }else d.show();
  }

  private void galaxyRecipeScreen(){
    shell("Kochbuch");
    LinearLayout categories=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);String[] groups={"Alle","Frühstück","Mittagessen","Abendessen"};String[] icons={"cookbook","sun","food","moon"};
    for(int i=0;i<groups.length;i++){
      final String category=groups[i];Button b=button(i==2?"Mittag":i==3?"Abend":category);b.setTextSize(11);b.setPadding(dp(2),dp(4),dp(2),dp(4));
      b.setCompoundDrawables(null,FitRocketGalaxy.icon(this,icons[i],FitRocketGalaxy.GOLD,22),null,null);b.setCompoundDrawablePadding(dp(3));
      b.setBackground(category.equals(recipeFilter)?FitRocketGalaxy.selected(this,17):FitRocketGalaxy.surface(this,17));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,galaxyControl(68),1);p.setMargins(dp(2),0,dp(2),dp(10));categories.addView(b,p);
      b.setOnClickListener(v->{recipeFilter=category;recipeScreen();});
    }page.addView(categories);
    Button create=button("Eigenes Rezept erstellen");FitRocketGalaxy.icon(create,"plus",ink(),21);FitRocketGalaxy.styleButton(create,true);page.addView(create,new LinearLayout.LayoutParams(-1,galaxyControl(49)));create.setOnClickListener(v->editOwnRecipe(null));
    LinearLayout utility=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);Button favorites=button("Favoriten"),options=button("Kochbuch-Optionen");favorites.setTextSize(12);options.setTextSize(12);
    utility.addView(favorites,new LinearLayout.LayoutParams(0,galaxyControl(45),1));utility.addView(options,new LinearLayout.LayoutParams(0,galaxyControl(45),1));favorites.setOnClickListener(v->favoritesScreen());
    options.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Kochbuch-Optionen")
      .setItems(new String[]{"Neues Rezept mit KI erstellen","Rezept aus einem Link importieren","Kategorie auswählen: "+recipeFilter,"Standardrezepte wiederherstellen"},(d,w)->{
        if(w==0)aiCompose("recipe");else if(w==1)importRecipeLink();else if(w==2)chooseCookbookCategory();else new AlertDialog.Builder(this).setTitle("Alle Standardrezepte wiederherstellen?")
          .setPositiveButton("Wiederherstellen",(a,b)->{prefs.edit().remove("hiddenStandardRecipes").apply();loadRecipes();recipeScreen();}).setNegativeButton("Abbrechen",null).show();
      }).setNegativeButton("Abbrechen",null).show());page.addView(utility);
    heading("Deine Rezepte");
    int columns=getResources().getConfiguration().screenWidthDp>=380&&getResources().getConfiguration().fontScale<=1.15f?2:1;
    android.widget.GridLayout grid=new android.widget.GridLayout(this);grid.setColumnCount(columns);page.addView(grid,new LinearLayout.LayoutParams(-1,-2));
    int shown=0;
    for(JSONObject recipe:recipes){
      String category=cookbookCategory(recipe);if(!"Alle".equals(recipeFilter)&&!recipeFilter.equalsIgnoreCase(category))continue;
      LinearLayout row=card(Color.WHITE);row.setPadding(dp(12),dp(12),dp(12),dp(14));row.setTag("galaxy-recipe-card:"+recipe.optString("id"));
      galaxyRecipePicture(row,recipe,columns==2?120:190);
      TextView name=label(recipe.optString("name"),14);name.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);name.setLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);if(Build.VERSION.SDK_INT>=29)name.setBreakStrategy(android.graphics.text.LineBreaker.BREAK_STRATEGY_BALANCED);name.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NORMAL);row.addView(name);
      String point;try{point=pt(recipePoints(recipe))+" P / Portion";}catch(Exception e){point="Zutaten prüfen";}
      TextView meta=label(recipe.optInt("minutes")+" Min.\n"+point,12);meta.setTextColor(muted());meta.setLines(2);row.addView(meta);
      Button more=button("Rezeptoptionen");more.setTextSize(11);more.setPadding(dp(4),dp(4),dp(4),dp(4));row.addView(more,new LinearLayout.LayoutParams(-1,galaxyControl(43)));
      more.setOnClickListener(v->galaxyRecipeOptions(recipe));row.setOnClickListener(v->recipeDialog(recipe));row.setFocusable(true);row.setContentDescription(recipe.optString("name")+". Rezept öffnen.");
      String id=recipe.optString("id");if(id.startsWith("OWN")||id.startsWith("AIRECIPE"))attachSwipeDelete(row,()->confirmDeleteOwnRecipe(recipe));
      android.widget.GridLayout.LayoutParams p=new android.widget.GridLayout.LayoutParams(android.widget.GridLayout.spec(shown/columns),android.widget.GridLayout.spec(shown%columns,1f));p.width=0;p.height=-2;p.setMargins(dp(5),dp(6),dp(5),dp(14));grid.addView(row,p);shown++;
    }
    if(shown==0)page.addView(label("Für diese Kategorie sind noch keine Rezeptideen vorhanden.",14));
    TextView date=label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",11);date.setTextColor(muted());page.addView(date);
  }
  private void galaxyRecipeOptions(JSONObject recipe){
    String id=recipe.optString("id");boolean own=id.startsWith("OWN")||id.startsWith("AIRECIPE");ArrayList<String> labels=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
    labels.add("Rezept & Zutaten ansehen");actions.add(()->recipeDialog(recipe));labels.add("Kategorie ändern");actions.add(()->assignRecipeCategory(recipe));
    if(id.startsWith("OWN")){labels.add("Bearbeiten");actions.add(()->editOwnRecipe(recipe));}
    if(own){labels.add("Rezeptfoto wählen / ändern");actions.add(()->selectRecipePhoto(id));labels.add("Eigenes Rezept löschen");actions.add(()->confirmDeleteOwnRecipe(recipe));}
    else {labels.add("Standardrezept ausblenden");actions.add(()->hideStandardRecipe(recipe));}
    new AlertDialog.Builder(this).setTitle(recipe.optString("name")).setItems(labels.toArray(new String[0]),(d,w)->actions.get(w).run()).setNegativeButton("Abbrechen",null).show();
  }

  /** Compatibility for older navigation callbacks; the menu is now the Profile tab. */
  private void more(){profilePage();}


  private JSONArray safeArray(String key){
    try{return new JSONArray(prefs.getString(key,"[]"));}
    catch(Exception e){return new JSONArray();}
  }
  private JSONArray favoriteItems(){
    try{return new JSONArray(prefs.getString("favoriteMeals","[]"));}
    catch(Exception e){return new JSONArray();}
  }
  private JSONObject findFoodById(String id){
    if(id==null||id.isEmpty())return null;
    for(JSONObject food:foods)if(id.equals(food.optString("id")))return food;
    return null;
  }

  private String favoriteUnit(JSONObject favorite,JSONObject food){
    String stored=favorite.optString("quantityUnit","");
    if("ml".equals(stored)||"g".equals(stored))return stored;
    if(food!=null)return FitRocketFoodDisplay.unit(food);
    return "Getränke".equals(favorite.optString("group"))?"ml":"g";
  }

  private void actuallySaveFavorite(JSONObject meal,double reference,String unit,String note){
    try{
      FitRocketFavoriteMath.positive(reference);
      JSONArray all=favoriteItems();
      if(all.length()>=300){msg("Maximal 300 Favoriten möglich.");return;}
      String id=meal.optString("foodId","");
      String title=meal.optString("baseName",
          FitRocketFavoriteMath.cleanName(meal.optString("name")));
      for(int i=0;i<all.length();i++){
        JSONObject fav=all.optJSONObject(i);
        if(fav!=null&&id.equals(fav.optString("foodId"))&&
            title.equalsIgnoreCase(fav.optString("name"))&&
            Math.abs(fav.optDouble("points")-pts(meal))<0.001&&
            Math.abs(fav.optDouble("referenceQuantity",-1)-reference)<0.01){
          msg("Dieser Favorit ist bereits gespeichert.");return;
        }
      }
      JSONObject favorite=new JSONObject();
      favorite.put("favoriteId",UUID.randomUUID().toString());
      favorite.put("name",title);
      favorite.put("points",pts(meal));
      favorite.put("group",meal.optString("group","Snack"));
      favorite.put("foodId",id);
      favorite.put("quality",meal.optString("quality",""));
      favorite.put("referenceQuantity",reference);
      if(meal.has("referencePoints"))favorite.put("referencePoints",
          meal.optDouble("referencePoints"));
      favorite.put("quantityUnit",unit);
      favorite.put("note",FitRocketFavoriteMath.normalizeNote(note));
      if(meal.has("aiIngredients"))favorite.put("aiIngredients",
        new JSONArray(meal.getJSONArray("aiIngredients").toString()));
      if(meal.has("aiUncertainty"))favorite.put("aiUncertainty",
        meal.optString("aiUncertainty"));
      FitRocketPreparation.copy(meal,favorite);
      all.put(favorite);
      if(!prefs.edit().putString("favoriteMeals",all.toString()).commit())
        throw new IllegalStateException("Speichern fehlgeschlagen");
      msg("★ Favorit gespeichert. Die Menge ist beim nächsten Mal frei wählbar.");
    }catch(Exception e){msg("Favorit konnte nicht gespeichert werden.");}
  }

  /** Favorites have a separate, editable free-text note; it never changes points. */
  private void saveFavorite(JSONObject meal){
    JSONObject food=findFoodById(meal.optString("foodId"));
    double reference=FitRocketFavoriteMath.referenceQuantity(meal,food);
    boolean missing=!(Double.isFinite(reference)&&reference>0);
    String unit=favoriteUnit(meal,food);
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);
    form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(10),dp(20),dp(10));
    form.addView(label("★ "+FitRocketFavoriteMath.cleanName(meal.optString("name")),17));
    EditText quantity=null;
    if(missing){
      form.addView(label("Welche Menge hatte dieser Eintrag ursprünglich? Damit können die Punkte später an die Menge angepasst werden.",13));
      quantity=edit("Ursprüngliche Menge in "+unit,"",8194);
      form.addView(quantity);
    }else{
      form.addView(label("Referenzmenge: "+String.format(Locale.GERMAN,"%.1f",reference)+" "+unit+
          " · "+pt(pts(meal))+" P",13));
    }
    form.addView(label("Persönliche Notiz (optional)",14));
    EditText note=new EditText(this);
    note.setHint("z. B. Marke, Zubereitung oder persönliche Hinweise");
    note.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE |
        android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    note.setMinLines(3);note.setMaxLines(6);
    note.setGravity(Gravity.TOP|Gravity.START);
    note.setTextColor(ink());note.setHintTextColor(muted());
    note.setBackground(shape(dark()?Color.rgb(40,45,59):Color.rgb(248,247,249),17));
    note.setPadding(dp(12),dp(12),dp(12),dp(12));
    form.addView(note,new LinearLayout.LayoutParams(-1,-2));
    form.addView(label("Maximal 600 Zeichen. Die Notiz wird im FitRocket-Backup gesichert.",12));
    ScrollView scroll=new ScrollView(this);scroll.addView(form);
    EditText amountField=quantity;
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Favorit speichern")
      .setView(scroll).setPositiveButton("Speichern",null)
      .setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        double amount=missing?
          FitRocketFavoriteMath.positive(num(amountField.getText().toString())):reference;
        String text=FitRocketFavoriteMath.normalizeNote(note.getText().toString());
        actuallySaveFavorite(meal,amount,unit,text);
        dialog.dismiss();
      }catch(Exception e){msg("Bitte Menge und Notiz prüfen: "+e.getMessage());}
    }));
    dialog.show();
  }

  /** Update a note by stable favoriteId, with a legacy-data fallback. */
  private void editFavoriteNote(JSONObject favorite){
    EditText field=new EditText(this);
    field.setHint("Persönliche Notiz eingeben …");
    field.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
      android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE |
      android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    field.setMinLines(4);field.setMaxLines(8);
    field.setGravity(Gravity.TOP|Gravity.START);
    field.setText(favorite.optString("note",""));
    field.setTextColor(ink());field.setHintTextColor(muted());
    field.setBackground(shape(dark()?Color.rgb(40,45,59):Color.rgb(248,247,249),18));
    field.setPadding(dp(14),dp(12),dp(14),dp(12));
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);
    content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(18),dp(12),dp(18),dp(8));
    content.addView(field,new LinearLayout.LayoutParams(-1,-2));
    content.addView(label("Maximal 600 Zeichen · leer lassen, um die Notiz zu entfernen.",12));
    AlertDialog dialog=new AlertDialog.Builder(this)
      .setTitle("Notiz · "+favorite.optString("name"))
      .setView(content).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Speichern",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        String note=FitRocketFavoriteMath.normalizeNote(field.getText().toString());
        JSONArray all=favoriteItems();
        boolean updated=false;
        for(int i=0;i<all.length();i++){
          JSONObject item=all.optJSONObject(i);
          if(item==null)continue;
          String id=favorite.optString("favoriteId","");
          boolean match=!id.isEmpty()?id.equals(item.optString("favoriteId")):
            favorite.toString().equals(item.toString());
          if(!match)continue;
          if(note.isEmpty())item.remove("note");
          else item.put("note",note);
          updated=true;break;
        }
        if(!updated)throw new IllegalStateException("Favorit wurde nicht gefunden");
        if(!prefs.edit().putString("favoriteMeals",all.toString()).commit())
          throw new IllegalStateException("Speichern fehlgeschlagen");
        dialog.dismiss();favoritesScreen();
        msg("Notiz gespeichert.");
      }catch(Exception e){msg("Notiz konnte nicht gespeichert werden: "+e.getMessage());}
    }));
    dialog.show();
  }

  private void removeFavorite(JSONObject favorite){
    JSONArray all=favoriteItems(),next=new JSONArray();
    for(int i=0;i<all.length();i++){
      JSONObject item=all.optJSONObject(i);
      if(item==null)continue;
      boolean same=!favorite.optString("favoriteId").isEmpty()
         ?favorite.optString("favoriteId").equals(item.optString("favoriteId"))
         :item.toString().equals(favorite.toString());
      if(!same)next.put(item);
    }
    prefs.edit().putString("favoriteMeals",next.toString()).apply();
    favoritesScreen();
  }

  private void bookFavorite(JSONObject favorite,String group,double reference,double quantity){
    try{
      double points=FitRocketFavoriteMath.scaledPointsPrecise(
        favorite,findFoodById(favorite.optString("foodId")),
        reference,quantity,foods);
      JSONObject entry=new JSONObject();
      String name=favorite.optString("name");
      String unit=favoriteUnit(favorite,findFoodById(favorite.optString("foodId")));
      entry.put("name",name+" ("+String.format(Locale.GERMAN,"%.1f",quantity)+" "+unit+")");
      entry.put("points",points);
      entry.put("group",group);
      entry.put("date",mealBookingDate());
      entry.put("quality",favorite.optString("quality","Favorit"));
      entry.put("foodId",favorite.optString("foodId",""));
      entry.put("baseName",name);
      entry.put("quantity",quantity);
      entry.put("quantityUnit",unit);
      JSONArray ingredients=FitRocketFavoriteMath.scaledIngredients(favorite,reference,quantity);
      if(ingredients!=null){
        entry.put("aiIngredients",ingredients);
        entry.put("aiUncertainty",favorite.optString("aiUncertainty",""));
      }
      FitRocketPreparation.copy(favorite,entry);
      meals.add(entry);persist("meals",meals);pendingNoSugarMeal=entry;
      msg("Favorit mit "+pt(points)+" Punkten eingetragen.");
      afterMealAdded();
    }catch(Exception e){msg("Menge oder Nährwerte prüfen: "+e.getMessage());}
  }

  private void bookFavoriteDialog(JSONObject fav){
    final String[] groups={"Frühstück","Mittagessen","Abendessen","Snack","Getränke"};
    JSONObject food=findFoodById(fav.optString("foodId"));
    final String unit=favoriteUnit(fav,food);
    double known=favoriteReference(fav,food);
    boolean missing=!(Double.isFinite(known)&&known>0);
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);
    form.setPadding(dp(20),dp(10),dp(20),dp(10));
    form.addView(label(fav.optString("name"),18));
    if(!fav.optString("note","").isEmpty()){
      form.addView(label("📝 "+fav.optString("note"),13));
    }
    if(missing)form.addView(label("Alter Favorit ohne gespeicherte Menge: "+
      "Bitte einmal angeben, auf wie viel "+unit+" sich die "+
      pt(pts(fav))+" Punkte ursprünglich bezogen.",13));
    EditText base=edit("Referenzmenge "+unit,
      missing?"":String.format(Locale.GERMAN,"%.1f",known),8194);
    if(missing){form.addView(label("Ursprüngliche Menge ("+unit+")",13));form.addView(base);}
    form.addView(label("Wie viel möchtest du heute eintragen ("+unit+")?",14));
    EditText amount=edit("Menge "+unit,
      missing?"":String.format(Locale.GERMAN,"%.1f",known),8194);
    form.addView(amount);
    Spinner group=groupSpinner();
    for(int j=0;j<groups.length;j++)
      if(groups[j].equals(fav.optString("group","Snack")))group.setSelection(j);
    form.addView(label("Mahlzeit",13));form.addView(group);
    TextView preview=label("Punkte werden zur neuen Menge berechnet.",16);
    form.addView(preview);
    Runnable update=()->{
      try{
        double ref=missing?num(base.getText().toString()):
          FitRocketFavoriteMath.referenceQuantity(fav,food);
        double qty=num(amount.getText().toString());
        double points=FitRocketFavoriteMath.scaledPointsPrecise(fav,food,ref,qty,foods);
        preview.setText(pt(qty)+" "+unit+" → "+pt(points)+" P");
      }catch(Exception e){preview.setText("Bitte gültige Mengen eingeben.");}
    };
    TextWatcher watcher=new TextWatcher(){
      public void beforeTextChanged(CharSequence s,int a,int b,int c){}
      public void onTextChanged(CharSequence s,int a,int b,int c){update.run();}
      public void afterTextChanged(Editable s){}
    };
    amount.addTextChangedListener(watcher);
    if(missing)base.addTextChangedListener(watcher);
    update.run();
    ScrollView scroll=new ScrollView(this);scroll.addView(form);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Favorit hinzufügen")
       .setView(scroll).setPositiveButton("Eintragen",null)
       .setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        double ref=missing?FitRocketFavoriteMath.positive(num(base.getText().toString()))
          :FitRocketFavoriteMath.referenceQuantity(fav,food);
        double qty=FitRocketFavoriteMath.positive(num(amount.getText().toString()));
        FitRocketFavoriteMath.scaledPointsPrecise(fav,food,ref,qty,foods);
        if(missing){
          fav.put("referenceQuantity",ref);fav.put("quantityUnit",unit);
          JSONArray updated=favoriteItems();
          for(int i=0;i<updated.length();i++){
            JSONObject saved=updated.optJSONObject(i);
            if(saved==null)continue;
            boolean match=!fav.optString("favoriteId").isEmpty()
              ?fav.optString("favoriteId").equals(saved.optString("favoriteId"))
              :fav.optString("name").equals(saved.optString("name"))&&
                Math.abs(pts(fav)-pts(saved))<0.001;
            if(match){
              saved.put("referenceQuantity",ref);saved.put("quantityUnit",unit);
              break;
            }
          }
          if(!prefs.edit().putString("favoriteMeals",updated.toString()).commit())
            throw new IllegalStateException("Referenzmenge nicht gespeichert");
        }
        dialog.dismiss();
        bookFavorite(fav,group.getSelectedItem().toString(),ref,qty);
      }catch(Exception ex){msg("Bitte beide Mengen korrekt eingeben.");}
    }));
    dialog.show();
  }

  /** Bad optional legacy quantities must not hide this favorite or the following records. */
  private double favoriteReference(JSONObject favorite,JSONObject food){
    try{return FitRocketFavoriteMath.referenceQuantity(favorite,food);}catch(IllegalArgumentException e){return Double.NaN;}
  }
  private LinearLayout favoriteCard(JSONObject fav,boolean management){
    JSONObject food=findFoodById(fav.optString("foodId"));double ref=favoriteReference(fav,food);String unit=favoriteUnit(fav,food);
    LinearLayout box=card(Color.WHITE);box.addView(label("★ "+fav.optString("name"),16));
    box.addView(label(fav.optString("group","Snack")+
      (Double.isFinite(ref)?" · bisher "+String.format(Locale.GERMAN,"%.0f",ref)+" "+unit+" / "+pt(pts(fav))+" P":" · Referenzmenge einmal festlegen"),12));
    if(!fav.optString("note","").isEmpty()){
      TextView note=label("📝 "+fav.optString("note"),13);note.setMaxLines(management?5:2);note.setEllipsize(android.text.TextUtils.TruncateAt.END);box.addView(note);
    }
    if(management){
      action(box,fav.optString("note","").isEmpty()?"📝 Notiz hinzufügen":"📝 Notiz bearbeiten",()->editFavoriteNote(fav));
      action(box,"Menge wählen und eintragen",()->bookFavoriteDialog(fav));
      action(box,"Aus Favoriten entfernen",()->new AlertDialog.Builder(this).setTitle("Favorit entfernen?")
        .setMessage("Bisherige Tagebucheinträge bleiben erhalten.").setPositiveButton("Entfernen",(d,w)->removeFavorite(fav)).setNegativeButton("Abbrechen",null).show());
    }else{
      TextView hint=label("Menge wählen und eintragen ›",13);hint.setTextColor(galactic()?FitRocketGalaxy.CYAN:ink());box.addView(hint);
      box.setFocusable(true);box.setOnClickListener(v->bookFavoriteDialog(fav));box.setContentDescription(fav.optString("name")+". Gespeicherter Favorit. Menge wählen und eintragen.");
    }
    return box;
  }
  private void favoritesScreen(){
    shell("Favoriten");
    if(page.getParent() instanceof ScrollView){ScrollView scroll=(ScrollView)page.getParent();scroll.setVerticalScrollBarEnabled(true);scroll.setScrollbarFadingEnabled(false);}
    page.addView(label("Eintragen für "+pretty(mealBookingDate())+" · Datum im Tagebuch wählen",13));
    JSONArray list=favoriteItems();LinearLayout intro=card(LAV);intro.addView(label("★ Deine gespeicherten Mahlzeiten",19));
    intro.addView(label(list.length()+" gespeicherte Favoriten · Wähle die Menge beim Eintragen erneut. Punkte werden angepasst; Notizen kannst du hier bearbeiten.",13));page.addView(intro);
    if(list.length()==0){
      LinearLayout empty=card(Color.WHITE);empty.addView(label("Noch keine Favoriten vorhanden.",15));
      empty.addView(label("Tippe im Tagebuch auf eine Mahlzeit und wähle „Als Favorit speichern“.",13));page.addView(empty);return;
    }
    for(int i=0;i<list.length();i++){JSONObject favorite=list.optJSONObject(i);if(favorite==null)continue;
      LinearLayout box=favoriteCard(favorite,true);box.setTag("favorite-card:"+i);page.addView(box);
    }
  }

  private void weeklyReview(){
    shell("Wochenrückblick");
    JSONObject report=FitRocketInsights.week(LocalDate.now(),budget,waterGoal(),
      safeArray("meals"),waterDays());
    LinearLayout overall=card(LAV);
    TextView headline=label("📊 Dein Wochenrückblick",21);
    headline.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);overall.addView(headline);
    overall.addView(label(pretty(report.optString("from"))+" bis "+
      pretty(report.optString("through")),13));
    page.addView(overall);

    LinearLayout graph=card(Color.WHITE);
    TextView graphTitle=label("Punkte pro Tag",17);
    graphTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);graph.addView(graphTitle);
    graph.addView(new FitRocketWeekChart(this,report.optJSONArray("daysDetail"),budget),
      new LinearLayout.LayoutParams(-1,dp(207)));
    TextView graphCaption=label("Die Linie zeigt dein Tagesbudget. Tage ohne Eintrag "+
        "werden nicht als Null-Punkte-Tage bewertet.",12);
    graphCaption.setTextColor(muted());graph.addView(graphCaption);
    page.addView(graph);

    LinearLayout totals=card(Color.WHITE);
    totals.addView(label("⭐ Dein Wochenkonto",17));
    totals.addView(label(pt(availableWeek())+" P verfügbar",22));
    totals.addView(label(weekly+" P Start   +"+pt(rolloversWeek())+
      " P Übertrag   +"+activityCredit()+" P Bewegung",13));
    totals.addView(label("−"+pt(spentWeek())+" P verwendet",13));
    page.addView(totals);

    LinearLayout water=card(Color.WHITE);
    water.addView(label("💧 Trinken",17));
    water.addView(label(report.optInt("waterGoalDays")+" von "+report.optInt("days")+
      " erfassten Kalendertagen mit erreichtem Trinkziel",14));
    water.addView(label(String.format(Locale.GERMAN,"%.2f Liter insgesamt",
      report.optInt("waterTotal")/1000.0),13));
    page.addView(water);

    heading("Die einzelnen Tage");
    JSONArray rows=report.optJSONArray("daysDetail");
    for(int i=0;rows!=null&&i<rows.length();i++){
      JSONObject day=rows.optJSONObject(i);if(day==null)continue;
      LinearLayout item=card(Color.WHITE);
      item.addView(label(pretty(day.optString("date"))+" · "+
        (day.optBoolean("logged")?pt(day.optDouble("points"))+" P gegessen":"Kein Mahlzeiteneintrag")+
        " · "+String.format(Locale.GERMAN,"%.2f L",day.optInt("waterMl")/1000.0),13));
      page.addView(item);
    }
  }

  private void waterReminderSettings(){
    LinearLayout box=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(8),dp(20),dp(8));
    CheckBox enable=new CheckBox(this);enable.setText("Wassererinnerungen einschalten");
    enable.setChecked(prefs.getBoolean("waterReminderEnabled",false));
    box.addView(enable);
    int start=prefs.getInt("waterReminderStart",9),end=prefs.getInt("waterReminderEnd",20);
    int hours=prefs.getInt("waterReminderInterval",2);
    box.addView(label("Erinnerungszeitraum (ganze Stunden, ohne Nachtruhe)",13));
    EditText first=edit("Beginn (0–22)",String.valueOf(start),2);
    EditText last=edit("Ende (1–23)",String.valueOf(end),2);
    EditText every=edit("Intervall in Stunden (1–6)",String.valueOf(hours),2);
    box.addView(label("Beginn (Uhrzeit)",13));box.addView(first);
    box.addView(label("Ende (Uhrzeit)",13));box.addView(last);
    box.addView(label("Alle wie viele Stunden?",13));box.addView(every);
    box.addView(label("Die Erinnerungen sind freiwillig. Android kann sie aus "
      +"Energiespargründen etwas verzögert anzeigen.",12));
    ScrollView scroll=new ScrollView(this);scroll.addView(box);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("💧 Wassererinnerungen")
      .setView(scroll).setPositiveButton("Speichern",null)
      .setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        int a=FitRocketExpression.integer(first.getText().toString());
        int b=FitRocketExpression.integer(last.getText().toString());
        int c=FitRocketExpression.integer(every.getText().toString());
        if(a<0||a>22||b<=a||b>23||c<1||c>6)throw new Exception();
        prefs.edit().putBoolean("waterReminderEnabled",enable.isChecked())
          .putInt("waterReminderStart",a)
          .putInt("waterReminderEnd",b)
          .putInt("waterReminderInterval",c).apply();
        FitRocketWaterReminder.schedule(this);
        if(enable.isChecked()&&Build.VERSION.SDK_INT>=33&&
            checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=
              android.content.pm.PackageManager.PERMISSION_GRANTED){
          requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1301);
        }
        dialog.dismiss();profilePage();
      }catch(Exception e){msg("Bitte gültige Uhrzeiten und Intervalle eingeben.");}
    }));
    dialog.show();
  }

  private void toggleUpdateChecks(){
    boolean newValue=!prefs.getBoolean("updateChecks",true);
    prefs.edit().putBoolean("updateChecks",newValue).apply();
    profilePage();
  }

  private void maybeCheckUpdatesOnLaunch(){
    if(!prefs.getBoolean("updateChecks",true))return;
    long last=prefs.getLong("updateCheckTimestamp",0),now=System.currentTimeMillis();
    if(now-last<86400000L)return;
    prefs.edit().putLong("updateCheckTimestamp",now).apply();
    FitRocketUpdate.check(this,new FitRocketUpdate.Callback(){
      public void onSuccess(FitRocketUpdate.Release release){
        try{
          if(!FitRocketUpdate.newer(release.version,installedVersion()))return;
          new AlertDialog.Builder(MainActivity.this)
            .setTitle("FitRocket "+release.version+" verfügbar")
            .setMessage("Eine neue signierte Version ist auf GitHub verfügbar. "
                +"Möchtest du die Änderungen ansehen?")
            .setPositiveButton("Update ansehen",(d,w)->checkForUpdates())
            .setNegativeButton("Später",null).show();
        }catch(Exception ignored){}
      }
      public void onFailure(String message){
        // Background discovery is unobtrusive; manual checks show meaningful errors.
      }
    });
  }

  private void progressPage(){
    if(galactic()){galaxyProgressPage();return;}
    shell("Fortschritt");page.addView(challengeEntry());
    LinearLayout score=card(LAV);
    TextView week=label("⭐ "+pt(availableWeek())+" Wochenpunkte",21);week.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    score.addView(week);
    score.addView(label(weekly+" Start · +"+pt(rolloversWeek())+" gespart · +"+
        activityCredit()+" Bewegung · −"+pt(spentWeek())+" verbraucht",13));
    page.addView(score);
    LinearLayout recap=card(Color.WHITE);
    recap.addView(label("📊 Diese Woche im Überblick",18));
    JSONObject stats=FitRocketInsights.week(LocalDate.now(),budget,waterGoal(),
       safeArray("meals"),waterDays());
    recap.addView(new FitRocketWeekChart(this,stats.optJSONArray("daysDetail"),budget),
       new LinearLayout.LayoutParams(-1,dp(190)));
    TextView hint=label("Balken: gegessene Punkte · Strichlinie: Tagesziel",12);
    hint.setTextColor(muted());recap.addView(hint);
    action(recap,"Vollständigen Wochenrückblick ansehen",()->weeklyReview());
    page.addView(recap);

    LinearLayout weightCard=card(Color.WHITE);
    double latest=latestWeight(),goal=goalWeight(),first=earliestWeight();
    TextView weightTitle=label("⚖ Gewicht",17);weightTitle.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    weightCard.addView(weightTitle);
    weightCard.addView(label(latest>0
       ?String.format(Locale.GERMAN,"Aktuell %.1f kg",latest)
       :"Noch keine Messung",16));
    if(goal>0)weightCard.addView(label(String.format(Locale.GERMAN,"Ziel %.1f kg",goal),13));
    if(first>0 && latest>0)
      weightCard.addView(label(String.format(Locale.GERMAN,"Veränderung %+.1f kg",latest-first),13));
    Double average=FitRocketInsights.movingAverage(weights,LocalDate.now(),7);
    Double change=FitRocketInsights.periodChange(weights,LocalDate.now(),30);
    if(average!=null)weightCard.addView(label(String.format(Locale.GERMAN,
       "7-Tage-Durchschnitt: %.1f kg",average),13));
    if(change!=null)weightCard.addView(label(String.format(Locale.GERMAN,
       "Monatsvergleich (7-Tage-Mittel): %+.1f kg",change),13));
    if(!weights.isEmpty())
      weightCard.addView(new FitRocketWeightChart(this,weights,goal>0?goal:null),
          new LinearLayout.LayoutParams(-1,dp(255)));
    settingsRow(weightCard,"Gewichtsverlauf ansehen","Messung eintragen und Ziel festlegen",()->weightScreen());
    page.addView(weightCard);

    LinearLayout activity=card(Color.WHITE);
    activity.addView(label("🚶 Bewegung & Auswertung",17));
    settingsRow(activity,"Aktivitäten & Smartwatch",earnedWeek()+" Bewegungspunkte diese Woche",()->activityPage());
    settingsRow(activity,"Ernährungsstatistik","Wochen- und Monatsauswertung",()->statistics());
    settingsRow(activity,"Wasserbilanz",
      String.format(Locale.GERMAN,"Heute %.2f von %.2f L",waterMl(today())/1000.0,waterGoal()/1000.0),
      ()->waterScreen());
    page.addView(activity);
  }

  private void profilePage(){
    if(galactic()){galaxyProfilePage();return;}
    shell("Profil");
    LinearLayout identity=card(Color.WHITE);
    LinearLayout top=new LinearLayout(this);top.setOrientation(LinearLayout.HORIZONTAL);
    top.setGravity(Gravity.CENTER_VERTICAL);
    TextView avatar=chip("🌿",LAV);avatar.setTextSize(28);
    avatar.setGravity(Gravity.CENTER);
    top.addView(avatar,new LinearLayout.LayoutParams(dp(61),dp(61)));
    LinearLayout summary=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);summary.setOrientation(LinearLayout.VERTICAL);
    String name=prefs.getString("profile_name","").trim();
    TextView display=label(name.isEmpty()?"Dein Profil":name,21);display.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    summary.addView(display);
    TextView description=label(profileReady()?"Dein persönliches Bewegungsprofil":"Richte deine persönlichen Daten ein",12);
    description.setTextColor(muted());summary.addView(description);
    top.addView(summary,new LinearLayout.LayoutParams(0,-2,1));identity.addView(top);
    settingsRow(identity,"Profilname bearbeiten","Name nur auf diesem Gerät",()->profileNameDialog());
    page.addView(identity);

    LinearLayout personal=card(Color.WHITE);
    personal.addView(label("Meine Ziele",18));
    settingsRow(personal,"Körperdaten & Aktivitätsprofil","Alter, Größe und Gewicht",()->profileDialog());
    settingsRow(personal,"Gewichtsziel",goalWeight()>0?
      String.format(Locale.GERMAN,"%.1f kg",goalWeight()):"Zielgewicht festlegen",()->weightScreen());
    settingsRow(personal,"Punktebudget",
      budget+" pro Tag · "+weekly+" zum Wochenstart · Übertrag "+(rolloverEnabled()?"an":"aus"),()->settingsDialog());
    settingsRow(personal,"Challenges & Medaillen","27 Orden und freiwillige Tages-Challenges",()->challengesScreen());
    settingsRow(personal,"Intervallfasten","Fastenplan, Timer und Verlauf",()->fastingScreen());
    settingsRow(personal,"Dein Pixel-Pet","Füttern, wachsen, spielen und streicheln",()->petScreen());
    page.addView(personal);

    LinearLayout appearance=card(Color.WHITE);
    appearance.addView(label("Darstellung",18));
    String mode=FitRocketTheme.normalized(prefs.getString(FitRocketTheme.KEY,FitRocketTheme.SYSTEM));
    settingsRow(appearance,"Hell-/Dunkelmodus",
      FitRocketTheme.DARK.equals(mode)?"Dunkel":
        FitRocketTheme.LIGHT.equals(mode)?"Hell":"Systemeinstellung",()->themeDialog());
    settingsRow(appearance,"Erklärhinweise",
      showHints()?"An – kurze Erläuterungen werden angezeigt":"Aus – dauerhaft ausgeblendet",
      ()->toggleHints());
    page.addView(appearance);

    LinearLayout integrations=card(Color.WHITE);
    integrations.addView(label("KI & Verbindungen",18));
    settingsRow(integrations,"KI-Assistent & Vorlieben",
      selectedAiProviderName()+" · Rezeptideen und Schätzungen",()->aiHub());
    settingsRow(integrations,"Smartwatch & Health Connect",
      "Schritte und Training synchronisieren",()->activityPage());
    settingsRow(integrations,"Wassererinnerungen",
      prefs.getBoolean("waterReminderEnabled",false)?"Aktiv · mit Ruhezeiten":"Ausgeschaltet",
      ()->waterReminderSettings());
    page.addView(integrations);

    LinearLayout storage=card(Color.WHITE);
    storage.addView(label("Daten & Sicherheit",18));
    settingsRow(storage,"Backup exportieren","Dein Tagebuch lokal sichern",()->startExport());
    settingsRow(storage,"Backup importieren","Mit Vorschau und Datenprüfung",()->startImport());
    settingsRow(storage,"Favoriten & Mahlzeiten","Gespeicherte Gerichte erneut eintragen",()->favoritesScreen());
    page.addView(storage);

    LinearLayout about=card(Color.WHITE);
    about.addView(label("App & Hilfe",18));
    settingsRow(about,"FAQ – Häufige Fragen","Portionen, Punkte, Favoriten, KI und Updates",
      ()->faqScreen());
    settingsRow(about,"In-App-Update prüfen","Direkt herunterladen · Installieren bestätigen · v"+installedVersion(),()->checkForUpdates());
    settingsRow(about,"Automatische Updateprüfung",
       prefs.getBoolean("updateChecks",true)?"Bei App-Start gelegentlich prüfen":"Deaktiviert",
       ()->toggleUpdateChecks());
    settingsRow(about,"Neueste APK & Release-Notizen","GitHub Releases öffnen",
        ()->openSafeUrl(FitRocketUpdate.REPO+"/releases/latest"));
    settingsRow(about,"FitRocket-Projektseite","Informationen und Quellcode",
        ()->openSafeUrl(FitRocketUpdate.REPO));
    page.addView(about);
  }

  private void toggleHints(){
    boolean old=showHints();
    new AlertDialog.Builder(this).setTitle("Erklärhinweise")
      .setMessage(old?"Kurze Erklärungstexte dauerhaft ausblenden? Die FAQ bleibt verfügbar.":
        "Kurze Erklärungstexte in der App wieder anzeigen?")
      .setPositiveButton(old?"Ausblenden":"Anzeigen",(d,w)->{
        prefs.edit().putBoolean("showHints",!old).apply();profilePage();
      }).setNegativeButton("Abbrechen",null).show();
  }
  private void galaxyProgressPage(){
    shell("Fortschritt");
    LinearLayout tabs=new FitRocketGalaxy.Row(this);String[] names={"Gewicht","Bewegung","Übersicht"};Runnable[] actions={()->weightScreen(),()->activityPage(),()->weeklyReview()};
    for(int i=0;i<3;i++){final Runnable go=actions[i];Button b=button(names[i]);b.setTextSize(13);if(i==0)b.setBackground(FitRocketGalaxy.selected(this,17));tabs.addView(b,new LinearLayout.LayoutParams(0,galaxyControl(47),1));b.setOnClickListener(v->go.run());}page.addView(tabs);
    page.addView(challengeEntry());
    LinearLayout weight=card(Color.WHITE);weight.addView(label("Gewichtsverlauf",17));double last=latestWeight(),goal=goalWeight();
    if(last>0){TextView latest=chip(String.format(Locale.GERMAN,"%.1f kg",last),LAV);latest.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);weight.addView(latest);}
    weight.addView(new FitRocketWeightChart(this,weights,goal>0?goal:null),new LinearLayout.LayoutParams(-1,dp(220)));
    Button entry=button("Gewicht eintragen");FitRocketGalaxy.icon(entry,"plus",ink(),18);FitRocketGalaxy.styleButton(entry,true);weight.addView(entry,new LinearLayout.LayoutParams(-1,galaxyControl(48)));entry.setOnClickListener(v->weightDialog());
    action(weight,"Gewichtsverlauf, Ziel & alle Messungen",()->weightScreen());page.addView(weight);
    LinearLayout movement=card(Color.WHITE);movement.addView(label("Bewegung (diese Woche)",17));int active=0;LocalDate now=LocalDate.now();
    for(LocalDate d=weekStart();!d.isAfter(now);d=d.plusDays(1)){
      boolean moved=stepsFor(d.toString())>0;for(JSONObject a:activities)if(d.toString().equals(a.optString("date"))&&a.optInt("minutes")>0)moved=true;if(moved)active++;
    }
    movement.addView(label(active+" von 7 Tagen aktiv",14));ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(7);bar.setProgress(active);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(FitRocketGalaxy.CYAN));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(FitRocketGalaxy.LINE));movement.addView(bar,new LinearLayout.LayoutParams(-1,dp(15)));
    action(movement,"Aktivitäten & Smartwatch",()->activityPage());page.addView(movement);
    LinearLayout week=card(Color.WHITE);week.addView(label(pt(availableWeek())+" Wochenpunkte übrig",18));week.addView(label(weekly+" Start · +"+pt(rolloversWeek())+" Übertrag · +"+activityCredit()+" Bewegung · −"+pt(spentWeek())+" verbraucht",12));
    action(week,"Vollständigen Wochenrückblick ansehen",()->weeklyReview());action(week,"Ernährungsstatistik",()->statistics());action(week,"Wasserbilanz",()->waterScreen());page.addView(week);
  }
  private void galaxyProfilePage(){
    shell("Profil");
    LinearLayout identity=card(Color.WHITE);String name=prefs.getString("profile_name","").trim();TextView title=label(name.isEmpty()?"Dein Profil":name,23);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);FitRocketGalaxy.icon(title,"profile",FitRocketGalaxy.GOLD,38);identity.addView(title);
    identity.addView(label("Dein eigener Weg bei FitRocket",12));identity.setOnClickListener(v->profileNameDialog());page.addView(identity);
    LinearLayout goals=card(Color.WHITE);goals.addView(label("Meine Ziele",18));
    settingsRow(goals,"Körperdaten & Aktivitätsprofil",profileReady()?"Dein persönliches Bewegungsprofil":"Alter, Größe und Gewicht einrichten",()->profileDialog());
    settingsRow(goals,"Gewichtsziel",goalWeight()>0?String.format(Locale.GERMAN,"%.1f kg",goalWeight()):"Dein Ziel festlegen",()->weightScreen());
    settingsRow(goals,"Punktebudget",budget+" pro Tag · "+weekly+" zum Wochenstart",()->settingsDialog());page.addView(goals);
    LinearLayout options=card(Color.WHITE);Switch rollover=new Switch(this);rollover.setText("Übrige Tagespunkte übernehmen");rollover.setTextSize(14);rollover.setTextColor(ink());rollover.setTypeface(FitRocketTheme.font(this));rollover.setChecked(rolloverEnabled());options.addView(rollover);
    options.addView(label("Bis zu 4 Punkte nach Tagesabschluss ins Wochenkonto.",11));rollover.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean(FitRocketPointLedger.ROLLOVER_KEY,checked).apply();FitRocketWidget.refresh(this);});
    settingsRow(options,"Erinnerungen","Wasser und Fasten",()->galaxyReminderOptions());
    settingsRow(options,"Design / Thema","Galaktik Dark · klassisches Design bleibt wählbar",()->themeDialog());
    Switch motion=new Switch(this);motion.setText("Sanfte Animationen");motion.setTextSize(14);motion.setTextColor(ink());motion.setTypeface(FitRocketTheme.font(this));motion.setChecked(prefs.getBoolean("galaxyMotion",true));options.addView(motion);motion.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("galaxyMotion",checked).apply());
    settingsRow(options,"Einstellungen","Schritte, KI, Vorlieben, Hilfe und Updates",()->galaxySettingsPage());
    settingsRow(options,"Daten & Sicherung","Backup, Rezeptfotos und Favoriten",()->galaxyDataPage());page.addView(options);
    Button fasting=button("Intervallfasten");FitRocketGalaxy.icon(fasting,"moon",ink(),21);page.addView(fasting,new LinearLayout.LayoutParams(-1,galaxyControl(49)));fasting.setOnClickListener(v->fastingScreen());
  }
  private void galaxyReminderOptions(){
    new AlertDialog.Builder(this).setTitle("Erinnerungen").setItems(new String[]{"Wassererinnerungen","Benachrichtigung zum Fastenziel"},(d,w)->{if(w==0)waterReminderSettings();else fastingScreen();}).setNegativeButton("Abbrechen",null).show();
  }
  private void galaxySettingsPage(){
    shell("Einstellungen");galaxyBack=()->profilePage();
    LinearLayout personal=card(Color.WHITE);personal.addView(label("Deine Einstellungen",18));
    settingsRow(personal,"Profilname bearbeiten","Name nur auf diesem Gerät",()->profileNameDialog());
    settingsRow(personal,"Körperdaten & Aktivitätsprofil","Alter, Größe und Gewicht",()->profileDialog());
    settingsRow(personal,"Punktebudget",budget+" pro Tag · "+weekly+" Wochenstart",()->settingsDialog());
    settingsRow(personal,"Challenges & Medaillen","27 Orden und freiwillige Tages-Challenges",()->challengesScreen());
    settingsRow(personal,"Intervallfasten","Fastenplan, Timer und Verlauf",()->fastingScreen());
    settingsRow(personal,"Dein Pixel-Pet","Füttern, spielen, streicheln und ausstatten",()->petScreen());
    settingsRow(personal,"Hell-/Dunkelmodus","Galaktik, System, Hell oder klassisch Dunkel",()->themeDialog());
    settingsRow(personal,"Erklärhinweise",showHints()?"An":"Aus",()->toggleHints());page.addView(personal);
    LinearLayout connected=card(Color.WHITE);settingsRow(connected,"KI-Assistent & Vorlieben",selectedAiProviderName(),()->aiHub());
    settingsRow(connected,"Smartwatch & Health Connect","Schritte und Training synchronisieren",()->activityPage());
    settingsRow(connected,"Wassererinnerungen",prefs.getBoolean("waterReminderEnabled",false)?"Aktiv":"Ausgeschaltet",()->waterReminderSettings());
    settingsRow(connected,"Favoriten & Mahlzeiten","Gespeicherte Gerichte erneut eintragen",()->favoritesScreen());page.addView(connected);
    LinearLayout about=card(Color.WHITE);settingsRow(about,"FAQ – Häufige Fragen","Portionen, Punkte, KI und Updates",()->faqScreen());
    settingsRow(about,"In-App-Update prüfen","Installierte Version "+installedVersion(),()->checkForUpdates());
    settingsRow(about,"Automatische Updateprüfung",prefs.getBoolean("updateChecks",true)?"Gelegentlich bei App-Start":"Deaktiviert",()->toggleUpdateChecks());
    settingsRow(about,"Neueste APK & Release-Notizen","GitHub Releases öffnen",()->openSafeUrl(FitRocketUpdate.REPO+"/releases/latest"));
    settingsRow(about,"FitRocket-Projektseite","Informationen und Quellcode",()->openSafeUrl(FitRocketUpdate.REPO));page.addView(about);
  }
  private void galaxyDataPage(){
    shell("Daten & Sicherung");galaxyBack=()->profilePage();
    page.addView(new FitRocketGalaxy.Art(this,"fitrocket_galaxy_backup"),new LinearLayout.LayoutParams(-1,dp(132)));
    LinearLayout intro=card(LAV);TextView title=label("Deine Erinnerungen bleiben bei dir.",20);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);FitRocketGalaxy.icon(title,"upload",FitRocketGalaxy.CYAN,34);intro.addView(title);intro.addView(label("Sichere deine Daten als lokale FitRocket-Datei.",13));page.addView(intro);
    LinearLayout data=card(Color.WHITE);settingsRow(data,"Backup exportieren","Deine Daten als Datei sichern",()->startExport());settingsRow(data,"Backup importieren","Mit Vorschau und Datenprüfung wiederherstellen",()->startImport());page.addView(data);
    LinearLayout contents=card(Color.WHITE);contents.addView(label("Was wird gesichert?",18));
    settingsRow(contents,"Tagebuch & Fortschritt",meals.size()+" Mahlzeiten · "+weights.size()+" Gewichtsmessungen",()->history());
    settingsRow(contents,"Rezepte & Fotos","Eigene Rezepte einschließlich eingebetteter Bilder",()->recipeScreen());
    settingsRow(contents,"Favoriten",favoriteItems().length()+" gespeicherte Favoriten",()->favoritesScreen());
    settingsRow(contents,"Fasten, Pet & Einstellungen","Verläufe, Ausstattung und deine Optionen",()->profilePage());
    contents.addView(label("API-Schlüssel bleiben aus Sicherheitsgründen außerhalb der Sicherungsdatei.",12));page.addView(contents);
    LinearLayout baseline=card(Color.WHITE);baseline.addView(label("Dein vertrautes Design",17));baseline.addView(label("Du kannst jederzeit zum bisherigen hellen oder dunklen Design wechseln. Deine Einträge bleiben dabei erhalten.",12));
    action(baseline,"Design / Thema",()->themeDialog());page.addView(baseline);
  }

  private void faqScreen(){
    shell("Hilfe & FAQ");
    LinearLayout intro=card(LAV);
    intro.addView(label("❔ Häufige Fragen",20));
    intro.addView(label("Tippe auf eine Frage für die Antwort.",13));page.addView(intro);
    final String[][] faq={
      {"Portion oder Gramm – wo ist der Unterschied?",
       "Im Lebensmitteldialog wählst du zwischen „Portionen (schnell)“ und „Menge in g/ml (genau)“. Die Portion nutzt die hinterlegte Referenz, bei Gramm bestimmst du die genaue Menge."},
      {"Kann ich 0,2 FitRocket-Punkte buchen?",
       "Ja. FitRocket rechnet bei Mengen proportional und speichert die Punkte auf 0,1 genau. Beispiel: 100 g = 1 P, 20 g = 0,2 P. Das Tagesbudget und das Wochenkonto berücksichtigen Zehntelpunkte."},
      {"Wie funktioniert eine Handvoll Nüsse?",
       "Beispielsweise kann 1 Handvoll = 25 g als Referenz gespeichert sein. Du kannst 1 Portion oder direkt 10 g wählen. Die neue Punktzahl wird proportional berechnet."},
      {"Was ist, wenn das Portionsgewicht unbekannt ist?",
       "Dann fragt FitRocket beim Wechsel zur Gramm-Eingabe nach dem Gewicht der Referenzportion. Diese Menge wird nicht geschätzt."},
      {"Was bedeutet 0 Punkte für Basislebensmittel?",
       "Die hinterlegten Basislebensmittel haben 0 Punkte. Zusätze wie Butter, Zucker, Käse und Öl müssen separat eingetragen werden."},
      {"Wie funktionieren Favoriten?",
       "Tippe im Tagebuch auf einen Eintrag und wähle „Als Favorit speichern“. Beim nächsten Hinzufügen kannst du die Menge ändern und die Punkte werden neu berechnet."},
      {"Wie lösche ich einen falschen Eintrag?",
       "Wische den Tagebucheintrag nach links und bestätige das Löschen. Eigene KI- oder Barcode-Produkte kannst du auch in der Suche entfernen."},
      {"Wie funktioniert das Wochenkonto?",
       "Das Wochenkonto startet montags mit 28 Punkten. Wenn unter Profil → Punktebudget die Punkteübernahme aktiviert ist, werden von einem abgeschlossenen Tag bis zu 4 ungenutzte Tagespunkte übertragen. Du kannst dort auch darauf verzichten. Die Auswahl berechnet die aktuelle Woche neu. Bewegungspunkte können optional hinzukommen."},
      {"Wie zuverlässig ist die KI?",
       "Sie schätzt Zutaten, Mengen und Nährwerte, kann sich aber irren. Kontrolliere alles vor dem Speichern. Die Punkte berechnet FitRocket lokal."},
      {"Wie funktioniert die Wasseranzeige?",
       "Ein Glas entspricht 250 ml. Du kannst Gläser antippen, über Plus und Minus ändern und dein Trinkziel individuell anpassen."},
      {"Wie aktualisiere ich FitRocket?",
       "Unter Profil → App & Hilfe → In-App-Update prüfen wird die signierte APK von GitHub heruntergeladen. Die Installation muss über den Android-Dialog bestätigt werden."},
      {"Bleiben meine Daten bei Updates?",
       "Ein normal signiertes Update erhält die Daten. Vor großen Änderungen empfiehlt sich ein JSON-Backup über Profil → Daten & Sicherheit."},
      {"Wie sichere ich mein Tagebuch?",
       "Profil → Daten & Sicherheit → Backup exportieren. Die JSON-Datei separat aufbewahren. API-Schlüssel werden nicht exportiert."},
      {"Wie aktiviere ich Erklärungstexte wieder?",
       "Profil → Darstellung → Erklärhinweise. Deine Wahl bleibt beim Neustart erhalten."},
      {"Woher kommen die Smartwatch-Werte?",
       "Health Connect kann Schritte und Training aus verbundenen Apps zusammenführen, wenn du die Berechtigung ausdrücklich erteilst."}
    };
    for(String[] item:faq){
      LinearLayout row=card(Color.WHITE);
      settingsRow(row,item[0],"Antwort ansehen",()->new AlertDialog.Builder(this)
        .setTitle(item[0]).setMessage(item[1])
        .setPositiveButton("Schließen",null).show());
      page.addView(row);
    }
  }

  private void profileNameDialog(){
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(18),dp(8),dp(18),dp(8));
    content.addView(label("Wie soll dich FitRocket nennen?",14));
    EditText name=edit("Name (optional)",prefs.getString("profile_name",""),1);
    content.addView(name);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Profilname")
      .setView(content).setNegativeButton("Abbrechen",null)
      .setPositiveButton("Speichern",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      String value=name.getText().toString().trim();
      if(value.length()>40){msg("Bitte maximal 40 Zeichen verwenden.");return;}
      prefs.edit().putString("profile_name",value).apply();dialog.dismiss();profilePage();
    }));
    dialog.show();
  }

  private void themeDialog(){
    String[] choices={"Galaktik Dark","Systemeinstellung (klassisch)","Hell (klassisch)","Dunkel (klassisch)"};
    String[] values={FitRocketTheme.GALACTIC,FitRocketTheme.SYSTEM,FitRocketTheme.LIGHT,FitRocketTheme.DARK};
    String saved=FitRocketTheme.normalized(prefs.getString(FitRocketTheme.KEY,FitRocketTheme.SYSTEM));
    int chosen=FitRocketTheme.GALACTIC.equals(saved)?0:FitRocketTheme.DARK.equals(saved)?3:FitRocketTheme.LIGHT.equals(saved)?2:1;
    new AlertDialog.Builder(this).setTitle("Darstellung")
      .setSingleChoiceItems(choices,chosen,(d,which)->{
        String value=values[which];
        d.dismiss();
        if(!value.equals(saved)){
          prefs.edit().putString(FitRocketTheme.KEY,value).apply();
          currentScreen="Profil";recreate();
        }
      }).setNeutralButton("Vorheriges Design",(d,w)->{
        prefs.edit().putString(FitRocketTheme.KEY,FitRocketTheme.normalized(prefs.getString("appearanceBeforeGalactic",FitRocketTheme.SYSTEM))).apply();currentScreen="Profil";recreate();
      }).setNegativeButton("Abbrechen",null).show();
  }

  private String installedVersion(){
    try{
      return getPackageManager().getPackageInfo(getPackageName(),0).versionName;
    }catch(Exception e){return "0.0.0";}
  }

  private void openSafeUrl(String target){
    if(!(target.equals(FitRocketUpdate.REPO) ||
        target.startsWith(FitRocketUpdate.REPO+"/releases/"))){
      msg("Unbekannter Download-Link.");return;
    }
    try{
      startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(target)));
    }catch(Exception e){msg("Kein Browser gefunden.");}
  }

  private boolean waitingForUpdatePermission=false;

  private void installDownloadedUpdate(java.io.File apk){
    if(!FitRocketInAppUpdate.hasInstallerPermission(this)){
      waitingForUpdatePermission=true;
      new AlertDialog.Builder(this).setTitle("Installation erlauben")
        .setMessage("Android muss FitRocket einmalig erlauben, Updates aus dieser App "
          +"zu installieren. Die neue APK wurde bereits innerhalb von FitRocket "
          +"heruntergeladen und auf App-Identität, Versionsnummer und Signatur geprüft. "
          +"Aktiviere „Aus dieser Quelle zulassen“ und kehre zur App zurück. "
          +"Android fragt danach vor der eigentlichen Installation nochmals um Zustimmung.")
        .setPositiveButton("Berechtigung öffnen",(d,w)->{
          try{FitRocketInAppUpdate.openPermissionSettings(this);}
          catch(Exception ex){
            waitingForUpdatePermission=false;
            msg("Android-Einstellungen konnten nicht geöffnet werden.");
          }
        })
        .setNegativeButton("Abbrechen",(d,w)->waitingForUpdatePermission=false)
        .show();
      return;
    }
    waitingForUpdatePermission=false;
    try{
      FitRocketInAppUpdate.launchInstaller(this,apk);
    }catch(Exception ex){
      new AlertDialog.Builder(this).setTitle("Update konnte nicht gestartet werden")
        .setMessage(ex.getMessage()==null?"Unbekannter Fehler.":ex.getMessage())
        .setPositiveButton("OK",null).show();
    }
  }

  private void downloadAndInstallUpdate(FitRocketUpdate.Release release){
    if(release.apkUrl.isEmpty()){
      new AlertDialog.Builder(this).setTitle("Kein APK-Download vorhanden")
        .setMessage("Das Release enthält keine passende FitRocket.apk. "
          +"Bitte die offizielle Release-Seite prüfen.")
        .setPositiveButton("Release öffnen",(d,w)->openSafeUrl(release.pageUrl))
        .setNegativeButton("Schließen",null).show();
      return;
    }
    ProgressDialog loading=new ProgressDialog(this);
    loading.setTitle("FitRocket "+release.version+" herunterladen");
    loading.setMessage("Sicheres Update wird direkt in der App geladen …");
    loading.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
    loading.setMax(100);
    loading.setIndeterminate(true);
    loading.setCancelable(false);
    loading.show();
    FitRocketInAppUpdate.download(this,release,new FitRocketInAppUpdate.Callback(){
      @Override public void onProgress(int percent){
        if(!loading.isShowing())return;
        if(percent>=0){loading.setIndeterminate(false);loading.setProgress(percent);}
        else loading.setIndeterminate(true);
      }
      @Override public void onReady(java.io.File apk){
        loading.dismiss();
        new AlertDialog.Builder(MainActivity.this)
          .setTitle("Update ist bereit")
          .setMessage("FitRocket "+release.version+" wurde heruntergeladen. "
            +"Die APK gehört zu FitRocket und wurde vorab mit der "
            +"Signatur der installierten App verglichen. "
            +"Android benötigt noch deine Bestätigung zur Installation. "
            +"Deine App-Daten bleiben bei einem regulären Update erhalten.")
          .setPositiveButton("Jetzt installieren",(d,w)->installDownloadedUpdate(apk))
          .setNegativeButton("Später",null).show();
      }
      @Override public void onFailure(String reason){
        loading.dismiss();
        new AlertDialog.Builder(MainActivity.this)
          .setTitle("Update konnte nicht geladen werden")
          .setMessage(reason)
          .setPositiveButton("Release öffnen",(d,w)->openSafeUrl(release.pageUrl))
          .setNegativeButton("Schließen",null).show();
      }
    });
  }

  private void checkForUpdates(){
    AlertDialog loading=new AlertDialog.Builder(this)
      .setTitle("Updateprüfung").setMessage("Prüfe das aktuelle GitHub Release …")
      .setCancelable(false).create();loading.show();
    FitRocketUpdate.check(this,new FitRocketUpdate.Callback(){
      @Override public void onSuccess(FitRocketUpdate.Release release){
        loading.dismiss();
        boolean update;
        try{update=FitRocketUpdate.newer(release.version,installedVersion());}
        catch(Exception e){msg("Versionsvergleich fehlgeschlagen.");return;}
        if(!update){
          new AlertDialog.Builder(MainActivity.this)
            .setTitle("FitRocket ist aktuell")
            .setMessage("Installiert: v"+installedVersion()+
               "\nNeueste Veröffentlichung: "+release.version)
            .setPositiveButton("OK",null)
            .setNeutralButton("Release öffnen",(d,w)->openSafeUrl(release.pageUrl)).show();
          return;
        }
        String notes=release.notes.isEmpty()?"Neues Update verfügbar.":release.notes;
        new AlertDialog.Builder(MainActivity.this)
          .setTitle("Update "+release.version+" verfügbar")
          .setMessage("Installiert: v"+installedVersion()+
            "\n\n"+notes+"\n\nFitRocket kann die neue APK jetzt direkt herunterladen und "
            +"den Android-Installationsdialog öffnen. Kein Browser oder manuelles "
            +"Suchen einer APK nötig. Android benötigt weiterhin deine Zustimmung. "
            +"Ein Backup vor einem größeren Update ist empfehlenswert.")
          .setPositiveButton("In FitRocket aktualisieren",(d,w)->downloadAndInstallUpdate(release))
          .setNeutralButton("Release ansehen",(d,w)->openSafeUrl(release.pageUrl))
          .setNegativeButton("Später",null).show();
      }
      @Override public void onFailure(String message){
        loading.dismiss();
        new AlertDialog.Builder(MainActivity.this).setTitle("Updateprüfung")
          .setMessage(message)
          .setPositiveButton("GitHub öffnen",(d,w)->
            openSafeUrl(FitRocketUpdate.REPO+"/releases"))
          .setNegativeButton("Schließen",null).show();
      }
    });
  }

  private void waterScreen(){
    shell("Trinken");heading("Deine Wasserbilanz");
    page.addView(waterCard(today()));
    if(showHints())page.addView(label("Jedes Glas zählt 250 ml. Du bestimmst dein Tagesziel selbst.",13));
    LinearLayout reminder=card(Color.WHITE);
    settingsRow(reminder,"Wassererinnerungen",
       prefs.getBoolean("waterReminderEnabled",false)?"Eingeschaltet":"Ausgeschaltet",
       ()->waterReminderSettings());page.addView(reminder);
  }
  private boolean rolloverEnabled(){return prefs.getBoolean(FitRocketPointLedger.ROLLOVER_KEY,true);}
  private void settingsDialog(){
    LinearLayout form=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(8),dp(20),dp(8));
    EditText daily=edit("Tagesbudget",String.valueOf(budget),2),week=edit("Wochenstart-Punkte",String.valueOf(weekly),2);
    form.addView(label("Tagesbudget (persönlich festlegen)",14));form.addView(daily);
    form.addView(label("Wochenstart-Punkte",14));form.addView(week);
    Switch rollover=new Switch(this);rollover.setText("Übrige Tagespunkte übernehmen");
    rollover.setTextColor(ink());rollover.setChecked(rolloverEnabled());rollover.setPadding(dp(6),dp(12),dp(6),dp(12));form.addView(rollover);
    form.addView(label("An: Nach Tagesabschluss kommen bis zu 4 übrige Punkte ins Wochenkonto. Aus: Du verzichtest auf diese Punkte. Das Tagesbudget bleibt gleich.",13));
    form.addView(label("Die Auswahl gilt für die gesamte aktuelle Woche und berechnet das Wochenkonto sofort neu. Montags startet es neu.",13));
    ScrollView scroll=new ScrollView(this);scroll.addView(form);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Punktebudget").setView(scroll)
      .setPositiveButton("Speichern",null).setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        int bb=FitRocketExpression.integer(daily.getText().toString()),ww=FitRocketExpression.integer(week.getText().toString());
        if(bb<1||bb>200||ww<0||ww>500)throw new IllegalArgumentException();
        budget=bb;weekly=ww;prefs.edit().putInt("budget",bb).putInt("weekly",ww)
          .putBoolean(FitRocketPointLedger.ROLLOVER_KEY,rollover.isChecked()).apply();
        FitRocketWidget.refresh(this);dialog.dismiss();profilePage();
      }catch(Exception e){msg("Bitte Tagesbudget 1–200 und Wochenstart-Punkte 0–500 eingeben.");}
    }));dialog.show();
  }
  private void statistics(){shell("Statistiken");LocalDate now=LocalDate.now(),start=now.minusDays(now.getDayOfWeek().getValue()-1);page.addView(label("Diese Woche",20));double weeklyUsed=0;for(int i=0;i<7;i++){LocalDate date=start.plusDays(i);double n=used(date.toString());weeklyUsed+=n;page.addView(label(date.getDayOfWeek().toString().substring(0,2)+" "+pretty(date.toString())+": "+pt(n)+" Punkte",15));}page.addView(label("Gesamt: "+pt(weeklyUsed)+" Punkte; Ø "+String.format(Locale.GERMAN,"%.1f",weeklyUsed/7.0)+" pro Kalendertag",15));page.addView(label("Dieser Monat",20));LocalDate first=now.withDayOfMonth(1);double total=0;int tracked=0,days=now.getDayOfMonth();for(int i=0;i<days;i++){String day=first.plusDays(i).toString();total+=used(day);if(count(day)>0)tracked++;}page.addView(label("Erfasste Punkte: "+pt(total)+" · Tage mit Einträgen: "+tracked+" / "+days,16));page.addView(label("Wochenkonto: "+weekly+" Start + "+pt(rolloversWeek())+" Tagesübertrag + "
   +activityCredit()+" Bewegungsbonus − "+pt(spentWeek())+" verbraucht = "+pt(availableWeek())+" Punkte übrig",15));page.addView(label("Ø je dokumentiertem Tag: "+(tracked>0?String.format(Locale.GERMAN,"%.1f",total/(double)tracked):"–"),16));if(showHints())page.addView(label("Achtung: Fehlende Tage gelten nicht als Null-Punkte-Tage.",13));if(!weights.isEmpty()){page.addView(label("Gewichtseinträge: "+weights.size(),16));for(int i=weights.size()-1;i>=Math.max(0,weights.size()-8);i--)page.addView(label(pretty(weights.get(i).optString("date"))+" · "+weights.get(i).optString("kg")+" kg",14));}}
  private double latestWeight(){
    double value=0;String lastDate="";
    for(JSONObject x:weights){
      String day=x.optString("date");
      double kg=x.optDouble("kg",0);
      if(kg>0 && day.compareTo(lastDate)>=0){value=kg;lastDate=day;}
    }
    if(value<=0&&profileReady())return weightKg();
    return value;
  }
  private double earliestWeight(){
    double value=0;String firstDate="9999-12-31";
    for(JSONObject x:weights){
      String day=x.optString("date");double kg=x.optDouble("kg",0);
      if(kg>0&&day.compareTo(firstDate)<0){value=kg;firstDate=day;}
    }
    return value;
  }
  private double goalWeight(){
    try{
      String val=prefs.getString("weightGoal","");
      return val.isEmpty()?0:Double.parseDouble(val);
    }catch(Exception e){return 0;}
  }
  private void goalWeightDialog(){
    LinearLayout content=new LinearLayout(this);content.setPadding(dp(18),dp(10),dp(18),dp(10));content.setOrientation(LinearLayout.VERTICAL);
    content.addView(label("Dein persönliches Wunschgewicht in Kilogramm",14));
    EditText edit=edit("Zielgewicht",goalWeight()>0?String.format(Locale.GERMAN,"%.1f",goalWeight()):"",8194);
    content.addView(edit);
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Gewichtsziel").setView(content)
      .setPositiveButton("Speichern",null).setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        double kg=num(edit.getText().toString());
        if(!Double.isFinite(kg)||kg<20||kg>300)throw new IllegalArgumentException();
        prefs.edit().putString("weightGoal",String.valueOf(kg)).apply();
        dialog.dismiss();weightScreen();
      }catch(Exception e){msg("Bitte ein Zielgewicht zwischen 20 und 300 kg eingeben.");}
    }));
    dialog.show();
  }
  private void weightScreen(){
    shell("Gewicht");
    LinearLayout summaryCard=card(Color.WHITE);
    TextView title=label("⚖ Dein Gewichtsverlauf",20);title.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);
    summaryCard.addView(title);
    LinearLayout metrics=new LinearLayout(this);metrics.setOrientation(LinearLayout.HORIZONTAL);
    double first=earliestWeight(),latest=latestWeight(),goal=goalWeight();
    String[] values={
      first>0?String.format(Locale.GERMAN,"%.1f kg",first):"–",
      latest>0?String.format(Locale.GERMAN,"%.1f kg",latest):"–",
      goal>0?String.format(Locale.GERMAN,"%.1f kg",goal):"–"
    };
    String[] names={"Start","Aktuell","Ziel"};
    for(int i=0;i<3;i++){
      LinearLayout metric=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);metric.setOrientation(LinearLayout.VERTICAL);
      TextView val=label(values[i],17);val.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);val.setGravity(Gravity.CENTER);
      TextView caption=label(names[i],12);caption.setGravity(Gravity.CENTER);
      metric.addView(val);metric.addView(caption);metrics.addView(metric,new LinearLayout.LayoutParams(0,-2,1));
    }
    summaryCard.addView(metrics);
    if(first>0&&latest>0)summaryCard.addView(label(
      "Seit Beginn: "+String.format(Locale.GERMAN,"%+.1f kg",latest-first),15));
    Double weeklyAverage=FitRocketInsights.movingAverage(weights,LocalDate.now(),7);
    Double monthlyShift=FitRocketInsights.periodChange(weights,LocalDate.now(),30);
    if(weeklyAverage!=null)summaryCard.addView(label(String.format(Locale.GERMAN,
      "Ø letzte 7 Tage: %.1f kg",weeklyAverage),15));
    if(monthlyShift!=null)summaryCard.addView(label(String.format(Locale.GERMAN,
      "Vergleich zum Vormonat (geglättet): %+.1f kg",monthlyShift),14));
    summaryCard.addView(label("Durchschnitt nur aus tatsächlich eingetragenen Messungen.",12));
    action(summaryCard,"＋ Gewicht eintragen",()->weightDialog());
    action(summaryCard,"🎯 Zielgewicht festlegen",()->goalWeightDialog());
    page.addView(summaryCard);
    LinearLayout chart=card(Color.WHITE);
    chart.addView(label("Deine Entwicklung",18));
    chart.addView(new FitRocketWeightChart(this,weights,goal>0?goal:null),
      new LinearLayout.LayoutParams(-1,dp(265)));
    page.addView(chart);
    heading("Letzte Messungen");
    ArrayList<JSONObject> sorted=new ArrayList<>(weights);
    sorted.sort((one,two)->two.optString("date").compareTo(one.optString("date")));
    int n=0;
    for(JSONObject item:sorted){
      LinearLayout line=card(Color.WHITE);
      line.addView(label(pretty(item.optString("date"))+"  ·  "+
          String.format(Locale.GERMAN,"%.1f kg",item.optDouble("kg")),16));
      page.addView(line);
      line.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Messung löschen?")
        .setMessage(pretty(item.optString("date"))+" · "+item.optString("kg")+" kg")
        .setPositiveButton("Löschen",(d,w)->{
          weights.remove(item);persist("weights",weights);weightScreen();
        }).setNegativeButton("Abbrechen",null).show());
      if(++n>=12)break;
    }
    if(sorted.isEmpty())page.addView(label("Noch keine Messungen eingetragen.",14));
  }
  private void weightDialog(){
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(6),dp(20),dp(8));
    content.addView(label("Wie viel wiegst du heute?",16));
    double initial=latestWeight();
    if(initial<30||initial>250)initial=80;
    TextView preview=label(String.format(Locale.GERMAN,"%.1f kg",initial),22);preview.setGravity(Gravity.CENTER);
    content.addView(preview);
    SeekBar scale=new SeekBar(this);scale.setMax(2200);
    scale.setProgress((int)Math.round(initial*10)-300);
    content.addView(scale);
    TextView range=label("30 kg                                                  250 kg",11);
    range.setGravity(Gravity.CENTER);content.addView(range);
    EditText input=edit("Kilogramm (z. B. 81,4)",String.format(Locale.GERMAN,"%.1f",initial),8194);
    content.addView(input);
    scale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
        if(fromUser){
          double value=(progress+300)/10.0;
          preview.setText(String.format(Locale.GERMAN,"%.1f kg",value));
          input.setText(String.format(Locale.GERMAN,"%.1f",value));
        }
      }
      public void onStartTrackingTouch(SeekBar b){}
      public void onStopTrackingTouch(SeekBar b){}
    });
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Gewicht erfassen").setView(content)
      .setPositiveButton("Speichern",null).setNegativeButton("Abbrechen",null).create();
    dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(btn->{
      try{
        double kg=num(input.getText().toString());
        if(!Double.isFinite(kg)||kg<20||kg>400)throw new IllegalArgumentException();
        JSONObject x=new JSONObject();x.put("date",today());x.put("kg",kg);
        // One measurement per day; replace the prior value without multiplying chart markers.
        weights.removeIf(item->today().equals(item.optString("date")));
        weights.add(x);persist("weights",weights);
        if(profileReady())prefs.edit().putString("profile_weight",String.valueOf(kg)).apply();
        dialog.dismiss();weightScreen();
      }catch(Exception e){msg("Bitte ein gültiges Gewicht in Kilogramm eingeben.");}
    }));
    dialog.show();
  }

  private LocalDate weekStart(){LocalDate d=LocalDate.now();return d.minusDays(d.getDayOfWeek().getValue()-1);}
  private boolean profileReady(){
    return prefs.contains("profile_age") && prefs.contains("profile_height")
        && prefs.contains("profile_weight") && prefs.contains("profile_sex");
  }
  private double weightKg(){return Double.parseDouble(prefs.getString("profile_weight","75"));}
  private double restDaily(){return FitRocketMath.restingCalories(
      prefs.getInt("profile_age",35), prefs.getInt("profile_height",170),
      weightKg(),prefs.getInt("profile_sex",2));}
  private void profileDialog(){
    LinearLayout box=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(8),dp(20),dp(8));
    box.addView(label("Deine Werte für die persönliche Aktivitätsrechnung",16));
    EditText age=edit("Alter",prefs.contains("profile_age")?String.valueOf(prefs.getInt("profile_age",35)):"",2);
    EditText height=edit("Körpergröße (cm)",prefs.contains("profile_height")?String.valueOf(prefs.getInt("profile_height",170)):"",2);
    EditText weight=edit("Körpergewicht (kg)",prefs.getString("profile_weight",prefs.getString("activityWeight","")),8194);
    box.addView(label("Alter",13));box.addView(age);box.addView(label("Größe (cm)",13));box.addView(height);
    box.addView(label("Gewicht (kg)",13));box.addView(weight);
    Spinner type=new Spinner(this);
    type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
      new String[]{"Weibliches Referenzprofil","Männliches Referenzprofil","Mittelwert / nicht angeben"}));
    type.setSelection(prefs.getInt("profile_sex",2));box.addView(label("Stoffwechsel-Referenzprofil",13));box.addView(type);
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Dein Bewegungsprofil").setView(box).setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();
    d.setOnShowListener(v->d.getButton(-1).setOnClickListener(btn->{
      try{
        int a=FitRocketExpression.integer(age.getText().toString());
        int h=FitRocketExpression.integer(height.getText().toString());
        double w=num(weight.getText().toString());
        int t=type.getSelectedItemPosition();
        double kcal=FitRocketMath.restingCalories(a,h,w,t);
        prefs.edit().putInt("profile_age",a).putInt("profile_height",h).putString("profile_weight",String.valueOf(w))
            .putInt("profile_sex",t).apply();
        d.dismiss();profilePage();
      }catch(Exception e){msg("Bitte Alter (18–100), Größe (120–230 cm) und Gewicht (30–300 kg) prüfen.");}
    }));d.show();
  }
  private JSONObject stepMap(){
    try{return new JSONObject(prefs.getString("stepDays","{}"));}
    catch(Exception e){return new JSONObject();}
  }
  private JSONObject healthStepMap(){
    try{return new JSONObject(prefs.getString("healthStepDays","{}"));}
    catch(Exception e){return new JSONObject();}
  }
  private int stepsFor(String date){
    JSONObject manual=stepMap().optJSONObject(date);
    int manualCount=manual==null?0:manual.optInt("total");
    if(prefs.getBoolean("healthUse",false) && prefs.getBoolean("healthStepsPreferred",true) && healthPermissionsGranted()){
      JSONObject watch=healthStepMap().optJSONObject(date);
      if(watch!=null && watch.optInt("total")>0)return watch.optInt("total");
    }
    return manualCount;
  }
  private int cadenceFor(String date){JSONObject x=stepMap().optJSONObject(date);return x==null?100:x.optInt("cadence",100);}
  private int workoutStepsFor(String date){
    long total=0;for(JSONObject a:activities){
      if(!date.equals(a.optString("date")))continue;
      if(a.has("workoutSteps"))total+=a.optInt("workoutSteps");
      else if("Gehen".equals(a.optString("name")))total+=(long)a.optInt("minutes")*100;
      else if("Laufen".equals(a.optString("name")))total+=(long)a.optInt("minutes")*150;
    }
    return (int)Math.min(100000,total);
  }
  private double stepKcalFor(String date){
    if(!profileReady())return 0;
    int steps=stepsFor(date);
    if(steps==0)return 0;
    int threshold=prefs.getInt("stepBaseline",3000);
    int eligible=FitRocketMath.extraSteps(steps,threshold,workoutStepsFor(date));
    return FitRocketMath.stepCalories(restDaily(),eligible,cadenceFor(date));
  }
  private int stepPointsFor(String date){
    JSONObject snapshots;
    try{snapshots=new JSONObject(prefs.getString("stepPointHistory","{}"));}
    catch(Exception e){snapshots=new JSONObject();}
    if(!date.equals(today())&&snapshots.has(date))return snapshots.optInt(date,0);
    int points=FitRocketMath.points(stepKcalFor(date),prefs.getInt("kcalPerPoint",65));
    if(!date.equals(today())){
      try{snapshots.put(date,points);
        prefs.edit().putString("stepPointHistory",snapshots.toString()).apply();
      }catch(Exception ignored){}
    }
    return points;
  }
  private void saveStepPointSnapshot(String day){
    if(!profileReady())return;
    try{
      JSONObject snapshots=new JSONObject(prefs.getString("stepPointHistory","{}"));
      snapshots.put(day,FitRocketMath.points(stepKcalFor(day),prefs.getInt("kcalPerPoint",65)));
      prefs.edit().putString("stepPointHistory",snapshots.toString()).apply();
    }catch(Exception ignored){}
  }
  private int totalStepPointsWeek(){
    int n=0;for(int i=0;i<7;i++)n+=stepPointsFor(weekStart().plusDays(i).toString());return n;
  }
  private int pointsOfActivity(JSONObject a){
    return a.has("points")?a.optInt("points"):FitRocketMath.points(a.optDouble("calories"),prefs.getInt("kcalPerPoint",65));
  }
  private int workoutPointsWeek(){
    int sum=0;String start=weekStart().toString(),end=weekStart().plusDays(7).toString();
    for(JSONObject a:activities){String date=a.optString("date");if(date.compareTo(start)>=0&&date.compareTo(end)<0)sum+=pointsOfActivity(a);}
    return sum;
  }
  private void stepDialog(){
    if(!profileReady()){profileDialog();return;}
    JSONObject x=stepMap().optJSONObject(today());
    LinearLayout content=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(10),dp(20),dp(10));
    EditText stepField=edit("Schritte gesamt",x==null?"":String.valueOf(x.optInt("total")),2);
    content.addView(label("Schritte heute (Gesamtwert)",14));content.addView(stepField);
    Spinner pace=new Spinner(this);pace.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
        new String[]{"Gemütlich (80 Schritte/Min.)","Normal (100 Schritte/Min.)","Zügig (120 Schritte/Min.)"}));
    int current=x==null?100:x.optInt("cadence",100);pace.setSelection(current==80?0:current==120?2:1);
    content.addView(label("Gehtempo",14));content.addView(pace);
    content.addView(label("FitRocket zählt nur Schritte über dem Grundwert und berücksichtigt Schritte aus eingetragenen Workouts.",12));
    if(prefs.getBoolean("healthUse",false) && prefs.getBoolean("healthStepsPreferred",true)){
      content.addView(label("Hinweis: Zurzeit werden bevorzugt die Uhr-Schritte genutzt. Wechsle im Aktivitätskonto zur manuellen Schrittquelle.",12));
    }
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Schritte aktualisieren").setView(content).setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();
    d.setOnShowListener(v->d.getButton(-1).setOnClickListener(btn->{
      try{int steps=FitRocketExpression.integer(stepField.getText().toString());if(steps<0||steps>100000)throw new IllegalArgumentException();
        int[] speeds={80,100,120};JSONObject map=stepMap();JSONObject day=new JSONObject();
        day.put("total",steps);day.put("cadence",speeds[pace.getSelectedItemPosition()]);
        map.put(today(),day);prefs.edit().putString("stepDays",map.toString()).apply();
        saveStepPointSnapshot(today());
        d.dismiss();activityPage();
      }catch(Exception e){msg("Bitte eine gültige Schrittzahl eingeben.");}
    }));d.show();
  }

  private int earnedWeek(){return workoutPointsWeek()+totalStepPointsWeek();}
  private double spentWeek(){
    return FitRocketPointLedger.weekSpent(LocalDate.now(),budget,d->used(d.toString()));
  }
  private double rolloversWeek(){
    return FitRocketPointLedger.weekRollovers(LocalDate.now(),budget,d->used(d.toString()),rolloverEnabled());
  }
  private int activityCredit(){return FitRocketMath.credit(earnedWeek(),prefs.getInt("activityShare",100));}
  private double availableWeek(){
    return FitRocketPointLedger.weeklyAvailable(weekly,rolloversWeek(),activityCredit(),spentWeek());
  }

  private void activityPage(){
    if(galactic()&&!galaxyActivityAdvanced){galaxyActivityPage();return;}
    shell("Aktivität");heading("Dein Aktivitätskonto");
    LinearLayout cardProfile=card(Color.WHITE);
    if(profileReady()){
      cardProfile.addView(label("Dein Profil · "+prefs.getInt("profile_age",0)+" J. · "+
        prefs.getInt("profile_height",0)+" cm · "+weightKg()+" kg",16));
      cardProfile.addView(label("Geschätzter Ruhebedarf: "+(int)Math.round(restDaily())+" kcal/Tag",13));
    }else{
      cardProfile.addView(label("Richte dein Bewegungsprofil für persönliche Punkte ein.",15));
    }
    action(cardProfile,profileReady()?"Profil ändern":"Profil einrichten",()->profileDialog());page.addView(cardProfile);
    LinearLayout overview=card(Color.WHITE);
    overview.addView(label("Diese Woche: "+earnedWeek()+" Bewegungspunkte",20));
    overview.addView(label("Training: "+workoutPointsWeek()+" · Schritte: "+totalStepPointsWeek(),15));
    overview.addView(label("Zum Wochenbudget: +"+activityCredit()+" Punkte",16));
    overview.addView(label("Wochenkonto: "+weekly+" Start + "+pt(rolloversWeek())+" Übertrag + "
        +activityCredit()+" Bewegung − "+pt(spentWeek())+" verbraucht = "+pt(availableWeek())+" übrig",14));
    overview.addView(label(rolloverEnabled()?"Täglich höchstens 4 ungenutzte Punkte, Tagesüberträge erst am Folgetag; Bewegungspunkte zählen sofort. Jeden Montag beginnt das Konto neu.":"Punkteübernahme ausgeschaltet: Ungenutzte Tagespunkte verfallen. Bewegungspunkte zählen nach gewähltem Anteil weiterhin sofort.",12));
    overview.addView(label("Tagesbudget bleibt: "+budget+" Punkte",13));page.addView(overview);
    LinearLayout transfers=card(Color.WHITE);
    transfers.addView(label("🌟 Tagesüberträge dieser Woche",17));
    LocalDate startDay=weekStart(),currentDay=LocalDate.now();
    boolean daysFinished=false;
    for(LocalDate day=startDay;day.isBefore(currentDay);day=day.plusDays(1)){
      daysFinished=true;
      double saved=rolloverEnabled()?FitRocketPointLedger.dailyTransfer(budget,used(day.toString())):0;
      transfers.addView(label(pretty(day.toString())+" · +"+pt(saved)+" / 4 P",14));
    }
    if(!rolloverEnabled())transfers.addView(label("Du verzichtest auf Tagesüberträge. Änderbar unter Profil → Punktebudget.",13));
    else if(!daysFinished)transfers.addView(label("Der erste Tagesübertrag wird nach Tagesabschluss gutgeschrieben.",13));
    page.addView(transfers);
    LinearLayout stepCard=card(MINT);
    int all=stepsFor(today());int w=workoutStepsFor(today());int eligible=FitRocketMath.extraSteps(all,prefs.getInt("stepBaseline",3000),w);
    stepCard.addView(label("👟 Schritte heute: "+all,18));
    stepCard.addView(label("Für Punkte: "+eligible+" Schritte · "+stepPointsFor(today())+" Punkte",14));
    stepCard.addView(label("Basis "+prefs.getInt("stepBaseline",3000)+" Schritte · Workouts "+w+" Schritte abgezogen",12));
    if(prefs.getBoolean("healthUse",false) && prefs.getBoolean("healthStepsPreferred",true) && healthPermissionsGranted() && healthStepMap().optJSONObject(today())!=null){
      stepCard.addView(label("Schrittquelle: Health Connect (Synchronisation)",12));
    }
    action(stepCard,"Schritte eintragen / bearbeiten",()->stepDialog());page.addView(stepCard);
    healthSection();
    LinearLayout settings=card(Color.WHITE);
    settings.addView(label("Verrechnung deiner Bewegung",17));
    Spinner share=new Spinner(this);share.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
        new String[]{"0 % · nur sammeln","50 % · teilweise verwenden","100 % · alles verwenden"}));
    int chosen=prefs.getInt("activityShare",100);share.setSelection(chosen==100?2:chosen==50?1:0);
    settings.addView(label("Training und Schritte werden am selben Tag dem Wochenkonto gutgeschrieben (bei 100 %).",12));
    settings.addView(share);
    action(settings,"Auswahl speichern",()->{prefs.edit().putInt("activityShare",share.getSelectedItemPosition()*50).apply();activityPage();});
    action(settings,"Punkte-Regeln anpassen",()->activityRulesDialog());
    page.addView(settings);
    LinearLayout activity=card(Color.WHITE);
    action(activity,"＋ Training hinzufügen",()->addActivityDialog());
    page.addView(activity);
    heading("Deine Workouts diese Woche");
    String start=weekStart().toString(),end=weekStart().plusDays(7).toString();int shown=0;
    for(int i=activities.size()-1;i>=0;i--){
      JSONObject act=activities.get(i);String date=act.optString("date");
      if(date.compareTo(start)<0||date.compareTo(end)>=0)continue;shown++;
      LinearLayout tile=card(Color.WHITE);tile.addView(label(act.optString("name")+" · +"+pointsOfActivity(act)+" P",16));
      tile.addView(label(pretty(date)+" · "+act.optInt("minutes")+" Min. · "+act.optInt("workoutSteps")+" Workout-Schritte"
          +("health_connect".equals(act.optString("source"))?" · ⌚ Health Connect":" · manuell"),13));
      page.addView(tile);
      tile.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Eintrag löschen?").setPositiveButton("Löschen",(d,which)->{
        if("health_connect".equals(act.optString("source"))){
          try{JSONArray hidden=new JSONArray(prefs.getString("healthIgnored","[]"));hidden.put(act.optString("externalId"));
            prefs.edit().putString("healthIgnored",hidden.toString()).apply();}catch(Exception ignored){}
        }
        activities.remove(act);persist("activities",activities);activityPage();}).setNegativeButton("Abbrechen",null).show());
    }
    if(shown==0)page.addView(label("Noch keine Workouts für diese Woche.",14));
    if(galactic())galaxyBack=()->{galaxyActivityAdvanced=false;activityPage();};
  }
  private void galaxyActivityPage(){
    shell("Aktivität");
    LinearLayout steps=card(Color.WHITE);TextView title=label("Schritte heute",15);FitRocketGalaxy.icon(title,"steps",FitRocketGalaxy.CYAN,31);steps.addView(title);
    TextView number=label(String.format(Locale.GERMAN,"%,d",stepsFor(today())),30);number.setTypeface(FitRocketTheme.font(this),Typeface.BOLD);steps.addView(number);
    steps.addView(label("Für Punkte: "+FitRocketMath.extraSteps(stepsFor(today()),prefs.getInt("stepBaseline",3000),workoutStepsFor(today()))+" Schritte · "+stepPointsFor(today())+" P",12));
    Button entry=button("Schritte eintragen / bearbeiten");entry.setTextSize(13);steps.addView(entry);entry.setOnClickListener(v->stepDialog());page.addView(steps);
    heading("Aktivität eintragen");
    LinearLayout types=galactic()?new FitRocketGalaxy.Row(this):new LinearLayout(this);Button walking=button("Gehen"),cycling=button("Radfahren");FitRocketGalaxy.icon(walking,"steps",ink(),24);FitRocketGalaxy.icon(cycling,"progress",ink(),24);
    types.addView(walking,new LinearLayout.LayoutParams(0,dp(61),1));types.addView(cycling,new LinearLayout.LayoutParams(0,dp(61),1));
    final String[] selected={"Gehen"};walking.setBackground(FitRocketGalaxy.selected(this,17));
    walking.setOnClickListener(v->{selected[0]="Gehen";walking.setBackground(FitRocketGalaxy.selected(this,17));cycling.setBackground(FitRocketGalaxy.surface(this,17));});
    cycling.setOnClickListener(v->{selected[0]="Radfahren";cycling.setBackground(FitRocketGalaxy.selected(this,17));walking.setBackground(FitRocketGalaxy.surface(this,17));});page.addView(types);
    page.addView(label("Dauer · Minuten",14));EditText duration=edit("Dauer in Minuten","30",2);page.addView(galaxyStepper(duration,1,600,5));
    Button add=button("Aktivität eintragen");FitRocketGalaxy.styleButton(add,true);FitRocketGalaxy.icon(add,"check",ink(),20);page.addView(add,new LinearLayout.LayoutParams(-1,galaxyControl(49)));add.setOnClickListener(v->addActivityDialog(selected[0],duration.getText().toString()));
    LinearLayout week=card(Color.WHITE);int minutes=0;String start=weekStart().toString(),end=weekStart().plusDays(7).toString();
    for(JSONObject a:activities)if(a.optString("date").compareTo(start)>=0&&a.optString("date").compareTo(end)<0)minutes+=a.optInt("minutes");
    week.addView(label("Diese Woche",18));week.addView(label(minutes+" Min. Bewegung",17));week.addView(label(earnedWeek()+" Bewegungspunkte · +"+activityCredit()+" im Wochenkonto",13));
    for(int i=activities.size()-1;i>=Math.max(0,activities.size()-3);i--){JSONObject a=activities.get(i);if(a.optString("date").compareTo(start)>=0&&a.optString("date").compareTo(end)<0)week.addView(label(a.optString("name")+" · "+a.optInt("minutes")+" Min.",12));}
    page.addView(week);
    LinearLayout options=card(Color.WHITE);action(options,"Schritte, Smartwatch & Punkteregeln",()->{galaxyActivityAdvanced=true;activityPage();});action(options,"Profil einrichten / ändern",()->profileDialog());action(options,"Alle Workouts & Wochenkonto",()->{galaxyActivityAdvanced=true;activityPage();});page.addView(options);
  }
  @Override protected void onPause(){
    if(galaxyDiaryPet!=null)galaxyDiaryPet.setRunning(false);
    if(galaxyWeekBubble!=null)galaxyWeekBubble.setRunning(false);
    if(fastingUi!=null)fastingUi.pause();
    if(petUi!=null)petUi.pause();
    super.onPause();
  }
  @Override protected void onDestroy(){
    if(noSugarDialog!=null){noSugarDialog.dismiss();noSugarDialog=null;}
    if(galaxyWeekBubble!=null)galaxyWeekBubble.setRunning(false);
    if(fastingUi!=null)fastingUi.clear();
    if(petUi!=null)petUi.clear();
    if(Build.VERSION.SDK_INT>=33&&fastingBackCallback!=null)
      getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(fastingBackCallback);
    super.onDestroy();
  }
  @Override public void onBackPressed(){
    if(galactic()&&galaxyBack!=null){galaxyBack.run();return;}
    if("Challenges".equals(currentScreen)){progressPage();return;}
    if("Medaillen-Archiv".equals(currentScreen)){challengesScreen();return;}
    if("Intervallfasten".equals(currentScreen)){if(!fastingUi.handleBack())history();return;}
    super.onBackPressed();
  }
  @Override protected void onResume(){
    super.onResume();
    if(galaxyDiaryPet!=null)galaxyDiaryPet.setRunning(true);
    if(galaxyWeekBubble!=null)galaxyWeekBubble.setRunning(true);
    if(fastingUi!=null)fastingUi.resume();
    if(petUi!=null)petUi.resume();
    if(prefs!=null)FitRocketFastingReminder.schedule(this);
    showPendingNoSugarReview();
    if("Challenges".equals(currentScreen))challengesScreen();
    else if("Medaillen-Archiv".equals(currentScreen))medalArchiveScreen();
    else if("Intervallfasten".equals(currentScreen))fastingScreen();
    FitRocketWidget.refresh(this);
    if(waitingForUpdatePermission && FitRocketInAppUpdate.hasInstallerPermission(this)){
      waitingForUpdatePermission=false;
      java.io.File apk=FitRocketInAppUpdate.updateFile(this);
      // Called only after an explicit user-requested update permission flow.
      installDownloadedUpdate(apk);
    }
    if(prefs!=null && lastRenderedDate!=null && !today().equals(lastRenderedDate)){
      if("Tagebuch".equals(currentScreen)){
        // When midnight passes while today's diary is open, show the new day.
        // Preserve a deliberately selected historical date.
        if(lastRenderedDate.equals(diaryDate.toString()))diaryDate=LocalDate.now();
        history();
      }else if("Aktivität".equals(currentScreen))activityPage();
      else if("Statistiken".equals(currentScreen))statistics();
    }
    if(prefs!=null && prefs.getBoolean("healthUse",false) && !healthBusy
         && android.os.Build.VERSION.SDK_INT>=34 && HealthSync.supported(this) && healthPermissionsGranted()){
      long now=System.currentTimeMillis();
      if(now-prefs.getLong("healthLastAttempt",0)>20L*60*1000)syncHealth(false);
    }
  }
  private boolean healthPermissionsGranted(){
    if(android.os.Build.VERSION.SDK_INT<34)return false;
    return checkSelfPermission(android.health.connect.HealthPermissions.READ_STEPS)==android.content.pm.PackageManager.PERMISSION_GRANTED
        && checkSelfPermission(android.health.connect.HealthPermissions.READ_EXERCISE)==android.content.pm.PackageManager.PERMISSION_GRANTED;
  }
  private void healthSection(){
    LinearLayout health=card(LAV);
    health.addView(label("⌚ Smartwatch & Health Connect",18));
    if(android.os.Build.VERSION.SDK_INT<34 || !HealthSync.supported(this)){
      health.addView(label("Der direkte Health-Connect-Abgleich benötigt Android 14 oder neuer. Manuelle Schritte und Training bleiben verfügbar.",13));
      page.addView(health);return;
    }
    boolean enabled=prefs.getBoolean("healthUse",false);
    boolean granted=healthPermissionsGranted();
    health.addView(label(enabled&&granted?"Verbunden · schreibgeschützter Zugriff":"Noch nicht verbunden",14));
    health.addView(label("Schritte und Workouts der laufenden Woche einlesen. "
        +"Deine Uhr muss sie über ihre Fitness-App in Health Connect bereitstellen.",13));
    if(enabled&&granted){
      long when=prefs.getLong("healthLastSuccess",0);
      health.addView(label(when==0?"Noch nicht synchronisiert":"Letzter Abgleich: "+
           java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT).format(new Date(when)),12));
      action(health,healthBusy?"Synchronisiere …":"Jetzt synchronisieren",()->syncHealth(true));
      action(health,prefs.getBoolean("healthStepsPreferred",true)
          ?"Schrittquelle: Uhr → auf manuell umstellen"
          :"Schrittquelle: manuell → auf Uhr umstellen",()->{
          boolean newValue=!prefs.getBoolean("healthStepsPreferred",true);
          prefs.edit().putBoolean("healthStepsPreferred",newValue).apply();
          activityPage();
      });
      action(health,"Berechtigungen verwalten",()->openHealthSettings());
      action(health,"Health Connect trennen",()->new AlertDialog.Builder(this)
          .setTitle("Verbindung trennen?")
          .setMessage("Die eingelesenen Schritte und Trainingseinheiten werden aus FitRocket entfernt. "
              +"Deine manuellen Einträge bleiben erhalten. Die Android-Zugriffsrechte kannst du separat in Health Connect widerrufen.")
          .setNegativeButton("Abbrechen",null)
          .setPositiveButton("Trennen",(d,w)->disconnectHealth()).show());
    }else{
      action(health,"Health Connect verbinden",()->connectHealth());
    }
    page.addView(health);
  }
  private void connectHealth(){
    if(android.os.Build.VERSION.SDK_INT<34 || !HealthSync.supported(this)){msg("Für den direkten Abgleich wird Android 14 oder neuer benötigt.");return;}
    if(!profileReady()){
      new AlertDialog.Builder(this).setTitle("Bewegungsprofil erforderlich")
        .setMessage("Für die Bewegungspunkte benötigt FitRocket zunächst dein Profil. "
            +"Danach kannst du Health Connect verbinden.")
        .setPositiveButton("Profil öffnen",(d,w)->profileDialog())
        .setNegativeButton("Abbrechen",null).show();
      return;
    }
    if(healthPermissionsGranted()){prefs.edit().putBoolean("healthUse",true).apply();syncHealth(true);return;}
    new AlertDialog.Builder(this).setTitle("Fitnessdaten einlesen?")
      .setMessage("FitRocket möchte deine Schritte und Trainingseinheiten aus Health Connect lesen. "
          +"Es werden keine Daten in Health Connect geschrieben oder an FitRocket-Server versendet. "
          +"Du kannst die Verbindung jederzeit trennen. Die Daten werden nur lokal gespeichert.")
      .setPositiveButton("Berechtigungen auswählen",(d,w)->requestPermissions(new String[]{
          android.health.connect.HealthPermissions.READ_STEPS,
          android.health.connect.HealthPermissions.READ_EXERCISE},HEALTH_PERMISSION_REQUEST))
      .setNegativeButton("Abbrechen",null).show();
  }
  @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grantResults){
    super.onRequestPermissionsResult(request,permissions,grantResults);
    if(request==FitRocketFastingReminder.PERMISSION_REQUEST){
      FitRocketFastingReminder.schedule(this);
      if("Intervallfasten".equals(currentScreen))fastingScreen();
      return;
    }
    if(request!=HEALTH_PERMISSION_REQUEST)return;
    if(healthPermissionsGranted()){
      prefs.edit().putBoolean("healthUse",true).apply();
      syncHealth(true);
    }else{
      msg("Für die gemeinsame Synchronisation werden die Freigaben für Schritte und Training benötigt.");
      activityPage();
    }
  }
  private void openHealthSettings(){
    if(android.os.Build.VERSION.SDK_INT<34)return;
    try{Intent i=new Intent(android.health.connect.HealthConnectManager.ACTION_MANAGE_HEALTH_PERMISSIONS);
      i.putExtra(Intent.EXTRA_PACKAGE_NAME,getPackageName());startActivity(i);
    }catch(Exception e){msg("Öffne Health Connect über die Android-Einstellungen.");}
  }
  private void syncHealth(boolean showResult){
    if(healthBusy || android.os.Build.VERSION.SDK_INT<34 || !HealthSync.supported(this))return;
    if(!healthPermissionsGranted()){
      prefs.edit().putBoolean("healthUse",false).apply();
      if(showResult)msg("Die Health-Connect-Berechtigungen fehlen. Bitte erneut verbinden.");
      if("Aktivität".equals(currentScreen))activityPage();
      return;
    }
    if(!profileReady()){
      if(showResult)msg("Bitte zuerst dein Bewegungsprofil einrichten.");
      return;
    }
    healthBusy=true;
    prefs.edit().putLong("healthLastAttempt",System.currentTimeMillis()).apply();
    HealthSync.readWeek(this,weekStart(),new HealthSync.Callback(){
      @Override public void onSuccess(HealthSync.Result result){
        if(!prefs.getBoolean("healthUse",false)){healthBusy=false;return;}
        try{
          int updated=applyHealthResult(result);
          prefs.edit().putLong("healthLastSuccess",System.currentTimeMillis()).apply();
          if(showResult)msg("Health Connect: 7 Tage Schritte und "+updated+" Trainings übernommen.");
          healthBusy=false;
          if("Aktivität".equals(currentScreen))activityPage();
          else if("Tagebuch".equals(currentScreen))history();
        }catch(Exception e){healthBusy=false;if(showResult)msg("Abgleich nicht gespeichert: "+e.getMessage());}
      }
      @Override public void onFailure(String reason){
        healthBusy=false;
        if(showResult)msg("Synchronisation fehlgeschlagen: "+reason);
        if("Aktivität".equals(currentScreen))activityPage();
      }
    });
  }
  private boolean nearDuplicate(JSONObject saved,String date,int type,long startMs,int minutes){
    int oldType=saved.optInt("typeIndex",-1);
    if(oldType<0){
      String title=saved.optString("name");
      if("Gehen".equals(title))oldType=0;
      else if("Radfahren".equals(title))oldType=1;
      else if("Schwimmen".equals(title))oldType=2;
      else if("Laufen".equals(title))oldType=3;
      else if("Krafttraining".equals(title))oldType=4;
      else if("Yoga".equals(title))oldType=5;
      else if("Tanzen".equals(title))oldType=6;
    }
    return FitRocketSyncRules.isDuplicate(saved.optString("date"),date,oldType,type,
        saved.optInt("minutes"),minutes,saved.optLong("startEpochMs"),startMs);
  }
  private int applyHealthResult(HealthSync.Result result) throws JSONException {
    final String start=weekStart().toString(),end=weekStart().plusDays(7).toString();
    // Build the replacement in memory first; never partially modify the journal on sync errors.
    ArrayList<JSONObject> nextActivities=new ArrayList<>();
    for(JSONObject a:activities){
      boolean inWeek=a.optString("date").compareTo(start)>=0&&a.optString("date").compareTo(end)<0;
      if(!inWeek||!"health_connect".equals(a.optString("source")))nextActivities.add(a);
    }
    Set<String> ignored=new HashSet<>();
    JSONArray hidden=new JSONArray(prefs.getString("healthIgnored","[]"));
    for(int i=0;i<hidden.length();i++)ignored.add(hidden.optString(i));
    Set<String> encountered=new HashSet<>();
    int added=0;
    for(HealthSync.Workout w:result.workouts){
      String date=w.date().toString();
      int type=FitRocketHealthType.typeIndex(w.type);
      int minutes=w.minutes();
      if(date.compareTo(start)<0||date.compareTo(end)>=0||ignored.contains(w.id)
          ||!encountered.add(w.id))continue;
      long epoch=w.start.toEpochMilli();
      boolean duplicate=false;
      for(JSONObject a:nextActivities)if(nearDuplicate(a,date,type,epoch,minutes)){duplicate=true;break;}
      if(duplicate)continue;
      double met=FitRocketMath.activityMet(type,1);
      double active=FitRocketMath.activeCalories(restDaily(),met,minutes);
      int steps=type==0?minutes*100:type==3?minutes*150:0;
      JSONObject a=new JSONObject();
      a.put("date",date);a.put("name",FitRocketHealthType.name(type));
      a.put("minutes",minutes);a.put("typeIndex",type);a.put("intensity",1);
      a.put("met",met);a.put("calories",active);
      a.put("points",FitRocketMath.points(active,prefs.getInt("kcalPerPoint",65)));
      a.put("startEpochMs",epoch);a.put("workoutSteps",steps);
      a.put("source","health_connect");a.put("externalId",w.id);a.put("sourceApp",w.source);
      a.put("calcVersion",3);nextActivities.add(a);added++;
    }
    JSONObject stepCopy=healthStepMap();
    for(Map.Entry<String,Integer> e:result.dailySteps.entrySet()){
      JSONObject x=new JSONObject();x.put("total",e.getValue());x.put("cadence",100);
      stepCopy.put(e.getKey(),x);
    }
    // Commit both sync datasets together. Manual step values are never overwritten.
    prefs.edit().putString("healthStepDays",stepCopy.toString())
      .putString("activities",new JSONArray(nextActivities).toString()).apply();
    activities.clear();activities.addAll(nextActivities);
    for(String day:result.dailySteps.keySet())saveStepPointSnapshot(day);
    return added;
  }
  private void disconnectHealth(){
    healthBusy=false;
    JSONObject previousHealthDays=healthStepMap();
    ArrayList<JSONObject> retained=new ArrayList<>();
    for(JSONObject x:activities)if(!"health_connect".equals(x.optString("source")))retained.add(x);
    activities.clear();activities.addAll(retained);
    prefs.edit().putBoolean("healthUse",false).remove("healthStepDays")
      .remove("healthIgnored").remove("healthLastAttempt").remove("healthLastSuccess").remove("healthStepsPreferred")
      .putString("activities",new JSONArray(activities).toString()).apply();
    // Rebuild snapshots from the remaining MANUAL steps rather than keeping
    // credits from a disconnected watch source.
    for(java.util.Iterator<String> keys=previousHealthDays.keys();keys.hasNext();){
      String day=keys.next();
      saveStepPointSnapshot(day);
    }
    msg("Health-Connect-Daten wurden aus FitRocket entfernt.");
    activityPage();
  }
  private void activityRulesDialog(){
    LinearLayout box=new LinearLayout(this);box.setPadding(dp(18),dp(10),dp(18),dp(10));box.setOrientation(LinearLayout.VERTICAL);
    box.addView(label("Grundschritte pro Tag",14));
    EditText threshold=edit("Grundschritte",String.valueOf(prefs.getInt("stepBaseline",3000)),2);box.addView(threshold);
    box.addView(label("Aktive Kalorien je Bewegungspunkt",14));
    EditText kcal=edit("Kalorien je Punkt",String.valueOf(prefs.getInt("kcalPerPoint",65)),2);box.addView(kcal);
    AlertDialog d=new AlertDialog.Builder(this).setTitle("FitRocket-Punkteregeln").setView(box).setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();
    d.setOnShowListener(v->d.getButton(-1).setOnClickListener(btn->{
      try{int steps=FitRocketExpression.integer(threshold.getText().toString());
        int value=FitRocketExpression.integer(kcal.getText().toString());
        if(steps<0||steps>20000||value<30||value>150)throw new IllegalArgumentException();
        prefs.edit().putInt("stepBaseline",steps).putInt("kcalPerPoint",value).apply();
        d.dismiss();activityPage();
      }catch(Exception e){msg("Bitte Grundschritte (0–20000) und kcal je Punkt (30–150) prüfen.");}
    }));d.show();
  }
  private void addActivityDialog(){
    addActivityDialog(null);
  }
  private void addActivityDialog(String preset){addActivityDialog(preset,"30");}
  private void addActivityDialog(String preset,String presetMinutes){
    if(!profileReady()){new AlertDialog.Builder(this).setTitle("Bewegungsprofil fehlt")
      .setMessage("Bitte zuerst Alter, Größe, Gewicht und Referenzprofil hinterlegen.")
      .setPositiveButton("Profil öffnen",(d,w)->profileDialog()).setNegativeButton("Abbrechen",null).show();return;}
    LinearLayout box=galactic()?new FitRocketGalaxy.Column(this,8):new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(5),dp(20),dp(5));
    String[] types={"Gehen","Radfahren","Schwimmen","Laufen","Krafttraining","Yoga","Tanzen","Gartenarbeit","Andere Aktivität"};
    Spinner kind=new Spinner(this);kind.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));
    if(preset!=null)for(int i=0;i<types.length;i++)if(types[i].equals(preset))kind.setSelection(i);
    box.addView(label("Sportart",14));box.addView(kind);
    Spinner intensity=new Spinner(this);intensity.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
        new String[]{"Locker","Mittel","Intensiv"}));box.addView(label("Intensität",14));box.addView(intensity);
    EditText duration=edit("Minuten",presetMinutes,2);
    box.addView(label("Trainingsdauer (Minuten)",14));box.addView(duration);
    EditText workoutSteps=edit("Workout-Schritte (optional)","",2);
    box.addView(label("Schritte dieser Einheit, falls im Tageszähler enthalten",12));box.addView(workoutSteps);
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Training erfassen").setView(box).setNegativeButton("Abbrechen",null).setPositiveButton("Berechnen",null).create();
    d.setOnShowListener(v->d.getButton(-1).setOnClickListener(btn->{
      try{
        int minutes=FitRocketExpression.integer(duration.getText().toString());
        int sport=kind.getSelectedItemPosition(),level=intensity.getSelectedItemPosition();
        if(minutes<1||minutes>600)throw new IllegalArgumentException();
        double met=FitRocketMath.activityMet(sport,level);
        double kcal=FitRocketMath.activeCalories(restDaily(),met,minutes);
        int points=FitRocketMath.points(kcal,prefs.getInt("kcalPerPoint",65));
        int defaultSteps=(sport==0?minutes*100:sport==3?minutes*150:0);
        int counted=workoutSteps.getText().toString().trim().isEmpty()?defaultSteps:FitRocketExpression.integer(workoutSteps.getText().toString());
        if(counted<0||counted>100000)throw new IllegalArgumentException();
        d.dismiss();
        final int finalSteps=counted;
        new AlertDialog.Builder(this).setTitle("Training speichern")
          .setMessage(types[sport]+" · "+minutes+" Min.\n"+String.format(Locale.GERMAN,"%.0f",kcal)+" aktive kcal\n"+points+" Bewegungspunkte\n"+counted+" Schritte nicht doppelt zählen")
          .setPositiveButton("Speichern",(dialog,which)->{
            try{JSONObject a=new JSONObject();
              a.put("date",today());a.put("name",types[sport]);a.put("typeIndex",sport);
              a.put("startEpochMs",System.currentTimeMillis()-minutes*60000L);
              a.put("minutes",minutes);a.put("intensity",level);a.put("met",met);
              a.put("restingKcal",restDaily());a.put("calories",kcal);a.put("workoutSteps",finalSteps);
              a.put("points",points);a.put("calcVersion",2);
              activities.add(a);persist("activities",activities);activityPage();
            }catch(Exception e){msg("Eintrag konnte nicht gespeichert werden.");}
          }).setNegativeButton("Abbrechen",null).show();
      }catch(Exception e){msg("Bitte Minuten und Schritte prüfen.");}
    }));d.show();
  }
  private void startExport(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"FitRocket-Backup-"+today()+".json");startActivityForResult(i,EXPORT_REQUEST);}
  private void startImport(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");startActivityForResult(i,IMPORT_REQUEST);}
  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if(result!=RESULT_OK||data==null)return;
    if(request==85){
      android.os.Bundle extras=data.getExtras();
      android.graphics.Bitmap bitmap=extras==null?null:(android.graphics.Bitmap)extras.get("data");
      if(bitmap==null){msg("Die Kamera hat kein Foto geliefert.");return;}
      ByteArrayOutputStream bytes=new ByteArrayOutputStream();
      bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG,80,bytes);
      applyRecipePhoto(android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP));
      return;
    }
    if(data.getData()==null)return;
    Uri uri=data.getData();
    if(request==84){
      try(InputStream photo=getContentResolver().openInputStream(uri)){
        applyRecipePhoto(encodedRecipePhoto(photo));
      }catch(Exception e){msg("Bild konnte nicht geladen werden.");}
      return;
    }
    if(request==EXPORT_REQUEST){
      try(OutputStream os=getContentResolver().openOutputStream(uri)){
        JSONObject payload=new JSONObject();
        payload.put("schemaVersion",8);
        payload.put(FitRocketChallenges.KEY,new FitRocketChallengeStore(prefs).refresh(LocalDate.now()).state);
        payload.put("budget",budget);payload.put("weekly",weekly);
        payload.put(FitRocketPointLedger.ROLLOVER_KEY,rolloverEnabled());
        payload.put(FitRocketPet.KEY,FitRocketPet.validated(new JSONObject(prefs.getString(FitRocketPet.KEY,"{}"))));
        payload.put(FitRocketFastingAlarmRules.ENABLED_KEY,prefs.getBoolean(FitRocketFastingAlarmRules.ENABLED_KEY,true));
        payload.put(FitRocketFasting.KEY,FitRocketFasting.validated(new JSONObject(prefs.getString(FitRocketFasting.KEY,FitRocketFasting.empty().toString()))));
        payload.put("profileName",prefs.getString("profile_name",""));
        payload.put("appearance",prefs.getString(FitRocketTheme.KEY,FitRocketTheme.SYSTEM));
        payload.put("galaxyMotion",prefs.getBoolean("galaxyMotion",true));
        payload.put("meals",new JSONArray(prefs.getString("meals","[]")));
        payload.put("weights",new JSONArray(prefs.getString("weights","[]")));
        payload.put("activities",new JSONArray(prefs.getString("activities","[]")));
        payload.put("steps",stepMap());
        try{payload.put("stepPointHistory",new JSONObject(prefs.getString("stepPointHistory","{}")));}
        catch(Exception ignored){}
        payload.put("healthSteps",healthStepMap());
        payload.put("healthIgnored",new JSONArray(prefs.getString("healthIgnored","[]")));
        payload.put("healthStepsPreferred",prefs.getBoolean("healthStepsPreferred",true));
        payload.put("waterDays",waterDays());
        payload.put("waterGoal",waterGoal());
        payload.put("scannedProducts",new JSONArray(prefs.getString("scannedProducts","[]")));
        payload.put("aiFoods",new JSONArray(prefs.getString("aiFoods","[]")));
        JSONArray backedRecipes=new JSONArray(prefs.getString("savedAiRecipes","[]"));
        for(int i=0;i<backedRecipes.length();i++){
          JSONObject recipe=backedRecipes.optJSONObject(i);
          if(recipe!=null&&recipe.has("imageFile")){
            try(InputStream photo=new FileInputStream(recipePhotoFile(recipe.optString("imageFile")))){
              recipe.put("imageData",encodedRecipePhoto(photo));recipe.remove("imageFile");
            }catch(Exception e){throw new IOException("Rezeptfoto fehlt: "+recipe.optString("name"),e);}
          }
          if(recipe!=null && !recipe.has("imageData") && recipe.has("imageUri")){
            try(InputStream photo=getContentResolver().openInputStream(Uri.parse(recipe.optString("imageUri")))){
              recipe.put("imageData",encodedRecipePhoto(photo));
              recipe.remove("imageUri");
            }catch(Exception ignored){/* Old missing photos cannot be recovered */ }
          }
        }
        payload.put("savedAiRecipes",backedRecipes);
        payload.put("hiddenStandardRecipes",new JSONArray(prefs.getString("hiddenStandardRecipes","[]")));
        payload.put("recipeCategoryOverrides",recipeCategoryOverrides());
        payload.put("favoriteMeals",favoriteItems());
        payload.put("waterReminderEnabled",prefs.getBoolean("waterReminderEnabled",false));
        payload.put("waterReminderStart",prefs.getInt("waterReminderStart",9));
        payload.put("waterReminderEnd",prefs.getInt("waterReminderEnd",20));
        payload.put("waterReminderInterval",prefs.getInt("waterReminderInterval",2));
        payload.put("updateChecks",prefs.getBoolean("updateChecks",true));
        payload.put("showHints",showHints());
        payload.put("aiPreferences",prefs.getString("aiPreferences",""));
        if(goalWeight()>0)payload.put("weightGoal",goalWeight());
        payload.put("activityShare",prefs.getInt("activityShare",100));
        payload.put("stepBaseline",prefs.getInt("stepBaseline",3000));
        payload.put("kcalPerPoint",prefs.getInt("kcalPerPoint",65));
        if(profileReady()){
          JSONObject p=new JSONObject();p.put("age",prefs.getInt("profile_age",35));p.put("height",prefs.getInt("profile_height",170));
          p.put("weight",weightKg());p.put("metabolicProfile",prefs.getInt("profile_sex",2));
          payload.put("profile",p);
        }
        os.write(payload.toString(2).getBytes(StandardCharsets.UTF_8));
        msg("Dein FitRocket-Backup wurde gespeichert.");
      }catch(Exception e){msg("Backup fehlgeschlagen.");}
    }else if(request==IMPORT_REQUEST){
      try(InputStream in=getContentResolver().openInputStream(uri)){
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;
        while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>90000000)throw new IOException("Backup zu groß");}
        JSONObject payload=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
        String backupPreview=FitRocketBackupCheck.preview(payload);
        final JSONObject importedFasting=FitRocketBackupCheck.fasting(payload);
        final JSONObject importedPet=FitRocketBackupCheck.pet(payload);
        final JSONObject importedChallenges=FitRocketBackupCheck.challenges(payload);
        final boolean importedFastingReminder=FitRocketBackupCheck.fastingReminderEnabled(payload);
        final boolean importedRollover=FitRocketBackupCheck.rolloverEnabled(payload);
        int schema=payload.optInt("schemaVersion",0);
        if((schema<1||schema>8)||!payload.has("meals")||!payload.has("weights"))throw new IllegalArgumentException();
        JSONArray ma=payload.getJSONArray("meals"),we=payload.getJSONArray("weights");
        JSONArray ac=payload.optJSONArray("activities");if(ac==null)ac=new JSONArray();
        final JSONArray importedActivities=ac;
        if(ma.length()>50000||we.length()>50000||ac.length()>50000)throw new IllegalArgumentException();
        int bb=payload.optInt("budget",23),ww=payload.optInt("weekly",FitRocketWeeklyWallet.DEFAULT_WEEKLY_POINTS);
        if(schema<=3 && ww==0)ww=FitRocketWeeklyWallet.DEFAULT_WEEKLY_POINTS;
        final int importedWeekly=ww;
        int share=payload.optInt("activityShare",100),baseline=payload.optInt("stepBaseline",3000),kpp=payload.optInt("kcalPerPoint",65);
        if(bb<1||bb>200||ww<0||ww>500||!(share==0||share==50||share==100)||
          baseline<0||baseline>20000||kpp<30||kpp>150)throw new IllegalArgumentException();
        JSONObject steps=payload.optJSONObject("steps");if(steps==null)steps=new JSONObject();
        if(steps.length()>2000)throw new IllegalArgumentException();
        JSONObject waterBackup=payload.optJSONObject("waterDays");
        if(waterBackup==null)waterBackup=new JSONObject();
        if(waterBackup.length()>2000)throw new IllegalArgumentException();
        for(java.util.Iterator<String> it=waterBackup.keys();it.hasNext();){
          String day=it.next();int ml=waterBackup.optInt(day,-1);
          if(ml<0||ml>10000||ml%250!=0)throw new IllegalArgumentException();
        }
        final JSONObject importedWater=waterBackup;
        int waterTarget=payload.optInt("waterGoal",1500);
        if(waterTarget<250||waterTarget>6000||waterTarget%250!=0)throw new IllegalArgumentException();
        final int importedWaterGoal=waterTarget;
        JSONArray scanned=payload.optJSONArray("scannedProducts");
        if(scanned==null)scanned=new JSONArray();
        if(scanned.length()>500)throw new IllegalArgumentException();
        final JSONArray importedScanned=scanned;
        JSONArray aiProducts=payload.optJSONArray("aiFoods");
        if(aiProducts==null)aiProducts=new JSONArray();
        if(aiProducts.length()>250)throw new IllegalArgumentException("Zu viele eigene Lebensmittel");
        final JSONArray importedAiFoods=aiProducts;
        JSONArray recipeProducts=payload.optJSONArray("savedAiRecipes");
        if(recipeProducts==null)recipeProducts=new JSONArray();
        if(recipeProducts.length()>80)throw new IllegalArgumentException("Zu viele Rezepte");
        final JSONArray importedAiRecipes=recipeProducts;
        JSONArray importedHidden=payload.optJSONArray("hiddenStandardRecipes");
        if(importedHidden==null)importedHidden=new JSONArray();
        if(importedHidden.length()>500)throw new IllegalArgumentException("Zu viele ausgeblendete Rezepte");
        final JSONArray restoreHidden=importedHidden;
        JSONObject importedCategories=payload.optJSONObject("recipeCategoryOverrides");
        if(importedCategories==null)importedCategories=new JSONObject();
        if(importedCategories.length()>500)throw new IllegalArgumentException("Zu viele Kategorien");
        final JSONObject restoreCategories=importedCategories;
        JSONArray favoriteBackup=payload.optJSONArray("favoriteMeals");
        if(favoriteBackup==null)favoriteBackup=new JSONArray();
        final JSONArray importedFavorites=favoriteBackup;
        boolean reminderEnabled=payload.optBoolean("waterReminderEnabled",false);
        int reminderStart=payload.optInt("waterReminderStart",9);
        int reminderEnd=payload.optInt("waterReminderEnd",20);
        int reminderInterval=payload.optInt("waterReminderInterval",2);
        if(reminderStart<0||reminderStart>22||reminderEnd<=reminderStart||
          reminderEnd>23||reminderInterval<1||reminderInterval>6)
          throw new IllegalArgumentException("Ungültige Erinnerungszeiten");
        final boolean importedReminderEnabled=reminderEnabled;
        final int importedReminderStart=reminderStart,importedReminderEnd=reminderEnd,
          importedReminderInterval=reminderInterval;
        final boolean importedUpdateChecks=payload.optBoolean("updateChecks",true);
        final boolean importedShowHints=payload.optBoolean("showHints",false);
        String preferencesBackup=payload.optString("aiPreferences","");
        if(preferencesBackup.length()>500)throw new IllegalArgumentException("Vorlieben zu lang");
        final String importedAiPreferences=preferencesBackup;
        String importedName=payload.optString("profileName",prefs.getString("profile_name",""));
        if(importedName.length()>40)throw new IllegalArgumentException("Profilname zu lang");
        final String restoredName=importedName;
        final String restoredAppearance=FitRocketTheme.normalized(
          payload.optString("appearance",prefs.getString(FitRocketTheme.KEY,FitRocketTheme.SYSTEM)));
        double weightTarget=payload.optDouble("weightGoal",0);
        if(!Double.isFinite(weightTarget)||weightTarget<0||weightTarget>400)throw new IllegalArgumentException();
        final double importedWeightGoal=weightTarget;
        final JSONObject importedSteps=steps;
        JSONObject importedSnapshot=payload.optJSONObject("stepPointHistory");
        if(importedSnapshot==null)importedSnapshot=new JSONObject();
        if(importedSnapshot.length()>2000)throw new IllegalArgumentException("Zu viele Schrittwerte");
        final JSONObject savedSnapshots=importedSnapshot;
        JSONObject importedHealthSteps=payload.optJSONObject("healthSteps");
        if(importedHealthSteps==null)importedHealthSteps=new JSONObject();
        if(importedHealthSteps.length()>2000)throw new IllegalArgumentException();
        final JSONObject healthSteps=importedHealthSteps;
        JSONArray importedIgnored=payload.optJSONArray("healthIgnored");
        if(importedIgnored==null)importedIgnored=new JSONArray();
        if(importedIgnored.length()>5000)throw new IllegalArgumentException();
        final JSONArray ignoredHealth=importedIgnored;
        JSONObject profile=payload.optJSONObject("profile");
        if(profile!=null){FitRocketMath.restingCalories(profile.getInt("age"),profile.getDouble("height"),
                profile.getDouble("weight"),profile.getInt("metabolicProfile"));}
        final JSONObject importedProfile=profile;
        new AlertDialog.Builder(this).setTitle("Backup importieren?")
          .setMessage(backupPreview+"\n\nBeim Import werden vorhandene lokale Mahlzeiten, "
            +"Gewichte, Aktivitäten, Favoriten, Challenges und Medaillen ersetzt. API-Schlüssel werden nicht importiert. "
            +"Möchtest du fortfahren?")
          .setPositiveButton("Importieren",(d,w)->{
            try{
              for(int i=0;i<importedAiRecipes.length();i++){
                 JSONObject recipe=importedAiRecipes.optJSONObject(i);
                 if(recipe==null)continue;
                 recipe.remove("imageFile");
                 if(recipe.has("imageData")){
                   recipe.put("imageFile",storeRecipePhoto(recipe,recipe.optString("imageData")));
                   recipe.remove("imageData");
                 }
               }
               android.content.SharedPreferences.Editor e=prefs.edit();
              e.putString("meals",ma.toString()).putString("weights",we.toString())
                .putString(FitRocketFasting.KEY,importedFasting.toString())
                .putString(FitRocketPet.KEY,importedPet.toString())
                .putString(FitRocketChallenges.KEY,importedChallenges.toString())
                .putBoolean(FitRocketFastingAlarmRules.ENABLED_KEY,importedFastingReminder)
                .putBoolean(FitRocketPointLedger.ROLLOVER_KEY,importedRollover)
                .putString("activities",importedActivities.toString()).putString("stepDays",importedSteps.toString())
                 .putString("stepPointHistory",savedSnapshots.toString())
                .putString("waterDays",importedWater.toString()).putInt("waterGoal",importedWaterGoal)
                .putString("scannedProducts",importedScanned.toString())
                .putString("aiFoods",importedAiFoods.toString())
                .putString("savedAiRecipes",importedAiRecipes.toString())
                .putString("hiddenStandardRecipes",restoreHidden.toString())
                .putString("recipeCategoryOverrides",restoreCategories.toString())
                .putString("favoriteMeals",importedFavorites.toString())
                .putBoolean("waterReminderEnabled",importedReminderEnabled)
                .putInt("waterReminderStart",importedReminderStart)
                .putInt("waterReminderEnd",importedReminderEnd)
                .putInt("waterReminderInterval",importedReminderInterval)
                .putBoolean("updateChecks",importedUpdateChecks)
                .putBoolean("showHints",importedShowHints)
                .putString("aiPreferences",importedAiPreferences)
                .putString("profile_name",restoredName)
                .putString(FitRocketTheme.KEY,restoredAppearance)
                .putBoolean("galaxyMotion",FitRocketBackupCheck.galaxyMotion(payload))
                .putString("healthStepDays",healthSteps.toString())
                .putString("healthIgnored",ignoredHealth.toString())
                .putBoolean("healthStepsPreferred",payload.optBoolean("healthStepsPreferred",true))
                .putBoolean("healthUse",false).remove("healthLastAttempt").remove("healthLastSuccess")
                .putInt("budget",bb).putInt("weekly",importedWeekly).putBoolean("weekly28MigrationDone",true).putInt("activityShare",share)
                .putInt("stepBaseline",baseline).putInt("kcalPerPoint",kpp);
              if(importedProfile!=null){
                e.putInt("profile_age",importedProfile.getInt("age"))
                  .putInt("profile_height",importedProfile.getInt("height"))
                  .putString("profile_weight",String.valueOf(importedProfile.getDouble("weight")))
                  .putInt("profile_sex",importedProfile.getInt("metabolicProfile"));
              }
              if(importedWeightGoal>0)e.putString("weightGoal",String.valueOf(importedWeightGoal));
              else e.remove("weightGoal");
              boolean changedAppearance=!restoredAppearance.equals(prefs.getString(FitRocketTheme.KEY,FitRocketTheme.SYSTEM));
              e.apply();budget=bb;weekly=importedWeekly;
              readArray("meals",meals);readArray("weights",weights);readArray("activities",activities);
              foods.clear();loadFoods();loadScannedFoods();loadAiFoods();loadRecipes();pruneRecipePhotos();
              FitRocketWaterReminder.schedule(this);
              FitRocketFastingReminder.dismiss(this);FitRocketFastingReminder.schedule(this);
              if(changedAppearance){currentScreen="Tagebuch";recreate();}else history();msg("Backup importiert.");
            }catch(Exception e){msg("Import konnte nicht abgeschlossen werden.");}
          }).setNegativeButton("Abbrechen",null).show();
      }catch(Exception e){msg("Die Backup-Datei ist ungültig.");}
    }
  }
    private class GlassView extends View {
    final String date;
    final Paint p=new Paint(3);
    GlassView(String date){super(MainActivity.this);this.date=date;}
    @Override protected void onDraw(Canvas c){
      super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2,cy=h*.75f;
      double n=used(date);float ratio=(float)(n/Math.max(1,budget));
      float rad=Math.min(w*.34f,h*.62f);RectF arc=new RectF(cx-rad,cy-rad,cx+rad,cy+rad);
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(dp(19));
      p.setColor(dark()?Color.rgb(57,58,72):Color.rgb(250,235,231));c.drawArc(arc,190,160,false,p);
      p.setShader(new SweepGradient(cx,cy,new int[]{Color.rgb(119,211,154),Color.rgb(173,222,98),Color.rgb(255,184,122),Color.rgb(247,115,119),Color.rgb(119,211,154)},new float[]{0f,.34f,.62f,.84f,1f}));
      c.drawArc(arc,190,160*Math.min(1f,Math.max(0f,ratio)),false,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
      p.setColor(ink());p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(28));
      c.drawText(pt(n)+" / "+budget+" P",cx,cy-dp(25),p);
      p.setTypeface(Typeface.DEFAULT);p.setTextSize(dp(13));p.setColor(muted());c.drawText("Gegessen an diesem Tag",cx,cy-dp(4),p);
      if(ratio>1){p.setTextSize(dp(12));p.setColor(dark()?Color.rgb(255,163,154):Color.rgb(205,91,91));c.drawText("Etwas über deinem Ziel",cx,cy+dp(18),p);}
    }
  }
}
