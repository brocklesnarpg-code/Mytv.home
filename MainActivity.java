package com.mytvhome.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, appsRow;
    private int white = Color.WHITE;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG immersiveSticky);
        buildUI();
    }
    private GradientDrawable bg(int a, int b, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a,b});
        d.setCornerRadius(radius); d.setStroke(2, 0x55FFFFFF); return d;
    }
    private TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(white);
        t.setTextSize(size); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private void buildUI() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(54,34,54,30);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xFF102B49,0xFF101827,0xFF050A13}));
        setContentView(root);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand=text("MYTVHOME",22,true); top.addView(brand,new LinearLayout.LayoutParams(0,60,1));
        TextView date=text(new SimpleDateFormat("EEE, dd MMM  •  hh:mm a", Locale.getDefault()).format(new Date()),16,false);
        top.addView(date); root.addView(top);
        TextView greeting=text("Your entertainment, beautifully arranged.",27,true);
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,90); gp.topMargin=24; root.addView(greeting,gp);
        TextView label=text("YOUR APPS",14,true); label.setTextColor(0xFFB9D7F4);
        root.addView(label);
        ScrollView scroll=new ScrollView(this); appsRow=new LinearLayout(this); appsRow.setPadding(0,18,0,18);
        appsRow.setOrientation(LinearLayout.HORIZONTAL); scroll.addView(appsRow);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        loadApps();
        TextView footer=text("Use your TV remote to select an app  •  Settings are available from your TV device",13,false);
        footer.setTextColor(0xFFB8C5D6); root.addView(footer);
    }
    private void loadApps() {
        PackageManager pm=getPackageManager();
        Intent query=new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> list=pm.queryIntentActivities(query,0);
        if(list.isEmpty()){ query.removeCategory(Intent.CATEGORY_LEANBACK_LAUNCHER); query.addCategory(Intent.CATEGORY_LAUNCHER); list=pm.queryIntentActivities(query,0); }
        int count=0;
        for(ResolveInfo ri:list) {
            if(ri.activityInfo.packageName.equals(getPackageName())) continue;
            final String pkg=ri.activityInfo.packageName;
            LinearLayout card=new LinearLayout(this); card.setGravity(Gravity.CENTER);
            card.setOrientation(LinearLayout.VERTICAL); card.setFocusable(true); card.setFocusableInTouchMode(true);
            card.setBackground(bg(0x553B6A91,0x55202D43,24));
            TextView icon=text("▶",30,true); icon.setGravity(Gravity.CENTER);
            TextView name=text(ri.loadLabel(pm).toString(),15,true); name.setGravity(Gravity.CENTER);
            card.addView(icon,new LinearLayout.LayoutParams(-1,74)); card.addView(name);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(190,145); cp.setMargins(0,0,18,0); appsRow.addView(card,cp);
            card.setOnFocusChangeListener((v,has)->{ if(has) v.setBackground(bg(0xFF3979AD,0xFF244768,24)); else v.setBackground(bg(0x553B6A91,0x55202D43,24)); });
            card.setOnClickListener(v->{ Intent launch=pm.getLaunchIntentForPackage(pkg); if(launch!=null) startActivity(launch); });
            count++;
        }
        if(count==0) {
            TextView empty=text("No TV apps found yet. Install apps on your TV and reopen MyTVHome.",18,false);
            appsRow.addView(empty);
        }
    }
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if(keyCode==KeyEvent.KEYCODE_MENU) { new android.app.AlertDialog.Builder(this)
            .setTitle("MyTVHome").setItems(new String[]{"Refresh apps","About"},(d,w)->{ if(w==0){ appsRow.removeAllViews(); loadApps(); } else new android.app.AlertDialog.Builder(this).setMessage("MyTVHome 1.0").setPositiveButton("OK",null).show(); }).show(); return true; }
        return super.onKeyDown(keyCode,event);
    }
}
