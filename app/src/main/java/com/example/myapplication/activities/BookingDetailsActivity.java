package com.example.myapplication.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.Booking;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.ReviewRepository;
import com.example.myapplication.utils.SessionManager;

public class BookingDetailsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvBookingId, tvStatusBadge, tvServiceName;
    private TextView tvPersonLabel, tvPersonName, tvPersonPhone;
    private TextView tvDateTime, tvAddress, tvProblemDescription;
    private Button btnCancelBooking, btnRateProvider;

    private BookingRepository bookingRepository;
    private ReviewRepository reviewRepository;
    private SessionManager sessionManager;

    private int bookingId = -1;
    private Booking currentBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        bookingRepository = new BookingRepository(this);
        reviewRepository = new ReviewRepository(this);
        sessionManager = new SessionManager(this);

        bookingId = getIntent().getIntExtra("BOOKING_ID", -1);

        btnBack = findViewById(R.id.btnBack);
        tvBookingId = findViewById(R.id.tvBookingId);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvServiceName = findViewById(R.id.tvServiceName);
        tvPersonLabel = findViewById(R.id.tvPersonLabel);
        tvPersonName = findViewById(R.id.tvPersonName);
        tvPersonPhone = findViewById(R.id.tvPersonPhone);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvAddress = findViewById(R.id.tvAddress);
        tvProblemDescription = findViewById(R.id.tvProblemDescription);
        btnCancelBooking = findViewById(R.id.btnCancelBooking);
        btnRateProvider = findViewById(R.id.btnRateProvider);

        btnBack.setOnClickListener(v -> finish());

        loadBookingDetails();

        tvPersonPhone.setOnClickListener(v -> {
            if (currentBooking != null) {
                String phone = "PROVIDER".equalsIgnoreCase(sessionManager.getUserRole()) ? currentBooking.getCustomerPhone() : currentBooking.getProviderPhone();
                if (phone != null && !phone.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                    startActivity(intent);
                }
            }
        });

        btnCancelBooking.setOnClickListener(v -> handleCancelBooking());
        btnRateProvider.setOnClickListener(v -> openReviewDialog());
    }

    private void loadBookingDetails() {
        currentBooking = bookingRepository.getBookingById(bookingId);
        if (currentBooking == null) {
            Toast.makeText(this, "Réservation introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvBookingId.setText("Réservation #" + currentBooking.getId());
        tvServiceName.setText(currentBooking.getServiceName());
        tvStatusBadge.setText(currentBooking.getStatus());
        tvDateTime.setText(currentBooking.getBookingDate() + " à " + currentBooking.getBookingTime());
        tvAddress.setText(currentBooking.getAddress());
        tvProblemDescription.setText(currentBooking.getProblemDescription());

        boolean isProvider = "PROVIDER".equalsIgnoreCase(sessionManager.getUserRole());
        if (isProvider) {
            tvPersonLabel.setText("Détails du Client");
            tvPersonName.setText(currentBooking.getCustomerName());
            tvPersonPhone.setText(currentBooking.getCustomerPhone());
        } else {
            tvPersonLabel.setText("Professionnel / Artisan");
            tvPersonName.setText(currentBooking.getProviderName());
            tvPersonPhone.setText(currentBooking.getProviderPhone());
        }

        String status = currentBooking.getStatus() != null ? currentBooking.getStatus().toUpperCase() : "PENDING";
        if (!isProvider) {
            if ("PENDING".equals(status)) {
                btnCancelBooking.setVisibility(View.VISIBLE);
                btnRateProvider.setVisibility(View.GONE);
            } else if ("COMPLETED".equals(status)) {
                btnCancelBooking.setVisibility(View.GONE);
                boolean alreadyReviewed = reviewRepository.hasReviewedBooking(currentBooking.getId());
                if (!alreadyReviewed) {
                    btnRateProvider.setVisibility(View.VISIBLE);
                } else {
                    btnRateProvider.setVisibility(View.GONE);
                }
            } else {
                btnCancelBooking.setVisibility(View.GONE);
                btnRateProvider.setVisibility(View.GONE);
            }
        } else {
            btnCancelBooking.setVisibility(View.GONE);
            btnRateProvider.setVisibility(View.GONE);
        }
    }

    private void handleCancelBooking() {
        new AlertDialog.Builder(this)
                .setTitle("Annuler la réservation")
                .setMessage("Voulez-vous vraiment annuler cette réservation ?")
                .setPositiveButton("Oui, annuler", (dialog, which) -> {
                    boolean success = bookingRepository.updateBookingStatus(bookingId, "CANCELLED");
                    if (success) {
                        Toast.makeText(BookingDetailsActivity.this, "Réservation annulée", Toast.LENGTH_SHORT).show();
                        loadBookingDetails();
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void openReviewDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_review, null);
        RatingBar dialogRatingBar = dialogView.findViewById(R.id.dialogRatingBar);
        EditText etReviewComment = dialogView.findViewById(R.id.etReviewComment);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Envoyer l'avis", (dialog, which) -> {
                    float rating = dialogRatingBar.getRating();
                    String comment = etReviewComment.getText().toString().trim();
                    int customerId = sessionManager.getUserId();

                    long result = reviewRepository.addReview(
                            currentBooking.getId(),
                            customerId,
                            currentBooking.getProviderId(),
                            rating,
                            comment
                    );

                    if (result > 0) {
                        Toast.makeText(BookingDetailsActivity.this, "Merci pour votre avis !", Toast.LENGTH_SHORT).show();
                        loadBookingDetails();
                    } else {
                        Toast.makeText(BookingDetailsActivity.this, "Erreur lors de l'envoi de l'avis.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
