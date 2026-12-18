package com.student.smartexpense.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.student.smartexpense.R;
import com.student.smartexpense.util.Prefs;

/** Email/password login through Firebase, with an offline option. */
public class LoginActivity extends AppCompatActivity {
    private EditText email;
    private EditText password;
    private Button signIn;
    private Button register;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        if (prefs.userId() != null) {
            openDashboard();
            return;
        }
        setContentView(R.layout.activity_login);
        email = findViewById(R.id.inputEmail);
        password = findViewById(R.id.inputPassword);
        signIn = findViewById(R.id.buttonSignIn);
        register = findViewById(R.id.buttonRegister);

        findViewById(R.id.buttonOffline).setOnClickListener(v -> enter(Prefs.LOCAL_USER));

        if (FirebaseApp.getApps(this).isEmpty()) { // no google-services.json
            signIn.setEnabled(false);
            register.setEnabled(false);
            TextView hint = findViewById(R.id.textHint);
            hint.setVisibility(View.VISIBLE);
            return;
        }
        signIn.setOnClickListener(v -> authenticate(false));
        register.setOnClickListener(v -> authenticate(true));
    }

    private void authenticate(boolean createAccount) {
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString();
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            email.setError("Enter a valid email");
            return;
        }
        if (pass.length() < 6) {
            password.setError("At least 6 characters");
            return;
        }
        setBusy(true);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        (createAccount ? auth.createUserWithEmailAndPassword(mail, pass)
                : auth.signInWithEmailAndPassword(mail, pass))
                .addOnCompleteListener(this, task -> {
                    setBusy(false);
                    FirebaseUser user = auth.getCurrentUser();
                    if (task.isSuccessful() && user != null) {
                        enter(user.getUid());
                    } else {
                        Exception e = task.getException();
                        Toast.makeText(this, e != null ? e.getLocalizedMessage()
                                : "Login failed", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setBusy(boolean busy) {
        signIn.setEnabled(!busy);
        register.setEnabled(!busy);
    }

    private void enter(String userId) {
        prefs.setUserId(userId);
        openDashboard();
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
