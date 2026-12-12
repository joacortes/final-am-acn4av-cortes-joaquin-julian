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
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.NumberFormat;
import java.util.Locale;

public class InicioActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView txtBienvenida;
    private TextView txtMatriculaProductor;
    private TextView txtEmailUsuario;

    private TextView txtCantidadCotizaciones;
    private TextView txtCantidadPolizas;
    private TextView txtTotalPrimas;
    private TextView txtTotalComisiones;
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
        txtCantidadCotizaciones = findViewById(R.id.txtCantidadCotizaciones);
        txtCantidadPolizas = findViewById(R.id.txtCantidadPolizas);
        txtTotalPrimas = findViewById(R.id.txtTotalPrimas);
        txtTotalComisiones = findViewById(R.id.txtTotalComisiones);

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

    private void cargarEstadisticas() {

        FirebaseUser usuarioActual = mAuth.getCurrentUser();

        if (usuarioActual == null) {
            return;
        }

        txtCantidadCotizaciones.setText(
                R.string.inicio_cargando_estadisticas
        );

        txtCantidadPolizas.setText("");
        txtTotalPrimas.setText("");
        txtTotalComisiones.setText("");

        db.collection("cotizaciones")
                .whereEqualTo("usuarioUid", usuarioActual.getUid())
                .get()
                .addOnSuccessListener(documentos -> {

                    int cantidadCotizaciones = 0;
                    int cantidadPolizas = 0;

                    double totalPrimas = 0;
                    double totalComisiones = 0;

                    for (QueryDocumentSnapshot documento : documentos) {

                        String estado = documento.getString("estado");

                        if (estado == null || "cotizada".equals(estado)) {

                            cantidadCotizaciones++;

                        } else if ("emitida".equals(estado)) {

                            cantidadPolizas++;

                            Double prima = documento.getDouble("prima");
                            Double comision = documento.getDouble("comision");

                            if (prima != null) {
                                totalPrimas += prima;
                            }

                            if (comision != null) {
                                totalComisiones += comision;
                            }
                        }
                    }

                    NumberFormat formatoMoneda =
                            NumberFormat.getCurrencyInstance(
                                    new Locale("es", "AR")
                            );

                    txtCantidadCotizaciones.setText(
                            getString(
                                    R.string.inicio_cantidad_cotizaciones,
                                    cantidadCotizaciones
                            )
                    );

                    txtCantidadPolizas.setText(
                            getString(
                                    R.string.inicio_cantidad_polizas,
                                    cantidadPolizas
                            )
                    );

                    txtTotalPrimas.setText(
                            getString(
                                    R.string.inicio_total_primas,
                                    formatoMoneda.format(totalPrimas)
                            )
                    );

                    txtTotalComisiones.setText(
                            getString(
                                    R.string.inicio_total_comisiones,
                                    formatoMoneda.format(totalComisiones)
                            )
                    );

                })
                .addOnFailureListener(e -> {

                    txtCantidadCotizaciones.setText(
                            R.string.inicio_error_estadisticas
                    );

                    Toast.makeText(
                            this,
                            R.string.inicio_error_estadisticas,
                            Toast.LENGTH_SHORT
                    ).show();

                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        cargarDatosProductor();
        cargarEstadisticas();
    }
}