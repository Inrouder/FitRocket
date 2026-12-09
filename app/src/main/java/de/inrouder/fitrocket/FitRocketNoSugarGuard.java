package de.inrouder.fitrocket;

import org.json.*;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.*;

/** Local evidence hints, never a diagnosis from total sugar grams and never an automatic failure. */
public final class FitRocketNoSugarGuard {
    public static final String KEY="noSugarReview";
    private static final Pattern REFINED=Pattern.compile("\\b(zucker|haushaltszucker|raffinade|kristallzucker|puderzucker|rubenzucker|rohrzucker|saccharose|sucrose|sugar|dextrose|traubenzucker|glukosesirup|glucosesirup|glucose syrup|corn syrup|glukose fruktose sirup|glucose fructose syrup|fruktose glukose sirup|glukose fruktosesirup|fruktose glukosesirup|zuckerstreusel|zuckersirup|invertzuckersirup|invertzucker)\\b");
    private static final Pattern LIKELY=Pattern.compile("\\b\\w*(schokolad|kuchen|kekse?|cookies?|muffins?|torte|donuts?|doughnuts?|bonbons?|gummibarchen|fruchtgummi|limonade|cola|eistee|marmelade|konfiture)\\w*\\b");
    private static final Pattern EXEMPT=Pattern.compile("\\b(zuckerfrei\\w*|ungesusst\\w*|unsweetened|fruchtzucker|fruktose|fructose|erythrit|xylit|stevia)\\b|\\b(?:ohne|kein\\w*)\\s+(?:(?:raffiniert\\w*|zugesetzt\\w*|weiss\\w*|braun\\w*)\\s+)?zucker(?:zusatz)?\\b|\\b(?:sugar free|no added sugar|fruit sugar|cola (?:zero|light)|colazero|colalight)\\b");
    private FitRocketNoSugarGuard(){}
    public static final class Evidence {
        public final String reason;public final boolean explicit;
        Evidence(String reason,boolean explicit){this.reason=reason;this.explicit=explicit;}
    }
    private static String normalize(String text){return Normalizer.normalize(text==null?"":text.substring(0,Math.min(text.length(),10000)),Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replace("ß","ss").replaceAll("[-–—]"," ").replaceAll("\\s+"," ").trim();}
    private static String withoutClaims(String text){return normalize(text)
        .replaceAll("\\b(?:kann spuren von|may contain traces of)\\b[^.;\\n]*","")
        .replaceAll("\\b(?:ohne|kein\\w*)\\s+(?:(?:raffiniert\\w*|zugesetzt\\w*|weiss\\w*|braun\\w*)\\s+)?zucker(?:zusatz)?\\b","")
        .replaceAll("\\b(?:no added sugar|sugar free|fruit sugar|milk sugar|davon zucker|von natur aus (?:enthalten\\w* )?zucker|naturlich enthalten\\w* zucker)\\b","")
        .replaceAll("\\bunraffiniert\\w*\\s+(?:rohrzucker|zucker|cane sugar)\\b","");}
    private static Evidence text(String value,boolean ingredients){
        String normalized=withoutClaims(value);Matcher refined=REFINED.matcher(normalized);
        if(refined.find())return new Evidence((ingredients?"In den Zutaten steht: ":"Der Name nennt: ")+refined.group()+".",true);
        if(!ingredients&&!EXEMPT.matcher(normalize(value)).find()&&LIKELY.matcher(normalized).find())return new Evidence("Der Name passt zu einem häufig mit raffiniertem Zucker zubereiteten Lebensmittel. Eine Zutatenliste fehlt.",false);
        return null;
    }
    public static Evidence inspect(JSONObject meal,List<JSONObject> foods,List<JSONObject> recipes){return inspect(meal,foods,recipes,new HashSet<>(),0,new int[]{1500});}
    private static JSONObject find(List<JSONObject> list,String id){if(id.isEmpty())return null;for(JSONObject item:list)if(id.equals(item.optString("id")))return item;return null;}
    private static Evidence inspect(JSONObject item,List<JSONObject> foods,List<JSONObject> recipes,Set<String> visited,int depth,int[] budget){
        if(item==null||depth>6||--budget[0]<0)return null;
        String ingredients=item.optString("ingredientsText","").trim();
        if(!ingredients.isEmpty()&&!normalize(ingredients).matches("keine angabe|unbekannt|nicht angegeben|null"))return text(ingredients,true);
        JSONArray parts=item.optJSONArray("aiIngredients");if(parts==null)parts=item.optJSONArray("ingredients");
        if(parts!=null&&parts.length()>0){
            Evidence possible=null;
            for(int i=0;i<Math.min(parts.length(),500);i++){
                JSONObject part=parts.optJSONObject(i);if(part==null)continue;
                if(part.has("grams")&&(!Double.isFinite(part.optDouble("grams",0))||part.optDouble("grams",0)<=0))continue;
                Evidence hit=inspect(part,foods,recipes,new HashSet<>(visited),depth+1,budget);
                if(hit!=null&&hit.explicit)return hit;if(hit!=null)possible=hit;
            }
            return possible;
        }
        String manual=item.optString("manualIngredients","");if(!manual.trim().isEmpty())return text(manual,true);
        String id=item.optString("foodId",item.optString("food_id",item.optString("id","")));
        if(!id.isEmpty()&&visited.add(id)){
            JSONObject linked=find(foods,id);if(linked==null)linked=find(recipes,id);
            if(linked!=null&&linked!=item)return inspect(linked,foods,recipes,visited,depth+1,budget);
        }
        JSONObject fresh=item.optJSONObject("newFood");if(fresh!=null)return inspect(fresh,foods,recipes,visited,depth+1,budget);
        return text(item.optString("baseName",item.optString("name","")),false);
    }
    private static LocalDate date(String text){try{LocalDate date=LocalDate.parse(text);if(date.getYear()<2000||date.getYear()>2100)throw new Exception();return date;}catch(Exception e){throw new IllegalArgumentException("Ungültiges Zucker-Hinweisdatum.");}}
    private static String uuid(String text){try{if(!UUID.fromString(text).toString().equals(text))throw new Exception();return text;}catch(Exception e){throw new IllegalArgumentException("Ungültige Zucker-Hinweiskennung.");}}
    public static void validateReview(JSONObject meal){
        if(!meal.has(KEY))return;
        try{JSONObject review=meal.getJSONObject(KEY);uuid(review.getString("id"));uuid(review.getString("runId"));date(review.getString("day"));
            String status=review.getString("status"),reason=review.getString("reason");if(!Arrays.asList("pending","allowed","confirmed","stale").contains(status)||reason.isEmpty()||reason.length()>500)throw new IllegalArgumentException("Ungültiger Zucker-Hinweis.");
        }catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("Ungültiger Zucker-Hinweis.",e);}
    }
    private static boolean current(JSONObject run,LocalDate day,LocalDate today){if(run==null)return false;LocalDate start=date(run.optString("start")),end=start.plusDays(run.optInt("days")-1);return !today.isBefore(start)&&!today.isAfter(end)&&!day.isBefore(start)&&!day.isAfter(today)&&!day.isAfter(end);}
    public static final class Result {
        public final JSONObject state,meal;public final boolean ended;
        Result(JSONObject state,JSONObject meal,boolean ended){this.state=state;this.meal=meal;this.ended=ended;}
    }
    /** Prepare only the newly booked meal. No challenge check or medal changes without a decision. */
    public static Result prepare(JSONObject source,JSONObject original,List<JSONObject> foods,List<JSONObject> recipes,LocalDate today){
        JSONObject state=FitRocketChallenges.validated(source),run=state.optJSONObject("runs").optJSONObject("nosugar");
        if(original==null||original.has(KEY)||run==null||!current(run,date(original.optString("date")),today))return null;
        Evidence evidence=inspect(original,foods,recipes);if(evidence==null)return null;
        try{if(!run.has("instanceId"))run.put("instanceId",UUID.randomUUID().toString());
            JSONObject meal=new JSONObject(original.toString());meal.put(KEY,new JSONObject().put("id",UUID.randomUUID().toString()).put("runId",run.getString("instanceId")).put("day",meal.getString("date")).put("status","pending").put("reason",evidence.reason));
            validateReview(meal);return new Result(FitRocketChallenges.validated(state),meal,false);
        }catch(JSONException e){throw new IllegalArgumentException(e);}
    }
    public static boolean pending(JSONObject source,JSONObject meal,LocalDate today){
        try{validateReview(meal);JSONObject review=meal.optJSONObject(KEY),run=source.optJSONObject("runs").optJSONObject("nosugar");return review!=null&&"pending".equals(review.optString("status"))&&review.optString("day").equals(meal.optString("date"))&&run!=null&&review.optString("runId").equals(run.optString("instanceId"))&&current(run,date(meal.optString("date")),today);}catch(Exception e){return false;}
    }
    /** Atomically commit this result with the diary. Never refresh a successful day before marking it false. */
    public static Result decide(JSONObject source,JSONObject original,boolean refined,LocalDate today,FitRocketChallenges.Snapshot data){
        JSONObject state=FitRocketChallenges.validated(source);validateReview(original);
        try{JSONObject meal=new JSONObject(original.toString()),review=meal.getJSONObject(KEY);boolean valid=pending(state,meal,today);
            if(!"pending".equals(review.getString("status")))return new Result(state,meal,false);
            if(!refined){review.put("status","allowed");return new Result(state,meal,false);}
            if(!valid){review.put("status","stale");return new Result(state,meal,false);}
            state=FitRocketChallenges.check(state,"nosugar",date(review.getString("day")),false,today);
            state=FitRocketChallenges.evaluate(state,data,today).state;
            state=FitRocketChallenges.stop(state,"nosugar");review.put("status","confirmed");
            return new Result(state,meal,true);
        }catch(JSONException e){throw new IllegalArgumentException("Zucker-Hinweis konnte nicht gespeichert werden.",e);}
    }
}
