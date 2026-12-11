
package com.brightminds.app;

import com.google.firebase.auth.FirebaseAuth;
import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.Locale;

public class MainActivity extends Activity {

    private FirebaseAuth firebaseAuth;
    private static final int BLUE=Color.rgb(35,130,220);
    private static final int NAVY=Color.rgb(20,55,95);
    private static final int BG=Color.rgb(246,251,255);
    private static final int PALE=Color.rgb(225,242,255);
    private static final int MUTED=Color.rgb(90,110,130);

    private LinearLayout page;
    private String timeframe="30m";
    private SharedPreferences prefs;

    private String kycStatus="Not submitted";

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        firebaseAuth = FirebaseAuth.getInstance();
        
        prefs=getSharedPreferences("bright_minds_data",MODE_PRIVATE);
        kycStatus=prefs.getString("kyc_status","Not submitted");
        showHome();
    }

    private TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0,7,0,7);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }

    private void start(String heading) {
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(BG);

        LinearLayout header=new LinearLayout(this);
        header.setOrientation(1);
        header.setPadding(20,15,20,13);
        header.setBackgroundColor(Color.WHITE);

        header.addView(label("BRIGHT MINDS",26,BLUE,true));
        header.addView(label(
            "TRADING ACADEMY  •  LEARN  •  TRADE  •  GROW",
            11,NAVY,true
        ));

        root.addView(header);

        ScrollView scroll=new ScrollView(this);
        page=new LinearLayout(this);
        page.setOrientation(1);
        page.setPadding(20,16,20,24);

        page.addView(label(heading,22,NAVY,true));
        scroll.addView(page);

        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }

    private void btn(String title,Runnable action) {
        Button b=new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(BLUE)
        );
        b.setOnClickListener(v->action.run());

        LinearLayout.LayoutParams p=
            new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,5,0,5);
        page.addView(b,p);
    }

    private void tile(String title,String desc,Runnable action) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(14,10,14,10);
        box.setBackgroundColor(Color.WHITE);

        box.addView(label(title,17,BLUE,true));
        box.addView(label(desc,13,MUTED,false));
        box.setOnClickListener(v->action.run());

        LinearLayout.LayoutParams p=
            new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,5,0,5);
        page.addView(box,p);
    }

    private void note(String s) {
        page.addView(label(s,14,Color.DKGRAY,false));
    }

    private EditText makeField(String hint,int type) {
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setInputType(type);
        page.addView(e,new LinearLayout.LayoutParams(-1,-2));
        return e;
    }

    private void field(String hint,int type) {
        makeField(hint,type);
    }

    private void homeNav() {
        btn("⌂  Home",this::showHome);
        btn("▥  Trading",this::trading);
        btn("◎  Learning",this::learning);
        btn("☻  Account",this::member);
    }

    private void showHome() {
        start("Welcome back");

        ImageView logo=new ImageView(this);
        int logoId=getResources().getIdentifier(
            "bright_minds_logo","drawable",getPackageName()
        );
        if(logoId!=0) {
            logo.setImageResource(logoId);
            logo.setAdjustViewBounds(true);
            logo.setMaxHeight(220);
            page.addView(logo);
        }

        TextView hero=label(
            "Learn smart. Trade responsibly.",18,NAVY,true
        );
        hero.setPadding(0,10,0,14);
        page.addView(hero);

        tile("Forex Learning","Beginner lessons and risk management",
            this::learning);
        tile("Trading Dashboard","Chart preview • 30m / 2H / 4H / 6H",
            this::trading);
        tile("Copy Trading","Understand providers and risks",
            this::copy);
        tile("My Account","Member profile and learning progress",
            this::member);
        tile("KYC Verification","Status: "+kycStatus,this::kyc);
        tile("Admin Dashboard","KYC review and admin preview",
            this::admin);

        note("DEMO MODE — no real funds, accounts, prices or trades.");
        note("Forex and CFD trading can cause substantial losses.");

        homeNav();
    }

    private void auth() {
        start("Create account / Login");
        note("Demo form only. Do not enter a real password.");

        field("Full name (demo)",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        field("Email address (demo)",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        field("Mobile number (demo)",InputType.TYPE_CLASS_PHONE);
        field("Password (demo only)",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD);

        btn("Continue (demo)",()->{
            start("Verification preview");
            note("No OTP is sent or verified.");
            btn("Back to Login",this::auth);
            btn("Home",this::showHome);
        });

        btn("Back Home",this::showHome);
    }

    private void learning() {
        start("Forex Learning Hub");

        String[][] lessons={
            {"01 What is Forex?","Exchange of one currency for another."},
            {"02 Currency pairs","Major, minor and exotic pairs."},
            {"03 Pips and spreads","Understand price movement and trading costs."},
            {"04 Candlestick charts","Learn open, high, low and close."},
            {"05 Trends and levels","Explore trends, support and resistance."},
            {"06 Risk management","Position sizing, leverage and drawdown."},
            {"07 Trading psychology","Build a plan and avoid revenge trading."},
            {"08 Demo practice","Practice before risking real money."}
        };

        for(String[] l:lessons) {
            page.addView(label(l[0],17,BLUE,true));
            note(l[1]);
        }

        note("Educational content only; not a signal service.");
        btn("Home",this::showHome);
    }

    private void trading() {
        start("Trading Dashboard");
        note("MARKET WATCH • ILLUSTRATIVE DATA ONLY");
        note("EUR/USD 1.0800 • GBP/USD 1.2700");
        note("USD/JPY 150.00 • XAU/USD 2,150.00");

        page.addView(label("Chart timeframe",16,NAVY,true));

        LinearLayout row=new LinearLayout(this);
        row.setOrientation(0);

        for(String tf:new String[]{"30m","2H","4H","6H"}) {
            Button b=new Button(this);
            b.setText(tf);
            b.setAllCaps(false);
            b.setOnClickListener(v->{
                timeframe=tf;
                trading();
            });
            row.addView(b,new LinearLayout.LayoutParams(0,-2,1));
        }

        page.addView(row);
        page.addView(label(
            "Sample price movement • "+timeframe,14,BLUE,true
        ));
        page.addView(new SampleChart(this));

        note("Balance: Not connected");
        note("Profit/Loss: Not connected");
        note("No live quotes or broker connection.");

        btn("Home",this::showHome);
    }

    private class SampleChart extends View {
        Paint p=new Paint(3);

        SampleChart(Activity a) {
            super(a);
            setMinimumHeight(220);
            setBackgroundColor(Color.WHITE);
        }

        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(),h=getHeight();

            p.setColor(0xffe5eef6);
            p.setStrokeWidth(1);

            for(int i=1;i<5;i++)
                c.drawLine(0,h*i/5,w,h*i/5,p);

            float[] vals={
                .72f,.66f,.70f,.57f,.61f,.48f,.53f,
                .43f,.47f,.32f,.38f,.25f,.30f,.20f
            };

            float dx=w/(vals.length+1);
            float prev=vals[0];

            for(int i=1;i<vals.length;i++) {
                float x1=i*dx,y1=prev*h;
                float x2=(i+1)*dx,y2=vals[i]*h;

                p.setColor(vals[i]<prev?0xff16a56a:0xffdf5b5b);
                p.setStrokeWidth(5);
                c.drawLine(x1,y1,x2,y2,p);
                prev=vals[i];
            }

            p.setColor(MUTED);
            p.setTextSize(12);
            c.drawText("SAMPLE CHART — NOT LIVE",12,18,p);
        }
    }

    private void copy() {
        start("Copy Trading");
        note("Copy trading mirrors another trader's positions.");
        note("Past performance does not guarantee future results.");
        note("Check regulation, track record and drawdown.");
        note("Understand fees, leverage and instruments.");
        note("Set independent risk limits.");
        note("This prototype does not connect to a broker.");
        btn("Home",this::showHome);
    }

    // KYC USER FORM
    private void kyc() {
        start("KYC Verification");

        note("DEMO KYC FORM");
        note("Do not enter real identity numbers or upload real documents.");
        note("This prototype stores demo information on this device only.");

        TextView status=label(
            "Current KYC Status: "+kycStatus,18,BLUE,true
        );
        page.addView(status);

        EditText name=makeField(
            "Demo full name",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PERSON_NAME
        );

        EditText email=makeField(
            "Demo email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        page.addView(label("Document type (demo)",15,NAVY,true));

        Spinner documentType=new Spinner(this);
        String[] types={
            "Select document type",
            "Passport (demo)",
            "National ID (demo)",
            "Driving Licence (demo)"
        };

        ArrayAdapter<String> adapter=new ArrayAdapter<>(
            this,android.R.layout.simple_spinner_item,types
        );
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );
        documentType.setAdapter(adapter);
        page.addView(documentType);

        CheckBox consent=new CheckBox(this);
        consent.setText(
            "I agree to submit these demo details for testing."
        );
        page.addView(consent);

        btn("Submit KYC",()->{
            String n=name.getText().toString().trim();
            String e=email.getText().toString().trim();

            if(n.isEmpty() || e.isEmpty()) {
                Toast.makeText(this,
                    "Enter demo name and email",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            if(documentType.getSelectedItemPosition()==0) {
                Toast.makeText(this,
                    "Select a demo document type",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            if(!consent.isChecked()) {
                Toast.makeText(this,
                    "Please accept the demo consent",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                .putString("kyc_name",n)
                .putString("kyc_email",e)
                .putString("kyc_document",
                    documentType.getSelectedItem().toString())
                .putString("kyc_status","Pending")
                .putString("kyc_admin_note","")
                .apply();

            kycStatus="Pending";

            Toast.makeText(this,
                "Demo KYC submitted",
                Toast.LENGTH_LONG).show();

            kyc();
        });

        btn("Home",this::showHome);
    }

    // ADMIN KYC REVIEW
    private void adminKycReview() {
        start("Admin KYC Review");

        String name=prefs.getString("kyc_name","");
        String email=prefs.getString("kyc_email","");
        String document=prefs.getString("kyc_document","");
        String adminNote=prefs.getString("kyc_admin_note","");

        note("KYC Status: "+kycStatus);

        if(name.isEmpty()) {
            note("No KYC demo submission found.");
            btn("Back to Admin",this::admin);
            return;
        }

        page.addView(label("Applicant details",17,BLUE,true));
        note("Name: "+name);
        note("Email: "+email);
        note("Document type: "+document);

        if(!adminNote.isEmpty()) {
            note("Admin note: "+adminNote);
        }

        if(kycStatus.equals("Pending")) {
            EditText reason=makeField(
                "Admin note (optional)",
                InputType.TYPE_CLASS_TEXT
            );

            btn("Approve KYC",()->{
                saveKycDecision("Approved",
                    reason.getText().toString().trim());
            });

            btn("Reject KYC",()->{
                String r=reason.getText().toString().trim();
                if(r.isEmpty()) {
                    Toast.makeText(this,
                        "Enter a rejection reason",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                saveKycDecision("Rejected",r);
            });
        } else {
            note("This submission has already been reviewed.");
        }

        btn("Back to Admin",this::admin);
        btn("Home",this::showHome);
    }

    private void saveKycDecision(String status,String adminNote) {
        prefs.edit()
            .putString("kyc_status",status)
            .putString("kyc_admin_note",adminNote)
            .apply();

        kycStatus=status;

        Toast.makeText(this,
            "KYC "+status,
            Toast.LENGTH_LONG).show();

        adminKycReview();
    }

    private void member() {
        start("Member Dashboard");

        note("Welcome, BRIGHT MINDS member");

        tile("Learning progress",
            "Demo progress: 0 of 8 lessons completed",
            this::learning);

        tile("Account status",
            "Demo account — not registered",
            this::auth);

        tile("KYC status",
            "Current status: "+kycStatus,
            this::kyc);

        tile("Wallet",
            "No funds are held in this demo",
            ()->{
                start("Wallet");
                note("Deposits and withdrawals are disabled.");
                btn("Home",this::showHome);
            });

        btn("Login / Register",this::auth);
        btn("Home",this::showHome);
    }

    private void admin() {
        start("Admin Dashboard Preview");

        note("ADMIN PREVIEW — local demo only");

        tile("User management",
            "Demo user management",
            ()->adminDetail("User management"));

        tile("KYC review",
            "Review and approve or reject demo submissions",
            this::adminKycReview);

        tile("Learning content",
            "Manage lessons preview",
            ()->adminDetail("Learning content"));

        tile("Trading providers",
            "Approved provider information preview",
            ()->adminDetail("Trading providers"));

        tile("Reports & audit",
            "Activity log preview",
            ()->adminDetail("Reports & audit"));

        note("Production admin access must require secure login,");
        note("server-side authorization and audit logs.");

        btn("Home",this::showHome);
    }

    private void adminDetail(String name) {
        start(name);
        note("This is a screen preview.");
        note("No live records or administrative actions are available.");
        btn("Back to Admin",this::admin);
    }
}
