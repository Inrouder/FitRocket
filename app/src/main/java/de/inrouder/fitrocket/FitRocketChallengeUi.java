package de.inrouder.fitrocket;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.IntConsumer;

/** Native challenge journal and scrollable medal cabinet in both existing themes. */
public final class FitRocketChallengeUi {
    private final Activity activity;private final LinearLayout root;private final FitRocketChallengeStore store;
    private final Runnable archive,water;private final IntConsumer filterChanged;private int filter;
    private FitRocketChallenges.Evaluation evaluation;private FitRocketChallenges.Snapshot data;
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd.MM.yyyy",Locale.GERMAN);
    public FitRocketChallengeUi(Activity activity,SharedPreferences prefs,LinearLayout root,Runnable archive,Runnable water,int filter,IntConsumer filterChanged){this.activity=activity;this.root=root;store=new FitRocketChallengeStore(prefs);this.archive=archive;this.water=water;this.filter=filter;this.filterChanged=filterChanged;}
    private int dp(float n){return FitRocketGalaxy.dp(activity,n);}
    private boolean galactic(){return FitRocketTheme.isGalactic(activity);}
    private TextView text(String value,int size){TextView t=new TextView(activity);t.setText(value);t.setTextSize(size);t.setTextColor(FitRocketTheme.text(activity));t.setTypeface(FitRocketTheme.font(activity));return t;}
    private TextView title(String value,int size){TextView t=text(value,size);t.setTypeface(FitRocketTheme.font(activity),Typeface.BOLD);return t;}
    private TextView caption(String value){TextView t=text(value,13);t.setTextColor(FitRocketTheme.secondary(activity));return t;}
    private LinearLayout column(){return new FitRocketGalaxy.Column(activity,10);}
    private LinearLayout card(){LinearLayout card=column();card.setPadding(dp(16),dp(16),dp(16),dp(16));if(galactic()){card.setBackground(FitRocketGalaxy.surface(activity,24));FitRocketGalaxy.depth(card,false);}else {GradientDrawable bg=new GradientDrawable();bg.setColor(FitRocketTheme.surface(activity));bg.setCornerRadius(dp(24));card.setBackground(bg);}return card;}
    private Button button(String value,boolean primary,Runnable action){Button b=new Button(activity);b.setText(value);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(FitRocketTheme.font(activity),Typeface.BOLD);b.setTextColor(FitRocketTheme.text(activity));b.setMinHeight(dp(52));b.setPadding(dp(12),dp(10),dp(12),dp(10));if(galactic())FitRocketGalaxy.styleButton(b,primary);else if(primary){b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(FitRocketTheme.accent(activity)));b.setTextColor(Color.WHITE);}b.setOnClickListener(v->run(action));return b;}
    private void run(Runnable task){try{task.run();}catch(Exception e){new AlertDialog.Builder(activity).setMessage(e.getMessage()==null?"Die Aktion konnte nicht gespeichert werden.":e.getMessage()).setPositiveButton("OK",null).show();}}
    private boolean load(){root.removeAllViews();try{evaluation=store.refresh(LocalDate.now());data=store.snapshot();return true;}catch(Exception e){root.addView(caption("Challenges konnten nicht geladen werden. Deine vorhandenen Daten bleiben gespeichert."));root.addView(caption(e.getMessage()==null?"Bitte das Backup prüfen.":e.getMessage()));return false;}}
    public void challenges(){
        if(!load())return;int earned=evaluation.state.optJSONObject("unlocked").length(),fresh=FitRocketChallenges.unseen(evaluation.state);
        int featured=0;boolean discovered=false;for(FitRocketChallenges.Medal candidate:FitRocketChallenges.MEDALS)if(evaluation.state.optJSONObject("unlocked").has(candidate.id)){featured=candidate.art;discovered=true;break;}
        LinearLayout welcome=card();FitRocketMedalView medal=new FitRocketMedalView(activity,featured,discovered);welcome.addView(medal,new LinearLayout.LayoutParams(-1,dp(110)));welcome.addView(title("Kleine Schritte. Große Sternenfreude.",21));
        welcome.addView(text("Dein Maskottchen sammelt mit dir 27 süße Medaillen. Wähle eine Challenge oder entdecke Erfolge aus deinen bisherigen Einträgen.",14));
        welcome.addView(button("Medaillen-Archiv · "+earned+" / 27"+(fresh>0?" · "+fresh+" neu":""),true,archive));root.addView(welcome);
        for(String type:FitRocketChallenges.TYPES)challenge(type);
        LinearLayout info=card();info.addView(title("Dein Tempo zählt",17));info.addView(caption("Die Challenges sind freiwillig. Ruhetage sind in Ordnung. Du verlierst keine Punkte und keine bereits verdienten Medaillen. Trainingserfolge zählen auch sanfte Bewegung wie Spaziergänge; Schritte allein gelten nicht als dokumentiertes Training."));
        info.addView(caption("Die Wasser-Challenge verwendet dein Trinkziel beim Start. Zusätzliche Wasser-Erfolge nutzen das aktuell eingestellte Ziel. Low Carb und No Sugar beruhen auf deinen eigenen Tagesbestätigungen, nicht auf einer automatischen Prüfung deiner Ernährung."));root.addView(info);
    }
    private void challenge(String type){
        LinearLayout box=card();box.setTag("challenge-card:"+type);int art=Arrays.asList(FitRocketChallenges.TYPES).indexOf(type)*3;
        LinearLayout top=new FitRocketGalaxy.Row(activity);FitRocketMedalView medal=new FitRocketMedalView(activity,art,evaluation.state.optJSONObject("unlocked").has(type+"_7"));top.addView(medal,new LinearLayout.LayoutParams(dp(82),dp(82)));top.addView(title(FitRocketChallenges.title(type)+"-Challenge",18),new LinearLayout.LayoutParams(0,-2,1));box.addView(top);
        String description="lowcarb".equals(type)?"Bewusst weniger Kohlenhydrate nach deinem persönlichen Plan. Bestätige abends selbst, ob du dein Tagesziel erreicht hast.":"water".equals(type)?"Erreiche an jedem Challenge-Tag dein beim Start festgelegtes Trinkziel. Die Wassereinträge im Tagebuch zählen automatisch.":"Ohne raffinierten Zucker durch den Tag. Fruchtzucker und natürlicher Milchzucker sind erlaubt. Neue Essenseinträge werden auf Hinweise geprüft; bei einem Verdacht entscheidest du selbst. Bestätige deinen Tag weiterhin selbst.";
        box.addView(text(description,14));JSONObject session=evaluation.state.optJSONObject("runs").optJSONObject(type);
        if(session==null){box.addView(caption("7, 14 oder 30 Tage in Folge · Bronze, Silber und Gold"));box.addView(button("Challenge starten",true,()->choose(type,false)));}
        else {
            LocalDate start=LocalDate.parse(session.optString("start")),end=start.plusDays(session.optInt("days")-1),today=LocalDate.now();FitRocketChallenges.RunProgress p=FitRocketChallenges.runProgress(type,session,data,today);
            box.addView(title((p.complete?"Geschafft! ":p.expired?"Zeitraum beendet · ":"")+p.success+" / "+session.optInt("days")+" Tage",18));
            box.addView(caption(start.format(DATE)+" – "+end.format(DATE)+" · Beste Serie: "+p.best+(p.best==1?" Tag":" Tage")));
            if("water".equals(type))box.addView(caption("Trinkziel dieser Challenge: "+String.format(Locale.GERMAN,"%.2f l",session.optInt("waterMl")/1000.0)+" pro Tag"));
            ProgressBar bar=new ProgressBar(activity,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(session.optInt("days"));bar.setProgress(p.success);if(galactic())bar.setProgressTintList(android.content.res.ColorStateList.valueOf(FitRocketGalaxy.CYAN));box.addView(bar,new LinearLayout.LayoutParams(-1,dp(10)));
            int columns=activity.getResources().getConfiguration().fontScale>1.3f?3:5;LinearLayout row=null;
            for(int i=0;i<session.optInt("days");i++){
                if(i%columns==0){row=new FitRocketGalaxy.Row(activity);box.addView(row);}LocalDate day=start.plusDays(i);boolean success=!day.isAfter(today)&&FitRocketChallenges.success(type,session,day,data);
                Button chip=button((success?"✓ ":"")+(i+1),false,()->day(type,session,day,success));chip.setTextSize(12);chip.setPadding(dp(2),dp(4),dp(2),dp(4));chip.setContentDescription(FitRocketChallenges.title(type)+", "+day.format(DATE)+", "+(success?"Ziel erreicht":"offen"));chip.setEnabled(!day.isAfter(today));chip.setTag("challenge-day:"+type+":"+day);
                if(success&&galactic())chip.setBackground(FitRocketGalaxy.selected(activity,14));row.addView(chip,new LinearLayout.LayoutParams(0,-2,1));
            }
            int remaining=(columns-session.optInt("days")%columns)%columns;for(int i=0;i<remaining;i++)row.addView(new Space(activity),new LinearLayout.LayoutParams(0,-1,1));
            if("water".equals(type))box.addView(button("Wasser eintragen",true,water));
            else if(!today.isBefore(start)&&!today.isAfter(end)){boolean checked=FitRocketChallenges.success(type,session,today,data);box.addView(button(checked?"Heutige Bestätigung bearbeiten":"Heutiges Ziel bestätigen",true,()->{LocalDate now=LocalDate.now();JSONObject current=store.read().optJSONObject("runs").optJSONObject(type);if(current==null){challenges();return;}LocalDate first=LocalDate.parse(current.optString("start"));if(now.isBefore(first)||!now.isBefore(first.plusDays(current.optInt("days")))){challenges();return;}day(type,current,now,FitRocketChallenges.success(type,current,now,store.snapshot()));}));}
            box.addView(button(p.complete||p.expired?"Erneut starten":"Neu starten / beenden",false,()->new AlertDialog.Builder(activity).setTitle(FitRocketChallenges.title(type)).setItems(new String[]{"Neu ab heute starten","Challenge beenden"},(d,w)->{if(w==0)choose(type,true);else new AlertDialog.Builder(activity).setMessage("Aktuelle Challenge beenden? Verdiente Medaillen bleiben erhalten.").setPositiveButton("Beenden",(dialog,which)->run(()->{store.stop(type,LocalDate.now());challenges();})).setNegativeButton("Abbrechen",null).show();}).setNegativeButton("Abbrechen",null).show()));
        }
        root.addView(box);
    }
    private void choose(String type,boolean restart){
        new AlertDialog.Builder(activity).setTitle(FitRocketChallenges.title(type)+" starten").setItems(new String[]{"7 Tage · Bronze","14 Tage · Silber","30 Tage · Gold"},(dialog,index)->{
            String message="Start: heute. "+FitRocketChallenges.DURATIONS[index]+" Tage in Folge. "+("water".equals(type)?"Trinkziel: "+String.format(Locale.GERMAN,"%.2f l",data.waterGoal/1000.0)+" pro Tag.":"Du bestätigst die Tage selbst nach deinem persönlichen Ziel.")+(restart?" Der bisherige Challenge-Zeitraum wird ersetzt; verdiente Medaillen bleiben.":"");
            new AlertDialog.Builder(activity).setTitle("Bereit für deine Challenge?").setMessage(message).setPositiveButton("Jetzt starten",(d,w)->run(()->{store.start(type,FitRocketChallenges.DURATIONS[index],LocalDate.now());challenges();})).setNegativeButton("Abbrechen",null).show();
        }).setNegativeButton("Abbrechen",null).show();
    }
    private void day(String type,JSONObject session,LocalDate day,boolean success){
        if("water".equals(type)){new AlertDialog.Builder(activity).setTitle(day.format(DATE)).setMessage(String.format(Locale.GERMAN,"%.2f / %.2f l eingetragen. Dieser Tag wird automatisch ausgewertet.",data.water.optInt(day.toString(),0)/1000.0,session.optInt("waterMl")/1000.0)).setPositiveButton("OK",null).show();return;}
        new AlertDialog.Builder(activity).setTitle(day.format(DATE)).setMessage(success?"Deine Bestätigung für diesen Tag entfernen? Bereits verdiente Medaillen bleiben erhalten.":"Hast du dein "+FitRocketChallenges.title(type)+"-Tagesziel an diesem Tag erreicht?")
            .setPositiveButton(success?"Bestätigung entfernen":"Ja, geschafft",(d,w)->run(()->{store.check(type,day,!success,LocalDate.now());challenges();})).setNegativeButton("Abbrechen",null).show();
    }
    public void cabinet(){
        if(!load())return;JSONObject unlocked=evaluation.state.optJSONObject("unlocked");root.addView(title("Deine Sternensammlung",23));root.addView(caption(unlocked.length()+" von 27 Medaillen · Einmal verdient, bleiben sie in deinem Archiv."));root.addView(caption("Gesperrte Medaillen bleiben eine Überraschung. Motiv und Name erscheinen erst beim Freischalten."));
        LinearLayout filters=new FitRocketGalaxy.Row(activity);String[] names={"Alle","Verdient","Offen"};
        for(int i=0;i<3;i++){final int value=i;Button b=button(names[i],i==filter,()->{filter=value;filterChanged.accept(value);cabinet();});filters.addView(b,new LinearLayout.LayoutParams(0,-2,1));}root.addView(filters);
        int columns=activity.getResources().getConfiguration().screenWidthDp>=380&&activity.getResources().getConfiguration().fontScale<=1.2f?2:1,shown=0;LinearLayout row=null;
        for(FitRocketChallenges.Medal medal:FitRocketChallenges.MEDALS){boolean earned=unlocked.has(medal.id);if(filter==1&&!earned||filter==2&&earned)continue;
            if(shown%columns==0){row=new FitRocketGalaxy.Row(activity);root.addView(row);}LinearLayout item=card();item.setTag("medal:"+medal.id);item.addView(new FitRocketMedalView(activity,medal.art,earned),new LinearLayout.LayoutParams(-1,dp(120)));
            TextView title=title(earned?medal.title:"Geheime Medaille",16);title.setMinLines(2);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);item.addView(title);
            TextView category=caption(earned?medal.category:"Überraschung");item.addView(category);TextView status=text(earned?(unlocked.optJSONObject(medal.id).optBoolean("seen")?"Verdient":"Neu freigeschaltet"):"Noch nicht freigeschaltet",13);status.setMinLines(2);item.addView(status);
            item.setContentDescription(earned?medal.title+", verdient. Details öffnen.":"Geheime Medaille, noch nicht freigeschaltet. Überraschung öffnen.");item.setFocusable(true);item.setOnClickListener(v->run(()->medal(medal)));row.addView(item,new LinearLayout.LayoutParams(0,-1,1));shown++;
        }
        if(columns==2&&shown%2!=0&&row!=null)row.addView(new Space(activity),new LinearLayout.LayoutParams(0,-1,1));
        if(shown==0)root.addView(caption(filter==1?"Deine erste Medaille wartet schon auf dich. Starte eine Challenge oder trage deinen Alltag ein.":"Alle Medaillen gesammelt. Dein Maskottchen jubelt!"));
    }
    private void medal(FitRocketChallenges.Medal medal){
        JSONObject award=store.read().optJSONObject("unlocked").optJSONObject(medal.id);boolean earned=award!=null;
        LinearLayout box=card();FitRocketMedalView art=new FitRocketMedalView(activity,medal.art,earned);box.addView(art,new LinearLayout.LayoutParams(-1,dp(180)));
        if(earned){
            box.addView(title(medal.title,22));box.addView(text(medal.description,16));
            box.addView(caption("Freigeschaltet am "+LocalDate.parse(award.optString("earnedOn")).format(DATE)));
            box.addView(caption("Challenges".equals(medal.category)?("water".equals(medal.metric)?"Wird während einer gestarteten Wasser-Challenge aus deinen Wassereinträgen berechnet.":"Beruht auf deinen eigenen Tagesbestätigungen innerhalb einer gestarteten Challenge."):"Wird aus deinen vorhandenen FitRocket-Einträgen berechnet. Schritte allein zählen nicht als Training. Es gibt keine zusätzlichen Ernährungs- oder Pet-Punkte."));
        }else{
            box.addView(title("Geheime Medaille",22));box.addView(text("Hier wartet eine kleine Überraschung auf dich. Motiv, Name und Einzelheiten werden erst beim Freischalten enthüllt.",16));
            box.addView(caption("Sammle in deinem Tempo weiter – mit Challenges und deinen gemeinsamen FitRocket-Momenten."));
        }
        ScrollView scroll=new ScrollView(activity);scroll.addView(box);if(earned)store.seen(medal.id);
        AlertDialog dialog=new AlertDialog.Builder(activity).setView(scroll).setPositiveButton(earned?"Schön!":"Ich bin gespannt!",null).create();dialog.setOnDismissListener(d->cabinet());dialog.show();
        if(earned&&FitRocketGalaxy.motion(activity)){art.setScaleX(.9f);art.setScaleY(.9f);art.animate().scaleX(1).scaleY(1).setDuration(300).start();}
    }
}
