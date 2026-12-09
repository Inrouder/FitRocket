package de.inrouder.fitrocket;

import java.time.LocalDate;
import org.json.*;
/** Validate import shape and diary records before existing local data are replaced. */
public final class FitRocketBackupCheck {
 private FitRocketBackupCheck(){}
 public static boolean galaxyMotion(JSONObject root){
  if(!root.has("galaxyMotion"))return true;
  Object value=root.opt("galaxyMotion");
  if(!(value instanceof Boolean))throw new IllegalArgumentException("Ungültige Animationseinstellung");
  return (Boolean)value;
 }
 private static boolean validPoints(double points){
  return Double.isFinite(points) && points>=0 && points<=3000
    && Math.abs(points*10-Math.rint(points*10))<0.0001;
 }
 public static JSONObject challenges(JSONObject root){
  if(!root.has(FitRocketChallenges.KEY)){
   if(root.optInt("schemaVersion",0)>=8)throw new IllegalArgumentException("Challenge-Daten fehlen im Backup.");
   return FitRocketChallenges.empty();
  }
  return FitRocketChallenges.validated(root.optJSONObject(FitRocketChallenges.KEY));
 }
 public static JSONObject pet(JSONObject root){
  if(!root.has(FitRocketPet.KEY))return FitRocketPet.empty();
  return FitRocketPet.validated(root.optJSONObject(FitRocketPet.KEY));
 }
 public static boolean fastingReminderEnabled(JSONObject root){
  if(!root.has(FitRocketFastingAlarmRules.ENABLED_KEY))return true;
  Object value=root.opt(FitRocketFastingAlarmRules.ENABLED_KEY);
  if(!(value instanceof Boolean))throw new IllegalArgumentException("Ungültige Fasten-Benachrichtigungseinstellung");
  return (Boolean)value;
 }
 public static JSONObject fasting(JSONObject root){
  if(!root.has(FitRocketFasting.KEY))return FitRocketFasting.empty();
  return FitRocketFasting.validated(root.optJSONObject(FitRocketFasting.KEY));
 }
 public static boolean rolloverEnabled(JSONObject root){
  if(!root.has(FitRocketPointLedger.ROLLOVER_KEY))return true;
  Object value=root.opt(FitRocketPointLedger.ROLLOVER_KEY);
  if(!(value instanceof Boolean))throw new IllegalArgumentException("Ungültige Punkteübernahme-Einstellung");
  return (Boolean)value;
 }
 public static String preview(JSONObject root){
  if(root==null)throw new IllegalArgumentException("Leeres Backup");
  int schema=root.optInt("schemaVersion",-1);
  if(schema<1||schema>8)throw new IllegalArgumentException("Nicht unterstützte Backup-Version: "+schema);
  JSONObject fasting=fasting(root),pet=pet(root);boolean rollover=rolloverEnabled(root);
  fastingReminderEnabled(root);
  galaxyMotion(root);
  JSONObject challenges=challenges(root);
  JSONArray meals=root.optJSONArray("meals"),weights=root.optJSONArray("weights");
  if(meals==null||weights==null)throw new IllegalArgumentException("Mahlzeiten oder Gewichte fehlen");
  if(meals.length()>50000||weights.length()>50000)throw new IllegalArgumentException("Zu viele Einträge");
  for(int i=0;i<meals.length();i++){
   JSONObject m=meals.optJSONObject(i);
   if(m==null||m.optString("name").trim().isEmpty()||m.optString("name").length()>300||
     !validPoints(m.optDouble("points",Double.NaN)))throw new IllegalArgumentException("Ungültige Mahlzeit "+(i+1));
   try{LocalDate.parse(m.getString("date"));}
   catch(Exception e){throw new IllegalArgumentException("Ungültiges Datum in Mahlzeit "+(i+1));}
   FitRocketNoSugarGuard.validateReview(m);
  }
  for(int i=0;i<weights.length();i++){
   JSONObject w=weights.optJSONObject(i);
   if(w==null)throw new IllegalArgumentException("Ungültige Gewichtsmessung");
   try{
    LocalDate.parse(w.getString("date"));
    double kg=w.getDouble("kg");
    if(!Double.isFinite(kg)||kg<20||kg>400)throw new Exception();
   }catch(Exception e){throw new IllegalArgumentException("Ungültiges Gewicht "+(i+1));}
  }
  JSONArray activities=root.optJSONArray("activities");
  if(activities!=null&&activities.length()>50000)throw new IllegalArgumentException("Zu viele Aktivitäten");
  JSONArray favorites=root.optJSONArray("favoriteMeals");
  if(favorites!=null){
   if(favorites.length()>300)throw new IllegalArgumentException("Zu viele Favoriten");
   for(int i=0;i<favorites.length();i++){
    JSONObject f=favorites.optJSONObject(i);
    if(f==null||f.optString("name").trim().isEmpty()||
      !validPoints(f.optDouble("points",Double.NaN)))
     throw new IllegalArgumentException("Ungültiger Favorit");
   }
  }
  return "Backup-Format: "+schema+"\nMahlzeiten: "+meals.length()+
   "\nGewichtseinträge: "+weights.length()+
   "\nAktivitäten: "+(activities==null?0:activities.length())+
   "\nGespeicherte Favoriten: "+(favorites==null?0:favorites.length())+
   "\nFastenzeiten: "+fasting.optJSONArray("history").length()+(fasting.has("active")?" + laufendes Fasten":"")+
   "\nPunkteübernahme: "+(rollover?"An":"Aus")+
   "\nPet: "+(pet.length()==0?"Nicht adoptiert":pet.optString("name")+" · Stufe "+(FitRocketPet.stage(pet)+1))+
   "\nMedaillen: "+challenges.optJSONObject("unlocked").length()+" / 27"+
   "\nFasten-Benachrichtigung: "+(fastingReminderEnabled(root)?"An":"Aus")+
   "\nAlle geprüften Tagebuch-Einträge sind gültig.";
 }
}
