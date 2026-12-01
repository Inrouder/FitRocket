package de.inrouder.fitrocket;

import java.util.*;

/** Full-name aliases for the existing natural ZeroPoints vegetables. Never substring-match a dish. */
public final class FitRocketVegetables {
    private static final Map<String,String> NAMES=new LinkedHashMap<>();
    static {
        add("ZP009","Artischocke|Artischocken");add("ZP010","Aubergine|Auberginen|Eggplant");
        add("ZP015","Blattsalat|Blattsalate|Kopfsalat|Eisbergsalat");add("ZP016","Blumenkohl|Cauliflower");
        add("ZP019","Broccoli|Brokkoli|Broccoli Röschen|Brokkoliröschen|Brokkoli Röschen");
        add("ZP021","Brunnenkresse");add("ZP023","Champignon|Champignons");add("ZP024","Chicorée");
        add("ZP025","Chilischote|Chilischoten");add("ZP026","Chinakohl");add("ZP042","Fenchel");
        add("ZP045","Frühlingszwiebel|Frühlingszwiebeln");add("ZP060","Grünkohl");
        add("ZP062","Gurke|Gurken|Salatgurke|Salatgurken");add("ZP080","Karotte|Karotten");
        add("ZP088","Knoblauch|Knoblauchzehe|Knoblauchzehen");add("ZP090","Kohlrabi");
        add("ZP094","Kürbis|Hokkaido Kürbis|Butternut Kürbis");add("ZP096","Lauch");
        add("ZP097","Lauchzwiebel|Lauchzwiebeln");add("ZP106","Mairübe|Mairüben");
        add("ZP112","Mangold");add("ZP123","Möhre|Möhren");add("ZP127","Okra");add("ZP130","Pak Choi");
        add("ZP134","Paprika|Paprikaschote|Paprikaschoten|rote Paprika|gelbe Paprika|grüne Paprika|Paprika rot|Paprika gelb|Paprika grün|Paprika gemischt");
        add("ZP136","Pastinake|Pastinaken");add("ZP137","Peperoni");
        add("ZP139","Petersilienwurzel|Petersilienwurzeln");add("ZP143","Pilz|Pilze");add("ZP146","Porree");
        add("ZP155","Radieschen");add("ZP161","Rettich");add("ZP164","Romanesco");add("ZP165","Rosenkohl");
        add("ZP167","Rote Bete|Rote Beete");add("ZP168","Rotkohl");add("ZP173","Schalotte|Schalotten");
        add("ZP179","Schwarzwurzel|Schwarzwurzeln");add("ZP187","Sellerie|Staudensellerie|Knollensellerie");
        add("ZP193","Spargel|grüner Spargel|weißer Spargel");add("ZP194","Spinat|Blattspinat|Babyspinat");
        add("ZP195","Spitzkohl");add("ZP198","Steckrübe|Steckrüben");add("ZP202","Stielmus");
        add("ZP214","Tomate");add("ZP215","Topinambur");add("ZP222","Wasserkastanie|Wasserkastanien");
        add("ZP225","Weiße Rübe|Weiße Rüben");add("ZP226","Weißkohl");add("ZP229","Wirsing");
        add("ZP233","Zucchini|Zucchino");add("ZP234","Zuckerschote|Zuckerschoten|Zuckererbsenschote|Zuckererbsenschoten");
        add("ZP236","Zwiebel|Zwiebeln|rote Zwiebel|rote Zwiebeln|weiße Zwiebel|weiße Zwiebeln");
    }
    private FitRocketVegetables(){}
    private static String fold(String name){return FitRocketAiRules.normalize(name==null?"":name.replace("ß","ss"));}
    private static void add(String id,String names){for(String name:names.split("\\|"))NAMES.put(fold(name),id);}
    public static String catalogId(String name){
        String value=fold(name);
        // Only harmless preparation qualifiers are removable. Oil, sauce, frying, breading,
        // juice, powders and unspecified mixtures remain separate nutrient-based products.
        for(int i=0;i<4;i++){
            String known=NAMES.get(value);if(known!=null)return known;
            String stripped=value.replaceFirst("^(?:bio|frisch|frische|frischer|frisches|rohe|roher|rohes|roh|tk|tiefgefroren|tiefgefrorene) ","")
                .replaceFirst(" (?:roh|frisch|natur|gekocht|gegart|gedampft|tiefgefroren|ohne zusatze|ohne fett|ohne ol)$","");
            if(stripped.equals(value))break;value=stripped;
        }
        return null;
    }
}
