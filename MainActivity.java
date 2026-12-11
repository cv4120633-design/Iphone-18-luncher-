package com.victor.ioslauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_WALLPAPER = 41;
    private FrameLayout root;
    private LinearLayout page;
    private boolean drawerOpen = false;
    private float downY;
    private final List<AppEntry> apps = new ArrayList<>();
    private SharedPreferences prefs;

    private static class AppEntry {
        String label, pkg;
        Drawable icon;
        AppEntry(String l, String p, Drawable d) { label=l; pkg=p; icon=d; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("launcher", MODE_PRIVATE);
        loadApps();
        buildHome();
        if (!prefs.getBoolean("welcomed", false)) showWelcome();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private void loadApps() {
        apps.clear();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = pm.queryIntentActivities(intent, 0);
        for (ResolveInfo r : found) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            try { apps.add(new AppEntry(r.loadLabel(pm).toString(), pkg, r.loadIcon(pm))); }
            catch (Exception ignored) { }
        }
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase()));
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private GradientBackground background() { return new GradientBackground(); }

    private void buildHome() {
        drawerOpen = false;
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(222,235,250));
        try {
            Drawable wall = WallpaperManager.getInstance(this).getDrawable();
            root.setBackground(wall);
        } catch (Exception ignored) { }
        page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(14));
        root.addView(page, new FrameLayout.LayoutParams(-1,-1));

        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView clock = text(android.text.format.DateFormat.format("h:mm", System.currentTimeMillis()).toString(), 27, Color.WHITE, true);
        top.addView(clock, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button quick = pill("Control Center"); quick.setOnClickListener(v -> showControlCenter()); top.addView(quick);
        page.addView(top);

        TextView date = text(android.text.format.DateFormat.format("EEEE, MMMM d", System.currentTimeMillis()).toString(), 14, Color.WHITE, true);
        page.addView(date);
        page.addView(space(18));

        GridLayout grid = new GridLayout(this); grid.setColumnCount(4); grid.setRowCount(2);
        int count = Math.min(8, apps.size());
        for (int i=0;i<count;i++) grid.addView(appTile(apps.get(i)), gridCellParams());
        page.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout dock = new LinearLayout(this); dock.setGravity(Gravity.CENTER); dock.setBackground(roundBg(0x99FFFFFF, 32));
        dock.setPadding(dp(8), dp(9), dp(8), dp(9));
        int dockCount = Math.min(4, apps.size());
        for (int i=0;i<dockCount;i++) dock.addView(appTile(apps.get(i)), new LinearLayout.LayoutParams(0, dp(76), 1));
        page.addView(dock, new LinearLayout.LayoutParams(-1, dp(88)));
        Button all = pill("⌕   Search / All Apps"); all.setOnClickListener(v -> showDrawer());
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(46)); ap.topMargin=dp(10); page.addView(all, ap);
        root.setOnTouchListener((v,e)-> { if(e.getAction()==MotionEvent.ACTION_DOWN) downY=e.getY(); if(e.getAction()==MotionEvent.ACTION_UP && downY-e.getY()>dp(55)) showDrawer(); return true; });
        setContentView(root);
    }

    private View space(int h) { View v=new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(h))); return v; }
    private android.graphics.drawable.GradientDrawable roundBg(int color, int radius) {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private Button pill(String label) {
        Button b=new Button(this); b.setText(label); b.setTextSize(12); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackground(roundBg(0x66505B70, 24)); b.setPadding(dp(12),0,dp(12),0); return b;
    }
    private View appTile(AppEntry app) {
        LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(Gravity.CENTER); tile.setPadding(dp(3),dp(4),dp(3),dp(4));
        ImageView icon=new ImageView(this); icon.setImageDrawable(app.icon); tile.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView label=text(app.label,10,Color.WHITE,true); label.setGravity(Gravity.CENTER); label.setMaxLines(1);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(18)); lp.topMargin=dp(3); tile.addView(label,lp);
        tile.setOnClickListener(v -> launch(app.pkg));
        tile.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setTitle(app.label).setItems(new String[]{"Open app","App info"},(d,w)->{ if(w==0)launch(app.pkg); else { Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+app.pkg)); startActivity(i); }}).show(); return true; });
        return tile;
    }
    private void launch(String pkg) {
        Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
        if(i!=null) try { startActivity(i); } catch(Exception e) { Toast.makeText(this,"Could not open app",Toast.LENGTH_SHORT).show(); }
    }

    private void showDrawer() {
        drawerOpen=true; root=new FrameLayout(this); root.setBackgroundColor(0xFFF0F3F8);
        LinearLayout wrap=new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL); wrap.setPadding(dp(18),dp(24),dp(18),dp(12)); root.addView(wrap);
        LinearLayout header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text("App Library",24,0xFF172033,true); header.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));
        Button back=pill("Home"); back.setTextColor(Color.WHITE); back.setOnClickListener(v->buildHome()); header.addView(back); wrap.addView(header);
        TextView hint=text("Tap an app to open it",13,0xFF687386,false); wrap.addView(hint);
        ScrollView scroll=new ScrollView(this); GridLayout grid=new GridLayout(this); grid.setColumnCount(4);
        for(AppEntry a:apps) grid.addView(drawerTile(a), gridCellParams()); scroll.addView(grid); wrap.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Button settings=pill("Launcher Settings"); settings.setOnClickListener(v->showSettings()); wrap.addView(settings);
        setContentView(root);
    }
    private GridLayout.LayoutParams gridCellParams() {
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0; p.height = GridLayout.LayoutParams.WRAP_CONTENT;
        p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        return p;
    }
    private View drawerTile(AppEntry app) {
        LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(Gravity.CENTER); tile.setPadding(dp(3),dp(8),dp(3),dp(8));
        ImageView icon=new ImageView(this); icon.setImageDrawable(app.icon); tile.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView name=text(app.label,10,0xFF263247,false); name.setGravity(Gravity.CENTER); name.setMaxLines(2); tile.addView(name,new LinearLayout.LayoutParams(-1,dp(32)));
        tile.setOnClickListener(v->launch(app.pkg)); return tile;
    }

    private void showControlCenter() {
        new AlertDialog.Builder(this).setTitle("Control Center").setItems(new String[]{"Wi-Fi settings","Bluetooth settings","Display & brightness","Sound settings","Airplane mode settings","Notifications","Launcher settings"},(d,w)->{
            Intent i;
            switch(w) {
                case 0: i=new Intent(Settings.ACTION_WIFI_SETTINGS); break;
                case 1: i=new Intent(Settings.ACTION_BLUETOOTH_SETTINGS); break;
                case 2: i=new Intent(Settings.ACTION_DISPLAY_SETTINGS); break;
                case 3: i=new Intent(Settings.ACTION_SOUND_SETTINGS); break;
                case 4: i=new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS); break;
                case 5: i=new Intent(Settings.ACTION_NOTIFICATION_SETTINGS); break;
                default: showSettings(); return;
            }
            try { startActivity(i); } catch(ActivityNotFoundException ex) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        }).setNegativeButton("Close",null).show();
    }

    private void showSettings() {
        String[] choices={"Change wallpaper","Set as default launcher","Switch back to original launcher","Open Android home settings","About this launcher"};
        new AlertDialog.Builder(this).setTitle("Launcher Settings").setItems(choices,(d,w)->{
            if(w==0) { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,PICK_WALLPAPER); }
            else if(w==1) requestDefault();
            else if(w==2 || w==3) openHomeSettings();
            else new AlertDialog.Builder(this).setTitle("iOS Style Launcher").setMessage("Lightweight Android home screen. Version 1.0\nAndroid 10 and newer. No root required.").setPositiveButton("OK",null).show();
        }).setNegativeButton("Close",null).show();
    }
    private void showWelcome() {
        new AlertDialog.Builder(this).setTitle("Welcome").setMessage("Welcome to iOS Style Launcher. Would you like to choose it as your default Home app? You can say no and explore first, or change this later in Settings.")
            .setPositiveButton("Choose default",(d,w)->{ prefs.edit().putBoolean("welcomed",true).apply(); requestDefault(); })
            .setNegativeButton("Explore first",(d,w)->prefs.edit().putBoolean("welcomed",true).apply()).setCancelable(false).show();
    }
    private void requestDefault() {
        try {
            if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q) {
                RoleManager rm=(RoleManager)getSystemService(ROLE_SERVICE);
                if(rm!=null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) startActivity(rm.createRequestRoleIntent(RoleManager.ROLE_HOME));
                else openHomeSettings();
            } else openHomeSettings();
        } catch(Exception e) { openHomeSettings(); }
    }
    private void openHomeSettings() {
        try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
        catch(Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_WALLPAPER && resultCode==RESULT_OK && data!=null && data.getData()!=null) {
            try {
                getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);
                WallpaperManager.getInstance(this).setStream(getContentResolver().openInputStream(data.getData()));
                Toast.makeText(this,"Wallpaper updated",Toast.LENGTH_SHORT).show(); buildHome();
            } catch(Exception e) { Toast.makeText(this,"Could not set wallpaper",Toast.LENGTH_SHORT).show(); }
        }
    }
    @Override public void onBackPressed() { if(drawerOpen) buildHome(); else showSettings(); }
    private class GradientBackground extends View { GradientBackground(){super(MainActivity.this);} }
}
