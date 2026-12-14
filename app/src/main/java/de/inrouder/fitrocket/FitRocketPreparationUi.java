package de.inrouder.fitrocket;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.util.*;

/** One explicit weighing-basis choice in both existing nutrition forms. No preference mutation. */
public final class FitRocketPreparationUi {
    private static final String BASIS="food-preparation-basis",REFERENCE="food-preparation-reference";
    private final JSONObject source;private final List<JSONObject> choices;
    private Spinner basis,reference;private LinearLayout references;private TextView explanation;private Runnable changed=()->{};
    public FitRocketPreparationUi(Activity activity,LinearLayout content,JSONObject source,List<JSONObject> foods){
        this.source=source;choices=FitRocketPreparation.cookedChoices(source,foods);if(choices.isEmpty())return;
        TextView heading=text(activity,"Wie hast du gewogen?",16);heading.setTypeface(FitRocketTheme.font(activity),Typeface.BOLD);content.addView(heading);
        basis=new Spinner(activity);basis.setTag(BASIS);basis.setContentDescription("Wiegezustand auswählen");
        basis.setAdapter(new ArrayAdapter<String>(activity,android.R.layout.simple_spinner_dropdown_item,new String[]{"Bitte auswählen","Packungswerte","Gekocht gewogen"}));content.addView(basis);
        references=new FitRocketGalaxy.Column(activity,8);references.addView(text(activity,"Passende gekochte Bibliotheksreferenz",14));
        int offset=choices.size()>1?1:0;String[] names=new String[choices.size()+offset];if(offset==1)names[0]="Bitte auswählen";for(int i=0;i<choices.size();i++)names[i+offset]=choices.get(i).optString("name").replace(" gekocht","");
        reference=new Spinner(activity);reference.setTag(REFERENCE);reference.setContentDescription("Gekochte Bibliotheksreferenz auswählen");reference.setAdapter(new ArrayAdapter<String>(activity,android.R.layout.simple_spinner_dropdown_item,names));references.addView(reference);content.addView(references);
        explanation=text(activity,"",14);content.addView(explanation);
        AdapterView.OnItemSelectedListener listener=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int position,long id){update();changed.run();}public void onNothingSelected(AdapterView<?> p){}};
        basis.setOnItemSelectedListener(listener);reference.setOnItemSelectedListener(listener);update();
    }
    private TextView text(Activity activity,String value,int size){TextView t=new TextView(activity);t.setText(value);t.setTextSize(size);t.setTypeface(FitRocketTheme.font(activity));t.setTextColor(FitRocketTheme.text(activity));t.setPadding(0,FitRocketGalaxy.dp(activity,4),0,FitRocketGalaxy.dp(activity,4));return t;}
    private void update(){
        if(basis==null)return;references.setVisibility(cooked()?View.VISIBLE:View.GONE);
        if(!ready())explanation.setText(cooked()?"Wähle die passende gekochte Nudelsorte oder Reissorte aus der Bibliothek.":"Packungswerte beziehen sich bei Nudeln und Reis häufig auf die trockene Ware. Bitte wähle passend zu deiner gewogenen Menge.");
        else if(cooked())explanation.setText(effective().optString("name")+" · "+FitRocketPointLedger.display(FitRocketPointLedger.food(effective(),100))+" P / 100 g gekocht. Allgemeiner Bibliotheks-Schätzwert ohne Soße oder andere Zusätze. Keine automatische Umrechnung von Trocken- in Kochgewicht.");
        else explanation.setText("Es gelten unverändert die Nährwerte des gescannten Produkts. Verwende das Gewicht im Zustand, auf den sich das Etikett bezieht – bei trockenen Nudeln und Reis das Trockengewicht.");
    }
    public void onChange(Runnable callback){changed=callback;}
    public boolean active(){return basis!=null;}
    public boolean ready(){return !active()||basis.getSelectedItemPosition()==1||(cooked()&&(choices.size()==1||reference.getSelectedItemPosition()>0));}
    public boolean cooked(){return active()&&basis.getSelectedItemPosition()==2;}
    public JSONObject effective(){return cooked()?choices.get(Math.max(0,Math.min(choices.size()-1,reference.getSelectedItemPosition()-(choices.size()>1?1:0)))):source;}
    public void record(JSONObject meal){if(active()&&ready())FitRocketPreparation.record(source,meal,cooked());}
    // Keep the existing positional form keys stable across app upgrades; new selectors have their own keys.
    public static boolean isSelector(View view){return BASIS.equals(view.getTag())||REFERENCE.equals(view.getTag());}
    public static void save(Bundle state,View form){for(String tag:new String[]{BASIS,REFERENCE}){View view=form.findViewWithTag(tag);if(view instanceof Spinner)state.putInt("fitrocket-"+tag,((Spinner)view).getSelectedItemPosition());}}
    public static void restore(Bundle state,View form){for(String tag:new String[]{BASIS,REFERENCE}){View view=form.findViewWithTag(tag);if(view instanceof Spinner){Spinner spinner=(Spinner)view;int value=state.getInt("fitrocket-"+tag,0);spinner.setSelection(Math.max(0,Math.min(spinner.getCount()-1,value)));}}}
}
