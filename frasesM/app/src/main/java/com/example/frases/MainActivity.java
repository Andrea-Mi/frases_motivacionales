package com.example.frases;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // URL de la API para frases en español (Quotable)
    private static final String URL = "https://api.quotable.io/random?language=es";

    // Vistas de la UI
    private TextView quoteTextView;
    private Button newQuoteButton, shareQuoteButton, changeBgButton;
    private ProgressBar progressBar;
    private RelativeLayout mainLayout;

    // Cola de solicitudes de Volley
    private RequestQueue requestQueue;

    // Array de colores de fondo
    private int[] backgroundColors;
    private int currentColorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar las vistas
        mainLayout = findViewById(R.id.main);
        quoteTextView = findViewById(R.id.quoteTextView);
        newQuoteButton = findViewById(R.id.newQuoteButton);
        shareQuoteButton = findViewById(R.id.shareQuoteButton);
        changeBgButton = findViewById(R.id.changeBgButton);
        progressBar = findViewById(R.id.progressBar);

        // Inicializar la cola de solicitudes de Volley
        requestQueue = Volley.newRequestQueue(this);

        // Inicializar el array de colores
        backgroundColors = new int[]{
                ContextCompat.getColor(this, R.color.background_1),
                ContextCompat.getColor(this, R.color.background_2),
                ContextCompat.getColor(this, R.color.background_3),
                ContextCompat.getColor(this, R.color.background_4)
        };

        // Configurar los listeners de los botones
        newQuoteButton.setOnClickListener(v -> fetchQuote());
        shareQuoteButton.setOnClickListener(v -> shareQuote());
        changeBgButton.setOnClickListener(v -> changeBackgroundColor());
    }

    /**
     * Realiza una solicitud a la API para obtener una nueva frase.
     */
    private void fetchQuote() {
        // Mostrar el ProgressBar y ocultar el TextView de la frase
        progressBar.setVisibility(View.VISIBLE);
        quoteTextView.setVisibility(View.GONE);

        // Crear la solicitud JSON (ahora es un JsonObjectRequest)
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                URL,
                null,
                response -> {
                    // Ocultar el ProgressBar
                    progressBar.setVisibility(View.GONE);
                    // Mostrar el TextView de la frase
                    quoteTextView.setVisibility(View.VISIBLE);
                    try {
                        String quote = response.getString("content");
                        String author = response.getString("author");
                        // Mostrar la frase y el autor en el TextView
                        quoteTextView.setText("\"" + quote + "\"\n- " + author);
                    } catch (JSONException e) {
                        // Manejar error de parseo de JSON
                        quoteTextView.setText("Error al parsear la respuesta.");
                        e.printStackTrace();
                    }
                },
                error -> {
                    // Ocultar el ProgressBar
                    progressBar.setVisibility(View.GONE);
                    // Mostrar el TextView de la frase
                    quoteTextView.setVisibility(View.VISIBLE);
                    // Manejar errores de red con un mensaje más claro
                    String errorMessage = "Error de red. Verifica tu conexión a internet.";
                    if (error instanceof com.android.volley.NoConnectionError || error.getCause() instanceof java.net.UnknownHostException) {
                        quoteTextView.setText(errorMessage);
                        Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    } else {
                        quoteTextView.setText("Error al obtener la frase.");
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

        // Agregar la solicitud a la cola
        requestQueue.add(jsonObjectRequest);
    }

    /**
     * Comparte la frase actual a través de otras aplicaciones.
     */
    private void shareQuote() {
        String quote = quoteTextView.getText().toString();
        if (!quote.isEmpty() && !quote.contains("Error")) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, quote);
            startActivity(Intent.createChooser(shareIntent, "Compartir frase vía"));
        } else {
            Toast.makeText(this, "No hay frase para compartir", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Cambia el color de fondo de la pantalla.
     */
    private void changeBackgroundColor() {
        currentColorIndex = (currentColorIndex + 1) % backgroundColors.length;
        mainLayout.setBackgroundColor(backgroundColors[currentColorIndex]);
    }
}