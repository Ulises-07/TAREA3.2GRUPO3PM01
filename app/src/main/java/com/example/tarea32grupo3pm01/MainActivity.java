package com.example.tarea32grupo3pm01;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap miMapa;
    private FusedLocationProviderClient clienteUbicacionFusionada;
    private final int CODIGO_SOLICITUD_PERMISO = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        clienteUbicacionFusionada = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment fragmentoMapa = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragmento_mapa);

        if (fragmentoMapa != null) {
            fragmentoMapa.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        miMapa = googleMap;

        if (verificarPermisos()) {
            activarUbicacionEnMapa();
        } else {
            pedirPermisos();
        }
    }

    private void activarUbicacionEnMapa() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        miMapa.setMyLocationEnabled(true);
        miMapa.getUiSettings().setMyLocationButtonEnabled(true);

        obtenerUbicacionActual();
    }

    private void obtenerUbicacionActual() {
        try {
            Task<Location> tareaUbicacion = clienteUbicacionFusionada.getLastLocation();

            tareaUbicacion.addOnSuccessListener(new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location ubicacion) {
                    if (ubicacion != null) {
                        double latitudActual = ubicacion.getLatitude();
                        double longitudActual = ubicacion.getLongitude();

                        LatLng miPosicion = new LatLng(latitudActual, longitudActual);

                        miMapa.animateCamera(CameraUpdateFactory.newLatLngZoom(miPosicion, 15));

                        miMapa.addMarker(new MarkerOptions().position(miPosicion).title("Estás aquí"));

                        Toast.makeText(MainActivity.this,
                                "Ubicación encontrada: " + latitudActual + ", " + longitudActual,
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "No se pudo obtener la ubicación exacta.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }


    private boolean verificarPermisos() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void pedirPermisos() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                CODIGO_SOLICITUD_PERMISO);
    }

    @Override
    public void onRequestPermissionsResult(int codigoSolicitud, @NonNull String[] permisos, @NonNull int[] resultados) {
        super.onRequestPermissionsResult(codigoSolicitud, permisos, resultados);

        if (codigoSolicitud == CODIGO_SOLICITUD_PERMISO) {
            if (resultados.length > 0 && resultados[0] == PackageManager.PERMISSION_GRANTED) {
                activarUbicacionEnMapa();
            } else {
                Toast.makeText(this, "Se requiere permiso de ubicación para mostrar tu posición", Toast.LENGTH_LONG).show();
            }
        }
    }
}