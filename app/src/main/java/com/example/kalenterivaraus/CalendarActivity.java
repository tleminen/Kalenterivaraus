package com.example.kalenterivaraus;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.applandeo.materialcalendarview.CalendarView;
import com.applandeo.materialcalendarview.EventDay;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CalendarActivity extends AppCompatActivity {

    private AppDatabase db;
    private CalendarView calendarView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        // Alusta näkymä ja tietokanta
        calendarView = findViewById(R.id.fullCalendarView);
        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "aikavali-database").build();

        // Lataa varaukset ja näytä ne kalenterissa
        loadBookingsAndDisplayInCalendar();

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            // Sulje tämä aktiviteetti ja palaa edelliseen
            finish();
        });
    }

    private void loadBookingsAndDisplayInCalendar() {
        // Suorita tietokantahaku taustasäikeessä
        new Thread(() -> {
            List<Aikavali> allBookings = db.aikavaliDao().getAaikavalit();
            final List<EventDay> events = new ArrayList<>();

            // Käy läpi kaikki varaukset
            for (Aikavali booking : allBookings) {
                Calendar startCal = Calendar.getInstance();
                startCal.setTimeInMillis(booking.alku);

                Calendar endCal = Calendar.getInstance();
                endCal.setTimeInMillis(booking.loppu);

                // Käy läpi jokainen päivä varauksen sisällä ja lisää se tapahtumalistalle
                // Asetetaan ajaksi puolipäivä, jotta vältetään aikavyöhykeongelmat
                startCal.set(Calendar.HOUR_OF_DAY, 12);
                endCal.set(Calendar.HOUR_OF_DAY, 12);

                while (!startCal.after(endCal)) {
                    // Lisätään kopio kalenterista, jotta alkuperäinen ei muutu
                    events.add(new EventDay((Calendar) startCal.clone(), R.drawable.booked_day_background, Color.RED));
                    // Siirry seuraavaan päivään
                    startCal.add(Calendar.DATE, 1);
                }
            }

            // Päivitä käyttöliittymä pääsäikeessä
            runOnUiThread(() -> calendarView.setEvents(events));

        }).start();
    }
}