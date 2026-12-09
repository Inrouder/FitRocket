package de.inrouder.fitrocket;

import android.content.SharedPreferences;
import org.json.*;
import java.time.LocalDate;

/** The only challenge write target is its own preferences key. */
public final class FitRocketChallengeStore {
    private final SharedPreferences prefs;
    public FitRocketChallengeStore(SharedPreferences prefs){this.prefs=prefs;}
    private JSONObject object(String key){try{return new JSONObject(prefs.getString(key,"{}"));}catch(Exception e){throw new IllegalArgumentException("Gespeicherte Daten konnten nicht gelesen werden: "+key,e);}}
    private JSONArray array(String key){try{return new JSONArray(prefs.getString(key,"[]"));}catch(Exception e){throw new IllegalArgumentException("Gespeicherte Daten konnten nicht gelesen werden: "+key,e);}}
    public FitRocketChallenges.Snapshot snapshot(){return new FitRocketChallenges.Snapshot(array("meals"),array("activities"),object("waterDays"),prefs.getInt("waterGoal",1500),array("favoriteMeals"),object(FitRocketPet.KEY));}
    public JSONObject read(){return FitRocketChallenges.validated(object(FitRocketChallenges.KEY));}
    private void save(JSONObject state){String json=FitRocketChallenges.validated(state).toString();if(!json.equals(prefs.getString(FitRocketChallenges.KEY,"{}"))&&!prefs.edit().putString(FitRocketChallenges.KEY,json).commit())throw new IllegalStateException("Challenges konnten nicht gespeichert werden.");}
    public FitRocketChallenges.Evaluation refresh(LocalDate today){FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(read(),snapshot(),today);save(result.state);return result;}
    public void start(String type,int days,LocalDate today){JSONObject state=refresh(today).state;save(FitRocketChallenges.start(state,type,days,prefs.getInt("waterGoal",1500),today));}
    public void check(String type,LocalDate day,boolean success,LocalDate today){save(FitRocketChallenges.check(refresh(today).state,type,day,success,today));refresh(today);}
    public void stop(String type,LocalDate today){save(FitRocketChallenges.stop(refresh(today).state,type));}
    public void seen(String id){save(FitRocketChallenges.seen(read(),id));}
}
