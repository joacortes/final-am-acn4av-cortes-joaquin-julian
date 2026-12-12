package com.example.cotizadorseguros;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class InicioActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView txtBienvenida;
    private TextView txtMatriculaProductor;
    private TextView txtEmailUsuario;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);

        // Inicialización de Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Vinculación de las vistas
        txtBienvenida = findViewById(R.id.txtBienvenida);
        txtMatriculaProductor = findViewById(R.id.txtMatriculaProductor);
        txtEmailUsuario = findViewById(R.id.txtEmailUsuario);

        // Obtener usuario autenticado
        FirebaseUser usuarioActual = mAuth.getCurrentUser();

        if (usuarioActual != null) {
            txtEmailUsuario.setText(usuarioActual.getEmail());
        }
    }

    public void nuevaCotizacion(View view) {

        Intent intent = new Intent(
                InicioActivity.this,
                MainActivity.class
        );

        startActivity(intent);
    }

    public void cerrarSesion(View view) {

        mAuth.signOut();

        Intent intent = new Intent(
                InicioActivity.this,
                LoginActivity.class
        );

        startActivity(intent);

        finish();
    }

    public void consultarCotizaciones(View view) {

        Intent intent = new Intent(
                InicioActivity.this,
                ConsultaCotizacionesActivity.class
        );

        startActivity(intent);
    }

    public void consultarPolizas(View view) {
        Intent intent = new Intent(
                InicioActivity.this,
                ConsultaPolizasActivity.class
        );

        startActivity(intent);
    }

    public void abrirPerfil(View view) {
        Intent intent = new Intent(
                InicioActivity.this,
                PerfilActivity.class
        );

        startActivity(intent);
    }

    private void cargarDatosProductor() {

        FirebaseUser usuarioActual =
                FirebaseAuth.getInstance().getCurrentUser();

        if (usuarioActual == null) {
            return;
        }

        String uid = usuarioActual.getUid();

        db.collection("productores")
                .document(uid)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        String nombre =
                                documento.getString("nombre");

                        String matricula =
                                documento.getString("matricula");

                        txtBienvenida.setText(
                                getString(
                                        R.string.inicio_bienvenida_productor,
                                        nombre
                                )
                        );

                        txtMatriculaProductor.setText(
                                getString(
                                        R.string.inicio_matricula_productor,
                                        matricula
                                )
                        );

                    } else {

                        txtMatriculaProductor.setText(
                                R.string.inicio_perfil_incompleto
                        );

                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            R.string.inicio_error_perfil,
                            Toast.LENGTH_SHORT
                    ).show();

                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        cargarDatosProductor();
    }
}