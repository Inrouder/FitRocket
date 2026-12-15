package de.inrouder.fitrocket;

import java.math.BigDecimal;
import java.math.MathContext;

/** Bounded arithmetic for user-entered numbers. Never evaluates code or changes domain limits. */
public final class FitRocketExpression {
    private static final MathContext PRECISION=MathContext.DECIMAL128;
    private static final String INVALID="Bitte eine gültige Rechnung eingeben, z. B. 200 : 4.";
    private FitRocketExpression(){}
    public static double number(String text){return decimal(text).doubleValue();}
    public static int integer(String text){
        try{return decimal(text).intValueExact();}
        catch(ArithmeticException e){throw new IllegalArgumentException("Hier ist eine ganze Zahl erforderlich.",e);}
    }
    public static BigDecimal decimal(String text){
        if(text==null||text.length()>256)throw new IllegalArgumentException(INVALID);
        Parser p=new Parser(text);BigDecimal value=p.expression();p.space();
        if(p.at!=text.length())throw new IllegalArgumentException(INVALID);
        return value;
    }
    private static BigDecimal valid(BigDecimal value){
        double n=value.doubleValue();
        if(!Double.isFinite(n)||(n==0&&value.signum()!=0))
            throw new IllegalArgumentException("Das Rechenergebnis ist zu groß oder zu klein.");
        return value;
    }
    private static final class Parser {
        final String text;int at,depth;
        Parser(String text){this.text=text;}
        void space(){while(at<text.length()&&(Character.isWhitespace(text.charAt(at))||Character.isSpaceChar(text.charAt(at))))at++;}
        char peek(){space();return at<text.length()?text.charAt(at):'\0';}
        BigDecimal expression(){
            BigDecimal n=term();
            while(true){char op=peek();if(op!='+'&&op!='-'&&op!='−')return n;at++;BigDecimal rhs=term();n=valid(op=='+'?n.add(rhs,PRECISION):n.subtract(rhs,PRECISION));}
        }
        BigDecimal term(){
            BigDecimal n=factor();
            while(true){
                char op=peek();boolean times=op=='*'||op=='×'||op=='x'||op=='X';
                if(!times&&op!='/'&&op!=':'&&op!='÷')return n;at++;BigDecimal rhs=factor();
                if(!times&&rhs.signum()==0)throw new IllegalArgumentException("Teilen durch null ist nicht möglich.");
                n=valid(times?n.multiply(rhs,PRECISION):n.divide(rhs,PRECISION));
            }
        }
        BigDecimal factor(){
            if(++depth>32)throw new IllegalArgumentException(INVALID);
            try{
                char c=peek();
                if(c=='+'||c=='-'||c=='−'){at++;BigDecimal n=factor();return c=='+'?n:n.negate();}
                if(c=='('){at++;BigDecimal n=expression();if(peek()!=')')throw new IllegalArgumentException(INVALID);at++;return n;}
                return literal();
            }finally{depth--;}
        }
        BigDecimal literal(){
            space();int start=at,digits=0;
            while(at<text.length()&&digit(text.charAt(at))){at++;digits++;}
            if(at<text.length()&&(text.charAt(at)=='.'||text.charAt(at)==',')){
                at++;while(at<text.length()&&digit(text.charAt(at))){at++;digits++;}
            }
            if(digits==0)throw new IllegalArgumentException(INVALID);
            if(at<text.length()&&(text.charAt(at)=='e'||text.charAt(at)=='E')){
                at++;if(at<text.length()&&(text.charAt(at)=='+'||text.charAt(at)=='-'))at++;
                int expStart=at;while(at<text.length()&&digit(text.charAt(at)))at++;
                if(at==expStart||at-expStart>3||Integer.parseInt(text.substring(expStart,at))>308)throw new IllegalArgumentException(INVALID);
            }
            try{return valid(new BigDecimal(text.substring(start,at).replace(',','.')));}
            catch(NumberFormatException e){throw new IllegalArgumentException(INVALID,e);}
        }
        boolean digit(char c){return c>='0'&&c<='9';}
    }
}
