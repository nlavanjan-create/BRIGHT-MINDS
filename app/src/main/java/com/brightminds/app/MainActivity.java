package com.brightminds.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BLUE=Color.rgb(35,130,220), NAVY=Color.rgb(20,55,95),
        BG=Color.rgb(246,251,255), PALE=Color.rgb(225,242,255), MUTED=Color.rgb(90,110,130);
    private LinearLayout page;
    private String timeframe="30m";

    @Override public void onCreate(Bundle b){ super.onCreate(b); showHome(); }

    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0,7,0,7); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private void start(String heading){
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(BG);
        LinearLayout header=new LinearLayout(this); header.setOrientation(1); header.setPadding(20,15,20,13);
        header.setBackgroundColor(Color.WHITE);
        header.addView(label("BRIGHT MINDS",26,BLUE,true));
        header.addView(label("TRADING ACADEMY  •  LEARN  •  TRADE  •  GROW",11,NAVY,true));
        root.addView(header);
        ScrollView scroll=new ScrollView(this);
        page=new LinearLayout(this); page.setOrientation(1); page.setPadding(20,16,20,24);
        page.addView(label(heading,22,NAVY,true)); scroll.addView(page);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }
    private void btn(String title,Runnable action){
        Button b=new Button(this); b.setText(title); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setTextSize(15); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(BLUE));
        b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,5,0,5); page.addView(b,p);
    }
    private void tile(String title,String desc,Runnable action){
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(14,10,14,10);
        box.setBackgroundColor(Color.WHITE); box.addView(label(title,17,BLUE,true)); box.addView(label(desc,13,MUTED,false));
        box.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,5,0,5); page.addView(box,p);
    }
    private void note(String s){page.addView(label(s,14,Color.DKGRAY,false));}
    private void field(String hint,int type){
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setInputType(type);
        page.addView(e,new LinearLayout.LayoutParams(-1,-2));
    }
    private void homeNav(){ btn("⌂  Home",this::showHome); btn("▥  Trading",this::trading); btn("◎  Learning",this::learning); btn("☻  Account",this::member); }

    private void showHome(){
        start("Welcome back");
        ImageView logo = new ImageView(this);
logo.setImageResource(
    getResources().getIdentifier(
        "bright_minds_logo", "drawable", getPackageName()
    )
);
logo.setAdjustViewBounds(true);
logo.setMaxHeight(220);
page.addView(logo);
        TextView hero=label("Learn smart. Trade responsibly.",18,NAVY,true); hero.setPadding(0,10,0,14); page.addView(hero);
        tile("Forex Learning","Beginner lessons, terminology and risk management",this::learning);
        tile("Trading Dashboard","Chart preview • 30m / 2H / 4H / 6H",this::trading);
        tile("Copy Trading","Understand providers, risks and consent",this::copy);
        tile("My Account","Member profile and learning progress",this::member);
        tile("KYC Verification","Secure verification process preview",this::kyc);
        tile("Admin Dashboard","Administrative interface preview",this::admin);
        note("DEMO MODE — no real funds, accounts, prices or trades are connected.");
        note("Forex and CFD trading can cause substantial losses.");
        homeNav();
    }
    private void auth(){
        start("Create account / Login");
        note("Demo form only. Do not enter a real password or sensitive information.");
        field("Full name (demo)",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        field("Email address (demo)",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        field("Mobile number (demo)",InputType.TYPE_CLASS_PHONE);
        field("Password (demo only)",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        btn("Continue (demo)",()->{start("Verification preview");note("No OTP is sent or verified in this prototype.");btn("Back to Login",this::auth);btn("Home",this::showHome);});
        btn("Back Home",this::showHome);
    }
    private void learning(){
        start("Forex Learning Hub");
        String[][] lessons={
            {"01  What is Forex?","Forex is the exchange of one currency for another. Learn base and quote currencies."},
            {"02  Currency pairs","Understand major, minor and exotic pairs and how quotes are read."},
            {"03  Pips and spreads","Learn how price movement and trading costs are measured."},
            {"04  Candlestick charts","Study open, high, low and close; learn common chart structures."},
            {"05  Trends and levels","Explore trend direction, support and resistance without assuming outcomes."},
            {"06  Risk management","Understand position sizing, leverage, stop-losses and drawdown."},
            {"07  Trading psychology","Build a plan, keep a journal and avoid revenge trading."},
            {"08  Demo practice","Practice in a broker demo account before risking real money."}
        };
        for(String[] l:lessons){page.addView(label(l[0],17,BLUE,true));note(l[1]);}
        note("Educational content only; not a signal service or investment recommendation.");
        btn("Home",this::showHome);
    }
    private void trading(){
        start("Trading Dashboard");
        note("MARKET WATCH  •  ILLUSTRATIVE DATA ONLY");
        note("EUR/USD     1.0800     •     GBP/USD     1.2700");
        note("USD/JPY     150.00     •     XAU/USD     2,150.00");
        page.addView(label("Chart timeframe",16,NAVY,true));
        LinearLayout row=new LinearLayout(this); row.setOrientation(0);
        for(String tf:new String[]{"30m","2H","4H","6H"}){
            Button b=new Button(this);b.setText(tf);b.setAllCaps(false);
            b.setOnClickListener(v->{timeframe=tf;trading();});
            row.addView(b,new LinearLayout.LayoutParams(0,-2,1));
        }
        page.addView(row);
        page.addView(label("Sample price movement • "+timeframe,14,BLUE,true));
        page.addView(new SampleChart(this));
        note("Balance: Not connected     Equity: Not connected");
        note("Profit/Loss: Not connected     Open trades: 0 (demo)");
        note("No live quote feed, broker connection, or order execution is included.");
        btn("Home",this::showHome);
    }
    private class SampleChart extends View{
        Paint p=new Paint(3);
        SampleChart(Activity a){super(a);setMinimumHeight(220);setBackgroundColor(Color.WHITE);}
        protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();p.setColor(0xffe5eef6);p.setStrokeWidth(1);
            for(int i=1;i<5;i++)c.drawLine(0,h*i/5,w,h*i/5,p);
            float[] vals={.72f,.66f,.70f,.57f,.61f,.48f,.53f,.43f,.47f,.32f,.38f,.25f,.30f,.20f};
            float dx=w/(vals.length+1),prev=vals[0];
            for(int i=1;i<vals.length;i++){float x1=i*dx,y1=prev*h,x2=(i+1)*dx,y2=vals[i]*h;
                p.setColor(vals[i]<prev?0xff16a56a:0xffdf5b5b);p.setStrokeWidth(5);c.drawLine(x1,y1,x2,y2,p);prev=vals[i];}
            p.setColor(MUTED);p.setTextSize(12);c.drawText("SAMPLE CHART — NOT LIVE",12,18,p);
        }
    }
    private void copy(){
        start("Copy Trading");
        note("Copy trading mirrors another trader's positions in a linked brokerage account.");
        note("Potential benefits do not remove risk. Past performance does not guarantee future results.");
        page.addView(label("Before connecting a provider",17,BLUE,true));
        note("• Check regulation, track record and drawdown.");
        note("• Understand fees, leverage and instruments traded.");
        note("• Set independent risk limits and monitor activity.");
        note("• Give explicit consent before any real account connection.");
        note("This prototype does not connect to Exness, MT5 or any broker and does not copy trades.");
        btn("Home",this::showHome);
    }
    private void kyc(){
        start("KYC Verification");
        note("Verification workflow preview");
        note("A production KYC process must use a vetted provider and encrypted, access-controlled storage.");
        note("This demo deliberately does not request, capture or upload identity documents, selfies or personal numbers.");
        btn("Start demo checklist",()->{start("KYC checklist preview");note("1. Explain why verification is required.");note("2. Show privacy notice and obtain consent.");note("3. Redirect to approved verification provider.");note("4. Receive status securely from provider.");note("5. Restrict access and define retention/deletion rules.");btn("Home",this::showHome);});
        btn("Home",this::showHome);
    }
    private void member(){
        start("Member Dashboard");
        note("Welcome, BRIGHT MINDS member");
        tile("Learning progress","Demo progress: 0 of 8 lessons completed",this::learning);
        tile("Account status","Demo account — not registered",this::auth);
        tile("KYC status","Not submitted",this::kyc);
        tile("Wallet","No funds are held in this demo",()->{start("Wallet");note("Deposits and withdrawals are disabled. No money can be added or withdrawn.");btn("Home",this::showHome);});
        btn("Login / Register",this::auth);btn("Home",this::showHome);
    }
    private void admin(){
        start("Admin Dashboard Preview");
        note("ADMIN PREVIEW — no real users or transactions");
        tile("User management","Would list verified member accounts",()->adminDetail("User management"));
        tile("KYC review","Would show provider verification statuses",()->adminDetail("KYC review"));
        tile("Learning content","Would manage lessons and course modules",()->adminDetail("Learning content"));
        tile("Trading providers","Would manage approved provider information",()->adminDetail("Trading providers"));
        tile("Reports & audit","Would show auditable activity logs",()->adminDetail("Reports & audit"));
        note("A production admin panel requires role-based access, MFA, audit logs and server-side authorization.");
        btn("Home",this::showHome);
    }
    private void adminDetail(String name){start(name);note("This is a screen preview. No live records or administrative actions are available.");btn("Back to Admin",this::admin);}
}
