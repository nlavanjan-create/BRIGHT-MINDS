package com.brightminds.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    private static final int BLUE = Color.rgb(35,130,220);
    private static final int NAVY = Color.rgb(20,55,95);
    private static final int BG = Color.rgb(246,251,255);
    private static final int MUTED = Color.rgb(90,110,130);

    private static final int PICK_PROFILE_PHOTO = 701;
    private static final int PICK_NIC_FRONT = 702;
    private static final int PICK_NIC_BACK = 703;
    private static final int PICK_SELFIE = 704;

    private LinearLayout page;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    private String kycStatus = "Not submitted";
    private String timeframe = "30m";

    private final java.util.List<String> signalHistory =
    new java.util.ArrayList<>();

    private String verificationId;
    private String pendingPhoneNumber;

    private ForceResendingToken resendToken;
    private boolean phoneRegistration;

    private ImageView profileImage;
    private Uri profilePhotoUri;

    private ImageView nicFrontPreview;
    private ImageView nicBackPreview;
    private ImageView selfiePreview;

    private Uri nicFrontUri;
    private Uri nicBackUri;
    private Uri selfieUri;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            ensureUserProfile();
        } else {
            showLogin();
        }
    }

    // COMMON UI

    private TextView label(
        String s, int size, int color, boolean bold
    ) {
        TextView t = new TextView(this);

        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0,7,0,7);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        }

        return t;
    }

    private void start(String heading) {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(1);
        header.setPadding(20,15,20,13);
        header.setBackgroundColor(Color.WHITE);

        header.addView(label(
            "BRIGHT MINDS",26,BLUE,true
        ));

        header.addView(label(
            "TRADING ACADEMY  •  LEARN  •  TRADE  •  GROW",
            11,NAVY,true
        ));

        root.addView(header);

        ScrollView scroll = new ScrollView(this);

        page = new LinearLayout(this);
        page.setOrientation(1);
        page.setPadding(20,16,20,24);

        page.addView(label(
            heading,22,NAVY,true
        ));

        scroll.addView(page);

        root.addView(
            scroll,
            new LinearLayout.LayoutParams(-1,0,1)
        );

        setContentView(root);
    }

    private void btn(String title,Runnable action) {

        Button b = new Button(this);

        b.setText(title);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);

        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(BLUE)
        );

        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);

        p.setMargins(0,5,0,5);

        page.addView(b,p);
    }

    private void tile(
        String title,
        String desc,
        Runnable action
    ) {

        LinearLayout box = new LinearLayout(this);

        box.setOrientation(1);
        box.setPadding(14,10,14,10);
        box.setBackgroundColor(Color.WHITE);

        box.addView(label(title,17,BLUE,true));
        box.addView(label(desc,13,MUTED,false));

        box.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);

        p.setMargins(0,5,0,5);

        page.addView(box,p);
    }

    private EditText makeField(String hint,int type) {

        EditText e = new EditText(this);

        e.setSingleLine(true);
        e.setHint(hint);
        e.setInputType(type);

        page.addView(
            e,
            new LinearLayout.LayoutParams(-1,-2)
        );

        return e;
    }

    private void note(String s) {
        page.addView(label(s,14,Color.DKGRAY,false));
    }

    private void toast(String s) {
        Toast.makeText(this,s,Toast.LENGTH_LONG).show();
    }

    private String errorMessage(Exception e) {

        return e == null || e.getMessage() == null
            ? "Please try again."
            : e.getMessage();
    }

    // USER PROFILE

    private void ensureUserProfile() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        String uid = user.getUid();

        db.collection("users").document(uid).get()
            .addOnSuccessListener(snapshot -> {

                if (snapshot.exists()) {
                    showHome();
                    return;
                }

                Map<String,Object> profile = new HashMap<>();

                profile.put("uid",uid);
                profile.put("email",user.getEmail());
                profile.put("phoneNumber",user.getPhoneNumber());
                profile.put("createdAt",FieldValue.serverTimestamp());

                db.collection("users").document(uid).set(profile)
                    .addOnSuccessListener(v -> {
                        toast("Profile saved!");
                        showHome();
                    })
                    .addOnFailureListener(e -> {
                        toast(errorMessage(e));
                        showHome();
                    });
            })
            .addOnFailureListener(e -> {
                toast("Profile loading failed: " + errorMessage(e));
                showHome();
            });
    }

    // LOGIN

    private void showLogin() {

        start("Welcome to BRIGHT MINDS");

        note("Login to your account");

        EditText email = makeField(
            "Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText password = makeField(
            "Password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        btn("Login",() -> {

            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Enter email and password");
                return;
            }

            firebaseAuth.signInWithEmailAndPassword(e,p)
                .addOnCompleteListener(this,task -> {

                    if (task.isSuccessful()) {
                        toast("Login successful!");
                        ensureUserProfile();
                    } else {
                        toast("Login failed: " +
                            errorMessage(task.getException()));
                    }
                });
        });

        btn("Login with Phone OTP",() -> showPhoneAuth(false));
        btn("Create New Account",this::showRegister);
        btn("Forgot Password?",this::showForgotPassword);
    }

    // REGISTER

    private void showRegister() {

        start("Create New Account");

        EditText email = makeField(
            "Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText password = makeField(
            "Create password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        EditText confirm = makeField(
            "Confirm password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        btn("Register",() -> {

            String e = email.getText().toString().trim();
            String p = password.getText().toString();
            String c = confirm.getText().toString();

            if (e.isEmpty() || p.isEmpty() || c.isEmpty()) {
                toast("Fill all fields");
                return;
            }

            if (p.length() < 6) {
                toast("Password must have at least 6 characters");
                return;
            }

            if (!p.equals(c)) {
                toast("Passwords do not match");
                return;
            }

            firebaseAuth.createUserWithEmailAndPassword(e,p)
                .addOnCompleteListener(this,task -> {

                    if (task.isSuccessful()) {
                        toast("Account created!");
                        ensureUserProfile();
                    } else {
                        toast("Registration failed: " +
                            errorMessage(task.getException()));
                    }
                });
        });

        btn("Register with Phone OTP",() -> showPhoneAuth(true));
        btn("Back to Login",this::showLogin);
    }

    // PHONE OTP

    private void showPhoneAuth(boolean registration) {

        phoneRegistration = registration;

        start(registration
            ? "Phone OTP Registration"
            : "Phone OTP Login");

        note("Enter your mobile number with country code.");
        note("Sri Lanka example: +94771234567");

        EditText phone = makeField(
            "+94XXXXXXXXX",
            InputType.TYPE_CLASS_PHONE
        );

        btn("Send OTP",() -> {

            String number = phone.getText().toString().trim();

            if (!number.matches("^\\+[1-9][0-9]{7,14}$")) {
                toast("Enter a valid number with country code");
                return;
            }

            pendingPhoneNumber = number;
            resendToken = null;

            startPhoneVerification(number,null);
        });

        btn("Back",registration
            ? this::showRegister
            : this::showLogin);
    }

    private void startPhoneVerification(
        String phoneNumber,
        ForceResendingToken token
    ) {

        toast("Requesting OTP...");

        PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            @Override
            public void onVerificationCompleted(
                PhoneAuthCredential credential
            ) {
                toast("Phone verified automatically!");
                signInWithPhoneCredential(credential);
            }

            @Override
            public void onVerificationFailed(FirebaseException e) {
                toast("OTP failed: " + errorMessage(e));
            }

            @Override
            public void onCodeSent(
                String id,
                ForceResendingToken newToken
            ) {
                verificationId = id;
                resendToken = newToken;

                toast("OTP sent successfully!");

                showOtpVerification();
            }
        };

        PhoneAuthOptions.Builder builder =
            PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L,TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks);

        if (token != null) {
            builder.setForceResendingToken(token);
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build());
    }

    private void showOtpVerification() {

        start("Verify Phone Number");

        note("OTP sent to: " + pendingPhoneNumber);

        EditText otp = makeField(
            "Enter 6-digit OTP",
            InputType.TYPE_CLASS_NUMBER
        );

        btn("Verify OTP",() -> {

            String code = otp.getText().toString().trim();

            if (code.length() != 6 || verificationId == null) {
                toast("Enter a valid 6-digit OTP");
                return;
            }

            PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId,code);

            signInWithPhoneCredential(credential);
        });

        btn("Resend OTP",() -> {

            if (pendingPhoneNumber != null) {
                startPhoneVerification(
                    pendingPhoneNumber,resendToken
                );
            }
        });

        btn("Change Phone Number",() ->
            showPhoneAuth(phoneRegistration)
        );
    }

    private void signInWithPhoneCredential(
        PhoneAuthCredential credential
    ) {

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this,task -> {

                if (task.isSuccessful()) {

                    verificationId = null;
                    resendToken = null;

                    toast("Phone verified!");

                    ensureUserProfile();

                } else {

                    Exception e = task.getException();

                    if (e instanceof FirebaseAuthInvalidCredentialsException) {
                        toast("Invalid OTP");
                    } else {
                        toast("Phone login failed: " + errorMessage(e));
                    }
                }
            });
    }

    // FORGOT PASSWORD

    private void showForgotPassword() {

        start("Reset Password");

        EditText email = makeField(
            "Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        btn("Send Reset Email",() -> {

            String e = email.getText().toString().trim();

            if (e.isEmpty()) {
                toast("Enter your email");
                return;
            }

            firebaseAuth.sendPasswordResetEmail(e)
                .addOnCompleteListener(this,task -> {

                    if (task.isSuccessful()) {
                        toast("Password reset email sent");
                    } else {
                        toast(errorMessage(task.getException()));
                    }
                });
        });

        btn("Back to Login",this::showLogin);
    }

    // HOME

    private void showHome() {

        start("Welcome to BRIGHT MINDS");

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {

            note("Account: " +
                (user.getEmail() != null
                    ? user.getEmail()
                    : user.getPhoneNumber()));

            loadKycStatus();
        }

        page.addView(label(
            "Learn smart. Trade responsibly.",
            18,NAVY,true
        ));

        tile("Forex Learning",
            "Beginner lessons and risk management",
            this::learning);

        tile("Trading Dashboard",
            "Chart preview • 30m / 2H / 4H / 6H",
            this::trading);

        tile("Copy Trading",
            "Understand providers and risks",
            this::copy);

        tile("AI Signal Center",
            "Gold + Forex • Demo BUY / SELL analysis",
            this::signalCenter);

        tile("My Account",
            "Member profile and learning progress",
            this::member);

        tile("Edit Profile",
            "Update your name, country, bio and photo",
            this::showEditProfile);

        tile("KYC Verification",
            "Status: " + kycStatus,
            this::kyc);

        tile("Admin Dashboard",
            "Admin KYC review demo",
            this::admin);

        note("DEMO MODE — no real trades or funds.");
        note("Forex and CFD trading involve substantial risk.");

        btn("Logout",() -> {
            firebaseAuth.signOut();
            kycStatus = "Not submitted";
            showLogin();
        });
    }

    private void loadKycStatus() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) return;

        db.collection("kyc").document(user.getUid()).get()
            .addOnSuccessListener(snapshot -> {

                if (snapshot.exists()) {

                    String status = snapshot.getString("status");

                    if (status != null) {
                        kycStatus = status;
                    }

                } else {
                    kycStatus = "Not submitted";
                }
            });
    }

    // LEARNING

    private void learning() {

        start("Forex Learning Hub");

        String[][] lessons = {
            {"01 What is Forex?","Exchange of one currency for another."},
            {"02 Currency pairs","Major, minor and exotic pairs."},
            {"03 Pips and spreads","Understand trading costs."},
            {"04 Candlestick charts","Open, high, low and close."},
            {"05 Trends and levels","Support and resistance."},
            {"06 Risk management","Position sizing and drawdown."},
            {"07 Trading psychology","Build a trading plan."},
            {"08 Demo practice","Practice before risking money."}
        };

        for (String[] lesson : lessons) {

            page.addView(label(
                lesson[0],17,BLUE,true
            ));

            note(lesson[1]);
        }

        note("Educational content only.");

        btn("Home",this::showHome);
    }

    // TRADING DASHBOARD

    private void trading() {

        start("Trading Dashboard");

        note("ILLUSTRATIVE DATA ONLY");
        note("EUR/USD 1.0800");
        note("GBP/USD 1.2700");
        note("USD/JPY 150.00");
        note("XAU/USD 2,150.00");

        page.addView(label(
            "Chart timeframe",16,NAVY,true
        ));

        LinearLayout row = new LinearLayout(this);

        for (String tf : new String[]{"30m","2H","4H","6H"}) {

            Button b = new Button(this);

            b.setText(tf);
            b.setAllCaps(false);

            b.setOnClickListener(v -> {
                timeframe = tf;
                trading();
            });

            row.addView(
                b,
                new LinearLayout.LayoutParams(0,-2,1)
            );
        }

        page.addView(row);

        page.addView(label(
            "Sample Chart • " + timeframe,
            14,BLUE,true
        ));

        page.addView(new SampleChart());

        note("Balance: Not connected");
        note("Profit/Loss: Not connected");
        note("No live broker connection.");

        btn("Home",this::showHome);
    }

    private class SampleChart extends View {

        Paint p = new Paint(3);

        SampleChart() {
            super(MainActivity.this);

            setMinimumHeight(220);
            setBackgroundColor(Color.WHITE);
        }

        @Override
        protected void onDraw(Canvas c) {

            super.onDraw(c);

            float w = getWidth();
            float h = getHeight();

            p.setColor(0xffe5eef6);
            p.setStrokeWidth(1);

            for (int i=1;i<5;i++) {
                c.drawLine(0,h*i/5,w,h*i/5,p);
            }

            float[] vals = {
                .72f,.66f,.70f,.57f,.61f,.48f,
                .53f,.43f,.47f,.32f,.38f,.25f,.30f,.20f
            };

            float dx = w/(vals.length+1);
            float prev = vals[0];

            for (int i=1;i<vals.length;i++) {

                float x1=i*dx;
                float y1=prev*h;

                float x2=(i+1)*dx;
                float y2=vals[i]*h;

                p.setColor(vals[i]<prev
                    ? 0xff16a56a
                    : 0xffdf5b5b);

                p.setStrokeWidth(5);

                c.drawLine(x1,y1,x2,y2,p);

                prev=vals[i];
            }

            p.setColor(MUTED);
            p.setTextSize(12);

            c.drawText(
                "SAMPLE CHART - NOT LIVE",
                12,18,p
            );
        }
    }

    // AI SIGNAL CENTER - DEMO DATA ONLY

    private void signalCenter() {

        start("AI Signal Center");

        note("DEMO MODE ONLY - Sample prices, NOT live market data.");
        note("No broker connection. No real trades are placed.");

        Spinner pairSpinner = new Spinner(this);

        String[] pairs = {
            "XAUUSD", "EURUSD", "GBPUSD", "USDJPY"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            pairs
        );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        pairSpinner.setAdapter(adapter);
        page.addView(pairSpinner);

        TextView result = label(
            "Select a market and tap Generate Demo Signal.",
            15,NAVY,true
        );

        page.addView(result);

        btn("Generate Demo Signal",() -> {

            String pair = pairSpinner.getSelectedItem().toString();

            double[] prices;

            if ("XAUUSD".equals(pair)) {

                prices = new double[] {
                    2318.0,2319.5,2317.8,2320.2,2321.0,
                    2322.4,2321.7,2324.1,2323.6,2325.0,
                    2326.2,2324.8,2327.1,2328.0,2327.5
                };

            } else if ("EURUSD".equals(pair)) {

                prices = new double[] {
                    1.0810,1.0815,1.0808,1.0820,1.0825,
                    1.0830,1.0826,1.0834,1.0840,1.0837,
                    1.0845,1.0850,1.0846,1.0854,1.0858
                };

            } else if ("GBPUSD".equals(pair)) {

                prices = new double[] {
                    1.2630,1.2625,1.2635,1.2640,1.2632,
                    1.2645,1.2650,1.2642,1.2655,1.2660,
                    1.2656,1.2665,1.2670,1.2668,1.2675
                };

            } else {

                prices = new double[] {
                    149.20,149.10,149.30,149.25,149.40,
                    149.50,149.35,149.55,149.60,149.48,
                    149.70,149.80,149.65,149.90,150.00
                };
            }

            double fast = averageLast(prices,5);
            double slow = averageLast(prices,10);

            double entry = prices[prices.length - 1];
            double rsi = demoRsi(prices);

            String signal = "WAIT";

            if (fast > slow && rsi >= 50 && rsi < 70) {
                signal = "BUY";
            } else if (fast < slow && rsi <= 50 && rsi > 30) {
                signal = "SELL";
            }

            double unit = "XAUUSD".equals(pair) ? 2.0 : 0.0010;

            String details;

            if ("BUY".equals(signal)) {

                details =
                    "Entry: " + formatPrice(entry)
                    + "\nStop Loss: " + formatPrice(entry - unit)
                    + "\nTake Profit 1: " + formatPrice(entry + unit)
                    + "\nTake Profit 2: " + formatPrice(entry + unit * 2)
                    + "\nTake Profit 3: " + formatPrice(entry + unit * 3);

            } else if ("SELL".equals(signal)) {

                details =
                    "Entry: " + formatPrice(entry)
                    + "\nStop Loss: " + formatPrice(entry + unit)
                    + "\nTake Profit 1: " + formatPrice(entry - unit)
                    + "\nTake Profit 2: " + formatPrice(entry - unit * 2)
                    + "\nTake Profit 3: " + formatPrice(entry - unit * 3);

            } else {

                details = "No clear demo trend. Wait for a clearer setup.";
            }

            String historyItem =
    pair + " | " + signal +
    " | Entry: " + formatPrice(entry);

signalHistory.add(0, historyItem);

            result.setText(
                "Market: " + pair
                + "\nDemo Signal: " + signal
                + "\nFast Average (5): " + formatPrice(fast)
                + "\nSlow Average (10): " + formatPrice(slow)
                + "\nDemo RSI: " + formatPrice(rsi)
                + "\n\n" + details
                + "\n\nSAMPLE DATA ONLY - NOT A REAL TRADING SIGNAL."
            );
        });

        btn("View Signal History",this::showSignalHistory);

        btn("Home",this::showHome);
    }

    // SIGNAL HISTORY

