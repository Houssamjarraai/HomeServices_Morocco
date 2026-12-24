package com.example.myapplication.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.Address;
import com.example.myapplication.models.Provider;
import com.example.myapplication.models.Service;
import com.example.myapplication.repositories.AddressRepository;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.repositories.ServiceRepository;
import com.example.myapplication.utils.DateUtils;
import com.example.myapplication.utils.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvProviderName, tvCategoryName, tvTotalPrice;
    private Spinner spinnerService;
    private Button btnSelectDate, btnSelectTime, btnConfirmBooking;
    private EditText etAddress, etProblemDescription;

    private ProviderRepository providerRepository;
    private ServiceRepository serviceRepository;
    private BookingRepository bookingRepository;
    private AddressRepository addressRepository;
    private SessionManager sessionManager;

    private int providerId = -1;
    private int categoryId = -1;

    private Provider provider;
    private List<Service> serviceList;
    private String selectedDate = "";
    private String selectedTime = "";
    private double calculatedPrice = 150.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        providerRepository = new ProviderRepository(this);
        serviceRepository = new ServiceRepository(this);
        bookingRepository = new BookingRepository(this);
        addressRepository = new AddressRepository(this);
        sessionManager = new SessionManager(this);

        providerId = getIntent().getIntExtra("PROVIDER_ID", -1);
        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);

        btnBack = findViewById(R.id.btnBack);
        tvProviderName = findViewById(R.id.tvProviderName);
        tvCategoryName = findViewById(R.id.tvCategoryName);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        spinnerService = findViewById(R.id.spinnerService);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        etAddress = findViewById(R.id.etAddress);
        etProblemDescription = findViewById(R.id.etProblemDescription);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        btnBack.setOnClickListener(v -> finish());

        loadProviderAndServices();
        prefillCustomerDefaultAddress();

        selectedDate = DateUtils.getCurrentDate();
        btnSelectDate.setText(selectedDate);
        selectedTime = "10:00 AM";
        btnSelectTime.setText(selectedTime);

        btnSelectDate.setOnClickListener(v -> openDatePicker());
        btnSelectTime.setOnClickListener(v -> openTimePicker());
        btnConfirmBooking.setOnClickListener(v -> handleConfirmBooking());
    }

    private void loadProviderAndServices() {
        provider = providerRepository.getProviderById(providerId);
        if (provider != null) {
            tvProviderName.setText(provider.getName());
            tvCategoryName.setText(provider.getCategoryName() != null ? provider.getCategoryName() : "Service");
            calculatedPrice = provider.getHourlyRate();
        }

        serviceList = serviceRepository.getServicesByCategory(categoryId > 0 ? categoryId : (provider != null ? provider.getCategoryId() : 1));
        List<String> names = new ArrayList<>();
        if (serviceList != null && !serviceList.isEmpty()) {
            for (Service s : serviceList) {
                names.add(s.getName() + " - " + String.format(Locale.getDefault(), "%.0f DH", s.getEstimatedPrice()));
            }
        } else {
            names.add("Intervention Standard - " + String.format(Locale.getDefault(), "%.0f DH", calculatedPrice));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerService.setAdapter(adapter);

        spinnerService.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (serviceList != null && position < serviceList.size()) {
                    calculatedPrice = serviceList.get(position).getEstimatedPrice();
                } else if (provider != null) {
                    calculatedPrice = provider.getHourlyRate();
                }
                tvTotalPrice.setText(String.format(Locale.getDefault(), "%.0f DH", calculatedPrice));
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        tvTotalPrice.setText(String.format(Locale.getDefault(), "%.0f DH", calculatedPrice));
    }

    private void prefillCustomerDefaultAddress() {
        int customerId = sessionManager.getUserId();
        List<Address> addresses = addressRepository.getAddressesForCustomer(customerId);
        if (addresses != null && !addresses.isEmpty()) {
            etAddress.setText(addresses.get(0).getFullAddress());
        }
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d);
            btnSelectDate.setText(selectedDate);
        }, year, month, day);
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void openTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(this, (view, h, m) -> {
            String amPm = h >= 12 ? "PM" : "AM";
            int formattedHour = h > 12 ? h - 12 : (h == 0 ? 12 : h);
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d %s", formattedHour, m, amPm);
            btnSelectTime.setText(selectedTime);
        }, hour, minute, false);
        dialog.show();
    }

    private void handleConfirmBooking() {
        String addressStr = etAddress.getText().toString().trim();
        String problemDesc = etProblemDescription.getText().toString().trim();

        if (TextUtils.isEmpty(addressStr)) {
            etAddress.setError("Veuillez saisir votre adresse");
            etAddress.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(problemDesc)) {
            etProblemDescription.setError("Veuillez décrire votre problème");
            etProblemDescription.requestFocus();
            return;
        }

        int customerId = sessionManager.getUserId();
        int selectedServiceIndex = spinnerService.getSelectedItemPosition();
        int selectedServiceId = (serviceList != null && selectedServiceIndex < serviceList.size()) ? serviceList.get(selectedServiceIndex).getId() : 1;

        long bookingId = bookingRepository.createBooking(
                customerId,
                providerId,
                selectedServiceId,
                selectedDate,
                selectedTime,
                addressStr,
                problemDesc,
                calculatedPrice
        );

        if (bookingId > 0) {
            Toast.makeText(this, "Réservation confirmée avec succès !", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(BookingActivity.this, BookingDetailsActivity.class);
            intent.putExtra("BOOKING_ID", (int) bookingId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de la réservation.", Toast.LENGTH_SHORT).show();
        }
    }
}
