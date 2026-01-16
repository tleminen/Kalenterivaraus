package com.example.kalenterivaraus;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.util.Pair;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import android.content.Intent;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private RecyclerView recyclerView;
    private AikavaliAdapter adapter;
    private EditText nameEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Varauksen nimi
        nameEditText = findViewById(R.id.nameEditText);

        // Alusta tietokanta
        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "aikavali-database").build();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadAikavalit();

        Button openPickerButton = findViewById(R.id.openDatePickerButton);
        openPickerButton.setOnClickListener(view -> {

            // Hae varatut päivät tietokannasta asynkronisesti
            new Thread(() -> {
                List<Aikavali> reservedDates = db.aikavaliDao().getAaikavalit();

                // Päivitä UI:ssa
                runOnUiThread(() -> {
                    // Rakenna rajoitteet
                    CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();

                    // Lisää validaattori, joka estää menneisyyden päivien valinnan
                    constraintsBuilder.setValidator(DateValidatorPointForward.from(MaterialDatePicker.todayInUtcMilliseconds()));

                    // Lisää DateValidatorRange, joka ottaa huomioon kaikki varatut aikavälit
                    constraintsBuilder.setValidator(new DateValidatorRange(reservedDates));

                    // Käytä dateRangePicker()-rakentajaa, jos haluat valita aikavälin
                    MaterialDatePicker<Pair<Long, Long>> dateRangePicker =
                            MaterialDatePicker.Builder.dateRangePicker()
                                    // ---------------------------------------------
                                    .setTitleText("Valitse aikaväli")
                                    .setCalendarConstraints(constraintsBuilder.build()) // Muista asettaa rajoitteet
                                    .build();

            dateRangePicker.show(getSupportFragmentManager(), "dateRangePicker");

            // Lisää kuuntelija valinnalle
            dateRangePicker.addOnPositiveButtonClickListener(selection -> {
                // Hae valittu aikaväli (Pair-objekti, jossa on alku- ja loppupäivän aikaleimat)
                Long startDate = selection.first;
                Long endDate = selection.second;

                String varauksenNimi = nameEditText.getText().toString();

                // Muunna aikaleimat haluamaasi muotoon (esim. Date-objekteiksi)
                // .....

                if (!varauksenNimi.isEmpty()) {
                    // Tarkista päällekkäisyydet
                    boolean isOverlapping = false;
                    for (Aikavali aikavali : reservedDates) {
                        if ((startDate >= aikavali.alku && startDate <= aikavali.loppu) || // Aloituspäivä varatun aikavälin sisällä
                                (endDate >= aikavali.alku && endDate <= aikavali.loppu) ||     // Lopetuspäivä varatun aikavälin sisällä
                                (startDate <= aikavali.alku && endDate >= aikavali.loppu)) {  // Valittu aikaväli ympäröi varatun aikavälin) {
                            isOverlapping = true;
                            break;
                        }
                    }

                    if (!isOverlapping) {
                        // Tallenna aikaväli ja nimi tietokantaan asynkronisesti
                        new Thread(() -> {
                            Aikavali aikavali = new Aikavali(startDate, endDate, varauksenNimi);
                            db.aikavaliDao().insert(aikavali);

                            // Päivitä UI:ssa
                            runOnUiThread(() -> {
                                showCustomToast("VARAUS ONNISTUI", R.color.green);
                                loadAikavalit(); // Päivitä RecyclerView
                                nameEditText.setText(""); // Tyhjennä nimikenttä


                            });
                        }).start();
                    } else {
                        showCustomToast("VARAUS EPÄONNISTUI\nSYY (Päällekkäinen varaus)", R.color.red);
                    }
                } else {
                    showCustomToast( "VARAUS EPÄONNISTUI\nSYY (Varaukse nimi puuttuu)", R.color.yellow);
                }

            });
        });
    }).start();
    });

        // button, jolla kalenteri avataan
        Button openCalendarActivityButton = findViewById(R.id.openCalendarActivityButton);

        openCalendarActivityButton.setOnClickListener(v -> {
            // Luo Intent, joka kertoo järjestelmälle, että haluamne avata CalendarActivityn.
            // Emme lähetä dataa mukana, koska CalendarActivity hakee tiedot itse.
            Intent intent = new Intent(MainActivity.this, CalendarActivity.class);
            startActivity(intent);
        });

}

    //recycleview tietokannan tietojen näyttäminen, poistaminen ja muokkaus
    private void loadAikavalit() {
        new Thread(() -> {
            //Haetaan tietokannasta varaukset
            List<Aikavali> aikavalit = db.aikavaliDao().getAaikavalit();

            // LISTAN JÄRJESTÄMINEN
            Collections.sort(aikavalit, new Comparator<Aikavali>() {
                @Override
                public int compare(Aikavali a1, Aikavali a2) {
                    long now = System.currentTimeMillis();

                    boolean a1IsInTheFuture = a1.alku >= now;
                    boolean a2IsInTheFuture = a2.alku >= now;

                    // Sääntö 1: Tuleva varaus on aina ennen mennyttä
                    if (a1IsInTheFuture && !a2IsInTheFuture) {
                        return -1; // a1 tulee ennen a2
                    }
                    if (!a1IsInTheFuture && a2IsInTheFuture) {
                        return 1; // a2 tulee ennen a1
                    }

                    // Sääntö 2: Jos molemmat ovat tulevaisuudessa, järjestä alkamisajan mukaan (aikaisin ensin)
                    if (a1IsInTheFuture && a2IsInTheFuture) {
                        return Long.compare(a1.alku, a2.alku);
                    }

                    // Sääntö 3: Jos molemmat ovat menneisyydessä, järjestä alkamisajan mukaan (uusin ensin)
                    // Järjestys on käänteinen, siksi Long.compare(a2.alku, a1.alku)
                    if (!a1IsInTheFuture && !a2IsInTheFuture) {
                        return Long.compare(a2.alku, a1.alku);
                    }

                    return 0; // Ovat muuten samanarvoisia
                }
            });

            runOnUiThread(() -> {
                if (adapter == null) {
                    adapter = new AikavaliAdapter(aikavalit, new AikavaliAdapter.OnItemClickListener() {
                        @Override
                        public void onEditClick(Aikavali aikavali) {
                            // Tässä avataan dialogi tai aktiviteetti muokkausta varten
                            Toast.makeText(MainActivity.this, "Muokkaus - Toimintoa ei ole vielä toteutettu", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onDeleteClick(Aikavali aikavali) {
                            // Vahvistusdialogin näyttäminen ennen poistoa
                            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                            builder.setTitle("Vahvista poisto");
                            builder.setMessage("Haluatko varmasti poistaa tämän varauksen?");

                            builder.setPositiveButton("Poista", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Käyttäjä klikkasi "Poista"-painiketta, poistetaan aikaväli
                                    new Thread(() -> {
                                        db.aikavaliDao().delete(aikavali);
                                        runOnUiThread(() -> {
                                            Toast.makeText(MainActivity.this, "Aikaväli poistettu", Toast.LENGTH_SHORT).show();
                                            loadAikavalit(); // Päivitä lista
                                        });
                                    }).start();
                                }
                            });

                            builder.setNegativeButton("Peruuta", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Käyttäjä peruutti dialogin, ei tehdä mitään
                                    dialog.dismiss();
                                }
                            });

                            // Luo ja näytä AlertDialog
                            AlertDialog dialog = builder.create();
                            dialog.show();
                        }
                    });
                    recyclerView.setAdapter(adapter);
                } else {
                    adapter.setAikavalit(aikavalit);
                }
                });
            }).start();
        }

    // Apumetodi mukautetun Toastin näyttämiseen
    private void showCustomToast(String message, int backgroundColor) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast, (ViewGroup) findViewById(R.id.custom_toast_container));

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        // Aseta taustaväri
        LinearLayout toastContainer = layout.findViewById(R.id.custom_toast_container);
        toastContainer.setBackgroundColor(getResources().getColor(backgroundColor));

        Toast toast = new Toast(getApplicationContext());
        toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }
}

