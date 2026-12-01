package de.inrouder.fitrocket;

import org.json.*;
import org.junit.Test;
import java.nio.file.*;
import java.util.*;
import static org.junit.Assert.*;

public class FitRocketVegetablesTest {
    private List<JSONObject> catalog()throws Exception {
        Path path=Path.of("src/main/assets/foods.json");if(!Files.exists(path))path=Path.of("app/src/main/assets/foods.json");
        JSONArray data=new JSONArray(new String(Files.readAllBytes(path),java.nio.charset.StandardCharsets.UTF_8));List<JSONObject> result=new ArrayList<>();
        for(int i=0;i<data.length();i++)result.add(data.getJSONObject(i));return result;
    }
    private JSONObject ingredient(String name,double grams)throws Exception {
        return new JSONObject().put("name",name).put("food_id","").put("grams",grams).put("kcal_100g",50)
            .put("saturated_fat_100g",.1).put("sugar_100g",3).put("protein_100g",2);
    }
    private JSONObject proposal(JSONObject... ingredients)throws Exception {JSONArray array=new JSONArray();for(JSONObject i:ingredients)array.put(i);return new JSONObject().put("servings",1).put("ingredients",array);}
    @Test public void naturalVegetableAliasesStayZeroAt100GramsTenKilosAndInRecipes()throws Exception {
        List<JSONObject> foods=catalog();
        for(String name:new String[]{"Brokkoli","Brokkoli (roh)","frischer Brokkoli","rote Paprika","Paprika, rot","Karotte","Möhre","Zwiebel","rote Zwiebeln","Gurke","Zucchini (gegart)","Blattspinat","TK Brokkoli","Blumenkohl gekocht ohne Fett"}){
            JSONObject known=FitRocketAiRules.existingByName(name,foods);assertNotNull(name,known);assertEquals("basic",known.getString("status"));String before=known.toString();
            for(int grams:new int[]{100,10000}){
                JSONObject item=ingredient(name,grams);assertEquals(name,0,FitRocketAiRules.pointsPerServingPrecise(proposal(item),foods),0);
                JSONObject personal=FitRocketAiRules.newFood(item,"AI");assertEquals("basic",personal.getString("status"));assertEquals(0,FitRocketPointLedger.food(personal,grams),0);
                JSONObject recipe=new JSONObject().put("servings",1).put("ingredients",new JSONArray().put(new JSONObject().put("id",personal.getString("id")).put("grams",grams)));
                assertEquals(0,FitRocketRecipe.pointsPerServingPrecise(recipe,Collections.singletonList(personal)),0);
            }assertEquals(before,known.toString());
        }
    }
    @Test public void additivesAndUnknownProductsAreNeverMatchedBySubstring()throws Exception {
        List<JSONObject> foods=catalog();
        for(String name:new String[]{"Brokkoli mit Käse","Paprika in Öl","Paprikapulver","Karottenkuchen","Spinat mit Sahne","Gemüsepfanne mit Öl","Gemüse","Bambussprossen","Brokkoli paniert","gebratene Zucchini","Zucchinisaft"}){
            assertNull(name,FitRocketVegetables.catalogId(name));assertNull(name,FitRocketZeroPoints.catalogId(name,Double.NaN));
            assertTrue(name,FitRocketAiRules.pointsPerServingPrecise(proposal(ingredient(name,100)),foods)>0);
        }
    }
    @Test public void oilStillCountsAndExplicitIngredientOverrideStaysLocal()throws Exception {
        List<JSONObject> foods=catalog();JSONObject vegetable=ingredient("Brokkoli roh",10000),oil=ingredient("Olivenöl",10).put("kcal_100g",900).put("sugar_100g",0).put("protein_100g",0);
        assertEquals(FitRocketAiRules.pointsPerServingPrecise(proposal(oil),foods),FitRocketAiRules.pointsPerServingPrecise(proposal(vegetable,oil),foods),0);
        vegetable.put("catalogOptOut",true);assertTrue(FitRocketAiRules.pointsPerServingPrecise(proposal(vegetable),foods)>0);
        JSONObject known=FitRocketAiRules.existingByName("Brokkoli",foods);String original=known.toString();
        JSONObject part=new JSONObject().put("id",known.getString("id")).put("grams",100).put("nutritionOverride",new JSONObject().put("kcal",150).put("saturatedFat_g",2).put("sugar_g",3).put("protein_g",2));
        assertTrue(FitRocketRecipe.pointsPerServingPrecise(new JSONObject().put("servings",1).put("ingredients",new JSONArray().put(part)),foods)>0);assertEquals(original,known.toString());
        assertNull(FitRocketAiRules.matchCatalog(known.getString("id"),"Schokoladenkuchen",foods));
    }
    @Test public void oldPersonalFoodKeepsIdNutritionAndMetadataWithoutRewritingHistory()throws Exception {
        JSONObject old=FitRocketAiRules.newFood(ingredient("Brokkoli mit Sauce",100),"AI").put("name","Brokkoli (roh)").put("barcode","123").put("futureField","keep");String before=old.toString();
        JSONObject updated=FitRocketZeroPoints.apply(old);assertEquals("basic",updated.getString("status"));assertEquals(old.getString("id"),updated.getString("id"));assertEquals("123",updated.getString("barcode"));assertEquals("keep",updated.getString("futureField"));assertEquals(old.getJSONObject("nutrition").toString(),updated.getJSONObject("nutrition").toString());assertEquals(before,old.toString());
        JSONObject meal=new JSONObject().put("date","2026-11-30").put("points",3).put("name","Brokkoli");assertEquals(3,FitRocketPointLedger.value(meal),0);
    }
}
