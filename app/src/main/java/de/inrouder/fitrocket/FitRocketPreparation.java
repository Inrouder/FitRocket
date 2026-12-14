package de.inrouder.fitrocket;

import org.json.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Explicit alternatives for weighed cooked staples. Never converts brand nutrition or weights. */
public final class FitRocketPreparation {
    private FitRocketPreparation(){}
    private static final Pattern MIXED=Pattern.compile("\\b(mit|sauce|sosse|sose|salat|salad|soup|suppe|gefullt|filled|ravioli|tortellini|fertig\\w*|gekocht\\w*|gegart\\w*|zubereitet\\w*|vorgekocht\\w*|mikrowelle|instant|risotto|milchreis|pesto|bolognese|carbonara|alfredo|cheese|kase|sahne|cream|curry|paella|pilaw|pilaf)\\b");
    private static final Pattern PASTA=Pattern.compile("\\b(?:(?:vollkorn)?(?:nudeln?|pasta|spaghetti|spaghettini|penne|fusilli|farfalle|rigatoni|tagliatelle)|vollkorn\\s*muscheln|conchiglie)\\b");
    private static final Pattern RICE=Pattern.compile("\\b(?:reis|basmatireis|jasminreis|basmati|jasmin)\\b");
    private static String normalize(String value){String bounded=value==null?"":value.substring(0,Math.min(value.length(),500));return Normalizer.normalize(bounded,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replace("ß","ss").replaceAll("[^a-z0-9]+"," ").trim();}
    public static List<JSONObject> cookedChoices(JSONObject source,List<JSONObject> foods){
        ArrayList<JSONObject> result=new ArrayList<>();
        if(source==null||!"nutrition".equals(source.optString("status"))||(!source.has("barcode")&&!source.optString("id").startsWith("SCAN")))return result;
        String name=normalize(source.optString("name"));if(MIXED.matcher(name).find())return result;
        String[] ids;
        if(PASTA.matcher(name).find())ids=Pattern.compile("\\b(?:vollkorn\\w*|whole\\s+(?:grain|wheat))\\b").matcher(name).find()?new String[]{"CALC011"}:new String[]{"CALC010","CALC011"};
        else if(RICE.matcher(name).find()){
            if(name.matches(".*\\b(?:vollkorn\\w*|naturreis|wildreis|brown)\\b.*"))return result;
            ids=name.contains("basmati")?new String[]{"CALC012"}:name.contains("jasmin")?new String[]{"CALC013"}:new String[]{"CALC012","CALC013"};
        }else return result;
        for(String id:ids)for(JSONObject food:foods)if(id.equals(food.optString("id"))&&"nutrition".equals(food.optString("status"))){
            try{FitRocketPointLedger.food(food,100);result.add(new JSONObject(food.toString()));}catch(Exception ignored){}break;
        }
        return result;
    }
    public static void record(JSONObject source,JSONObject meal,boolean cooked){
        try{
            meal.put("preparationBasis",cooked?"cooked_catalog":"package");meal.put("preparationSourceId",source.optString("id"));
            meal.put("preparationSourceName",source.optString("name"));meal.put("preparationBarcode",source.optString("barcode"));
            // Ingredients still belong to the scanned product, even when a generic cooked reference is chosen.
            if(source.opt("ingredientsText") instanceof String&&!source.optString("ingredientsText").isEmpty())meal.put("ingredientsText",source.optString("ingredientsText"));
        }catch(JSONException e){throw new IllegalArgumentException(e);}
    }
    /** Preserve evidence through favorites; point calculations continue to use foodId/reference values. */
    public static void copy(JSONObject from,JSONObject to){
        if(!Arrays.asList("cooked_catalog","package").contains(from.optString("preparationBasis")))return;
        try{for(String key:new String[]{"preparationBasis","preparationSourceId","preparationSourceName","preparationBarcode","ingredientsText"})if(from.opt(key) instanceof String)to.put(key,from.getString(key));}catch(JSONException e){throw new IllegalArgumentException(e);}
    }
}