// Apuluokka, joka estää valitsemasta varattuja päiviä (implementoi CalendarConstraints.Validator-rajapinnan)
class DateValidatorRange implements CalendarConstraints.DateValidator {
    List<Aikavali> reservedDates;

    DateValidatorRange(List<Aikavali> reservedDates) {
        this.reservedDates = reservedDates;
    }

    @Override
    public boolean isValid(long date) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(date);
        day.set(Calendar.HOUR_OF_DAY, 0); // Aseta tunti, minuutti ja sekunti nollaan
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        long paivainMillis = day.getTimeInMillis();

        // Tarkista, onko päivä varattujen päivien sisäpuolella
        for (Aikavali aikavali : reservedDates) {
            // Nollataan myös varauksen alku- ja loppupäivät keskiyöhön
            Calendar startOfBooking = Calendar.getInstance();
            startOfBooking.setTimeInMillis(aikavali.alku);
            startOfBooking.set(Calendar.HOUR_OF_DAY, 0);
            startOfBooking.set(Calendar.MINUTE, 0);
            startOfBooking.set(Calendar.SECOND, 0);
            startOfBooking.set(Calendar.MILLISECOND, 0);
            long startOfBookingMillis = startOfBooking.getTimeInMillis();

            Calendar endOfBooking = Calendar.getInstance();
            endOfBooking.setTimeInMillis(aikavali.loppu);
            endOfBooking.set(Calendar.HOUR_OF_DAY, 0);
            endOfBooking.set(Calendar.MINUTE, 0);
            endOfBooking.set(Calendar.SECOND, 0);
            endOfBooking.set(Calendar.MILLISECOND, 0);
            long endOfBookingMillis = endOfBooking.getTimeInMillis();
            // Jos päivä on varatun aikavälin sisällä, se ei ole kelvollinen
            if (paivainMillis >= startOfBookingMillis && paivainMillis <= endOfBookingMillis) {
                return false;
            }
        }
            // Jos päivä ei ole minkään varatun aikavälin sisällä, se on kelvollinen
            return true;
        }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull android.os.Parcel dest, int flags) {
    }

    public static final Parcelable.Creator<DateValidatorRange> CREATOR = new Parcelable.Creator<DateValidatorRange>() {
        @Override
        public DateValidatorRange createFromParcel(android.os.Parcel in) {
            return new DateValidatorRange(new ArrayList<>());
        }

        @Override
        public DateValidatorRange[] newArray(int size) {
            return new DateValidatorRange[size];
        }
    };
}

