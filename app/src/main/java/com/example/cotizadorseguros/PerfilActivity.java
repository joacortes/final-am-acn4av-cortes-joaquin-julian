package com.example.cotizadorseguros;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import android.view.View;
import java.util.HashMap;
import java.util.Map;

public class PerfilActivity extends AppCompatActivity {

    private EditText inputNombre;
    private EditText inputApellido;
    private EditText inputDni;
    private EditText inputMatricula;
    private EditText inputTelefono;
    private EditText inputEmail;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String uidProductor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_perfil);
        inputNombre = findViewById(R.id.inputNombre);
        inputApellido = findViewById(R.id.inputApellido);
        inputDni = findViewById(R.id.inputDni);
        inputMatricula = findViewById(R.id.inputMatricula);
        inputTelefono = findViewById(R.id.inputTelefono);
        inputEmail = findViewById(R.id.inputEmail);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser usuarioActual = mAuth.getCurrentUser();

        if (usuarioActual != null) {

            uidProductor = usuarioActual.getUid();

            inputEmail.setText(usuarioActual.getEmail());

            cargarPerfil();

        } else {

            Toast.makeText(
                    this,
                    "No hay una sesión iniciada",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    public void guardarPerfil(View view) {

        String nombre = inputNombre.getText().toString().trim();
        String apellido = inputApellido.getText().toString().trim();
        String dni = inputDni.getText().toString().trim();
        String matricula = inputMatricula.getText().toString().trim();
        String telefono = inputTelefono.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();

        if (nombre.isEmpty()
                || apellido.isEmpty()
                || dni.isEmpty()
                || matricula.isEmpty()
                || telefono.isEmpty()) {

            Toast.makeText(
                    this,
                    R.string.perfil_error_campos,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (uidProductor == null) {
            return;
        }

        if (!dni.matches("[0-9]{7,8}")) {
            inputDni.setError(getString(R.string.perfil_error_dni));
            return;
        }

        if (!matricula.matches("[0-9]+")) {
            inputMatricula.setError(getString(R.string.perfil_error_matricula));
            return;
        }

        if (!telefono.matches("[0-9]{10,15}")) {
            inputTelefono.setError(getString(R.string.perfil_error_telefono));
            return;
        }

        Map<String, Object> productor = new HashMap<>();

        productor.put("nombre", nombre);
        productor.put("apellido", apellido);
        productor.put("dni", dni);
        productor.put("matricula", matricula);
        productor.put("telefono", telefono);
        productor.put("email", email);

        db.collection("productores")
                .document(uidProductor)
                .set(productor)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            R.string.perfil_guardado_correctamente,
                            Toast.LENGTH_SHORT
                    ).show();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    private void cargarPerfil() {

        db.collection("productores")
                .document(uidProductor)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        inputNombre.setText(documento.getString("nombre"));
                        inputApellido.setText(documento.getString("apellido"));
                        inputDni.setText(documento.getString("dni"));
                        inputMatricula.setText(documento.getString("matricula"));
                        inputTelefono.setText(documento.getString("telefono"));

                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            R.string.perfil_error_carga,
                            Toast.LENGTH_SHORT
                    ).show();

                });
    }

    public void volverInicio(View view) {
        finish();
    }

}