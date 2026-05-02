package projet.ensa.ma.threadsasynctaskethandler;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // 1) Références vers l’interface
    private TextView txtViewStatus;
    private ProgressBar progressionBar;
    private ImageView img;

    // 2) Handler lié au UI thread (Main thread)
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //  Lier les vues XML au code Java (findViewById)
        txtViewStatus = findViewById(R.id.txtViewStatus);
        progressionBar = findViewById(R.id.progressionBar);
        img = findViewById(R.id.image);

        Button boutLoadThread = findViewById(R.id.boutLoadThread);
        Button btnCalculAsyn = findViewById(R.id.btnCalculAsyn);
        Button btToast = findViewById(R.id.btToast);

        // Créer le Handler qui poste sur le UI thread
        mainHandler = new Handler(Looper.getMainLooper());

        //  Bouton Toast : doit toujours répondre immédiatement
        btToast.setOnClickListener(v ->
                Toast.makeText(getApplicationContext(), "UI réactive", Toast.LENGTH_SHORT).show()
        );

        //  Lancer un Thread pour charger une image sans bloquer
        boutLoadThread.setOnClickListener(v -> loadImageWithThread());

        //  Lancer un calcul lourd avec AsyncTask
        btnCalculAsyn.setOnClickListener(v -> new HeavyCalcTask().execute());
    }


    // PARTIE 1 : THREAD (niveau débutant)

    private void loadImageWithThread() {

        //Afficher la ProgressBar (UI thread)
        progressionBar.setVisibility(View.VISIBLE);
        progressionBar.setProgress(0);
        txtViewStatus.setText("Statuts : uploading image  (Thread)...");

        //  Créer un thread de fond
        new Thread(() -> {

            //  Simuler un travail long (ex: téléchargement)
            try {
                Thread.sleep(4000); // 4 secondes
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            //  Charger l'image en background
            // Ici on utilise l'icône du projet (mipmap)
            Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);

            //  PROBLÈME : on ne peut pas modifier l'UI ici !
            // Solution  revenir au UI thread avec Handler.post(...)
            mainHandler.post(() -> {
                img.setImageBitmap(bitmap);
                progressionBar.setVisibility(View.INVISIBLE);
                txtViewStatus.setText("Status :  image uploaded (Thread)");
            });

        }).start(); //  start() démarre réellement le thread
    }

    // -----------------------------------------
    // PARTIE 2 : ASYNCTASK (pédagogique)

    private class HeavyCalcTask extends AsyncTask<Void, Integer, Long> {

        //  Avant le traitement : UI thread
        @Override
        protected void onPreExecute() {
            progressionBar.setVisibility(View.VISIBLE);
            progressionBar.setProgress(0);
            txtViewStatus.setText("Status : heavy calcul  (AsyncTask)...");
        }

        //  Traitement long : Worker thread
        @Override
        protected Long doInBackground(Void... voids) {

            long result = 0;

            for (int i = 1; i <= 100; i++) {

                //    Simulation d'un calcul lourd

                for (int k = 0; k < 200000; k++) {
                    result += (i * k) % 7;
                }


                //    Mise à jour progression
                publishProgress(i); // Appelle onProgressUpdate sur UI thread
            }

            return result;
        }

        //  Pendant la progression : UI thread
        @Override
        protected void onProgressUpdate(Integer... values) {
            progressionBar.setProgress(values[0]);
        }

        //  Après le traitement : UI thread
        @Override
        protected void onPostExecute(Long result) {
            progressionBar.setVisibility(View.INVISIBLE);
            txtViewStatus.setText("Statut : calcul terminé résultat = " + result);
        }
    }
}