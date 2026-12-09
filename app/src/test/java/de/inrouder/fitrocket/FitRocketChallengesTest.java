package de.inrouder.fitrocket;

import org.json.*;
import org.junit.Test;
import java.time.*;
import java.util.*;
import static org.junit.Assert.*;

public class FitRocketChallengesTest {
    private final LocalDate today=LocalDate.of(2026,12,9);
    private FitRocketChallenges.Snapshot empty(){return data(new JSONArray(),new JSONArray(),new JSONObject(),1500,new JSONArray(),new JSONObject());}
    private FitRocketChallenges.Snapshot data(JSONArray meals,JSONArray activities,JSONObject water,int goal,JSONArray favorites,JSONObject pet){return new FitRocketChallenges.Snapshot(meals,activities,water,goal,favorites,pet);}
    private JSONObject meal(LocalDate date)throws Exception{return new JSONObject().put("name","Tomaten").put("points",0).put("date",date.toString());}
    private JSONObject activity(LocalDate date,int minutes)throws Exception{return new JSONObject().put("name","Spaziergang").put("minutes",minutes).put("date",date.toString());}
    private void rejected(Runnable action){try{action.run();fail("Expected validation failure");}catch(IllegalArgumentException expected){}}
    @Test public void twentySevenStableDistinctMedalsHaveUniqueRasterArt(){
        assertEquals(27,FitRocketChallenges.MEDALS.size());Set<String> ids=new HashSet<>();Set<Integer> art=new HashSet<>();
        for(FitRocketChallenges.Medal medal:FitRocketChallenges.MEDALS){assertTrue(ids.add(medal.id));assertTrue(art.add(medal.art));assertTrue(medal.goal>0);assertFalse(medal.description.isEmpty());}
        assertTrue(ids.contains("training_7"));assertTrue(art.contains(26));
    }
    @Test public void manualGoalsRequireJoiningAndNeverInferDietFromZeroPoints()throws Exception {
        rejected(()->FitRocketChallenges.check(FitRocketChallenges.empty(),"lowcarb",today,true,today));
        JSONArray meals=new JSONArray();for(int i=0;i<30;i++)meals.put(meal(today.minusDays(i)));
        FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(FitRocketChallenges.empty(),data(meals,new JSONArray(),new JSONObject(),1500,new JSONArray(),new JSONObject()),today);
        assertTrue(result.state.getJSONObject("unlocked").has("diary_30"));assertFalse(result.state.getJSONObject("unlocked").has("lowcarb_7"));assertFalse(result.state.getJSONObject("unlocked").has("nosugar_7"));
    }
    @Test public void eachMainChallengeUnlocksAllThreeTiersAtTheActualMilestones()throws Exception {
        JSONObject state=FitRocketChallenges.empty(),water=new JSONObject();LocalDate start=today.minusDays(29);
        for(String type:FitRocketChallenges.TYPES)state=FitRocketChallenges.start(state,type,30,1500,start);
        for(int i=0;i<30;i++){
            LocalDate day=start.plusDays(i);water.put(day.toString(),1500);
            for(String type:new String[]{"lowcarb","nosugar"})state=FitRocketChallenges.check(state,type,day,true,day);
            state=FitRocketChallenges.evaluate(state,data(new JSONArray(),new JSONArray(),water,1500,new JSONArray(),new JSONObject()),day).state;
            for(String type:FitRocketChallenges.TYPES)for(int tier:new int[]{7,14,30})assertEquals(i+1>=tier,state.getJSONObject("unlocked").has(type+"_"+tier));
        }
        for(String type:FitRocketChallenges.TYPES)assertEquals(30,state.getJSONObject("best").getInt(type));
    }
    @Test public void duplicateChecksCannotAwardExtraDaysAndDatesStayInsideTheRun()throws Exception {
        JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,today);
        for(int i=0;i<10;i++)state=FitRocketChallenges.check(state,"nosugar",today,true,today);
        assertEquals(1,state.getJSONObject("runs").getJSONObject("nosugar").getJSONObject("checks").length());
        final JSONObject current=state;
        rejected(()->FitRocketChallenges.check(current,"nosugar",today.minusDays(1),true,today));
        rejected(()->FitRocketChallenges.check(current,"nosugar",today.plusDays(1),true,today));
        rejected(()->FitRocketChallenges.check(current,"nosugar",today.plusDays(7),true,today.plusDays(7)));
        rejected(()->FitRocketChallenges.check(current,"water",today,true,today));
        assertEquals(0,FitRocketChallenges.evaluate(state,empty(),today).state.getJSONObject("unlocked").length());
    }
    @Test public void missedDaysBreakTheSeriesInsteadOfCountingUnloggedDays()throws Exception {
        LocalDate start=today.minusDays(14);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"lowcarb",14,1500,start);
        for(int i=0;i<14;i++)if(i!=5)state=FitRocketChallenges.check(state,"lowcarb",start.plusDays(i),true,today);
        FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(state,empty(),today);FitRocketChallenges.RunProgress run=FitRocketChallenges.runProgress("lowcarb",result.state.getJSONObject("runs").getJSONObject("lowcarb"),empty(),today);
        assertEquals(13,run.success);assertEquals(8,run.best);assertTrue(run.expired);assertFalse(run.complete);assertTrue(result.state.getJSONObject("unlocked").has("lowcarb_7"));assertFalse(result.state.getJSONObject("unlocked").has("lowcarb_14"));
    }
    @Test public void waterTargetIsFrozenAtStartAndCannotBeManuallyClaimed()throws Exception {
        LocalDate start=today.minusDays(6);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"water",7,2000,start),water=new JSONObject();
        for(int i=0;i<7;i++)water.put(start.plusDays(i).toString(),1500);
        FitRocketChallenges.Snapshot currentGoalLower=data(new JSONArray(),new JSONArray(),water,1500,new JSONArray(),new JSONObject());
        assertFalse(FitRocketChallenges.evaluate(state,currentGoalLower,today).state.getJSONObject("unlocked").has("water_7"));
        for(int i=0;i<7;i++)water.put(start.plusDays(i).toString(),2000);
        assertTrue(FitRocketChallenges.evaluate(state,currentGoalLower,today).state.getJSONObject("unlocked").has("water_7"));
        final JSONObject current=state;rejected(()->FitRocketChallenges.check(current,"water",today,true,today));
    }
    @Test public void futureAndMalformedRecordsCannotCreateAchievements()throws Exception {
        JSONArray meals=new JSONArray().put(meal(today.plusDays(1))).put(new JSONObject().put("date","not-a-date").put("name","Test"));
        JSONArray activities=new JSONArray().put(activity(today.plusDays(1),300)).put(activity(today,-10));
        JSONObject water=new JSONObject().put(today.plusDays(1).toString(),1500).put(today.toString(),"2000");
        FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(FitRocketChallenges.empty(),data(meals,activities,water,1500,new JSONArray().put(JSONObject.NULL),new JSONObject()),today);
        assertEquals(0,result.state.getJSONObject("unlocked").length());
    }
    @Test public void trainingNeedsTenMinutesPerCalendarDayAndSevenConsecutiveDates()throws Exception {
        JSONArray activities=new JSONArray();for(int i=0;i<7;i++){activities.put(activity(today.minusDays(i),6));activities.put(activity(today.minusDays(i),4));}
        FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(FitRocketChallenges.empty(),data(new JSONArray(),activities,new JSONObject(),1500,new JSONArray(),new JSONObject()),today);
        assertTrue(result.state.getJSONObject("unlocked").has("training_7"));assertTrue(result.state.getJSONObject("unlocked").has("workouts_10"));assertEquals(70, (int)result.progress.get("minutes_300"));
        activities.getJSONObject(6).put("minutes",3);activities.getJSONObject(7).put("minutes",3);
        assertFalse(FitRocketChallenges.evaluate(FitRocketChallenges.empty(),data(new JSONArray(),activities,new JSONObject(),1500,new JSONArray(),new JSONObject()),today).state.getJSONObject("unlocked").has("training_7"));
    }
    @Test public void zeroPointMealsRecipesFavoritesAndPetUseTheirRealDataWithoutMutation()throws Exception {
        JSONArray meals=new JSONArray();for(int i=0;i<10;i++)meals.put(meal(today.minusDays(i)).put("quality","FitRocket-Rezept"));
        JSONObject pet=FitRocketPet.adopt(new JSONObject(),today.minusDays(30),"Novi").put("fedTenths",1200);JSONArray favorites=new JSONArray().put(new JSONObject().put("name","Lieblingsessen"));
        String oldMeals=meals.toString(),oldPet=pet.toString(),oldFavorites=favorites.toString();
        FitRocketChallenges.Evaluation result=FitRocketChallenges.evaluate(FitRocketChallenges.empty(),data(meals,new JSONArray(),new JSONObject(),1500,favorites,pet),today);
        for(String id:new String[]{"diary_7","recipes_10","favorite_1","pet_5"})assertTrue(id,result.state.getJSONObject("unlocked").has(id));
        assertEquals(oldMeals,meals.toString());assertEquals(oldPet,pet.toString());assertEquals(oldFavorites,favorites.toString());
    }
    @Test public void medalsAndTheirFirstEarnedDateSurviveEditsStopRestartAndSeenUpdates()throws Exception {
        LocalDate start=today.minusDays(6);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"lowcarb",7,1500,start);
        for(int i=0;i<7;i++)state=FitRocketChallenges.check(state,"lowcarb",start.plusDays(i),true,today);
        state=FitRocketChallenges.evaluate(state,empty(),today).state;assertEquals(1,FitRocketChallenges.unseen(state));
        state=FitRocketChallenges.seen(state,"lowcarb_7");assertEquals(0,FitRocketChallenges.unseen(state));
        state=FitRocketChallenges.check(state,"lowcarb",today,false,today);state=FitRocketChallenges.stop(state,"lowcarb");state=FitRocketChallenges.start(state,"lowcarb",14,1500,today.plusDays(1));state=FitRocketChallenges.evaluate(state,empty(),today.plusDays(1)).state;
        assertEquals(today.toString(),state.getJSONObject("unlocked").getJSONObject("lowcarb_7").getString("earnedOn"));assertEquals(7,state.getJSONObject("best").getInt("lowcarb"));assertEquals(0,FitRocketChallenges.unseen(state));
    }
    @Test public void invalidStateFailsAtomicallyAndUnknownOptionalFieldsRoundTrip()throws Exception {
        JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"lowcarb",7,1500,today).put("futureNote","keep me");String before=state.toString();
        JSONObject bad=new JSONObject(before);bad.getJSONObject("runs").getJSONObject("lowcarb").put("days","7");rejected(()->FitRocketChallenges.validated(bad));
        rejected(()->FitRocketChallenges.start(state,"lowcarb",8,1500,today));rejected(()->FitRocketChallenges.start(state,"water",7,0,today));
        JSONObject unknown=new JSONObject(before);unknown.getJSONObject("unlocked").put("made_up",new JSONObject().put("earnedOn",today.toString()).put("seen",false));rejected(()->FitRocketChallenges.validated(unknown));
        assertEquals(before,state.toString());assertEquals("keep me",FitRocketChallenges.validated(new JSONObject(before)).getString("futureNote"));
    }
    @Test public void backupEightRequiresChallengeDataAndOldFormatsDefaultToEmpty()throws Exception {
        for(int schema=1;schema<=7;schema++)assertEquals(0,FitRocketBackupCheck.challenges(new JSONObject().put("schemaVersion",schema)).getJSONObject("unlocked").length());
        JSONObject root=new JSONObject().put("schemaVersion",8).put("meals",new JSONArray()).put("weights",new JSONArray());rejected(()->FitRocketBackupCheck.preview(root));
        JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",14,1500,today);root.put("challenges",state);
        assertTrue(FitRocketBackupCheck.preview(root).contains("Medaillen: 0 / 27"));assertEquals(state.toString(),FitRocketBackupCheck.challenges(new JSONObject(root.toString())).toString());
        root.put("challenges",new JSONArray());rejected(()->FitRocketBackupCheck.preview(root));
    }
}