private void showSignalHistory() {

    start("AI Signal History");

    note("Previous BUY / SELL / WAIT Signals");

    if (signalHistory.isEmpty()) {

        note("No signals generated yet.");

    } else {

        for (int i = 0; i < signalHistory.size(); i++) {

            page.addView(label(
                (i + 1) + ". " + signalHistory.get(i),
                15, NAVY, true
            ));
        }
    }

    btn("Clear History", () -> {
        signalHistory.clear();
        showSignalHistory();
    });

    btn("Back to AI Signals", this::signalCenter);
    btn("Home", this::showHome);
}
    

    private double averageLast(double[] values,int count) {

        double total = 0;

        int startIndex = Math.max(0,values.length-count);

        for (int i=startIndex;i<values.length;i++) {
            total += values[i];
        }

        return total/(values.length-startIndex);
    }

    private double demoRsi(double[] values) {

        double gains = 0;
        double losses = 0;

        int startIndex = Math.max(1,values.length-10);

        for (int i=startIndex;i<values.length;i++) {

            double change = values[i]-values[i-1];

            if (change>0) {
                gains += change;
            } else {
                losses -= change;
            }
        }

        if (losses==0) return 100.0;

        double rs = gains/losses;

        return 100.0-(100.0/(1.0+rs));
    }

    private String formatPrice(double value) {

        return String.format(
            java.util.Locale.US,
            "%.5f",
            value
        );
                }

    // COPY TRADING

    private void copy() {

        start("Copy Trading");

        note("Copy trading mirrors another trader's positions.");
        note("Past performance does not guarantee future results.");
        note("Check regulation, track record and drawdown.");
        note("Understand fees and leverage.");
        note("Set independent risk limits.");
        note("This prototype has no broker connection.");

        btn("Home",this::showHome);
    }

    // EDIT PROFILE

    private void showEditProfile() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        start("Edit My Profile");

        profileImage = new ImageView(this);

        profileImage.setScaleType(
            ImageView.ScaleType.CENTER_CROP
        );

        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(180,180);

        imageParams.gravity = Gravity.CENTER;
        imageParams.setMargins(0,10,0,10);

        page.addView(profileImage,imageParams);

        String savedPhoto = getPreferences(MODE_PRIVATE)
            .getString("profile_photo_" + user.getUid(),null);

        if (savedPhoto != null) {

            try {
                profilePhotoUri = Uri.parse(savedPhoto);
                profileImage.setImageURI(profilePhotoUri);
            } catch (Exception ignored) {
                profilePhotoUri = null;
            }
        }

        btn("Choose Profile Photo",this::chooseProfilePhoto);

        note("Photo preview is stored on this phone only.");
        note("Cloud photo upload is not configured.");

        EditText displayName = makeField(
            "Your name",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText country = makeField(
            "Country",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText bio = new EditText(this);

        bio.setHint("Short bio");
        bio.setMinLines(3);
        bio.setGravity(Gravity.TOP);

        bio.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );

        page.addView(
            bio,
            new LinearLayout.LayoutParams(-1,-2)
        );

        note("Email: " + user.getEmail());
        note("Phone: " + user.getPhoneNumber());

        db.collection("users").document(user.getUid()).get()
            .addOnSuccessListener(snapshot -> {

                if (snapshot.exists()) {

                    String name = snapshot.getString("displayName");
                    String savedCountry = snapshot.getString("country");
                    String savedBio = snapshot.getString("bio");

                    if (name != null) {
                        displayName.setText(name);
                    } else if (user.getDisplayName() != null) {
                        displayName.setText(user.getDisplayName());
                    }

                    if (savedCountry != null) {
                        country.setText(savedCountry);
                    }

                    if (savedBio != null) {
                        bio.setText(savedBio);
                    }

                } else if (user.getDisplayName() != null) {
                    displayName.setText(user.getDisplayName());
                }
            });

        btn("Save Profile",() -> {

            String name = displayName.getText().toString().trim();
            String userCountry = country.getText().toString().trim();
            String userBio = bio.getText().toString().trim();

            if (name.isEmpty()) {
                toast("Please enter your name");
                return;
            }

            Map<String,Object> profile = new HashMap<>();

            profile.put("uid",user.getUid());
            profile.put("displayName",name);
            profile.put("country",userCountry);
            profile.put("bio",userBio);
            profile.put("updatedAt",FieldValue.serverTimestamp());

            db.collection("users").document(user.getUid())
                .set(profile,SetOptions.merge())
                .addOnSuccessListener(v -> {

                    UserProfileChangeRequest request =
                        new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();

                    user.updateProfile(request)
                        .addOnCompleteListener(task -> {
                            toast("Profile saved successfully!");
                            member();
                        });
                })
                .addOnFailureListener(e ->
                    toast("Profile save failed: " + errorMessage(e))
                );
        });

        btn("Back to My Account",this::member);
        btn("Home",this::showHome);
    }

    private void chooseProfilePhoto() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION |
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        try {
            startActivityForResult(intent,PICK_PROFILE_PHOTO);
        } catch (Exception e) {
            toast("Unable to open photo picker");
        }
    }

    // KYC PHOTO PICKER

    private void chooseKycPhoto(int requestCode) {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION |
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        try {
            startActivityForResult(intent,requestCode);
        } catch (Exception e) {
            toast("Unable to open photo picker");
        }
    }

    private ImageView createKycPreview() {

        ImageView image = new ImageView(this);

        image.setScaleType(
            ImageView.ScaleType.CENTER_CROP
        );

        image.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(180,130);

        params.setMargins(0,5,0,10);

        page.addView(image,params);

        return image;
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {

        super.onActivityResult(requestCode,resultCode,data);

        if (resultCode != RESULT_OK ||
            data == null ||
            data.getData() == null) {
            return;
        }

        Uri selectedUri = data.getData();

        try {

            int flags = data.getFlags() &
                (Intent.FLAG_GRANT_READ_URI_PERMISSION |
                 Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            getContentResolver().takePersistableUriPermission(
                selectedUri,flags
            );

        } catch (Exception ignored) { }

        if (requestCode == PICK_PROFILE_PHOTO) {

            profilePhotoUri = selectedUri;

            FirebaseUser user = firebaseAuth.getCurrentUser();

            if (user != null) {

                getPreferences(MODE_PRIVATE).edit()
                    .putString(
                        "profile_photo_" + user.getUid(),
                        profilePhotoUri.toString()
                    ).apply();
            }

            if (profileImage != null) {
                profileImage.setImageURI(profilePhotoUri);
            }

            toast("Profile photo selected!");
        }

        else if (requestCode == PICK_NIC_FRONT) {

            nicFrontUri = selectedUri;

            if (nicFrontPreview != null) {
                nicFrontPreview.setImageURI(nicFrontUri);
            }

            toast("Front photo preview selected!");
        }

        else if (requestCode == PICK_NIC_BACK) {

            nicBackUri = selectedUri;

            if (nicBackPreview != null) {
                nicBackPreview.setImageURI(nicBackUri);
            }

            toast("Back photo preview selected!");
        }

        else if (requestCode == PICK_SELFIE) {

            selfieUri = selectedUri;

            if (selfiePreview != null) {
                selfiePreview.setImageURI(selfieUri);
            }

            toast("Selfie preview selected!");
        }
    }

    // KYC DEMO FORM

    private void kyc() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        start("KYC Verification");

        note("BRIGHT MINDS - DEMO KYC");
        note("This form is for testing only.");
        note("Do NOT enter your real NIC number.");
        note("Do NOT select real identity documents.");
        note("Photos are previewed on this phone only.");
        note("No NIC number, phone number or photo is uploaded.");

        page.addView(label(
            "Current KYC Status: " + kycStatus,
            18,BLUE,true
        ));

        note("User ID:");
        note(user.getUid());

        EditText name = makeField(
            "Demo Full Name",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText nic = makeField(
            "Demo NIC Number - fake test value only",
            InputType.TYPE_CLASS_TEXT
        );

        EditText phone = makeField(
            "Demo Phone Number (+94) - fake value only",
            InputType.TYPE_CLASS_PHONE
        );

        note("NIC FRONT PHOTO - DEMO PREVIEW");

        nicFrontPreview = createKycPreview();

        btn("Choose NIC Front Demo Image",() ->
            chooseKycPhoto(PICK_NIC_FRONT)
        );

        note("NIC BACK PHOTO - DEMO PREVIEW");

        nicBackPreview = createKycPreview();

        btn("Choose NIC Back Demo Image",() ->
            chooseKycPhoto(PICK_NIC_BACK)
        );

        note("SELFIE PHOTO - DEMO PREVIEW");
        note("Choose an existing sample photo. Live selfie verification is not included.");

        selfiePreview = createKycPreview();

        btn("Choose Selfie Demo Image",() ->
            chooseKycPhoto(PICK_SELFIE)
        );

        CheckBox consent = new CheckBox(this);

        consent.setText(
            "I understand this is a demo. No real identity information will be submitted."
        );

        page.addView(consent);

        btn("Submit Demo KYC",() -> {

            String demoName = name.getText().toString().trim();
            String demoNic = nic.getText().toString().trim();
            String demoPhone = phone.getText().toString().trim();

            if (demoName.isEmpty() ||
                demoNic.isEmpty() ||
                demoPhone.isEmpty()) {

                toast("Fill all demo fields");
                return;
            }

            if (!consent.isChecked()) {
                toast("Please accept the demo notice");
                return;
            }

            Map<String,Object> demoData = new HashMap<>();

            demoData.put("uid",user.getUid());
            demoData.put("status","Pending");
            demoData.put("demoOnly",true);
            demoData.put("submittedAt",FieldValue.serverTimestamp());

            db.collection("kyc")
                .document(user.getUid())
                .set(demoData,SetOptions.merge())
                .addOnSuccessListener(v -> {

                    kycStatus = "Pending";

                    toast("Demo KYC submitted!");

                    kyc();
                })
                .addOnFailureListener(err ->
                    toast("KYC save failed: " + errorMessage(err))
                );
        });

        btn("Home",this::showHome);
    }

    // ADMIN DASHBOARD

    private void admin() {

        start("Admin Dashboard Preview");

        note("ADMIN DEMO ONLY");
        note("This is not secure administrator access.");
        note("Do not use this for real KYC approvals.");

        tile("KYC Review",
            "View pending demo KYC applications",
            this::adminKycReview);

        tile("User Management",
            "User management preview",
            () -> adminDetail("User Management"));

        tile("Learning Content",
            "Manage lessons preview",
            () -> adminDetail("Learning Content"));

        tile("Reports & Audit",
            "Activity log preview",
            () -> adminDetail("Reports & Audit"));

        btn("Home",this::showHome);
    }

    // ADMIN KYC REVIEW

    private void adminKycReview() {

        start("KYC Review");

        note("DEMO KYC APPLICATIONS");
        note("Only demo status and User ID are displayed.");
        note("NIC numbers, phone numbers and photos are not stored.");

        db.collection("kyc")
            .whereEqualTo("demoOnly",true)
            .get()
            .addOnSuccessListener(snapshot -> {

                if (snapshot.isEmpty()) {

                    note("No demo KYC applications found.");

                    return;
                }

                for (DocumentSnapshot doc : snapshot.getDocuments()) {

                    String uid = doc.getId();

                    String status = doc.getString("status");

                    if (status == null) {
                        status = "Unknown";
                    }

                    LinearLayout box = new LinearLayout(this);

                    box.setOrientation(1);
                    box.setPadding(14,12,14,12);
                    box.setBackgroundColor(Color.WHITE);

                    box.addView(label(
                        "User ID: " + uid,
                        13,NAVY,true
                    ));

                    box.addView(label(
                        "Status: " + status,
                        16,BLUE,true
                    ));

                    page.addView(box);

                    if ("Pending".equalsIgnoreCase(status)) {

                        Button approve = new Button(this);

                        approve.setText("Approve");
                        approve.setAllCaps(false);

                        approve.setOnClickListener(v ->
                            setDemoKycStatus(uid,"Approved")
                        );

                        page.addView(approve);

                        Button reject = new Button(this);

                        reject.setText("Reject");
                        reject.setAllCaps(false);

                        reject.setOnClickListener(v ->
                            setDemoKycStatus(uid,"Rejected")
                        );

                        page.addView(reject);
                    }
                }
            })
            .addOnFailureListener(e ->
                toast("KYC loading failed: " + errorMessage(e))
            );

        btn("Refresh KYC List",this::adminKycReview);
        btn("Back to Admin",this::admin);
        btn("Home",this::showHome);
    }

    // APPROVE / REJECT DEMO KYC

    private void setDemoKycStatus(
        String uid,
        String newStatus
    ) {

        Map<String,Object> update = new HashMap<>();

        update.put("status",newStatus);
        update.put("reviewedAt",FieldValue.serverTimestamp());

        FirebaseUser reviewer = firebaseAuth.getCurrentUser();

        if (reviewer != null) {
            update.put("reviewedBy",reviewer.getUid());
        }

        db.collection("kyc")
            .document(uid)
            .update(update)
            .addOnSuccessListener(v -> {

                toast("Demo KYC " + newStatus);

                adminKycReview();
            })
            .addOnFailureListener(e ->
                toast("Update failed: " + errorMessage(e))
            );
    }

    private void adminDetail(String name) {

        start(name);

        note("This is a screen preview only.");
        note("No live administrative actions are available.");
        note("Admin access must be verified securely on a server.");

        btn("Back to Admin",this::admin);
    }

    // MEMBER DASHBOARD

    private void member() {

        start("Member Dashboard");

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {

            note("Name: " + user.getDisplayName());
            note("Email: " + user.getEmail());
            note("Phone: " + user.getPhoneNumber());
            note("User ID: " + user.getUid());
        }

        btn("Edit Profile",this::showEditProfile);

        tile("Learning Progress",
            "Demo progress: 0 of 8 lessons",
            this::learning);

        tile("KYC Status",
            "Current status: " + kycStatus,
            this::kyc);

        tile("Wallet",
            "No funds held in this demo",
            () -> {

                start("Wallet");

                note("Deposits and withdrawals are disabled.");

                btn("Home",this::showHome);
            });

        btn("Logout",() -> {

            firebaseAuth.signOut();

            kycStatus = "Not submitted";

            showLogin();
        });

        btn("Home",this::showHome);
    }

    @Override
    public void onBackPressed() {

        if (firebaseAuth.getCurrentUser() == null) {
            showLogin();
        } else {
            showHome();
        }
    }
    }
