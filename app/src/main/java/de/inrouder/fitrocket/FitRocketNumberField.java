package de.inrouder.fitrocket;

import android.text.InputType;
import android.widget.EditText;

/** Text keyboard exposes operators; parsing rejects invalid text without silently stripping it. */
public final class FitRocketNumberField {
    private FitRocketNumberField(){}
    public static void enable(EditText field){
        field.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setSingleLine(true);
        field.setTooltipText("Du kannst rechnen: 200 : 4 = 50");
    }
}
