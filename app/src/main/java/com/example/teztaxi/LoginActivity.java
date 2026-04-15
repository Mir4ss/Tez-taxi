package com.example.teztaxi;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoogleSignIn;
    private TextView tvForgotPassword, tvRegister;
    private ImageView ivTogglePassword;

    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase Auth инициализация
        mAuth = FirebaseAuth.getInstance();

        // Google Sign-In баптау
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        initViews();
        setRegisterSpannable();
        setListeners();
    }

    private void initViews() {
        etEmail          = findViewById(R.id.etEmail);
        etPassword       = findViewById(R.id.etPassword);
        btnLogin         = findViewById(R.id.btnLogin);
        btnGoogleSignIn  = findViewById(R.id.btnGoogleSignIn);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister       = findViewById(R.id.tvRegister);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
    }

    // "Don't have an account? Register" — Register бөлігін bold + түсті ету
    private void setRegisterSpannable() {
        String full = "Don't have an account? Register";
        SpannableString ss = new SpannableString(full);
        int start = full.indexOf("Register");
        ss.setSpan(new ForegroundColorSpan(0xFF162839), start, full.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new StyleSpan(Typeface.BOLD), start, full.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvRegister.setText(ss);
    }

    private void setListeners() {
        btnLogin.setOnClickListener(v -> loginWithEmail());
        btnGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
        tvForgotPassword.setOnClickListener(v -> forgotPassword());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
    }

    // ─── EMAIL / PASSWORD LOGIN ───────────────────────────────────────────────
    private void loginWithEmail() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email енгізіңіз");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Құпия сөз енгізіңіз");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null && user.isEmailVerified()) {
                            goToMain();
                        } else {
                            // Email расталмаған — қайта хат жіберу
                            if (user != null) user.sendEmailVerification();
                            mAuth.signOut();
                            showToast("Алдымен email-ды растаңыз. Хат жіберілді ✉️");
                            setLoading(false);
                        }
                    } else {
                        showToast("Қате: " + task.getException().getMessage());
                        setLoading(false);
                    }
                });
    }

    // ─── GOOGLE SIGN-IN ───────────────────────────────────────────────────────
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                showToast("Google қатесі: " + e.getMessage());
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        saveUserToFirestore(mAuth.getCurrentUser());
                        goToMain();
                    } else {
                        showToast("Google аутентификация қатесі");
                    }
                });
    }

    // ─── FIRESTORE — пайдаланушыны сақтау ────────────────────────────────────
    private void saveUserToFirestore(FirebaseUser user) {
        if (user == null) return;

        Map<String, Object> userData = new HashMap<>();
        userData.put("name",      user.getDisplayName() != null ? user.getDisplayName() : "");
        userData.put("email",     user.getEmail());
        userData.put("photoUrl",  user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "");
        userData.put("role",      "passenger"); // жолаушы немесе жүргізуші
        userData.put("createdAt", System.currentTimeMillis());

        // SetOptions.merge() — бар деректерді жоймайды
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(userData, SetOptions.merge())
                .addOnFailureListener(e ->
                        showToast("Деректер сақталмады: " + e.getMessage()));
    }

    // ─── FORGOT PASSWORD ──────────────────────────────────────────────────────
    private void forgotPassword() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            etEmail.setError("Email енгізіңіз");
            etEmail.requestFocus();
            return;
        }
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        showToast("Қалпына келтіру сілтемесі жіберілді ✉️");
                    } else {
                        showToast("Қате: " + task.getException().getMessage());
                    }
                });
    }

    // ─── PASSWORD VISIBILITY TOGGLE ───────────────────────────────────────────
    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            etPassword.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivTogglePassword.setImageResource(R.drawable.ic_visibility);
        } else {
            etPassword.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivTogglePassword.setImageResource(R.drawable.ic_visibility_off);
        }
        isPasswordVisible = !isPasswordVisible;
        etPassword.setSelection(etPassword.getText().length());
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────
    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Кіруде..." : "Login  →");
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void goToMain() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        // Базадан пайдаланушының құжатын оқимыз
        FirebaseFirestore.getInstance().collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("role")) {
                        String role = documentSnapshot.getString("role");

                        // Егер рөлі бұрыннан бар болса ғана MainActivity-ге (Hello World) өтеді
                        if (role != null && (role.equals("Client") || role.equals("Driver") || role.equals("Admin"))) {
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        } else {
                            // Рөлі жоқ болса, таңдау бетіне жібереміз
                            Intent intent = new Intent(LoginActivity.this, RoleSelectionActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }
                    } else {
                        // Құжат мүлдем жоқ болса (жаңадан Google арқылы кіргендер)
                        Intent intent = new Intent(LoginActivity.this, RoleSelectionActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }
                    finish();
                })
                .addOnFailureListener(e -> {
                    showToast("Базамен байланыс қатесі: " + e.getMessage());
                });
    }

    // ─── AUTO LOGIN ТЕКСЕРУ ───────────────────────────────────────────────────
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = mAuth.getCurrentUser();
        // Егер адам кіріп тұрса, тікелей MainActivity-ге емес, goToMain() арқылы Firestore-ды тексертіп барып жібереміз
        if (user != null && user.isEmailVerified()) {
            goToMain();
        }
    }
}