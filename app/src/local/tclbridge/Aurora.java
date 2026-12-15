package local.tclbridge;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Aurora {
  static final int INK=0xfff5f8ff, MUTED=0xffc4cede, ICE=0xff80cbf4, AMBER=0xffffdcaa, DARK=0xff0a1427;
  static int dp(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
  static LinearLayout column(Context c){LinearLayout out=new LinearLayout(c);out.setOrientation(LinearLayout.VERTICAL);return out;}
  static TextView text(Context c,String value,int sp,int color){
    TextView t=new TextView(c);t.setText(value);t.setTextSize(sp);t.setTextColor(color);
    t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));return t;
  }
  static TextView title(Context c,String value,int sp){
    TextView t=text(c,value,sp,INK);t.setTypeface(Typeface.create(Typeface.create("sans-serif",Typeface.NORMAL),720,false));t.setLetterSpacing(-.025f);return t;
  }
  static GradientDrawable shape(Context c,int color,int stroke){
    GradientDrawable bg=new GradientDrawable();bg.setColor(color);bg.setCornerRadius(dp(c,12));
    if(stroke!=0)bg.setStroke(dp(c,3),stroke);return bg;
  }
  static void style(Button b,boolean primary){
    Context c=b.getContext();StateListDrawable bg=new StateListDrawable();
    bg.addState(new int[]{-android.R.attr.state_enabled},shape(c,0xff304055,0));
    bg.addState(new int[]{android.R.attr.state_focused},shape(c,primary?ICE:0xff233954,INK));
    bg.addState(new int[]{android.R.attr.state_pressed},shape(c,primary?ICE:0xff233954,INK));
    bg.addState(new int[]{},shape(c,primary?ICE:Color.TRANSPARENT,0));
    b.setBackground(bg);b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,primary?DARK:INK}));b.setTextSize(19);b.setAllCaps(false);
    b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setMinHeight(dp(c,52));
    b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setPadding(dp(c,20),dp(c,8),dp(c,20),dp(c,8));
    b.setCompoundDrawablePadding(dp(c,10));
  }
  static void icon(TextView t,int res){t.setCompoundDrawablesRelativeWithIntrinsicBounds(res,0,0,0);t.setCompoundDrawablePadding(dp(t.getContext(),8));}
}
