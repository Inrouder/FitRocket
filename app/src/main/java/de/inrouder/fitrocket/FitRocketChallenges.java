package de.inrouder.fitrocket;

import org.json.*;
import java.time.LocalDate;
import java.util.*;

/** Local, fictional collectibles. Never changes nutrition, points, workouts or the pet economy. */
public final class FitRocketChallenges {
    public static final String KEY="challenges";
    public static final String[] TYPES={"lowcarb","water","nosugar"};
    public static final int[] DURATIONS={7,14,30};
    public static final class Medal {
        public final String id,title,description,category,metric;public final int goal,art;
        Medal(String id,String title,String description,String category,String metric,int goal,int art){
            this.id=id;this.title=title;this.description=description;this.category=category;this.metric=metric;this.goal=goal;this.art=art;
        }
    }
    public static final List<Medal> MEDALS;
    static {
        ArrayList<Medal> list=new ArrayList<>();String[] tiers={"Bronze","Silber","Gold"};
        for(String type:TYPES)for(int tier=0;tier<3;tier++){
            int days=DURATIONS[tier];list.add(new Medal(type+"_"+days,title(type)+" · "+tiers[tier],
                days+" Tage in Folge in einer gestarteten "+title(type)+"-Challenge erreichen.","Challenges",type,days,list.size()));
        }
        add(list,"diary_1","Erster Stern","An einem Tag mindestens eine Mahlzeit eintragen.","Tagebuch","diary",1);
        add(list,"diary_3","Tagebuch-Trio","3 Tage in Folge Mahlzeiten eintragen.","Tagebuch","diary",3);
        add(list,"diary_7","Sternenwoche","7 Tage in Folge Mahlzeiten eintragen.","Tagebuch","diary",7);
        add(list,"diary_30","Mondjournal","30 Tage in Folge Mahlzeiten eintragen.","Tagebuch","diary",30);
        add(list,"water_1day","Erster Wassertropfen","An einem dokumentierten Tag dein aktuelles Trinkziel erreichen.","Wasser","hydration",1);
        add(list,"water_3days","Tropfen-Trio","3 Tage in Folge dein aktuelles Trinkziel erreichen.","Wasser","hydration",3);
        add(list,"training_1","Sanfter Start","An einem Tag mindestens 10 Minuten Training eintragen. Ein Spaziergang zählt auch.","Bewegung","training",1);
        add(list,"training_3","Bewegungs-Trio","3 Tage in Folge jeweils mindestens 10 Trainingsminuten eintragen.","Bewegung","training",3);
        add(list,"training_7","Eine Woche in Bewegung","7 Tage in Folge jeweils mindestens 10 Trainingsminuten eintragen. Sanfte Bewegung zählt.","Bewegung","training",7);
        add(list,"workouts_10","Raketenroutine","10 Trainingseinheiten mit einer positiven Dauer eintragen.","Bewegung","workouts",10);
        add(list,"minutes_60","Eine aktive Stunde","Insgesamt 60 Trainingsminuten sammeln, über beliebig viele Tage.","Bewegung","minutes",60);
        add(list,"minutes_300","Sternenreisender","Insgesamt 300 Trainingsminuten sammeln, in deinem Tempo.","Bewegung","minutes",300);
        add(list,"recipes_1","Kleiner Sternenkoch","Ein Rezept aus dem Kochbuch ins Tagebuch eintragen.","Kochbuch","recipes",1);
        add(list,"recipes_10","Galaktische Küche","10 Rezeptmahlzeiten aus dem Kochbuch eintragen. Portionen zählen nicht mehrfach.","Kochbuch","recipes",10);
        add(list,"favorite_1","Herzensgericht","Mindestens eine Mahlzeit als Favorit speichern.","Kochbuch","favorites",1);
        add(list,"pet_1","Ein Freund zieht ein","Dein Pixel-Pet adoptieren.","Pet","pet",1);
        add(list,"pet_3","Gemeinsam wachsen","Dein Pet auf Entwicklungsstufe 3 bringen.","Pet","pet",3);
        add(list,"pet_5","Sternenwächter","Dein Pet auf Entwicklungsstufe 5 bringen.","Pet","pet",5);
        MEDALS=Collections.unmodifiableList(list);
    }
    private static void add(List<Medal> list,String id,String title,String description,String category,String metric,int goal){list.add(new Medal(id,title,description,category,metric,goal,list.size()));}
    private FitRocketChallenges(){}
    public static String title(String type){switch(type){case "lowcarb":return "Low Carb";case "water":return "Trink Wasser";case "nosugar":return "No Sugar";default:throw new IllegalArgumentException("Unbekannte Challenge.");}}
    public static Medal medal(String id){for(Medal m:MEDALS)if(m.id.equals(id))return m;throw new IllegalArgumentException("Unbekannte Medaille.");}
    private static void type(String id){title(id);}
    private static LocalDate date(String value){try{LocalDate d=LocalDate.parse(value);if(d.getYear()<2000||d.getYear()>2100)throw new Exception();return d;}catch(Exception e){throw new IllegalArgumentException("Ungültiges Challenge-Datum.");}}
    private static int integer(JSONObject object,String key,int min,int max){Object v=object.opt(key);if(!(v instanceof Number))throw new IllegalArgumentException("Ungültiger Challenge-Zähler.");double n=((Number)v).doubleValue();if(!Double.isFinite(n)||n!=Math.rint(n)||n<min||n>max)throw new IllegalArgumentException("Ungültiger Challenge-Zähler.");return (int)n;}
    public static JSONObject empty(){try{return new JSONObject().put("runs",new JSONObject()).put("best",new JSONObject()).put("unlocked",new JSONObject());}catch(JSONException e){throw new IllegalStateException(e);}}
    /** Strict validation occurs before any restore or mutation; unknown optional fields survive. */
    public static JSONObject validated(JSONObject source){
        if(source==null)throw new IllegalArgumentException("Challenge-Daten fehlen.");
        try{
            String json=source.toString();if(json.length()>100000)throw new IllegalArgumentException("Challenge-Daten sind zu groß.");
            JSONObject state=new JSONObject(json);if(state.length()==0)return empty();
            JSONObject runs=state.getJSONObject("runs"),best=state.getJSONObject("best"),awards=state.getJSONObject("unlocked");
            if(runs.length()>3||best.length()>3||awards.length()>MEDALS.size())throw new IllegalArgumentException("Zu viele Challenge-Daten.");
            for(Iterator<String> it=runs.keys();it.hasNext();){
                String key=it.next();type(key);JSONObject run=runs.getJSONObject(key);LocalDate start=date(run.getString("start"));
                if(run.has("instanceId")){String id=run.getString("instanceId");if(!UUID.fromString(id).toString().equals(id))throw new IllegalArgumentException("Ungültige Challenge-Kennung.");}
                int days=integer(run,"days",7,30);if(days!=7&&days!=14&&days!=30)throw new IllegalArgumentException("Ungültige Challenge-Dauer.");
                int ml=integer(run,"waterMl",0,6000);if("water".equals(key)?ml<250||ml%250!=0:ml!=0)throw new IllegalArgumentException("Ungültiges Challenge-Trinkziel.");
                JSONObject checks=run.getJSONObject("checks");if(checks.length()>days||("water".equals(key)&&checks.length()>0))throw new IllegalArgumentException("Ungültige Tagesbestätigungen.");
                for(Iterator<String> dates=checks.keys();dates.hasNext();){String day=dates.next();LocalDate d=date(day);if(d.isBefore(start)||!d.isBefore(start.plusDays(days))||!(checks.opt(day) instanceof Boolean))throw new IllegalArgumentException("Ungültiger Challenge-Tag.");}
            }
            for(Iterator<String> it=best.keys();it.hasNext();){String key=it.next();type(key);integer(best,key,0,30);}
            for(Iterator<String> it=awards.keys();it.hasNext();){String id=it.next();medal(id);JSONObject award=awards.getJSONObject(id);date(award.getString("earnedOn"));if(!(award.opt("seen") instanceof Boolean))throw new IllegalArgumentException("Ungültiger Medaillenstatus.");}
            return state;
        }catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("Ungültige Challenge-Daten.",e);}
    }
    public static JSONObject start(JSONObject source,String type,int days,int waterMl,LocalDate today){
        type(type);date(today.toString());JSONObject state=validated(source);
        try{state.getJSONObject("runs").put(type,new JSONObject().put("start",today.toString()).put("days",days).put("waterMl","water".equals(type)?waterMl:0).put("checks",new JSONObject()).put("instanceId",UUID.randomUUID().toString()));return validated(state);}catch(JSONException e){throw new IllegalArgumentException(e);}
    }
    public static JSONObject check(JSONObject source,String type,LocalDate day,boolean success,LocalDate today){
        type(type);if("water".equals(type))throw new IllegalArgumentException("Wasser wird aus deinem Tagebuch übernommen.");
        JSONObject state=validated(source);date(today.toString());date(day.toString());
        try{JSONObject run=state.getJSONObject("runs").getJSONObject(type);LocalDate start=date(run.getString("start"));
            if(day.isBefore(start)||day.isAfter(today)||!day.isBefore(start.plusDays(run.getInt("days"))))throw new IllegalArgumentException("Dieser Tag gehört nicht zur gestarteten Challenge.");
            run.getJSONObject("checks").put(day.toString(),success);return validated(state);
        }catch(JSONException e){throw new IllegalArgumentException("Starte zuerst die Challenge.",e);}
    }
    public static JSONObject stop(JSONObject source,String type){type(type);JSONObject state=validated(source);state.optJSONObject("runs").remove(type);return state;}
    public static JSONObject seen(JSONObject source,String id){medal(id);JSONObject state=validated(source);JSONObject award=state.optJSONObject("unlocked").optJSONObject(id);if(award==null)throw new IllegalArgumentException("Diese Medaille ist noch nicht freigeschaltet.");try{award.put("seen",true);return state;}catch(JSONException e){throw new IllegalStateException(e);}}
    public static int unseen(JSONObject state){int n=0;JSONObject unlocked=state.optJSONObject("unlocked");for(Medal m:MEDALS){JSONObject a=unlocked==null?null:unlocked.optJSONObject(m.id);if(a!=null&&!a.optBoolean("seen"))n++;}return n;}
    public static final class Snapshot {
        public final JSONArray meals,activities,favorites;public final JSONObject water,pet;public final int waterGoal;
        public Snapshot(JSONArray meals,JSONArray activities,JSONObject water,int waterGoal,JSONArray favorites,JSONObject pet){
            this.meals=meals;this.activities=activities;this.water=water;this.waterGoal=waterGoal;this.favorites=favorites;this.pet=pet;
        }
    }
    public static final class RunProgress {
        public final int success,best,current;public final boolean complete,expired;
        RunProgress(int success,int best,int current,boolean complete,boolean expired){this.success=success;this.best=best;this.current=current;this.complete=complete;this.expired=expired;}
    }
    public static boolean success(String type,JSONObject run,LocalDate day,Snapshot data){
        return "water".equals(type)?waterAmount(data.water,day.toString())>=run.optInt("waterMl",Integer.MAX_VALUE):run.optJSONObject("checks").optBoolean(day.toString(),false);
    }
    private static int waterAmount(JSONObject water,String key){Object v=water.opt(key);if(!(v instanceof Number))return 0;double n=((Number)v).doubleValue();return Double.isFinite(n)&&n>=0&&n<=10000&&n%250==0?(int)n:0;}
    public static RunProgress runProgress(String type,JSONObject run,Snapshot data,LocalDate today){
        LocalDate start=date(run.optString("start")),end=start.plusDays(run.optInt("days")-1);int success=0,best=0,current=0;
        for(LocalDate d=start;!d.isAfter(end)&&!d.isAfter(today);d=d.plusDays(1)){
            if(success(type,run,d,data)){success++;current++;best=Math.max(best,current);}else if(!d.equals(today))current=0;
        }
        return new RunProgress(success,best,current,success==run.optInt("days"),today.isAfter(end));
    }
    public static final class Evaluation {
        public final JSONObject state;public final Map<String,Integer> progress;
        Evaluation(JSONObject state,Map<String,Integer> progress){this.state=state;this.progress=Collections.unmodifiableMap(progress);}
    }
    private static LocalDate pastDate(JSONObject record,LocalDate today){try{LocalDate d=date(record.optString("date"));return d.isAfter(today)?null:d;}catch(Exception e){return null;}}
    private static int longest(Set<LocalDate> dates){int best=0,n=0;LocalDate previous=null;for(LocalDate day:new TreeSet<>(dates)){n=previous!=null&&previous.plusDays(1).equals(day)?n+1:1;best=Math.max(best,n);previous=day;}return best;}
    public static Evaluation evaluate(JSONObject source,Snapshot data,LocalDate today){
        JSONObject state=validated(source);date(today.toString());Map<String,Integer> metrics=new HashMap<>(),progress=new LinkedHashMap<>();
        Set<LocalDate> diary=new HashSet<>(),hydration=new HashSet<>(),training=new HashSet<>();Map<LocalDate,Integer> trainingMinutes=new HashMap<>();int recipes=0,workouts=0,minutes=0;
        for(int i=0;i<data.meals.length();i++){JSONObject meal=data.meals.optJSONObject(i);if(meal==null)continue;LocalDate day=pastDate(meal,today);if(day==null||meal.optString("name").trim().isEmpty())continue;diary.add(day);if("FitRocket-Rezept".equals(meal.optString("quality")))recipes++;}
        if(data.waterGoal>=250&&data.waterGoal<=6000&&data.waterGoal%250==0)for(Iterator<String> it=data.water.keys();it.hasNext();){String key=it.next();try{LocalDate day=date(key);if(!day.isAfter(today)&&waterAmount(data.water,key)>=data.waterGoal)hydration.add(day);}catch(Exception ignored){}}
        for(int i=0;i<data.activities.length();i++){JSONObject a=data.activities.optJSONObject(i);if(a==null)continue;LocalDate day=pastDate(a,today);double n=a.optDouble("minutes",0);if(day==null||!Double.isFinite(n)||n<=0||n>1440||n!=Math.rint(n))continue;int m=(int)n;workouts++;minutes=Math.min(100000000,minutes+m);trainingMinutes.put(day,Math.min(1440,trainingMinutes.getOrDefault(day,0)+m));}
        for(Map.Entry<LocalDate,Integer> day:trainingMinutes.entrySet())if(day.getValue()>=10)training.add(day.getKey());
        int petStage=0;try{JSONObject pet=FitRocketPet.validated(data.pet);if(pet.length()>0&&!date(pet.getString("adoptedOn")).isAfter(today))petStage=FitRocketPet.stage(pet)+1;}catch(Exception ignored){}
        int favorites=0;for(int i=0;i<data.favorites.length();i++){JSONObject f=data.favorites.optJSONObject(i);if(f!=null&&!f.optString("name").trim().isEmpty())favorites++;}
        metrics.put("diary",longest(diary));metrics.put("hydration",longest(hydration));metrics.put("training",longest(training));metrics.put("workouts",workouts);metrics.put("minutes",minutes);metrics.put("recipes",recipes);metrics.put("favorites",favorites);metrics.put("pet",petStage);
        try{
            JSONObject runs=state.getJSONObject("runs"),best=state.getJSONObject("best"),awards=state.getJSONObject("unlocked");
            for(String type:TYPES){JSONObject run=runs.optJSONObject(type);if(run!=null)best.put(type,Math.max(best.optInt(type),runProgress(type,run,data,today).best));metrics.put(type,best.optInt(type));}
            for(Medal medal:MEDALS){int n=metrics.getOrDefault(medal.metric,0);progress.put(medal.id,Math.min(medal.goal,n));if(n>=medal.goal&&!awards.has(medal.id))awards.put(medal.id,new JSONObject().put("earnedOn",today.toString()).put("seen",false));}
            return new Evaluation(validated(state),progress);
        }catch(JSONException e){throw new IllegalStateException(e);}
    }
}
