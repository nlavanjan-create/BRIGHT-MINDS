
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
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    private static final int BLUE = Color.rgb(35,130,220);
    private static final int NAVY = Color.rgb(20,55,95);
    private static final int BG = Color.rgb(246,251,255);
    private static final int MUTED = Color.rgb(90,110,130);

    private LinearLayout page;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    private String kycStatus = "Not submitted";
    private String timeframe = "30m";

    private String verificationId;
    private String pendingPhoneNumber;
    private ForceResendingToken resendToken;
    private boolean phoneRegistration;
    private static final int PICK_PROFILE_PHOTO = 701;
    private ImageView profileImage;
    private Uri profilePhotoUri;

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

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0,7,0,7);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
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

        header.addView(label("BRIGHT MINDS",26,BLUE,true));
        header.addView(label(
            "TRADING ACADEMY  •  LEARN  •  TRADE  •  GROW",
            11,NAVY,true
        ));

        root.addView(header);

        ScrollView scroll = new ScrollView(this);

        page = new LinearLayout(this);
        page.setOrientation(1);
        page.setPadding(20,16,20,24);

        page.addView(label(heading,22,NAVY,true));

        scroll.addView(page);
        root.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        setContentView(root);
    }

    private void btn(String title, Runnable action) {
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

    private void tile(String title, String desc, Runnable action) {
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

    private EditText makeField(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setInputType(type);

        page.addView(e,
            new LinearLayout.LayoutParams(-1,-2));

        return e;
    }

    private void note(String s) {
        page.addView(label(s,14,Color.DKGRAY,false));
    }

    private void toast(String message) {
        Toast.makeText(this,message,Toast.LENGTH_LONG).show();
    }

    private String errorMessage(Exception e) {
        if (e == null || e.getMessage() == null) {
            return "Please try again.";
        }
        return e.getMessage();
    }

    // FIRESTORE USER PROFILE

    private void ensureUserProfile() {
        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        String uid = user.getUid();

        db.collection("users")
            .document(uid)
            .get()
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

                db.collection("users")
                    .document(uid)
                    .set(profile)
                    .addOnSuccessListener(v -> {
                        toast("Profile saved!");
                        showHome();
                    })
                    .addOnFailureListener(e -> {
                        toast("Profile save failed: " + errorMessage(e));
                        showHome();
                    });
            })
            .addOnFailureListener(e -> {
                toast("Profile loading failed: " + errorMessage(e));
                showHome();
            });
    }

    // EMAIL LOGIN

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

        btn("Login", () -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Enter email and password");
                return;
            }

            firebaseAuth.signInWithEmailAndPassword(e,p)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        toast("Login successful!");
                        ensureUserProfile();
                    } else {
                        toast("Login failed: " +
                            errorMessage(task.getException()));
                    }
                });
        });

        btn("Login with Phone OTP", () -> showPhoneAuth(false));
        btn("Create New Account", this::showRegister);
        btn("Forgot Password?", this::showForgotPassword);
    }

    // EMAIL REGISTER

    private void showRegister() {
        start("Create New Account");
        note("Join BRIGHT MINDS");

        EditText email = makeField(
            "Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText password = makeField(
            "Create password (minimum 6 characters)",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        EditText confirm = makeField(
            "Confirm password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        btn("Register", () -> {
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
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        toast("Account created!");
                        ensureUserProfile();
                    } else {
                        toast("Registration failed: " +
                            errorMessage(task.getException()));
                    }
                });
        });

        btn("Register with Phone OTP", () -> showPhoneAuth(true));
        btn("Back to Login",this::showLogin);
    }

    // PHONE OTP REGISTER AND LOGIN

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

        btn("Send OTP", () -> {
            String number = phone.getText().toString().trim();

            if (!number.matches("^\\+[1-9][0-9]{7,14}$")) {
                toast("Enter a valid number with country code. Example: +94771234567");
                return;
            }

            pendingPhoneNumber = number;
            resendToken = null;

            startPhoneVerification(number, null);
        });

        btn("Back", registration ? this::showRegister : this::showLogin);
    }

    private void startPhoneVerification(
        String phoneNumber,
        ForceResendingToken token
    ) {
        toast("Requesting OTP. Please wait...");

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
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks);

        if (token != null) {
            builder.setForceResendingToken(token);
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build());
    }

    // OTP ENTRY SCREEN

    private void showOtpVerification() {
        start("Verify Phone Number");

        note("OTP sent to: " + pendingPhoneNumber);
        note("Enter the 6-digit verification code.");

        EditText otp = makeField(
            "Enter 6-digit OTP",
            InputType.TYPE_CLASS_NUMBER
        );

        btn("Verify OTP", () -> {
            String code = otp.getText().toString().trim();

            if (code.length() != 6) {
                toast("Enter the 6-digit OTP");
                return;
            }

            if (verificationId == null) {
                toast("Please request OTP again");
                return;
            }

            PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId,code);

            signInWithPhoneCredential(credential);
        });

        btn("Resend OTP", () -> {
            if (pendingPhoneNumber == null) {
                toast("Enter your phone number again");
                showPhoneAuth(phoneRegistration);
                return;
            }

            startPhoneVerification(
                pendingPhoneNumber,
                resendToken
            );
        });

        btn("Change Phone Number", () ->
            showPhoneAuth(phoneRegistration));
    }

    // COMPLETE PHONE SIGN IN

    private void signInWithPhoneCredential(
        PhoneAuthCredential credential
    ) {
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this, task -> {

                if (task.isSuccessful()) {
                    verificationId = null;
                    resendToken = null;

                    toast("Phone verified! Login successful.");
                    ensureUserProfile();

                } else {
                    Exception e = task.getException();

                    if (e instanceof FirebaseAuthInvalidCredentialsException) {
                        toast("Invalid OTP. Please try again.");
                    } else {
                        toast("Phone login failed: " + errorMessage(e));
                    }
                }
            });
    }

    // FORGOT PASSWORD

    private void showForgotPassword() {
        start("Reset Password");
        note("Enter your registered email address.");

        EditText email = makeField(
            "Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        btn("Send Reset Email", () -> {
            String e = email.getText().toString().trim();

            if (e.isEmpty()) {
                toast("Enter your email");
                return;
            }

            firebaseAuth.sendPasswordResetEmail(e)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        toast("Password reset email sent");
                    } else {
                        toast("Reset failed: " +
                            errorMessage(task.getException()));
                    }
                });
        });

        btn("Back to Login",this::showLogin);
    }

    // HOME DASHBOARD

    private void showHome() {
        start("Welcome to BRIGHT MINDS");

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {
            if (user.getPhoneNumber() != null) {
                note("Phone: " + user.getPhoneNumber());
            } else {
                note("Account: " + user.getEmail());
            }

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

        tile("My Account",
            "Member profile and learning progress",
            this::member);

        tile("KYC Verification",
            "Status: " + kycStatus,
            this::kyc);

        tile("Admin Dashboard",
            "Admin information preview",
            this::admin);

        note("DEMO MODE — no real trades or funds.");
        note("Forex and CFD trading involve substantial risk.");

        btn("Logout", () -> {
            firebaseAuth.signOut();
            kycStatus = "Not submitted";
            toast("Logged out");
            showLogin();
        });
    }

    // LOAD KYC STATUS

    private void loadKycStatus() {
        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) return;

        db.collection("kyc")
            .document(user.getUid())
            .get()
            .addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    String status = snapshot.getString("status");
                    if (status != null) {
                        kycStatus = status;
                    }
                } else {
                    kycStatus = "Not submitted";
                }
            })
            .addOnFailureListener(e ->
                toast("KYC status loading failed: " + errorMessage(e))
            );
    }

    // LEARNING

    private void learning() {
        start("Forex Learning Hub");

        String[][] lessons = {
            {"01 What is Forex?","Exchange of one currency for another."},
            {"02 Currency pairs","Major, minor and exotic pairs."},
            {"03 Pips and spreads","Understand trading costs."},
            {"04 Candlestick charts","Learn open, high, low and close."},
            {"05 Trends and levels","Support and resistance."},
            {"06 Risk management","Position sizing and drawdown."},
            {"07 Trading psychology","Build a trading plan."},
            {"08 Demo practice","Practice before risking money."}
        };

        for (String[] l : lessons) {
            page.addView(label(l[0],17,BLUE,true));
            note(l[1]);
        }

        note("Educational content only.");
        btn("Home",this::showHome);
    }

    // TRADING

    private void trading() {
        start("Trading Dashboard");

        note("ILLUSTRATIVE DATA ONLY");
        note("EUR/USD 1.0800");
        note("GBP/USD 1.2700");
        note("USD/JPY 150.00");
        note("XAU/USD 2,150.00");

        page.addView(label("Chart timeframe",16,NAVY,true));

        LinearLayout row = new LinearLayout(this);

        for (String tf : new String[]{"30m","2H","4H","6H"}) {
            Button b = new Button(this);
            b.setText(tf);
            b.setAllCaps(false);

            b.setOnClickListener(v -> {
                timeframe = tf;
                trading();
            });

            row.addView(b,
                new LinearLayout.LayoutParams(0,-2,1));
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

                p.setColor(
                    vals[i]<prev ? 0xff16a56a : 0xffdf5b5b
                );

                p.setStrokeWidth(5);
                c.drawLine(x1,y1,x2,y2,p);
                prev=vals[i];
            }

            p.setColor(MUTED);
            p.setTextSize(12);
            c.drawText("SAMPLE CHART - NOT LIVE",12,18,p);
        }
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

    // KYC - DEMO SUBMISSION TO FIRESTORE

    private void kyc() {
        start("KYC Verification");

        note("DEMO KYC FORM");
        note("Do not enter real identity details here.");
        note("This is not a secure identity verification service.");

        page.addView(label(
            "Current KYC Status: " + kycStatus,
            18,BLUE,true
        ));

        EditText name = makeField(
            "Demo full name",
            InputType.TYPE_CLASS_TEXT
        );

        EditText email = makeField(
            "Demo email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        Spinner document = new Spinner(this);

        String[] types = {
            "Select document type",
            "Passport (demo)",
            "National ID (demo)",
            "Driving Licence (demo)"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            types
        );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        document.setAdapter(adapter);
        page.addView(document);

        CheckBox consent = new CheckBox(this);
        consent.setText("I agree to submit demo details.");
        page.addView(consent);

        btn("Submit Demo KYC", () -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();

            if (user == null) {
                toast("Please login first");
                showLogin();
                return;
            }

            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();

            if (n.isEmpty() || e.isEmpty()) {
                toast("Enter demo name and email");
                return;
            }

            if (document.getSelectedItemPosition() == 0) {
                toast("Select document type");
                return;
            }

            if (!consent.isChecked()) {
                toast("Please accept consent");
                return;
            }

            Map<String,Object> data = new HashMap<>();
            data.put("uid",user.getUid());
            data.put("demoName",n);
            data.put("demoEmail",e);
            data.put("demoDocument",document.getSelectedItem().toString());
            data.put("status","Pending");
            data.put("submittedAt",FieldValue.serverTimestamp());

            db.collection("kyc")
                .document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(v -> {
                    kycStatus = "Pending";
                    toast("Demo KYC saved to Firestore");
                    kyc();
                })
                .addOnFailureListener(err ->
                    toast("KYC save failed: " + errorMessage(err))
                );
        });

        btn("Home",this::showHome);
    }

    // ADMIN PREVIEW

    private void admin() {
        start("Admin Dashboard Preview");

        note("ADMIN PREVIEW ONLY");
        note("This screen does not grant administrator access.");
        note("User approvals require a trusted server.");
        note("KYC decisions must be made through secure admin tools.");

        tile("KYC Review",
            "Secure admin review is not configured yet",
            () -> adminDetail("KYC Review"));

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

    private void adminDetail(String name) {
        start(name);

        note("This is a screen preview only.");
        note("No live administrative actions are available.");
        note("Admin access must be verified securely on a server.");

        btn("Back to Admin",this::admin);
    }

    // MEMBER ACCOUNT

    private void member() {
        start("Member Dashboard");

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {
            note("Email: " + user.getEmail());
            note("Phone: " + user.getPhoneNumber());
            note("User ID: " + user.getUid());

            db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        note("Profile: Saved in Firestore");
                    } else {
                        note("Profile: Not found");
                    }
                })
                .addOnFailureListener(e ->
                    toast("Profile loading failed")
                );
        }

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
            toast("Logged out");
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
