package de.inrouder.fitrocket;

import org.json.*;
import org.junit.Test;
import java.time.*;
import java.util.*;
import static org.junit.Assert.*;

public class FitRocketNoSugarGuardTest {
    private final LocalDate today=LocalDate.of(2026,12,9);
    private final List<JSONObject> none=Collections.emptyList();
    private JSONObject meal(String name)throws Exception{return new JSONObject().put("name",name).put("date",today.toString()).put("points",2.8);}
    private JSONObject active(){return FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,today);}
    private FitRocketChallenges.Snapshot snapshot(){return new FitRocketChallenges.Snapshot(new JSONArray(),new JSONArray(),new JSONObject(),1500,new JSONArray(),new JSONObject());}
    private FitRocketNoSugarGuard.Evidence inspect(JSONObject item){return FitRocketNoSugarGuard.inspect(item,none,none);}
    private void rejected(Runnable action){try{action.run();fail("Expected validation failure");}catch(IllegalArgumentException expected){}}
    @Test public void fruitMilkFructoseAndNutritionSugarAreAllowed()throws Exception {
        for(String name:new String[]{"Banane","Apfel","Weintrauben","Datteln","Fruchtzucker","Fruktose","Fructose","Milchzucker","Laktose","Honig","Erythrit","Xylit","Stevia","Vollrohrzucker"})assertNull(name,inspect(meal(name).put("nutrition",new JSONObject().put("sugar_g",99))));
        assertNull(inspect(meal("Obstsalat").put("ingredientsText","Äpfel, Banane, Trauben, Fruktose, Milchzucker")));
        assertNull(inspect(meal("Naturjoghurt").put("ingredientsText","Milch, davon Zucker 4,8 g")));
    }
    @Test public void explicitRefinedIngredientsAndCautiousNameHintsRemainDistinct()throws Exception {
        for(String ingredient:new String[]{"Zucker","Rohrzucker","Rübenzucker","Puderzucker","Saccharose","sucrose","Dextrose","Glukose-Fruktose-Sirup","Glukose-Fruktosesirup","glucose syrup"}){
            FitRocketNoSugarGuard.Evidence e=inspect(meal("Produkt").put("ingredientsText","Wasser, "+ingredient+", Salz"));assertNotNull(ingredient,e);assertTrue(e.explicit);
        }
        FitRocketNoSugarGuard.Evidence possible=inspect(meal("Vegan Cookies Dark chocolate and caramel"));assertNotNull(possible);assertFalse(possible.explicit);assertTrue(possible.reason.contains("Zutatenliste fehlt"));
        assertTrue(inspect(meal("Haushaltszucker")).explicit);
    }
    @Test public void ClaimsDoNotHideAContradictoryActualIngredient()throws Exception {
        for(String name:new String[]{"Kuchen ohne Zucker","Kekse ohne Zuckerzusatz","Zuckerfreie Schokolade","Cola Zero","Cola light","ColaZero","Cookies mit Fruktose","Schokoladenkuchen mit Xylit"})assertNull(name,inspect(meal(name)));
        assertNull(inspect(meal("Kuchen").put("ingredientsText","Mehl, Milch, Eier, ohne raffinierten Zucker")));
        assertNull(inspect(meal("Keks").put("ingredientsText","Mehl, unraffinierter Rohrzucker, kann Spuren von Zucker enthalten")));
        assertNotNull(inspect(meal("Cookies ohne Zucker").put("ingredientsText","Mehl, Zucker, Butter")));
        assertNotNull(inspect(meal("Produkt").put("ingredientsText","ohne Zuckerzusatz, Zucker")));
    }
    @Test public void CompleteIngredientsWinOverGenericDishNames()throws Exception {
        assertNull(inspect(meal("Schokokuchen").put("ingredientsText","Mehl, Kakao, Erythrit, Milch")));
        assertNotNull(inspect(meal("Schokokuchen").put("ingredientsText","unbekannt")));
        assertNull(inspect(meal("Kuchen").put("manualIngredients","100 g Mehl\n2 Eier\n50 g Erythrit")));
        assertNotNull(inspect(meal("Kuchen").put("manualIngredients","100 g Mehl\n50 g Zucker")));
    }
    @Test public void CatalogRecipeAndAiCompositionsResolveActualFoodRatherThanPointCount()throws Exception {
        JSONObject sugar=new JSONObject().put("id","S1").put("name","Haushaltszucker");
        JSONObject apple=new JSONObject().put("id","A1").put("name","Apfel");
        List<JSONObject> foods=Arrays.asList(sugar,apple);
        JSONObject recipe=new JSONObject().put("id","R1").put("name","Geburtstagskuchen").put("ingredients",new JSONArray().put(new JSONObject().put("id","A1").put("grams",100)).put(new JSONObject().put("id","S1").put("grams",5)));
        assertNotNull(FitRocketNoSugarGuard.inspect(meal("Rezeptportion").put("foodId","R1"),foods,Arrays.asList(recipe)));
        recipe.getJSONArray("ingredients").getJSONObject(1).put("grams",0);
        assertNull(FitRocketNoSugarGuard.inspect(meal("Kuchen").put("foodId","R1"),foods,Arrays.asList(recipe)));
        JSONObject ai=meal("KI-Mahlzeit").put("aiIngredients",new JSONArray().put(new JSONObject().put("food_id","A1").put("grams",150)).put(new JSONObject().put("grams",10).put("newFood",new JSONObject().put("name","Zucker"))));
        assertNotNull(FitRocketNoSugarGuard.inspect(ai,foods,none));
        ai.getJSONArray("aiIngredients").remove(1);assertNull(FitRocketNoSugarGuard.inspect(ai,foods,none));
        JSONObject product=new JSONObject().put("id","P1").put("name","Naturprodukt").put("ingredientsText","Milch, Zucker");
        JSONObject linkedAi=meal("Essen").put("aiIngredients",new JSONArray().put(new JSONObject().put("food_id","P1").put("name","Naturprodukt").put("grams",100)));
        assertNotNull(FitRocketNoSugarGuard.inspect(linkedAi,Arrays.asList(product),none));
    }
    @Test public void RecursiveRecipesAndLargeUntrustedTextsAreBounded()throws Exception {
        JSONObject recursive=new JSONObject().put("id","R").put("name","Eigenes Gericht").put("ingredients",new JSONArray().put(new JSONObject().put("id","R").put("grams",1)));
        assertNull(FitRocketNoSugarGuard.inspect(meal("Gericht").put("foodId","R"),none,Arrays.asList(recursive)));
        assertNull(inspect(meal("Gericht").put("ingredientsText","Wasser ".repeat(20000))));
        assertNotNull(inspect(meal("Gericht").put("ingredientsText","Zucker, "+"Wasser ".repeat(20000))));
    }
    @Test public void OnlyNewBookingsInsideAnActiveJoinedRunPrepareWarnings()throws Exception {
        JSONObject m=meal("Kuchen");assertNull(FitRocketNoSugarGuard.prepare(FitRocketChallenges.empty(),m,none,none,today));
        JSONObject state=active();assertNull(FitRocketNoSugarGuard.prepare(state,meal("Kuchen").put("date",today.minusDays(1)),none,none,today));
        assertNull(FitRocketNoSugarGuard.prepare(state,meal("Kuchen").put("date",today.plusDays(1)),none,none,today));
        assertNull(FitRocketNoSugarGuard.prepare(state,m,none,none,today.plusDays(7)));
        assertNull(FitRocketNoSugarGuard.prepare(state,meal("Banane"),none,none,today));
        FitRocketNoSugarGuard.Result result=FitRocketNoSugarGuard.prepare(state,m,none,none,today);assertNotNull(result);assertTrue(FitRocketNoSugarGuard.pending(result.state,result.meal,today));
        assertNull(FitRocketNoSugarGuard.prepare(result.state,result.meal,none,none,today));
    }
    @Test public void PreparingAndOverridingNeverChangeChecksPointsOrInputObjects()throws Exception {
        JSONObject state=FitRocketChallenges.check(active(),"nosugar",today,true,today),m=meal("Kuchen");String before=state.toString(),oldMeal=m.toString();
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(state,m,none,none,today);
        assertEquals(before,state.toString());assertEquals(oldMeal,m.toString());assertEquals(before,pending.state.toString());assertEquals(2.8,pending.meal.getDouble("points"),0);
        FitRocketNoSugarGuard.Result ignored=FitRocketNoSugarGuard.decide(pending.state,pending.meal,false,today,snapshot());
        assertFalse(ignored.ended);assertEquals(before,ignored.state.toString());assertEquals("allowed",ignored.meal.getJSONObject(FitRocketNoSugarGuard.KEY).getString("status"));assertEquals(2.8,ignored.meal.getDouble("points"),0);
        assertFalse(FitRocketNoSugarGuard.pending(ignored.state,ignored.meal,today));
        assertFalse(FitRocketNoSugarGuard.decide(ignored.state,ignored.meal,true,today,snapshot()).ended);
    }
    @Test public void ConfirmedSugarEndsOnlyNoSugarAndDoesNotPrematurelyAwardDaySeven()throws Exception {
        LocalDate start=today.minusDays(6);JSONObject state=FitRocketChallenges.start(FitRocketChallenges.empty(),"nosugar",7,1500,start);
        state=FitRocketChallenges.start(state,"lowcarb",7,1500,today);state=FitRocketChallenges.start(state,"water",7,1500,today);
        for(int i=0;i<7;i++)state=FitRocketChallenges.check(state,"nosugar",start.plusDays(i),true,today);
        state.getJSONObject("best").put("nosugar",6);
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(state,meal("Kuchen"),none,none,today);
        FitRocketNoSugarGuard.Result confirmed=FitRocketNoSugarGuard.decide(pending.state,pending.meal,true,today,snapshot());
        assertTrue(confirmed.ended);assertFalse(confirmed.state.getJSONObject("runs").has("nosugar"));assertTrue(confirmed.state.getJSONObject("runs").has("water"));assertTrue(confirmed.state.getJSONObject("runs").has("lowcarb"));
        assertFalse(confirmed.state.getJSONObject("unlocked").has("nosugar_7"));assertEquals(6,confirmed.state.getJSONObject("best").getInt("nosugar"));assertEquals(2.8,confirmed.meal.getDouble("points"),0);
    }
    @Test public void PreviouslyEarnedMedalsRemainPermanentAfterConfirmedSugar()throws Exception {
        JSONObject state=active();state.getJSONObject("unlocked").put("nosugar_7",new JSONObject().put("earnedOn",today.minusDays(3).toString()).put("seen",true));state.getJSONObject("best").put("nosugar",7);
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(state,meal("Kuchen"),none,none,today);
        FitRocketNoSugarGuard.Result result=FitRocketNoSugarGuard.decide(pending.state,pending.meal,true,today,snapshot());
        assertTrue(result.state.getJSONObject("unlocked").getJSONObject("nosugar_7").getBoolean("seen"));assertEquals(7,result.state.getJSONObject("best").getInt("nosugar"));
    }
    @Test public void RestartedMovedOrExpiredRecordsCannotEndADifferentRun()throws Exception {
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(active(),meal("Kuchen"),none,none,today);
        JSONObject restarted=FitRocketChallenges.start(pending.state,"nosugar",7,1500,today);String before=restarted.toString();
        FitRocketNoSugarGuard.Result stale=FitRocketNoSugarGuard.decide(restarted,pending.meal,true,today,snapshot());assertFalse(stale.ended);assertEquals(before,stale.state.toString());assertEquals("stale",stale.meal.getJSONObject(FitRocketNoSugarGuard.KEY).getString("status"));
        JSONObject moved=new JSONObject(pending.meal.toString()).put("date",today.minusDays(1));assertFalse(FitRocketNoSugarGuard.decide(pending.state,moved,true,today,snapshot()).ended);
        assertFalse(FitRocketNoSugarGuard.decide(pending.state,pending.meal,true,today.plusDays(7),snapshot()).ended);
    }
    @Test public void LegacyRunsGetAnOptionalStableInstanceAndNewRunsGetDistinctOnes()throws Exception {
        JSONObject legacy=active();legacy.getJSONObject("runs").getJSONObject("nosugar").remove("instanceId");String before=legacy.toString();
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(legacy,meal("Kuchen"),none,none,today);assertEquals(before,legacy.toString());assertTrue(FitRocketNoSugarGuard.pending(pending.state,pending.meal,today));
        String id=pending.state.getJSONObject("runs").getJSONObject("nosugar").getString("instanceId");
        assertNotEquals(id,FitRocketChallenges.start(pending.state,"nosugar",7,1500,today).getJSONObject("runs").getJSONObject("nosugar").getString("instanceId"));
    }
    @Test public void OptionalReviewMetadataRoundTripsAndMalformedBackupsFailBeforeImport()throws Exception {
        FitRocketNoSugarGuard.Result pending=FitRocketNoSugarGuard.prepare(active(),meal("Kuchen"),none,none,today);
        JSONObject root=new JSONObject().put("schemaVersion",8).put("challenges",pending.state).put("meals",new JSONArray().put(pending.meal)).put("weights",new JSONArray());
        FitRocketBackupCheck.preview(new JSONObject(root.toString()));assertEquals(pending.state.toString(),FitRocketBackupCheck.challenges(root).toString());
        pending.meal.getJSONObject(FitRocketNoSugarGuard.KEY).put("status","unknown");rejected(()->FitRocketBackupCheck.preview(root));
        pending.meal.remove(FitRocketNoSugarGuard.KEY);FitRocketBackupCheck.preview(root);
        pending.meal.put(FitRocketNoSugarGuard.KEY,new JSONObject().put("id","not-uuid"));rejected(()->FitRocketBackupCheck.preview(root));
    }
    @Test public void BarcodeIngredientsPreferGermanAndPersistWithoutChangingNutritionPoints()throws Exception {
        JSONObject n=new JSONObject().put("energy-kcal_100g",400).put("saturated-fat_100g",2).put("sugars_100g",30).put("proteins_100g",4);
        JSONObject p=new JSONObject().put("product_name","Cookies").put("ingredients_text_de","Mehl, Zucker, Butter").put("ingredients_text","Flour, erythritol").put("nutriments",n);
        FitRocketProductLookup.Product product=FitRocketProductLookup.parse("12345678",new JSONObject().put("product",p));
        JSONObject food=product.toFood();assertEquals("Mehl, Zucker, Butter",food.getString("ingredientsText"));assertNotNull(inspect(food));assertEquals(FitRocketMath.foodPoints(400,2,30,4),product.points(100));
        p.remove("ingredients_text_de");product=FitRocketProductLookup.parse("12345678",new JSONObject().put("product",p));assertEquals("Flour, erythritol",product.ingredients);assertNull(inspect(product.toFood()));
        p.remove("ingredients_text");assertFalse(FitRocketProductLookup.parse("12345678",new JSONObject().put("product",p)).toFood().has("ingredientsText"));
    }
}
