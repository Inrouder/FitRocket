package de.inrouder.fitrocket;

import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class FitRocketExpressionTest {
    @Test public void dividesFamilyQuantity(){assertEquals(50,FitRocketExpression.number("200 : 4"),0);}
    @Test public void acceptsCommonOperators(){for(String s:new String[]{"200/4","200÷4","25*2","25×2","25x2","25X2","80−30","80-30","20+30"})assertEquals(s,50,FitRocketExpression.number(s),0);assertEquals(0,FitRocketExpression.number("0x10"),0);}
    @Test public void respectsPrecedenceParenthesesAndLeftAssociativity(){assertEquals(14,FitRocketExpression.number("2+3*4"),0);assertEquals(20,FitRocketExpression.number("(2+3)*4"),0);assertEquals(2,FitRocketExpression.number("16:4:2"),0);assertEquals(-5,FitRocketExpression.number("-(3+2)"),0);}
    @Test public void acceptsDecimalCommaPointWhitespaceAndUnarySigns(){assertEquals(1.25,FitRocketExpression.number(" 2,5 : 2 "),0);assertEquals(1.25,FitRocketExpression.number("2.5/2"),0);assertEquals(.5,FitRocketExpression.number("+,5"),0);assertEquals(50,FitRocketExpression.number("200\u00a0:\u00a04"),0);}
    @Test public void retainsPlainNumbersAndScientificNotation(){for(String s:new String[]{"50","50,0","50.0","5e1","5E+1"})assertEquals(50,FitRocketExpression.number(s),0);assertEquals(.005,FitRocketExpression.number("5e-3"),0);}
    @Test public void decimalArithmeticDoesNotInventFractionalPetTenths(){assertEquals(new BigDecimal("0.3"),FitRocketExpression.decimal("0,1 + 0,2"));assertEquals(3,FitRocketExpression.decimal("1,2 : 4").movePointRight(1).intValueExact());}
    @Test public void rejectsIncompleteMalformedAndNonArithmeticInput(){for(String s:new String[]{""," ","200 :","(200:4","200:4)","2//4","2**3","20 0","1,2.3","NaN","Infinity","50 g","1;2","Math.random()","0xFF","1e","1e9999","2(3)"})invalid(s);invalid(null);}
    @Test public void rejectsDivisionByZeroOverflowAndUnderflow(){for(String s:new String[]{"200:0","1/(2-2)","1/-0","1e308*10","1e-308*1e-308"})invalid(s);}
    @Test public void integerFieldsRequireWholeResultsWithoutTruncation(){assertEquals(50,FitRocketExpression.integer("200:4"));for(String s:new String[]{"1:2","2147483648","-2147483649"})try{FitRocketExpression.integer(s);fail(s);}catch(IllegalArgumentException expected){}}
    @Test public void boundsInputAndRecursion(){invalid(repeat("1",257));invalid(repeat("(",40)+"1"+repeat(")",40));invalid(repeat("-",40)+"1");}
    private String repeat(String value,int count){StringBuilder b=new StringBuilder();for(int i=0;i<count;i++)b.append(value);return b.toString();}
    private void invalid(String s){try{FitRocketExpression.number(s);fail(String.valueOf(s));}catch(IllegalArgumentException expected){}}
}
